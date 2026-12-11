package com.training.employeemanagement.dto;

import com.training.employeemanagement.model.Status;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeResponse(
        String id,
        String firstName,
        String lastName,
        String email,
        String mobileNumber,
        String department,
        String designation,
        BigDecimal salary,
        LocalDate joiningDate,
        Status status
) {
}
