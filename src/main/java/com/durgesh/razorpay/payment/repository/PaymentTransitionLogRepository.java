package com.durgesh.razorpay.payment.repository;

import com.durgesh.razorpay.payment.entity.PaymentTransitionLogs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface PaymentTransitionLogRepository extends JpaRepository<PaymentTransitionLogs, UUID> {

}
