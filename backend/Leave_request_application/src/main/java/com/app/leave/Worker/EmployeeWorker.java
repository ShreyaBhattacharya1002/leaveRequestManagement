package com.app.leave.Worker;


import com.app.leave.Entity.Employee;
import com.app.leave.Repository.IEmployeeRepository;
import io.camunda.zeebe.client.ZeebeClient;
import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.client.api.worker.JobClient;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

@Component
public class EmployeeWorker {

    @Autowired
    private IEmployeeRepository employeeRepository;

    /************************ "save-requested-leave" worker  ******************************/
    @JobWorker(type = "save-requested-leave")
    public void handleSaveRequestedLeave(JobClient client, ActivatedJob job) {
        System.out.println("'save-requested-leave' worker is running");

        Map<String, Object> variables = job.getVariablesAsMap();
        System.out.println("Received variables: " + variables);

        Integer empId = (Integer) variables.get("employeeId");
        Integer leaveRequest = (Integer) variables.get("leaveRequest");
        String startDate = (String) variables.get("leaveStartDate");
        String endDate = (String) variables.get("leaveEndDate");
        String leaveReason = (String) variables.get("reason");

        Optional<Employee> optionalEmployee = employeeRepository.findById(empId);

        if (optionalEmployee.isPresent()) {
            Employee employee = optionalEmployee.get();
            employee.setLeaveRequest(leaveRequest);
            employee.setLeaveStartDate(startDate);
            employee.setLeaveEndDate(endDate);
            employee.setReason(leaveReason);
            employeeRepository.save(employee);

            System.out.println("Leave request saved for employee: " + empId);

            client.newCompleteCommand(job.getKey()).send().join();
        } else {
            System.out.println("Employee not found, throwing BPMN error...");

            client.newThrowErrorCommand(job.getKey())
                    .errorCode("EMPLOYEE_NOT_FOUND")
                    .errorMessage("Employee with ID " + empId + " not found")
                    .send()
                    .join();
        }
    }


    /************************ "application-not-saved" worker ******************************/
    @JobWorker(type = "application-not-saved")
    public void handleApplicationNotSaved(JobClient client, ActivatedJob job) {
        System.out.println(" 'leave-approved' worker is running....");

        System.out.println("Application not saved....");
        client.newCompleteCommand(job.getKey()).send().join();
    }

    /************************ "check-leave-balance" worker  ******************************/
    @JobWorker(type = "check-leave-balance")
    public void handleCheckLeaveBalance(JobClient client, ActivatedJob job) {
        Map<String, Object> variables = job.getVariablesAsMap();

        Integer empId = (Integer) variables.get("employeeId");
        Boolean isLeaveAvailable = false;

        Optional<Employee> optionalEmployee = employeeRepository.findById(empId);

        if (optionalEmployee.isPresent()) {
            Employee employee = optionalEmployee.get();

            Integer available = employee.getTotalLeave() - employee.getLeaveTaken();

            if (employee.getLeaveRequest() <= available) {
                isLeaveAvailable = true;
                employee.setLeaveTaken(employee.getLeaveTaken() + employee.getLeaveRequest());
                employee.setAvailableLeave(employee.getTotalLeave() - employee.getLeaveTaken());
                employeeRepository.save(employee);
                System.out.println("Leave available");
            }
            else {
                System.out.println("Available leave is less than requested leave");
                client.newFailCommand(job.getKey())
                        .retries(0)
                        .errorMessage("Available leave is less than requested leave")
                        .send()
                        .join();
            }

            variables.put("isLeaveAvailable", isLeaveAvailable);

            client.newCompleteCommand(job.getKey()).variables(variables).send().join();
        } else {
            System.out.println("Employee not found for ID: " + empId);
            client.newFailCommand(job.getKey())
                    .retries(0)
                    .errorMessage("Employee not found for ID: " + empId)
                    .send()
                    .join();
        }
    }


