package com.app.leave.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Generated;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor

public class EmailRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

//    @Column(name = "Sender_Email")
    private String senderEmail;

//    @Column(name = "Receiver_Email")
    private String receiverEmail;

//    @Column(name = "Subject")
    private String subject;

//    @Column(name = "Body")
    private String body;

}
