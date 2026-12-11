package com.training.employeemanagement.service;

import com.training.employeemanagement.dto.CreateEmployeeRequest;
import com.training.employeemanagement.dto.EmployeeResponse;
import com.training.employeemanagement.dto.UpdateEmployeeRequest;
import com.training.employeemanagement.exception.DuplicateEmailException;
import com.training.employeemanagement.exception.ResourceNotFoundException;
import com.training.employeemanagement.model.Employee;
import com.training.employeemanagement.model.Status;
import com.training.employeemanagement.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public EmployeeResponse createEmployee(CreateEmployeeRequest request) {
        String email = normalizeEmail(request.getEmail());

        if (employeeRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEmailException("An employee with this email already exists");
        }

        Employee employee = new Employee(
                request.getFirstName().trim(),
                request.getLastName().trim(),
                email,
                request.getMobileNumber(),
                request.getDepartment().trim(),
                request.getDesignation().trim(),
                request.getSalary(),
                request.getJoiningDate(),
                Status.ACTIVE
        );

        return toResponse(employeeRepository.save(employee));
    }

    public List<EmployeeResponse> getAllEmployees() {
        return employeeRepository.findAll().stream().map(this::toResponse).toList();
    }

    public List<EmployeeResponse> getEmployeesByDepartment(String department) {
        return employeeRepository.findByDepartmentIgnoreCase(department.trim())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public EmployeeResponse getEmployeeById(String id) {
        return toResponse(findEmployee(id));
    }

    public EmployeeResponse updateEmployee(String id, UpdateEmployeeRequest request) {
        Employee employee = findEmployee(id);
        String email = normalizeEmail(request.getEmail());

        if (employeeRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateEmailException("That email is already used by another employee");
        }

        employee.setFirstName(request.getFirstName().trim());
        employee.setLastName(request.getLastName().trim());
        employee.setEmail(email);
        employee.setMobileNumber(request.getMobileNumber());
        employee.setDepartment(request.getDepartment().trim());
        employee.setDesignation(request.getDesignation().trim());
        employee.setSalary(request.getSalary());
        employee.setJoiningDate(request.getJoiningDate());

        // Only change status when the client sent one.
        if (request.getStatus() != null) {
            employee.setStatus(request.getStatus());
        }

        return toResponse(employeeRepository.save(employee));
    }

    public void deleteEmployee(String id) {
        Employee employee = findEmployee(id);
        employeeRepository.delete(employee);
    }

    private Employee findEmployee(String id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getMobileNumber(),
                employee.getDepartment(),
                employee.getDesignation(),
                employee.getSalary(),
                employee.getJoiningDate(),
                employee.getStatus()
        );
    }
}
