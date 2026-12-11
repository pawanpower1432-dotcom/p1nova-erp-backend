package com.p1nova.erp.service.impl;

import com.p1nova.erp.entity.Attendance;
import com.p1nova.erp.entity.Employee;
import com.p1nova.erp.entity.Shift;
import com.p1nova.erp.enums.AttendanceStatus;
import com.p1nova.erp.repository.AttendanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class AttendanceAutoCheckoutService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    /*
     * Runs every minute.
     *
     * It checks employees who have checked in
     * but have not checked out yet.
     */
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void autoCheckoutEmployees() {

        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        List<Attendance> openAttendances =
                attendanceRepository
                        .findByAttendanceDateAndCheckInIsNotNullAndCheckOutIsNull(
                                today
                        );

        for (Attendance attendance : openAttendances) {

            Employee employee =
                    attendance.getEmployee();

            if (employee == null
                    || employee.getShift() == null) {
                continue;
            }

            Shift shift =
                    employee.getShift();

            if (Boolean.FALSE.equals(
                    shift.getActive())) {
                continue;
            }

            LocalTime shiftEnd =
                    shift.getEndTime();

            LocalDateTime shiftEndDateTime =
                    LocalDateTime.of(
                            today,
                            shiftEnd
                    );

            /*
             * Auto checkout only after shift end.
             */
            if (!now.isBefore(shiftEndDateTime)) {

                performAutoCheckout(
                        attendance,
                        shiftEndDateTime
                );
            }
        }
    }

    private void performAutoCheckout(
            Attendance attendance,
            LocalDateTime checkOutTime) {

        if (attendance.getCheckIn() == null
                || attendance.getCheckOut() != null) {
            return;
        }

        attendance.setCheckOut(
                checkOutTime
        );

        Duration duration =
                Duration.between(
                        attendance.getCheckIn(),
                        checkOutTime
                );

        double workingHours =
                duration.toMinutes() / 60.0;

        attendance.setWorkingHours(
                Math.round(
                        workingHours * 100.0
                ) / 100.0
        );

        /*
         * Preserve existing half-day rule.
         */
        if (workingHours < 4) {

            attendance.setStatus(
                    AttendanceStatus.HALF_DAY
            );

        } else {

            attendance.setStatus(
                    AttendanceStatus.PRESENT
            );
        }

        attendanceRepository.save(
                attendance
        );
    }
}