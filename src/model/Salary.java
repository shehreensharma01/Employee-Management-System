package model;

import java.sql.Date;
import java.sql.Timestamp;

public class Salary {
    private int id;
    private int employeeId;
    private String employeeName;
    private String empCode;
    private double basicSalary;
    private double hra;
    private double da;
    private double medicalAllowance;
    private double travelAllowance;
    private double pfDeduction;
    private double taxDeduction;
    private double otherDeductions;
    private double netSalary;
    private String payMonth;
    private Date payDate;
    private String status;
    private Timestamp createdAt;

    public Salary() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    public String getEmpCode() { return empCode; }
    public void setEmpCode(String empCode) { this.empCode = empCode; }

    public double getBasicSalary() { return basicSalary; }
    public void setBasicSalary(double basicSalary) { this.basicSalary = basicSalary; }

    public double getHra() { return hra; }
    public void setHra(double hra) { this.hra = hra; }

    public double getDa() { return da; }
    public void setDa(double da) { this.da = da; }

    public double getMedicalAllowance() { return medicalAllowance; }
    public void setMedicalAllowance(double medicalAllowance) { this.medicalAllowance = medicalAllowance; }

    public double getTravelAllowance() { return travelAllowance; }
    public void setTravelAllowance(double travelAllowance) { this.travelAllowance = travelAllowance; }

    public double getPfDeduction() { return pfDeduction; }
    public void setPfDeduction(double pfDeduction) { this.pfDeduction = pfDeduction; }

    public double getTaxDeduction() { return taxDeduction; }
    public void setTaxDeduction(double taxDeduction) { this.taxDeduction = taxDeduction; }

    public double getOtherDeductions() { return otherDeductions; }
    public void setOtherDeductions(double otherDeductions) { this.otherDeductions = otherDeductions; }

    public double getNetSalary() { return netSalary; }
    public void setNetSalary(double netSalary) { this.netSalary = netSalary; }

    public double calculateNetSalary() {
        return basicSalary + hra + da + medicalAllowance + travelAllowance
                - pfDeduction - taxDeduction - otherDeductions;
    }

    public double getTotalEarnings() {
        return basicSalary + hra + da + medicalAllowance + travelAllowance;
    }

    public double getTotalDeductions() {
        return pfDeduction + taxDeduction + otherDeductions;
    }

    public String getPayMonth() { return payMonth; }
    public void setPayMonth(String payMonth) { this.payMonth = payMonth; }

    public Date getPayDate() { return payDate; }
    public void setPayDate(Date payDate) { this.payDate = payDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
