package com.durgesh.razorpay.payment.simulator;

import com.durgesh.razorpay.common.enums.PaymentStatus;
import com.durgesh.razorpay.payment.entity.Payment;
import com.durgesh.razorpay.payment.repository.PaymentRepository;
import com.durgesh.razorpay.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class BankCallbackSimulator {

    private final PaymentRepository paymentRepository;
    private final PaymentService paymentService;
    private final SimulatorConfig simulatorConfig;


    public void processCallbacks() {

        LocalDateTime globalWindow = LocalDateTime.now().minusSeconds(1);

        List<Payment> candidatesList = paymentRepository.findByStatusAndCreatedAtBefore(PaymentStatus.AUTHORIZING, globalWindow);
        log.info("Simulating payments for :  {} payments", candidatesList.size());
        if(candidatesList.isEmpty()){
            return;
        }

        for( Payment payment: candidatesList){
            simulateCallback(payment);
        }
    }

    private void simulateCallback(Payment payment) {
        SimulatorConfig.MethodSimulatorConfig methodConfig = simulatorConfig.configFor(payment.getMethod());
        log.info("SimulatorConfig Details :  {} paymentId : {}",methodConfig,payment.getId());

    }
}
