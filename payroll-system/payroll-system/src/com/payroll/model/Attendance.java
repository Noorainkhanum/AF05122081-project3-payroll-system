package com.payroll.model;

import java.time.LocalDate;

public class Attendance {
    private int       attId;
    private int       empId;
    private LocalDate attDate;
    private String    status;   // PRESENT / ABSENT / LEAVE

    public Attendance() { }

    public Attendance(int empId, LocalDate attDate, String status) {
        this.empId   = empId;
        this.attDate = attDate;
        this.status  = status;
    }

    public int       getAttId()   { return attId; }
    public int       getEmpId()   { return empId; }
    public LocalDate getAttDate() { return attDate; }
    public String    getStatus()  { return status; }

    public void setAttId(int attId)             { this.attId = attId; }
    public void setEmpId(int empId)             { this.empId = empId; }
    public void setAttDate(LocalDate attDate)   { this.attDate = attDate; }
    public void setStatus(String status)        { this.status = status; }
}
