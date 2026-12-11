package com.p1nova.erp.service.impl;

import com.p1nova.erp.dto.AttendanceRequestDTO;
import com.p1nova.erp.dto.AttendanceResponseDTO;
import com.p1nova.erp.entity.*;
import com.p1nova.erp.enums.AttendanceStatus;
import com.p1nova.erp.enums.Role;
import com.p1nova.erp.exception.BadRequestException;
import com.p1nova.erp.exception.ResourceNotFoundException;
import com.p1nova.erp.repository.*;
import com.p1nova.erp.service.AttendanceService;
import com.p1nova.erp.service.NotificationService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class AttendanceServiceImpl implements AttendanceService {

    private static final int CHECK_IN_GRACE_MINUTES = 10;
    private static final int MAX_MONTHLY_LATE_EXCUSES = 3;

    @Value("${attendance.office.latitude}")
    private double officeLatitude;

    @Value("${attendance.office.longitude}")
    private double officeLongitude;

    @Value("${attendance.office.radius-meters}")
    private double officeRadiusMeters;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private WeeklyOffScheduleRepository weeklyOffScheduleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private TeamMemberRepository teamMemberRepository;

    @Autowired
    private NotificationService notificationService;

    @Override
    public AttendanceResponseDTO checkIn(
            AttendanceRequestDTO request) {

        User user = getCurrentUser();

        if (user.getRole() == Role.CEO) {
            throw new AccessDeniedException(
                    "CEO does not need to mark attendance");
        }

        if (user.getRole() == Role.EMPLOYEE) {

            validateOwnEmployee(
                    user,
                    request.getEmployeeId());

        } else if (user.getRole() == Role.TEAM_LEAD) {

            if (!isOwnOrTeamMember(
                    user,
                    request.getEmployeeId())) {

                throw new AccessDeniedException(
                        "Team Lead can mark attendance only for self or team members");
            }

        } else if (user.getRole() != Role.MANAGER
                && user.getRole() != Role.HR) {

            throw new AccessDeniedException(
                    "Access denied");
        }

        Employee employee =
                employeeRepository.findById(
                                request.getEmployeeId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Employee not found"));

        /*
         * Every employee must have a shift.
         */
        if (employee.getShift() == null) {
            throw new BadRequestException(
                    "Employee shift is not assigned");
        }

        if (Boolean.FALSE.equals(
                employee.getShift().getActive())) {

            throw new BadRequestException(
                    "Employee shift is inactive");
        }

        LocalDate today = LocalDate.now();

        if (attendanceRepository
                .findByEmployeeIdAndAttendanceDate(
                        request.getEmployeeId(),
                        today)
                .isPresent()) {

            throw new BadRequestException(
                    "Attendance already marked for today");
        }

        /*
         * Weekly off check
         */
        LocalDate weekStartDate =
                today.with(DayOfWeek.MONDAY);

        List<WeeklyOffSchedule> weeklyOffSchedules =
                weeklyOffScheduleRepository
                        .findByWeekStartDate(
                                weekStartDate);

        boolean isWeeklyOff =
                weeklyOffSchedules.stream()
                        .anyMatch(schedule ->
                                schedule.getEmployee()
                                        .getId()
                                        .equals(employee.getId())
                                        && schedule
                                        .getWeekOffDay()
                                        .name()
                                        .equalsIgnoreCase(
                                                today.getDayOfWeek()
                                                        .name()));

        if (isWeeklyOff) {

            Attendance attendance =
                    new Attendance();

            attendance.setEmployee(employee);
            attendance.setAttendanceDate(today);
            attendance.setStatus(
                    AttendanceStatus.WEEK_OFF);

            attendance.setLate(false);
            attendance.setLateMinutes(0);
            attendance.setLateReviewRequired(false);
            attendance.setLateReviewed(false);

            Attendance saved =
                    attendanceRepository.save(
                            attendance);

            return convertToResponse(saved);
        }

        /*
         * Location validation
         *
         * Employee must be inside the configured
         * office radius before check-in.
         */
        validateOfficeLocation(
                request.getLatitude(),
                request.getLongitude()
        );

        /*
         * Check-in
         */
        LocalDateTime checkIn =
                LocalDateTime.now();

        Attendance attendance =
                new Attendance();

        attendance.setEmployee(employee);
        attendance.setAttendanceDate(today);
        attendance.setCheckIn(checkIn);
        attendance.setStatus(
                AttendanceStatus.PRESENT);

        /*
         * Shift-based late calculation
         */
        Shift shift = employee.getShift();

        LocalTime shiftStart =
                shift.getStartTime();

        LocalDateTime shiftStartDateTime =
                LocalDateTime.of(
                        today,
                        shiftStart);

        LocalDateTime graceEnd =
                shiftStartDateTime.plusMinutes(
                        CHECK_IN_GRACE_MINUTES);

        boolean isLate =
                checkIn.isAfter(graceEnd);

        attendance.setLate(isLate);

        if (!isLate) {

            attendance.setLateMinutes(0);
            attendance.setLateReviewRequired(false);
            attendance.setLateReviewed(false);

        } else {

            long lateMinutes =
                    Duration.between(
                                    shiftStartDateTime,
                                    checkIn)
                            .toMinutes();

            attendance.setLateMinutes(
                    (int) lateMinutes);

            attendance.setLateReviewed(false);

            /*
             * Count previous late records in the
             * current calendar month.
             */
            LocalDate monthStart =
                    today.withDayOfMonth(1);

            LocalDate monthEnd =
                    today.withDayOfMonth(
                            today.lengthOfMonth());

            long previousLateCount =
                    attendanceRepository
                            .countByEmployeeIdAndAttendanceDateBetweenAndLateTrue(
                                    employee.getId(),
                                    monthStart,
                                    monthEnd);

            /*
             * First 3 late occurrences are allowed.
             *
             * If previous late count is already 3,
             * today's late is the 4th late.
             */
            boolean fourthLate =
                    previousLateCount
                            >= MAX_MONTHLY_LATE_EXCUSES;

            attendance.setLateReviewRequired(
                    fourthLate);

            if (fourthLate) {

                sendFourthLateNotifications(
                        employee,
                        checkIn,
                        previousLateCount + 1
                );
            }
        }

        Attendance saved =
                attendanceRepository.save(
                        attendance);

        return convertToResponse(saved);
    }

    private void validateOfficeLocation(
            Double latitude,
            Double longitude) {

        if (latitude == null
                || longitude == null) {

            throw new BadRequestException(
                    "Location is required for attendance check-in");
        }

        if (latitude < -90
                || latitude > 90) {

            throw new BadRequestException(
                    "Invalid latitude");
        }

        if (longitude < -180
                || longitude > 180) {

            throw new BadRequestException(
                    "Invalid longitude");
        }

        double distanceMeters =
                calculateDistanceInMeters(
                        latitude,
                        longitude,
                        officeLatitude,
                        officeLongitude
                );

        if (distanceMeters > officeRadiusMeters) {

            throw new AccessDeniedException(
                    "You are outside the office location. " +
                            "Attendance can be marked only within " +
                            (int) officeRadiusMeters +
                            " meters of the office.");
        }
    }

    private double calculateDistanceInMeters(
            double latitude1,
            double longitude1,
            double latitude2,
            double longitude2) {

        final double earthRadiusMeters =
                6_371_000;

        double lat1Radians =
                Math.toRadians(latitude1);

        double lat2Radians =
                Math.toRadians(latitude2);

        double deltaLatitude =
                Math.toRadians(
                        latitude2 - latitude1);

        double deltaLongitude =
                Math.toRadians(
                        longitude2 - longitude1);

        double a =
                Math.sin(deltaLatitude / 2)
                        * Math.sin(deltaLatitude / 2)
                        + Math.cos(lat1Radians)
                        * Math.cos(lat2Radians)
                        * Math.sin(deltaLongitude / 2)
                        * Math.sin(deltaLongitude / 2);

        double c =
                2 * Math.atan2(
                        Math.sqrt(a),
                        Math.sqrt(1 - a));

        return earthRadiusMeters * c;
    }

    @Override
    public AttendanceResponseDTO checkOut(
            Long employeeId) {

        User user = getCurrentUser();

        if (user.getRole() == Role.CEO) {
            throw new AccessDeniedException(
                    "CEO does not need to mark attendance");
        }

        if (user.getRole() == Role.EMPLOYEE) {

            validateOwnEmployee(
                    user,
                    employeeId);

        } else if (user.getRole() == Role.TEAM_LEAD) {

            if (!isOwnOrTeamMember(
                    user,
                    employeeId)) {

                throw new AccessDeniedException(
                        "Team Lead can mark attendance only for self or team members");
            }

        } else if (user.getRole() != Role.MANAGER
                && user.getRole() != Role.HR) {

            throw new AccessDeniedException(
                    "Access denied");
        }

        Attendance attendance =
                attendanceRepository
                        .findByEmployeeIdAndAttendanceDate(
                                employeeId,
                                LocalDate.now())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Today's attendance not found"));

        if (attendance.getStatus()
                == AttendanceStatus.WEEK_OFF) {

            throw new BadRequestException(
                    "Employee is on weekly off today");
        }

        if (attendance.getCheckOut() != null) {

            throw new BadRequestException(
                    "Employee already checked out");
        }

        if (attendance.getCheckIn() == null) {

            throw new BadRequestException(
                    "Employee has not checked in");
        }

        LocalDateTime checkOut =
                LocalDateTime.now();

        attendance.setCheckOut(checkOut);

        Duration duration =
                Duration.between(
                        attendance.getCheckIn(),
                        checkOut);

        double workingHours =
                duration.toMinutes() / 60.0;

        attendance.setWorkingHours(
                Math.round(
                        workingHours * 100.0) / 100.0);

        /*
         * Existing half-day logic preserved.
         */
        if (workingHours < 4) {

            attendance.setStatus(
                    AttendanceStatus.HALF_DAY);

        } else {

            attendance.setStatus(
                    AttendanceStatus.PRESENT);
        }

        Attendance saved =
                attendanceRepository.save(
                        attendance);

        return convertToResponse(saved);
    }

    @Override
    public AttendanceResponseDTO getAttendanceById(
            Long id) {

        User user = getCurrentUser();

        Attendance attendance =
                attendanceRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Attendance not found"));

        Long employeeId =
                attendance.getEmployee().getId();

        if (user.getRole() == Role.EMPLOYEE) {

            validateOwnEmployee(
                    user,
                    employeeId);

        } else if (user.getRole() == Role.TEAM_LEAD) {

            if (!isOwnOrTeamMember(
                    user,
                    employeeId)) {

                throw new AccessDeniedException(
                        "Team Lead can view only self or team member attendance");
            }

        } else if (user.getRole() != Role.CEO
                && user.getRole() != Role.MANAGER
                && user.getRole() != Role.HR) {

            throw new AccessDeniedException(
                    "Access denied");
        }

        return convertToResponse(attendance);
    }

    @Override
    public List<AttendanceResponseDTO> getAllAttendance() {

        User user = getCurrentUser();

        if (user.getRole() == Role.EMPLOYEE) {

            if (user.getEmployee() == null) {
                throw new AccessDeniedException(
                        "Employee profile not linked");
            }

            return attendanceRepository
                    .findByEmployeeId(
                            user.getEmployee().getId())
                    .stream()
                    .map(this::convertToResponse)
                    .toList();
        }

        if (user.getRole() == Role.TEAM_LEAD) {

            if (user.getEmployee() == null) {
                throw new AccessDeniedException(
                        "Team Lead profile not linked");
            }

            return attendanceRepository.findAll()
                    .stream()
                    .filter(attendance ->
                            isOwnOrTeamMember(
                                    user,
                                    attendance.getEmployee().getId()))
                    .map(this::convertToResponse)
                    .toList();
        }

        if (user.getRole() == Role.CEO
                || user.getRole() == Role.MANAGER
                || user.getRole() == Role.HR) {

            return attendanceRepository.findAll()
                    .stream()
                    .map(this::convertToResponse)
                    .toList();
        }

        throw new AccessDeniedException(
                "Access denied");
    }

    @Override
    public List<AttendanceResponseDTO> getEmployeeAttendance(
            Long employeeId) {

        User user = getCurrentUser();

        if (user.getRole() == Role.EMPLOYEE) {

            validateOwnEmployee(
                    user,
                    employeeId);

        } else if (user.getRole() == Role.TEAM_LEAD) {

            if (!isOwnOrTeamMember(
                    user,
                    employeeId)) {

                throw new AccessDeniedException(
                        "Team Lead can view only self or team member attendance");
            }

        } else if (user.getRole() == Role.CEO
                || user.getRole() == Role.MANAGER
                || user.getRole() == Role.HR) {

            employeeRepository.findById(employeeId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Employee not found"));

        } else {

            throw new AccessDeniedException(
                    "Access denied");
        }

        return attendanceRepository
                .findByEmployeeId(employeeId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    private void validateOwnEmployee(
            User user,
            Long employeeId) {

        if (user.getEmployee() == null
                || !user.getEmployee()
                .getId()
                .equals(employeeId)) {

            throw new AccessDeniedException(
                    "Users can access only their own attendance");
        }
    }

    private boolean isOwnOrTeamMember(
            User user,
            Long employeeId) {

        if (user.getEmployee() == null) {
            return false;
        }

        Long teamLeadId =
                user.getEmployee().getId();

        // Team Lead's own attendance
        if (teamLeadId.equals(employeeId)) {
            return true;
        }

        Team team =
                teamRepository.findAll()
                        .stream()
                        .filter(existingTeam ->
                                existingTeam.getTeamLead() != null
                                        && existingTeam.getTeamLead()
                                        .getId()
                                        .equals(teamLeadId))
                        .findFirst()
                        .orElse(null);

        if (team == null) {
            return false;
        }

        return teamMemberRepository
                .existsByTeamIdAndEmployeeId(
                        team.getId(),
                        employeeId);
    }

    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new AccessDeniedException(
                    "Authentication required");
        }

        return userRepository
                .findByUsername(
                        authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"));
    }

    private void sendFourthLateNotifications(
            Employee employee,
            LocalDateTime checkIn,
            long monthlyLateCount) {

        String employeeName = employee.getName();
        Long employeeId = employee.getId();

        String shiftName =
                employee.getShift() != null
                        ? employee.getShift().getName()
                        : "N/A";

        String title =
                "4th Late Attendance - Review Required";

        String message =
                "Employee: " + employeeName
                        + " (ID: " + employeeId + ")"
                        + "\nDate: " + checkIn.toLocalDate()
                        + "\nShift: " + shiftName
                        + "\nCheck-in: " + checkIn.toLocalTime()
                        + "\nMonthly late count: " + monthlyLateCount
                        + "\nAction: Review and decide Full Day or Half Day.";

        /*
         * Notify all HR users
         */
        userRepository.findByRole(Role.HR)
                .forEach(user -> {

                    if (user.getEmployee() != null) {

                        notificationService.createNotification(
                                user.getEmployee().getId(),
                                title,
                                message
                        );
                    }
                });

        /*
         * Notify all Manager users
         */
        userRepository.findByRole(Role.MANAGER)
                .forEach(user -> {

                    if (user.getEmployee() != null) {

                        notificationService.createNotification(
                                user.getEmployee().getId(),
                                title,
                                message
                        );
                    }
                });

        /*
         * Notify the Team Lead of this employee's team
         */
        Team employeeTeam =
                teamRepository.findAll()
                        .stream()
                        .filter(team ->
                                teamMemberRepository
                                        .existsByTeamIdAndEmployeeId(
                                                team.getId(),
                                                employeeId))
                        .findFirst()
                        .orElse(null);

        if (employeeTeam != null
                && employeeTeam.getTeamLead() != null) {

            notificationService.createNotification(
                    employeeTeam.getTeamLead().getId(),
                    title,
                    message
            );
        }
    }

    private AttendanceResponseDTO convertToResponse(
            Attendance attendance) {

        return new AttendanceResponseDTO(
                attendance.getId(),
                attendance.getEmployee().getId(),
                attendance.getAttendanceDate(),
                attendance.getCheckIn(),
                attendance.getCheckOut(),
                attendance.getWorkingHours(),
                attendance.getStatus(),
                attendance.getLate(),
                attendance.getLateMinutes(),
                attendance.getLateReviewRequired(),
                attendance.getLateReviewed()
        );
    }
}