    /************************ Available Leave Count After Deduction --> "leave-availability" worker  ******************************/
    @JobWorker(type = "leave-availability")
    public void handleLeaveAvailability(JobClient client, ActivatedJob job) {
        Map<String, Object> variables = job.getVariablesAsMap();

        Integer empId = (Integer) variables.get("employeeId");

        Optional<Employee> optionalEmployee = employeeRepository.findById(empId);

        if (optionalEmployee.isPresent()) {
            Employee employee = optionalEmployee.get();
            Integer available = employee.getTotalLeave() - employee.getLeaveTaken() + employee.getLeaveRequest();
            System.out.println("Available leave : " + available);

            client.newCompleteCommand(job.getKey()).send().join();
        }
    }

    /************************ "leave-availability" worker  ******************************/
    @JobWorker(type = "insufficient-leave")
    public void handleInsufficientLeave(JobClient client, ActivatedJob job) {

        System.out.println("Insufficient Leave Balance");
        client.newCompleteCommand(job.getKey()).send().join();
    }

    /************************ "leave-rejected" worker  ******************************/
    @JobWorker(type = "leave-rejected")
    public void handleLeaveRejected(JobClient client, ActivatedJob job) {
        Map<String, Object> variables = job.getVariablesAsMap();

        Integer empId = (Integer) variables.get("employeeId");
        String leaveStatus = (String) variables.get("status");

        Optional<Employee> optionalEmployee = employeeRepository.findById(empId);
        Employee employee = optionalEmployee.get();
        Integer leaveTaken = employee.getLeaveTaken()-employee.getLeaveRequest();
        Integer available = employee.getTotalLeave()-employee.getLeaveTaken()+employee.getLeaveRequest();
        employee.setLeaveTaken(leaveTaken);
        employee.setReason(" ");
        employee.setStatus(leaveStatus);
        employee.setAvailableLeave(available);
        employeeRepository.save(employee);

        System.out.println("Leave Rejected by "+employee.getManagerName());
        System.out.println("Leave Available : "+available);
        client.newCompleteCommand(job.getKey()).send().join();
    }

    /************************ "leave-approved" worker  ******************************/
    @JobWorker(type = "leave-approved")
    public void handleLeaveApproved(JobClient client, ActivatedJob job) {
        System.out.println(" 'leave-approved' worker is running");
        Map<String, Object> variables = job.getVariablesAsMap();

        Integer empId = (Integer) variables.get("employeeId");
        String leaveStatus = (String) variables.get("status");

        Optional<Employee> optionalEmployee = employeeRepository.findById(empId);
        Employee employee = optionalEmployee.get();
        employee.setStatus(leaveStatus);
        employeeRepository.save(employee);

        System.out.println("Leave Approved By : "+employee.getManagerName());
        System.out.println("Available leave : "+employee.getAvailableLeave());
        client.newCompleteCommand(job.getKey()).send().join();
    }

    /***********************Subprocess message throw event workers********************/

    /************************ "leave-rejected-by-hr" worker  ******************************/
    @JobWorker(type = "leave-rejected-by-hr")
    public void handleLeaveRejectedByHr(JobClient client, ActivatedJob job) {
        Map<String, Object> variables = job.getVariablesAsMap();

        Integer empId = (Integer) variables.get("employeeId");
        String leaveStatus = (String) variables.get("status");

        Optional<Employee> optionalEmployee = employeeRepository.findById(empId);
        Employee employee = optionalEmployee.get();
        Integer leaveTaken = employee.getLeaveTaken()-employee.getLeaveRequest();
        Integer available = employee.getTotalLeave()-employee.getLeaveTaken()+employee.getLeaveRequest();
        employee.setLeaveTaken(leaveTaken);
        employee.setReason(" ");
        employee.setStatus(leaveStatus);
        employee.setAvailableLeave(available);
        employeeRepository.save(employee);

        System.out.println("Leave Rejected by HR");
        System.out.println("Leave Available : "+available);
        client.newCompleteCommand(job.getKey()).send().join();
    }


    /***********************Subprocess message catch event workers********************/

    /************************ "retry-save" worker  ******************************/
//    @JobWorker(type = "retry-save")
//    public void handleRetrySave(JobClient client, ActivatedJob job) {
//
//    }

}
