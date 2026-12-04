package com.app.leave.Controller;

import com.app.leave.Entity.EmailRequest;
import com.app.leave.Service.EmailRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/email")

public class EmailRequestController {

    @Autowired
    private EmailRequestService emailService;

    @PostMapping("/send")  // localhost:8081/api/email/send
    public ResponseEntity<String> sendEmail(@RequestBody EmailRequest request) {
        // Save the request to the database
        emailService.save(request);

        // Send the email
        emailService.sendEmail(
                request.getSenderEmail(),
                request.getReceiverEmail(),
                request.getSubject(),
                request.getBody()
        );

        return ResponseEntity.ok("Email sent successfully");
    }
}
