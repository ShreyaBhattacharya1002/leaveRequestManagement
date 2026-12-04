package com.app.leave.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor

@Table(name = "Employee_Details")
public class Employee {

    @Id
    @Column(name = "employeeId")
    private Integer employeeId;

    @Column(name = "Employee_Name")
    private String employeeName;

    @Column(name = "Employee_Email")
    private String employeeEmail;

    @Column(name = "Designation")
    private String designation;

    @Column(name = "Manager_Name")
    private String managerName;

    @Column(name = "employee_Location")
    private String employeeLocation;

    @Column(name = "Joining_Date")
    private LocalDate joiningDate;

    @Column(name = "Total_Leave")
    private Integer totalLeave;

    @Column(name = "Leave_Taken")
    private Integer leaveTaken;

    @Column(name = "Remaining_Leave")
    private Integer availableLeave; //leave balance

    @Column(name = "requested_days")
    private Integer leaveRequest;

    @Column(name = "Leave_Start_Date")
    private  String leaveStartDate;

    @Column(name = "Leave_End_Date")
    private String leaveEndDate;

    @Column(name = "status")
    private String status;

    @Column(name = "reason")
    private String reason;

}
