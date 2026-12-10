package com.training.employeemanagement.service;

import com.training.employeemanagement.dto.CreateEmployeeRequest;
import com.training.employeemanagement.dto.EmployeeResponse;
import com.training.employeemanagement.dto.UpdateEmployeeRequest;
import com.training.employeemanagement.exception.DuplicateEmailException;
import com.training.employeemanagement.exception.ResourceNotFoundException;
import com.training.employeemanagement.model.Employee;
import com.training.employeemanagement.model.Status;
import com.training.employeemanagement.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

    private CreateEmployeeRequest createRequest() {
        CreateEmployeeRequest r = new CreateEmployeeRequest();
        r.setFirstName(" Priya ");
        r.setLastName("Sharma");
        r.setEmail("  Priya.Sharma@Company.com ");
        r.setMobileNumber("9876543210");
        r.setDepartment(" IT ");
        r.setDesignation("Software Engineer");
        r.setSalary(new BigDecimal("55000"));
        r.setJoiningDate(LocalDate.of(2024, 6, 15));
        return r;
    }

    private UpdateEmployeeRequest updateRequest(String email) {
        UpdateEmployeeRequest r = new UpdateEmployeeRequest();
        r.setFirstName("Priya");
        r.setLastName("Sharma");
        r.setEmail(email);
        r.setMobileNumber("9876543210");
        r.setDepartment("Engineering");
        r.setDesignation("Senior Engineer");
        r.setSalary(new BigDecimal("65000"));
        r.setJoiningDate(LocalDate.of(2024, 6, 15));
        return r;
    }

    private Employee existingEmployee(Status status) {
        Employee e = new Employee("Priya", "Sharma", "priya.sharma@company.com", "9876543210",
                "IT", "Software Engineer", new BigDecimal("55000"), LocalDate.of(2024, 6, 15), status);
        e.setId("emp123");
        return e;
    }

    @Test
    void createEmployee_normalizesEmail_trimsFields_andDefaultsToActive() {
        when(employeeRepository.existsByEmailIgnoreCase("priya.sharma@company.com")).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> {
            Employee e = inv.getArgument(0);
            e.setId("emp123");
            return e;
        });

        EmployeeResponse response = employeeService.createEmployee(createRequest());

        ArgumentCaptor<Employee> saved = ArgumentCaptor.forClass(Employee.class);
        verify(employeeRepository).save(saved.capture());
        assertEquals("priya.sharma@company.com", saved.getValue().getEmail());
        assertEquals("Priya", saved.getValue().getFirstName());
        assertEquals("IT", saved.getValue().getDepartment());
        assertEquals(Status.ACTIVE, saved.getValue().getStatus());
        assertEquals("emp123", response.id());
    }

    @Test
    void createEmployee_duplicateEmail_throwsAndDoesNotSave() {
        when(employeeRepository.existsByEmailIgnoreCase("priya.sharma@company.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> employeeService.createEmployee(createRequest()));
        verify(employeeRepository, never()).save(any());
    }

    @Test
    void getEmployeeById_unknownId_throwsNotFound() {
        when(employeeRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> employeeService.getEmployeeById("missing"));
    }

    @Test
    void getEmployeesByDepartment_trimsInputAndMapsResults() {
        when(employeeRepository.findByDepartmentIgnoreCase("IT"))
                .thenReturn(List.of(existingEmployee(Status.ACTIVE)));

        List<EmployeeResponse> result = employeeService.getEmployeesByDepartment("  IT ");

        assertEquals(1, result.size());
        assertEquals("IT", result.get(0).department());
    }

    @Test
    void updateEmployee_withoutStatus_keepsExistingStatus() {
        when(employeeRepository.findById("emp123")).thenReturn(Optional.of(existingEmployee(Status.INACTIVE)));
        when(employeeRepository.existsByEmailIgnoreCaseAndIdNot("priya.sharma@company.com", "emp123"))
                .thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        EmployeeResponse response =
                employeeService.updateEmployee("emp123", updateRequest("priya.sharma@company.com"));

        assertEquals("Engineering", response.department());
        assertEquals(new BigDecimal("65000"), response.salary());
        assertEquals(Status.INACTIVE, response.status());
    }

    @Test
    void updateEmployee_withStatus_changesStatus() {
        when(employeeRepository.findById("emp123")).thenReturn(Optional.of(existingEmployee(Status.ACTIVE)));
        when(employeeRepository.existsByEmailIgnoreCaseAndIdNot("priya.sharma@company.com", "emp123"))
                .thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateEmployeeRequest request = updateRequest("priya.sharma@company.com");
        request.setStatus(Status.INACTIVE);

        assertEquals(Status.INACTIVE, employeeService.updateEmployee("emp123", request).status());
    }

    @Test
    void updateEmployee_emailUsedByAnotherEmployee_throwsDuplicate() {
        when(employeeRepository.findById("emp123")).thenReturn(Optional.of(existingEmployee(Status.ACTIVE)));
        when(employeeRepository.existsByEmailIgnoreCaseAndIdNot("taken@company.com", "emp123"))
                .thenReturn(true);

        assertThrows(DuplicateEmailException.class,
                () -> employeeService.updateEmployee("emp123", updateRequest("taken@company.com")));
        verify(employeeRepository, never()).save(any());
    }

    @Test
    void deleteEmployee_unknownId_throwsNotFound() {
        when(employeeRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> employeeService.deleteEmployee("missing"));
        verify(employeeRepository, never()).delete(any());
    }

    @Test
    void deleteEmployee_existingId_deletesDocument() {
        Employee employee = existingEmployee(Status.ACTIVE);
        when(employeeRepository.findById("emp123")).thenReturn(Optional.of(employee));

        employeeService.deleteEmployee("emp123");

        verify(employeeRepository).delete(employee);
    }
}
