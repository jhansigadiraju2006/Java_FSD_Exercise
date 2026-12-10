package com.training.employeemanagement.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;
import java.time.LocalDate;

@Document(collection = "employees")
public class Employee {

    @Id
    private String id;

    private String firstName;
    private String lastName;
    private String email;
    private String mobileNumber;
    private String department;
    private String designation;

    // Stored as a MongoDB Decimal128 (exact decimal) instead of a string.
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal salary;

    private LocalDate joiningDate;
    private Status status = Status.ACTIVE;

    public Employee() {
    }

    public Employee(String firstName, String lastName, String email, String mobileNumber,
                    String department, String designation, BigDecimal salary,
                    LocalDate joiningDate, Status status) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.mobileNumber = mobileNumber;
        this.department = department;
        this.designation = designation;
        this.salary = salary;
        this.joiningDate = joiningDate;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public BigDecimal getSalary() { return salary; }
    public void setSalary(BigDecimal salary) { this.salary = salary; }

    public LocalDate getJoiningDate() { return joiningDate; }
    public void setJoiningDate(LocalDate joiningDate) { this.joiningDate = joiningDate; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
