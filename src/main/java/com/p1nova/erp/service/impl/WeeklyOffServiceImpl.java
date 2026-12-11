package com.p1nova.erp.service.impl;

import com.p1nova.erp.dto.WeeklyOffResponseDTO;
import com.p1nova.erp.entity.Employee;
import com.p1nova.erp.entity.WeeklyOffSchedule;
import com.p1nova.erp.enums.EmployeeStatus;
import com.p1nova.erp.enums.WeekOffDay;
import com.p1nova.erp.exception.BadRequestException;
import com.p1nova.erp.exception.ResourceNotFoundException;
import com.p1nova.erp.repository.EmployeeRepository;
import com.p1nova.erp.repository.WeeklyOffScheduleRepository;
import com.p1nova.erp.service.WeeklyOffService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.p1nova.erp.entity.User;
import com.p1nova.erp.enums.Role;
import com.p1nova.erp.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import java.time.LocalDate;
import java.time.temporal.IsoFields;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class WeeklyOffServiceImpl implements WeeklyOffService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private WeeklyOffScheduleRepository weeklyOffScheduleRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public List<WeeklyOffResponseDTO> generateWeeklyOff(
            LocalDate weekStartDate) {

        if (weekStartDate == null
                || weekStartDate.getDayOfWeek()
                != java.time.DayOfWeek.MONDAY) {

            throw new BadRequestException(
                    "Week start date must be a Monday");
        }

        List<WeeklyOffSchedule> existing =
                weeklyOffScheduleRepository
                        .findByWeekStartDate(weekStartDate);

        if (!existing.isEmpty()) {
            return existing.stream()
                    .map(this::convertToResponse)
                    .toList();
        }

        List<Employee> eligibleEmployees =
                employeeRepository.findByStatus(EmployeeStatus.ACTIVE)
                        .stream()
                        .sorted(Comparator.comparing(Employee::getId))
                        .toList();

        if (eligibleEmployees.isEmpty()) {
            throw new BadRequestException(
                    "No eligible employees found for weekly off");
        }

        List<WeeklyOffSchedule> schedules =
                new ArrayList<>();

        /*
         * Even week:
         * First half  -> Saturday
         * Second half -> Sunday
         *
         * Odd week:
         * First half  -> Sunday
         * Second half -> Saturday
         */

        int weekNumber =
                weekStartDate.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)
                        + weekStartDate.getDayOfYear() / 7;

        boolean reverse = weekNumber % 2 != 0;

        int half = (eligibleEmployees.size() + 1) / 2;

        for (int i = 0; i < eligibleEmployees.size(); i++) {

            WeeklyOffSchedule schedule =
                    new WeeklyOffSchedule();

            schedule.setEmployee(eligibleEmployees.get(i));
            schedule.setWeekStartDate(weekStartDate);

            boolean firstHalf = i < half;

            if (!reverse) {
                schedule.setWeekOffDay(
                        firstHalf
                                ? WeekOffDay.SATURDAY
                                : WeekOffDay.SUNDAY
                );
            } else {
                schedule.setWeekOffDay(
                        firstHalf
                                ? WeekOffDay.SUNDAY
                                : WeekOffDay.SATURDAY
                );
            }

            schedules.add(schedule);
        }

        return weeklyOffScheduleRepository
                .saveAll(schedules)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    public List<WeeklyOffResponseDTO> getWeeklyOff(
            LocalDate weekStartDate) {

        if (weekStartDate == null
                || weekStartDate.getDayOfWeek()
                != java.time.DayOfWeek.MONDAY) {

            throw new BadRequestException(
                    "Week start date must be a Monday");
        }

        User user = getCurrentUser();

        List<WeeklyOffSchedule> schedules =
                weeklyOffScheduleRepository
                        .findByWeekStartDate(weekStartDate);

        if (user.getRole() == Role.EMPLOYEE) {

            if (user.getEmployee() == null) {
                throw new AccessDeniedException(
                        "Employee profile not linked");
            }

            Long ownEmployeeId =
                    user.getEmployee().getId();

            return schedules.stream()
                    .filter(schedule ->
                            schedule.getEmployee()
                                    .getId()
                                    .equals(ownEmployeeId))
                    .map(this::convertToResponse)
                    .toList();
        }

        if (user.getRole() == Role.TEAM_LEAD) {

            if (user.getEmployee() == null) {
                throw new AccessDeniedException(
                        "Team Lead profile not linked");
            }

            Long ownEmployeeId =
                    user.getEmployee().getId();

            return schedules.stream()
                    .filter(schedule ->
                            schedule.getEmployee()
                                    .getId()
                                    .equals(ownEmployeeId)
                                    || userRepository
                                    .findByEmployeeId(
                                            schedule.getEmployee()
                                                    .getId())
                                    .map(existingUser ->
                                            existingUser.getRole()
                                                    == Role.EMPLOYEE)
                                    .orElse(false))
                    .map(this::convertToResponse)
                    .toList();
        }

        if (user.getRole() == Role.CEO
                || user.getRole() == Role.MANAGER
                || user.getRole() == Role.HR) {

            return schedules.stream()
                    .map(this::convertToResponse)
                    .toList();
        }

        throw new AccessDeniedException(
                "Access denied");
    }

    @Override
    public WeeklyOffResponseDTO getEmployeeWeeklyOff(
            Long employeeId,
            LocalDate weekStartDate) {

        if (weekStartDate == null
                || weekStartDate.getDayOfWeek()
                != java.time.DayOfWeek.MONDAY) {

            throw new BadRequestException(
                    "Week start date must be a Monday");
        }

        User user = getCurrentUser();

        if (user.getRole() == Role.EMPLOYEE) {

            if (user.getEmployee() == null
                    || !user.getEmployee()
                    .getId()
                    .equals(employeeId)) {

                throw new AccessDeniedException(
                        "Employees can access only their own weekly off");
            }

        } else if (user.getRole() == Role.TEAM_LEAD) {

            if (user.getEmployee() == null) {

                throw new AccessDeniedException(
                        "Team Lead profile not linked");
            }

            boolean ownEmployee =
                    user.getEmployee()
                            .getId()
                            .equals(employeeId);

            boolean employeeUser =
                    userRepository
                            .findByEmployeeId(employeeId)
                            .map(existingUser ->
                                    existingUser.getRole()
                                            == Role.EMPLOYEE)
                            .orElse(false);

            if (!ownEmployee && !employeeUser) {

                throw new AccessDeniedException(
                        "Team Lead can access own or employee weekly off");
            }

        } else if (user.getRole() != Role.CEO
                && user.getRole() != Role.MANAGER
                && user.getRole() != Role.HR) {

            throw new AccessDeniedException(
                    "Access denied");
        }

        WeeklyOffSchedule schedule =
                weeklyOffScheduleRepository
                        .findByEmployeeIdAndWeekStartDate(
                                employeeId,
                                weekStartDate)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Weekly off not found"));

        return convertToResponse(schedule);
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

    private WeeklyOffResponseDTO convertToResponse(
            WeeklyOffSchedule schedule) {

        Employee employee = schedule.getEmployee();

        return new WeeklyOffResponseDTO(
                schedule.getId(),
                employee.getId(),
                employee.getName(),
                schedule.getWeekStartDate(),
                schedule.getWeekOffDay()
        );
    }
}