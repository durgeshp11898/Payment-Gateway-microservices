package com.durgesh.razorpay.payment.statemacine;

import com.durgesh.razorpay.common.enums.PaymentActor;
import com.durgesh.razorpay.common.enums.PaymentEvent;
import com.durgesh.razorpay.common.enums.PaymentStatus;
import com.durgesh.razorpay.payment.entity.Payment;
import com.durgesh.razorpay.payment.entity.PaymentTransitionLogs;
import com.durgesh.razorpay.payment.repository.PaymentTransitionLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentTransitionService {

    private final PaymentTransitionLogRepository paymentTransitionLogRepository;
    private final PaymentStateMachine paymentStateMachine;

    public PaymentStatus  applyTransition(Payment payment, PaymentEvent paymentEvent) {
        log.info("applyTransition method invoked for Payment : {} with PaymentEvent : {}",payment,paymentEvent);
        PaymentStatus next = paymentStateMachine.transition(payment.getPaymentStatus(), paymentEvent);
        log.info("applyTransition found the next Payment Status {}",next);

        PaymentTransitionLogs log = PaymentTransitionLogs.builder()
                .payment(payment)
                .fromStatus(payment.getPaymentStatus())
                .event(paymentEvent)
                .toStatus(next)
                .actor(PaymentActor.SYSTEM) //TODO: fetch merchant context to identify actor
                .occurredAt(LocalDateTime.now())
                .build();
        payment.setPaymentStatus(next);
        paymentTransitionLogRepository.save(log);
        return next;
    }
}
