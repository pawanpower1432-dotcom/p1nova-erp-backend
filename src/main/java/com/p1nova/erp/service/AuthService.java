package com.p1nova.erp.service;

import java.util.List;
import com.p1nova.erp.dto.*;

public interface AuthService {

    AuthResponseDTO login(LoginRequestDTO request);

    AuthResponseDTO refreshToken(RefreshTokenRequestDTO request);

    void logout(RefreshTokenRequestDTO request);

    void updateRole(UpdateRoleRequestDTO request);

    String forgotPassword(ForgotPasswordRequestDTO request);

    String resetPassword(ResetPasswordRequestDTO request);

    void createUserAccount(CreateUserRequestDTO request);

    void changeCredentials(ChangeCredentialsRequestDTO request);

    List<UserResponseDTO> getAllUsers();
}