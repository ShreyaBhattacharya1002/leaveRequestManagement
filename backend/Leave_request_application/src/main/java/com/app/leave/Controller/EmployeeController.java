package com.app.leave.Controller;

import com.app.leave.DTO.EmployeeDTO;
import com.app.leave.Entity.Employee;
import com.app.leave.Service.EmployeeService;
import io.camunda.zeebe.client.ZeebeClient;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private ZeebeClient zeebeClient;


    @PostMapping("/startApplication")      // localhost:8081/api/startApplication
    @Operation(summary = "Start Application via message")
    public ResponseEntity<String> startLeaveRequest(@RequestBody EmployeeDTO dTO) {
        Map<String, Object> variable = new HashMap<>();

//        System.out.println("Leave process started now.....");

        variable.put("employeeId", dTO.getEmployeeId());
//      variable.put("leaveRequest", dTO.getLeaveRequest());

        /*
        zeebeClient.newCreateInstanceCommand()
                .bpmnProcessId("Leave_request_application")
                .latestVersion()
                .variables(variable)
                .send()
                .join();
         */

        zeebeClient.newPublishMessageCommand()
                .messageName("start_leave_request")
                .withoutCorrelationKey()
                .variables(variable)
                .send()
                .join();

        System.out.println("Leave Process started vis message for employee id : "+dTO.getEmployeeId());

        return ResponseEntity.ok("Leave process triggered successfully using message start event");
    }

    @PostMapping("/save")       // localhost:8081/api/apply
    @Operation(summary = "Post employee Details")
    public String saveEmployeeDetails(@RequestBody Employee employee) {
        employeeService.saveEmployee(employee);
        return "Employee details saved successfully.....";
    }

    @GetMapping("/leave/{employeeId}")      // localhost:8081/api/leave/{employeeId}
    @Operation(summary = "Get leave balance by employee id")
    public Integer getLeaveBalanceById(@PathVariable Integer employeeId) {
        return employeeService.getAvailableLeave(employeeId);
    }

    @DeleteMapping("/delete-employee/{employeeId}")      // localhost:8081/api/deleteEmployee/{employeeId}
    @Operation(summary = "Delete employee by employee id")
    public String deleteEmployee(@PathVariable Integer employeeId) {
        employeeService.deleteEmployeeById(employeeId);
        return "Employee deleted successfully...." ;
    }

    @PutMapping("/update-manager/{employeeId}")    // localhost:8081/api/update-manager/{employeeId}?managerName=someone
    @Operation(summary = "Update Manager by employee id")
    public String updateManagerById(@PathVariable Integer employeeId, @RequestParam String managerName) {
        employeeService.updateManagerByEmployeeId(employeeId, managerName);
        return "Manager name updated successfully" ;
    }

    @PutMapping("/reset-leave/{employeeId}")    // localhost:8081/api/reset-leave/{employeeId}?leaveRequest=(enter the number)
    @Operation(summary = "Reset Leave Taken by employee id")
    public String resetLeaveById(@PathVariable Integer employeeId, @RequestParam Integer leaveTaken) {
        employeeService.resetLeaveByEmployeeId(employeeId, leaveTaken);
        return "Manager name updated successfully" ;
    }

}
