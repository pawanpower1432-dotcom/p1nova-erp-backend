package com.p1nova.erp.service.impl;

import com.p1nova.erp.dto.*;
import com.p1nova.erp.entity.Employee;
import com.p1nova.erp.entity.PasswordResetToken;
import com.p1nova.erp.entity.RefreshToken;
import com.p1nova.erp.entity.User;
import com.p1nova.erp.enums.EmployeeStatus;
import com.p1nova.erp.enums.Role;
import com.p1nova.erp.exception.BadRequestException;
import com.p1nova.erp.exception.ResourceNotFoundException;
import com.p1nova.erp.repository.EmployeeRepository;
import com.p1nova.erp.repository.PasswordResetTokenRepository;
import com.p1nova.erp.repository.UserRepository;
import com.p1nova.erp.security.JwtService;
import com.p1nova.erp.service.AuthService;
import com.p1nova.erp.service.EmailService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HexFormat;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmployeeRepository employeeRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailService emailService;
    private final RefreshTokenService refreshTokenService;

    public AuthServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            EmployeeRepository employeeRepository,
            PasswordResetTokenRepository passwordResetTokenRepository,
            EmailService emailService,
            RefreshTokenService refreshTokenService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.employeeRepository = employeeRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.emailService = emailService;
        this.refreshTokenService = refreshTokenService;
    }

    // LOGIN
    @Override
    @Transactional(noRollbackFor = BadRequestException.class)
    public AuthResponseDTO login(LoginRequestDTO request) {

        User user = userRepository
                .findByUsername(request.getUsername())
                .orElseThrow(() ->
                        new BadRequestException(
                                "Invalid username or password"));

        // Account disabled check
        if (!user.isEnabled()) {
            throw new BadRequestException(
                    "Account is disabled");
        }

        // Account lock expiry check
        if (!user.isAccountNonLocked()) {

            if (user.getLockedUntil() != null
                    && LocalDateTime.now().isBefore(user.getLockedUntil())) {

                throw new BadRequestException(
                        "Account temporarily locked. Try again later.");
            }

            // Unlock after lock duration
            user.setAccountNonLocked(true);
            user.setFailedLoginAttempts(0);
            user.setLockedUntil(null);
        }

        // Password validation
        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            int attempts = user.getFailedLoginAttempts() + 1;
            user.setFailedLoginAttempts(attempts);

            if (attempts >= 5) {
                user.setAccountNonLocked(false);
                user.setLockedUntil(LocalDateTime.now().plusMinutes(15));
            }

            userRepository.save(user);

            throw new BadRequestException(
                    "Invalid username or password");
        }

        Employee employee = user.getEmployee();

        validateEmployeeStatus(employee);

        // Reset failed attempts after successful login
        user.setFailedLoginAttempts(0);
        user.setAccountNonLocked(true);
        user.setLockedUntil(null);

        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        String accessToken =
                jwtService.generateAccessToken(
                        user.getUsername(),
                        user.getRole().name(),
                        user.getTokenVersion()
                );

        String refreshToken =
                refreshTokenService.createRefreshToken(user);

        Long employeeId = employee != null
                ? employee.getId()
                : null;

        return new AuthResponseDTO(
                accessToken,
                refreshToken,
                employeeId,
                user.getRole().name(),
                user.isMustChangePassword());
    }

    // REFRESH ACCESS TOKEN AND ROTATE REFRESH TOKEN
    @Override
    @Transactional(noRollbackFor = BadRequestException.class)
    public AuthResponseDTO refreshToken(
            RefreshTokenRequestDTO request) {

        if (request == null
                || request.getRefreshToken() == null
                || request.getRefreshToken().isBlank()) {

            throw new BadRequestException(
                    "Refresh token is required");
        }

        String rawRefreshToken = request.getRefreshToken();

        // 1. Validate existing database token
        RefreshToken storedToken =
                refreshTokenService.validateRefreshToken(
                        rawRefreshToken);

        // 2. Get token owner
        User user = storedToken.getUser();

        if (!user.isEnabled() || !user.isAccountNonLocked()) {
            refreshTokenService.revokeAllUserTokens(user.getId());

            throw new BadRequestException(
                    "Account is unavailable");
        }

        // 3. Verify employee status
        Employee employee = user.getEmployee();

        if (employee != null
                && employee.getStatus() != EmployeeStatus.ACTIVE) {

            refreshTokenService.revokeAllUserTokens(user.getId());

            throw new BadRequestException(
                    "Your employee account is currently inactive. Please contact HR.");
        }

        // 4. Rotate refresh token
        String newRefreshToken =
                refreshTokenService.rotateRefreshToken(
                        rawRefreshToken);

        // 5. Generate new access token
        String newAccessToken =
                jwtService.generateAccessToken(
                        user.getUsername(),
                        user.getRole().name(),
                        user.getTokenVersion()
                );

        // 6. Get employee ID
        Long employeeId = employee != null
                ? employee.getId()
                : null;

        // 7. Return new authentication response
        return new AuthResponseDTO(
                newAccessToken,
                newRefreshToken,
                employeeId,
                user.getRole().name(),
                user.isMustChangePassword());
    }

    // UPDATE USER ROLE
    @Override
    @Transactional
    public void updateRole(UpdateRoleRequestDTO request) {

        Long CEO_USER_ID = userRepository.findByRole(Role.CEO)
                .stream()
                .map(User::getId)
                .findFirst()
                .orElse(null);

        User user = userRepository
                .findByUsername(request.getUsername())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"));

        // Protect the designated CEO account using immutable User ID
        if (CEO_USER_ID != null &&
                CEO_USER_ID.equals(user.getId())) {

            if (request.getRole() != Role.CEO) {
                throw new BadRequestException(
                        "CEO account role cannot be changed");
            }

            return;
        }

        // Prevent other users from becoming CEO
        if (request.getRole() == Role.CEO) {
            throw new BadRequestException(
                    "Only the designated CEO account can have CEO role");
        }

        // Update role
        user.setRole(request.getRole());

        // Invalidate existing access tokens
        Integer currentVersion = user.getTokenVersion();

        user.setTokenVersion(
                currentVersion == null ? 1 : currentVersion + 1
        );

        userRepository.save(user);

        // Revoke all refresh sessions
        refreshTokenService.revokeAllUserTokens(user.getId());
    }

    // FORGOT PASSWORD
    @Override
    @Transactional
    public String forgotPassword(
            ForgotPasswordRequestDTO request) {

        userRepository.findByUsernameForUpdate(request.getUsername())
                .ifPresent(user -> {

                    LocalDateTime now = LocalDateTime.now();

                    long recentRequests =
                            passwordResetTokenRepository
                                    .countByUser_IdAndCreatedAtAfter(
                                            user.getId(),
                                            now.minusMinutes(15));

                    if (recentRequests >= 3) {
                        return;
                    }

                    String tokenValue = UUID.randomUUID().toString();

                    String tokenHash;

                    try {
                        tokenHash = HexFormat.of().formatHex(
                                MessageDigest.getInstance("SHA-256")
                                        .digest(tokenValue.getBytes(StandardCharsets.UTF_8))
                        );
                    } catch (NoSuchAlgorithmException exception) {
                        throw new IllegalStateException(
                                "SHA-256 algorithm unavailable", exception);
                    }

                    PasswordResetToken resetToken =
                            new PasswordResetToken(
                                    tokenHash,
                                    user,
                                    LocalDateTime.now().plusMinutes(15));

                    passwordResetTokenRepository.save(resetToken);

                    String email = user.getEmployee() != null
                            ? user.getEmployee().getEmail()
                            : user.getUsername();

                    emailService.sendPasswordResetEmail(
                            email,
                            tokenValue);
                });

        return "If the account exists, password reset instructions will be sent to the registered email";
    }

    // CREATE USER ACCOUNT
    @Override
    @Transactional
    public void createUserAccount(
            CreateUserRequestDTO request) {

        User currentUser = getCurrentUser();

        if (currentUser.getRole() != Role.HR) {
            throw new AccessDeniedException(
                    "Only HR can create user accounts");
        }

        Employee employee = employeeRepository
                .findById(request.getEmployeeId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found"));

        if (userRepository
                .findByEmployeeId(request.getEmployeeId())
                .isPresent()) {

            throw new BadRequestException(
                    "User account already exists for this employee");
        }

        if (userRepository
                .findByUsername(request.getUsername())
                .isPresent()) {

            throw new BadRequestException(
                    "Username already exists");
        }

        if (request.getRole() != Role.EMPLOYEE
                && request.getRole() != Role.TEAM_LEAD) {

            throw new AccessDeniedException(
                    "HR can create only Employee or Team Lead accounts");
        }

        User user = new User();

        user.setUsername(request.getUsername());

        user.setPassword(
                passwordEncoder.encode(request.getPassword()));

        user.setRole(request.getRole());
        user.setMustChangePassword(true);
        user.setEmployee(employee);

        userRepository.save(user);
    }

    // RESET PASSWORD
    @Override
    @Transactional
    public String resetPassword(
            ResetPasswordRequestDTO request) {

        String tokenHash;

        try {
            tokenHash = HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256")
                            .digest(
                                    request.getToken()
                                            .getBytes(StandardCharsets.UTF_8)
                            )
            );
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 algorithm unavailable", exception);
        }

        PasswordResetToken resetToken =
                passwordResetTokenRepository
                        .findByTokenHashForUpdate(tokenHash)
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Invalid reset token"));

        if (resetToken.isUsed()) {
            throw new BadRequestException(
                    "Reset token has already been used");
        }

        if (resetToken.getExpiryTime()
                .isBefore(LocalDateTime.now())) {

            throw new BadRequestException(
                    "Reset token has expired");
        }

        User user = resetToken.getUser();

        user.setPassword(
                passwordEncoder.encode(
                        request.getNewPassword()));

        user.setMustChangePassword(true);

        // Invalidate existing access tokens
        user.setTokenVersion(user.getTokenVersion() + 1);

        // Reset failed login attempts
        user.setFailedLoginAttempts(0);
        user.setAccountNonLocked(true);
        user.setLockedUntil(null);

        userRepository.save(user);

        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);

        // Revoke all existing refresh sessions
        refreshTokenService.revokeAllUserTokens(user.getId());

        return "Password reset successfully";
    }

    // CHANGE USERNAME AND PASSWORD
    @Override
    @Transactional
    public void changeCredentials(
            ChangeCredentialsRequestDTO request) {

        User user = getCurrentUser();

        if (!passwordEncoder.matches(
                request.getCurrentPassword(),
                user.getPassword())) {

            throw new BadRequestException(
                    "Current password is incorrect");
        }

        if (userRepository
                .findByUsername(request.getNewUsername())
                .filter(existingUser ->
                        !existingUser.getId().equals(user.getId()))
                .isPresent()) {

            throw new BadRequestException(
                    "Username already exists");
        }

        user.setUsername(request.getNewUsername());

        user.setPassword(
                passwordEncoder.encode(
                        request.getNewPassword()));

        user.setMustChangePassword(false);

        // Invalidate existing access tokens
        Integer currentVersion = user.getTokenVersion();

        user.setTokenVersion(
                currentVersion == null ? 1 : currentVersion + 1
        );

        userRepository.save(user);

        // Revoke all refresh sessions
        refreshTokenService.revokeAllUserTokens(user.getId());
    }

    // GET ALL USERS
    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDTO> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(user -> {

                    Employee employee = user.getEmployee();

                    String employeeName = null;
                    String email = null;
                    String department = null;
                    EmployeeStatus status = null;

                    if (employee != null) {

                        employeeName = employee.getName();
                        email = employee.getEmail();
                        status = employee.getStatus();

                        if (employee.getDepartment() != null) {
                            department =
                                    employee.getDepartment()
                                            .getDepartmentName();
                        }
                    }

                    return new UserResponseDTO(
                            user.getId(),
                            user.getUsername(),
                            employeeName,
                            email,
                            department,
                            user.getRole(),
                            status,
                            user.getLastLogin()
                    );
                })
                .toList();
    }

    // VALIDATE EMPLOYEE STATUS
    private void validateEmployeeStatus(Employee employee) {

        if (employee != null
                && employee.getStatus() != EmployeeStatus.ACTIVE) {

            throw new BadRequestException(
                    "Your employee account is currently inactive. Please contact HR.");
        }
    }

    @Override
    @Transactional
    public void logout(RefreshTokenRequestDTO request) {

        if (request == null ||
                request.getRefreshToken() == null ||
                request.getRefreshToken().isBlank()) {

            throw new BadRequestException("Refresh token is required");
        }

        // Validate the current refresh token
        var refreshToken = refreshTokenService.validateRefreshToken(
                request.getRefreshToken()
        );

        var user = refreshToken.getUser();

        // Revoke all refresh tokens for this user
        refreshTokenService.revokeAllUserTokens(user.getId());

        // Invalidate all previously issued access tokens
        Integer currentVersion = user.getTokenVersion();

        user.setTokenVersion(
                currentVersion == null ? 1 : currentVersion + 1
        );
    }

    // GET CURRENT AUTHENTICATED USER
    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            throw new AccessDeniedException(
                    "Authentication required");
        }

        return userRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"));
    }
}