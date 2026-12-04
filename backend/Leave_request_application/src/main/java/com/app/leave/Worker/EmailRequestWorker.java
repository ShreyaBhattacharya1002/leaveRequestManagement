package com.app.leave.Worker;

import com.app.leave.Entity.EmailRequest;
import com.app.leave.Service.EmailRequestService;
import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.client.api.worker.JobClient;
import io.camunda.zeebe.spring.client.annotation.JobWorker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class EmailRequestWorker {

    @Autowired
    private EmailRequestService emailService;

    @JobWorker(type = "send-email")
    public void handleSendEmail(JobClient client, ActivatedJob job) {
        Map<String, Object> variables = job.getVariablesAsMap();

        String from = (String) variables.get("senderEmail");
        String to = (String) variables.get("receiverEmail");
        String subject = (String) variables.get("subject");
        String body = (String) variables.get("body");

        // Save and send email
        EmailRequest request = new EmailRequest();
        request.setSenderEmail(from);
        request.setReceiverEmail(to);
        request.setSubject(subject);
        request.setBody(body);

//        emailService.save(request);
        emailService.sendEmail(from, to, subject, body);

        client.newCompleteCommand(job.getKey()).send().join();
    }

}
