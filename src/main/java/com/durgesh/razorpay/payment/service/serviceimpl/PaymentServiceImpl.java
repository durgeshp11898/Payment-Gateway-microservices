package com.durgesh.razorpay.payment.service.serviceimpl;

import com.durgesh.razorpay.common.enums.OrderStatus;
import com.durgesh.razorpay.common.enums.PaymentStatus;
import com.durgesh.razorpay.common.exceptions.BusinessRuleViolationException;
import com.durgesh.razorpay.common.exceptions.ResourceNotFoundException;
import com.durgesh.razorpay.common.utils.ExceptionsUtil;
import com.durgesh.razorpay.payment.dto.request.PaymentInitRequest;
import com.durgesh.razorpay.payment.dto.response.PaymentResponse;
import com.durgesh.razorpay.payment.entity.OrderRecord;
import com.durgesh.razorpay.payment.entity.Payment;
import com.durgesh.razorpay.payment.gateway.PaymentGatewayRouter;
import com.durgesh.razorpay.payment.gateway.dto.PaymentRequest;
import com.durgesh.razorpay.payment.repository.OrderRepository;
import com.durgesh.razorpay.payment.repository.PaymentRepository;
import com.durgesh.razorpay.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final PaymentGatewayRouter paymentGatewayRouter;

    @Override
    @Transactional
    public PaymentResponse intiatePayment(UUID merchantId, PaymentInitRequest paymentInitRequest) {
        log.info("Payment initiated in PaymentServiceImpl with PaymentInitRequest method : {}  for orderID: {}, PaymentDetails : {}",paymentInitRequest.method(),paymentInitRequest.orderId(),paymentInitRequest.methodDetails());

        OrderRecord order = orderRepository.findByIdAndMerchantId(paymentInitRequest.orderId(), merchantId)
                .orElseThrow(() -> new ResourceNotFoundException(ExceptionsUtil.ORDER_NOT_EXISTS, "ORDER_ID", "Order not found"));

        if(order.getOrderStatus() != OrderStatus.CREATED && order.getOrderStatus() != OrderStatus.ATTEMPTED) {
            log.error("Order status should be CREATED or ATTEMPTED not : {}",order.getOrderStatus());
            throw new BusinessRuleViolationException(ExceptionsUtil.ORDER_NOT_PAYABLE,
                   "Order can not accept payment in orderStatus : "+order.getOrderStatus());
        }
        order.setOrderStatus(OrderStatus.ATTEMPTED);
        order.setAttempts(order.getAttempts()+1);

        log.info("Setting up the Order details for Payment : {} ",order.toString());

        Payment payment = Payment.builder()
                .orderRecord(order)
                .merchantId(merchantId)
                .amount(order.getAmount())
                .paymentStatus(PaymentStatus.CREATED)
                .method(paymentInitRequest.method())
                .idempotencyKey(UUID.randomUUID().toString()) //TODO: idempotency
                .methodDetails(paymentInitRequest.methodDetails())
                .build();
        log.info("Saving the Payment Object in DB : {} ",payment);
        Payment savedPayment = paymentRepository.save(payment);
        PaymentRequest paymentRequest = new PaymentRequest(payment.getId(),
                paymentInitRequest.orderId(), merchantId,
                order.getAmount(), paymentInitRequest.method(),
                paymentInitRequest.methodDetails());
        log.info("Invoking the PaymentGatewayRouter with PaymentRequest : {}",paymentRequest);
        paymentGatewayRouter.initiatePayment(paymentRequest);



        return null;
    }
}
