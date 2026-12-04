package com.app.leave.Service;


import com.app.leave.Entity.Employee;
import com.app.leave.Repository.IEmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class EmployeeService {

    @Autowired
    private IEmployeeRepository employeeRepository;

    public Employee saveEmployee(Employee employee) {
        if(employee == null) {
            throw new IllegalArgumentException("Employee details can't be null...");
        }
        return employeeRepository.save(employee);
    }

    public Optional<Employee> findEmployeeById(Integer employeeId) {
        Optional<Employee> employee = employeeRepository.findById(employeeId);
        return employee;
    }

    public Integer getAvailableLeave(Integer employeeId) {
        Employee employee = employeeRepository.findById(employeeId).get();
        Integer available = employee.getTotalLeave() - employee.getLeaveTaken();
        employee.setAvailableLeave(available);
        employeeRepository.save(employee);
        return available;
    }

    public  void deleteEmployeeById(Integer employeeId) {
        Optional<Employee> optionalEmployee = employeeRepository.findById(employeeId);

        if(optionalEmployee.isPresent()) {
            employeeRepository.deleteById(employeeId);
            System.out.println("Employee with id : " +employeeId +"is deleted successfully");
        } else {
            System.out.println("Employee with id : " +employeeId +"not found");
        }
    }

    public String updateManagerByEmployeeId(Integer employeeId, String managerName) {
        Optional<Employee> optionalEmployee = employeeRepository.findById(employeeId);

        Employee employee = optionalEmployee.get();
        employee.setManagerName(managerName);
        employeeRepository.save(employee);
        return "Manager name updated successfully" ;
    }

    public void resetLeaveByEmployeeId(Integer employeeId, Integer leaveTaken) {
        Optional<Employee> optionalEmployee = employeeRepository.findById(employeeId);

        Employee employee = optionalEmployee.get();
        employee.setLeaveTaken(leaveTaken);
        employeeRepository.save(employee);
    }
}
