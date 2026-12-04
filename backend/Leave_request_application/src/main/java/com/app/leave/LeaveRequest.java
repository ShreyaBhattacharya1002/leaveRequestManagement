package com.app.leave;


import io.camunda.zeebe.spring.client.annotation.Deployment;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@Deployment(resources = {"classpath*:*.bpmn", "classpath*:*.form"})
public class LeaveRequest {
    public static void main(String[] args) {

        SpringApplication.run(LeaveRequest.class, args);
        System.out.println("Process Started......");
    }
}