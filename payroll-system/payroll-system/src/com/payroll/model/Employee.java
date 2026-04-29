package com.payroll.model;

import java.time.LocalDate;

public class Employee {
    private int       empId;
    private String    name;
    private String    email;
    private String    phone;
    private String    designation;
    private int       deptId;
    private String    deptName;       // joined column for display
    private double    basicSalary;
    private LocalDate joinDate;

    public Employee() { }

    // Getters & setters
    public int       getEmpId()       { return empId; }
    public String    getName()        { return name; }
    public String    getEmail()       { return email; }
    public String    getPhone()       { return phone; }
    public String    getDesignation() { return designation; }
    public int       getDeptId()      { return deptId; }
    public String    getDeptName()    { return deptName; }
    public double    getBasicSalary() { return basicSalary; }
    public LocalDate getJoinDate()    { return joinDate; }

    public void setEmpId(int empId)               { this.empId = empId; }
    public void setName(String name)              { this.name = name; }
    public void setEmail(String email)            { this.email = email; }
    public void setPhone(String phone)            { this.phone = phone; }
    public void setDesignation(String designation){ this.designation = designation; }
    public void setDeptId(int deptId)             { this.deptId = deptId; }
    public void setDeptName(String deptName)      { this.deptName = deptName; }
    public void setBasicSalary(double basicSalary){ this.basicSalary = basicSalary; }
    public void setJoinDate(LocalDate joinDate)   { this.joinDate = joinDate; }

    @Override
    public String toString() {
        return String.format(
            "ID:%-4d | %-22s | %-20s | %-18s | Dept:%-15s | Basic: %.2f",
            empId, name, email == null ? "-" : email,
            designation == null ? "-" : designation,
            deptName == null ? "-" : deptName,
            basicSalary);
    }
}
