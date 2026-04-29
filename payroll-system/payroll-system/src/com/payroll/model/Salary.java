package com.payroll.model;

public class Salary {
    private int    salaryId;
    private int    empId;
    private String monthYear;
    private double basic;
    private double allowances;
    private double deductions;
    private double bonus;
    private double netSalary;

    public Salary() { }

    public Salary(int empId, String monthYear, double basic,
                  double allowances, double deductions, double bonus) {
        this.empId      = empId;
        this.monthYear  = monthYear;
        this.basic      = basic;
        this.allowances = allowances;
        this.deductions = deductions;
        this.bonus      = bonus;
        this.netSalary  = basic + allowances + bonus - deductions;
    }

    public int    getSalaryId()   { return salaryId; }
    public int    getEmpId()      { return empId; }
    public String getMonthYear()  { return monthYear; }
    public double getBasic()      { return basic; }
    public double getAllowances() { return allowances; }
    public double getDeductions() { return deductions; }
    public double getBonus()      { return bonus; }
    public double getNetSalary()  { return netSalary; }

    public void setSalaryId(int salaryId)        { this.salaryId = salaryId; }
    public void setEmpId(int empId)              { this.empId = empId; }
    public void setMonthYear(String monthYear)   { this.monthYear = monthYear; }
    public void setBasic(double basic)           { this.basic = basic; }
    public void setAllowances(double allowances) { this.allowances = allowances; }
    public void setDeductions(double deductions) { this.deductions = deductions; }
    public void setBonus(double bonus)           { this.bonus = bonus; }
    public void setNetSalary(double netSalary)   { this.netSalary = netSalary; }
}
