package com.app.leave.Repository;

import com.app.leave.Entity.EmailRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IEmailRequestRepository extends JpaRepository<EmailRequest, Long> {
}
