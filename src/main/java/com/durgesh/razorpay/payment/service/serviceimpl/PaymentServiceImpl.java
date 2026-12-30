package com.durgesh.razorpay.payment.service.serviceimpl;

import com.durgesh.razorpay.common.enums.OrderStatus;
import com.durgesh.razorpay.common.enums.PaymentEvent;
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
import com.durgesh.razorpay.payment.gateway.dto.PaymentResult;
import com.durgesh.razorpay.payment.mapper.PaymentMapper;
import com.durgesh.razorpay.payment.repository.OrderRepository;
import com.durgesh.razorpay.payment.repository.PaymentRepository;
import com.durgesh.razorpay.payment.service.PaymentService;
import com.durgesh.razorpay.payment.statemacine.PaymentTransitionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final PaymentGatewayRouter paymentGatewayRouter;
    private final PaymentMapper paymentMapper;
    private final PaymentTransitionService paymentTransitionService;

    @Override
    @Transactional
    public PaymentResponse initiatePayment(UUID merchantId, PaymentInitRequest paymentInitRequest) {
        log.info("Payment initiated in PaymentServiceImpl with PaymentInitRequest method : {}  for orderID: {}, PaymentDetails : {}", paymentInitRequest.method(), paymentInitRequest.orderId(), paymentInitRequest.methodDetails());

        OrderRecord order = orderRepository.findByIdAndMerchantId(paymentInitRequest.orderId(), merchantId)
                .orElseThrow(() -> new ResourceNotFoundException(ExceptionsUtil.ORDER_NOT_EXISTS, "ORDER_ID", "Order not found"));

        if (order.getOrderStatus() != OrderStatus.CREATED && order.getOrderStatus() != OrderStatus.ATTEMPTED) {
            log.error("Order status should be CREATED or ATTEMPTED not : {}", order.getOrderStatus());
            throw new BusinessRuleViolationException(ExceptionsUtil.ORDER_NOT_PAYABLE,
                    "Order can not accept payment in orderStatus : " + order.getOrderStatus());
        }
        order.setOrderStatus(OrderStatus.ATTEMPTED);
        order.setAttempts(order.getAttempts() + 1);

        log.info("Setting up the Order details for Payment : {} ", order.toString());

        Payment payment = Payment.builder()
                .orderRecord(order)
                .merchantId(merchantId)
                .amount(order.getAmount())
                .paymentStatus(PaymentStatus.CREATED)
                .method(paymentInitRequest.method())
                .idempotencyKey(UUID.randomUUID().toString()) //TODO: idempotency
                .methodDetails(paymentInitRequest.methodDetails())
                .build();
        log.info("Saving the Payment Object in DB : {} ", payment);
        Payment savedPayment = paymentRepository.save(payment);
        PaymentRequest paymentRequest = new PaymentRequest(payment.getId(),
                paymentInitRequest.orderId(), merchantId,
                order.getAmount(), paymentInitRequest.method(),
                paymentInitRequest.methodDetails());
        log.info("Invoking the PaymentGatewayRouter with PaymentRequest : {}", paymentRequest);
        paymentTransitionService.applyTransition(payment, PaymentEvent.AUTHORIZE_ATTEMPT);
        PaymentResult result = paymentGatewayRouter.initiatePayment(paymentRequest);
        log.info("Response from PaymentGatewayRouter method : {}", result);
        switch (result) {
            case PaymentResult.Success success -> {
                log.warn("Invalid state");
                return null;
            }
            case PaymentResult.Failure failure -> {
                paymentTransitionService.applyTransition(payment, PaymentEvent.AUTHORIZE_FAIL);
                payment.setPaymentStatus(PaymentStatus.FAILED);
                payment.setErrorCode(failure.errorCode());
                payment.setErrorDescription(failure.errorDescription());
                log.info("Response from PaymentGatewayRouter method payment: {}", payment);
            }
            case PaymentResult.Pending pending -> {
                payment.setProcessorReference(pending.registrationRef());
            }
        }
        log.info("Saving all latest Modifiable entries for Payment & Order  Entitles");
        payment = paymentRepository.save(payment);
        orderRepository.save(order);
        //TODO:: send an outbox (kafka event)
        PaymentResponse response = paymentMapper.toPaymentResponse(payment);
        log.info("Method invocation successfully completed with PaymentResponse : {}", response);
        return response;
    }

    @Override
    @Transactional
    public PaymentResponse capturePayment(UUID paymentId, UUID merchantId) {
        log.info("CapturePayment invoked for PaymentId : {}", paymentId);
        Payment payment = paymentRepository.findByIdAndMerchantId(paymentId, merchantId)
                .orElseThrow(() -> new ResourceNotFoundException(ExceptionsUtil.INVALID_PAYMENT_ID, "PAYMENT_ID", "Payment not found"));

        paymentTransitionService.applyTransition(payment, PaymentEvent.CAPTURE_REQUEST);
        payment.setPaymentStatus(PaymentStatus.CAPTURING); //TODO : State machine properly
        PaymentResult paymentResult = paymentGatewayRouter.capturePayment(payment.getMethod(), payment.getId());

        if (paymentResult instanceof PaymentResult.Success success) {
            paymentTransitionService.applyTransition(payment, PaymentEvent.CAPTURE_SUCCESS);
            payment.setPaymentStatus(PaymentStatus.CAPTURED);
            payment.setCapturedAt(LocalDateTime.now());
            log.info("Payment captured for  paymentId : {}",paymentId);
        } else if (paymentResult instanceof PaymentResult.Failure failure) {
            paymentTransitionService.applyTransition(payment, PaymentEvent.CAPTURE_FAIL);
            payment.setPaymentStatus(PaymentStatus.AUTHORIZED);
            payment.setCapturedAt(LocalDateTime.now());
            payment.setErrorCode(failure.errorCode());
            payment.setErrorDescription(failure.errorDescription());
            log.warn("Payment captured failed for  paymentId : {}",paymentId);
        }
        log.info("updating  the capturePayment : {} ",payment);
        paymentRepository.save(payment);

        //TODO:: send an outbox (kafka event)
        return paymentMapper.toPaymentResponse(payment);
    }

    @Override
    @Transactional
    public void resolveAuthorization(UUID paymentId, boolean approve, String bankRef, String errorCode, String errorDescription) {

//        Payment payment = paymentRepository.findById(paymentId)
//                .orElseThrow(() -> new ResourceNotFoundException("Payment", paymentId));

        Payment payment = paymentRepository.findByIdForUpdate(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException(ExceptionsUtil.INVALID_PAYMENT_ID,"Payment", paymentId));

        if (payment.getPaymentStatus() != PaymentStatus.AUTHORIZING) {
            log.warn("Payment is not in Authorizing state, paymentID: {}, status: {}", paymentId, payment.getPaymentStatus());
            return;
        }

        OrderRecord orderRecord = payment.getOrderRecord();

        if (approve) {
            paymentTransitionService.applyTransition(payment, PaymentEvent.AUTHORIZE_SUCCESS);
            payment.setBankReference(bankRef);
            payment.setAuthorizedAt(LocalDateTime.now());

            // Auto-capture
            paymentTransitionService.applyTransition(payment, PaymentEvent.CAPTURE_REQUEST);
            PaymentResult captureResult = paymentGatewayRouter.capturePayment(payment.getMethod(), paymentId);

            if(captureResult instanceof PaymentResult.Success success) {
                paymentTransitionService.applyTransition(payment, PaymentEvent.CAPTURE_SUCCESS);
                payment.setCapturedAt(LocalDateTime.now());
                orderRecord.setOrderStatus(OrderStatus.PAID);
            } else if (captureResult instanceof  PaymentResult.Failure failure){
                paymentTransitionService.applyTransition(payment, PaymentEvent.CAPTURE_FAIL);
                payment.setErrorCode(failure.errorCode());
                payment.setErrorDescription(failure.errorDescription());
            }
        } else {
            paymentTransitionService.applyTransition(payment, PaymentEvent.AUTHORIZE_FAIL);
            payment.setErrorCode(errorCode);
            payment.setErrorDescription(errorDescription);
        }

        paymentRepository.save(payment);
        orderRepository.save(orderRecord);

        //TODO:: send an outbox kafka
//        eventPublisher.publish(EventAggregateType.PAYMENT, payment.getId(), "PAYMENT_STATUS_CHANGED",
//                Map.of("orderId", payment.getOrder().getId().toString(),
//                        "paymentId", payment.getId().toString(),
//                        "merchantId", payment.getMerchantId().toString(),
//                        "paymentStatus", payment.getStatus().name(),
//                        "amountUnits", payment.getAmount().getAmountUnits(),
//                        "amountCurrency", payment.getAmount().getCurrency(),
//                        "paymentMethod", payment.getMethod()
//                )
//        );
    }
}

