package com.durgesh.razorpay.payment.service.serviceimpl;

import com.durgesh.razorpay.common.enums.OrderStatus;
import com.durgesh.razorpay.common.exceptions.BusinessRuleViolationException;
import com.durgesh.razorpay.common.exceptions.DuplicateResourceException;
import com.durgesh.razorpay.common.exceptions.ResourceNotFoundException;
import com.durgesh.razorpay.common.utils.ExceptionsUtil;
import com.durgesh.razorpay.payment.dto.request.CreateOrderRequest;
import com.durgesh.razorpay.payment.dto.response.OrderResponse;
import com.durgesh.razorpay.payment.dto.response.PaymentResponse;
import com.durgesh.razorpay.payment.entity.OrderRecord;
import com.durgesh.razorpay.payment.entity.Payment;
import com.durgesh.razorpay.payment.mapper.PaymentMapper;
import com.durgesh.razorpay.payment.repository.OrderRepository;
import com.durgesh.razorpay.payment.repository.PaymentRepository;
import com.durgesh.razorpay.payment.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;

    @Value("${payment.order.default-expiry-time:15}")
    private int defaultOrderExpiryTime;

    @Override
    @Transactional
    public OrderResponse createOrder(UUID merchantId, CreateOrderRequest request) {
        log.info("Order creation is initiated in service implementation");
        if(null != request.receipt() && orderRepository.existsByMerchantIdAndReceipt(merchantId,request.receipt())){
            throw new DuplicateResourceException("Order with Receipt already exist ! ",ExceptionsUtil.ORDER_ALREADY_EXISTS);
        }
        OrderRecord orderRecord = OrderRecord.builder()
                .amount(request.amount())
                .receipt(request.receipt())
                .expiresAt(request.expiresAt() != null ? request.expiresAt() : LocalDateTime.now().plusMinutes(defaultOrderExpiryTime))
                .notes(request.notes())
                .merchantId(merchantId)
                .customerId(merchantId)
                .orderStatus(OrderStatus.CREATED)
                .build();

        log.info("Before Saving OrderDetails Inside Database: {} ",orderRecord);

        OrderRecord order = orderRepository.save(orderRecord);

        //TODO:: publish kafka event about order creation

        OrderResponse response = OrderResponse.builder()
                .amount(order.getAmount())
                .createdAt(LocalDateTime.now())
                .expiresAt(order.getExpiresAt())
                .id(order.getId())
                .merchantId(order.getMerchantId())
                .receipt(order.getReceipt())
                .status(order.getOrderStatus())
                .notes(order.getNotes())
                .attempts(order.getAttempts())
                .build();
        return response;
    }

    @Override
    public OrderResponse getById(UUID merchantId, UUID orderId) {
        log.info("Fetching the OrderId : {} for the MerchantId : {}",orderId,merchantId);
        OrderRecord order = orderRepository.findByIdAndMerchantId(orderId, merchantId)
                .orElseThrow(() -> new ResourceNotFoundException(ExceptionsUtil.ORDER_NOT_EXISTS, "ORDER_ID", "Order not found"));
        log.info("Order Details fetched successfully : {}",order.toString());
        OrderResponse response = OrderResponse.builder()
                .id(order.getId())
                .merchantId(order.getMerchantId())
                .customerId(order.getCustomerId())
                .receipt(order.getReceipt())
                .amount(order.getAmount())
                .status(order.getOrderStatus())
                .attempts(order.getAttempts())
                .notes(order.getNotes())
                .expiresAt(order.getExpiresAt())
                .createdAt(LocalDateTime.now()) //TODO : after auditing
                .build();
        return response;
    }

    @Override
    @Transactional
    public OrderResponse cancel(UUID merchantId, UUID orderId) {
        log.info("Fetching the OrderId for cancelling  : {} for the MerchantId : {}",orderId,merchantId);
        OrderRecord order = orderRepository.findByIdAndMerchantId(orderId, merchantId)
                .orElseThrow(() -> new ResourceNotFoundException(ExceptionsUtil.ORDER_NOT_EXISTS, "ORDER_ID", "Order not found"));
        if(order.getOrderStatus().equals(OrderStatus.CANCELLED) || order.getOrderStatus().equals(OrderStatus.PAID)){
            log.error("Cannot cancel order with status : {}",order.getOrderStatus().name());
            throw new BusinessRuleViolationException(ExceptionsUtil.CANNOT_CANCLE_ORDER,
                    "Cannot cancel order with status"+order.getOrderStatus().name());
        }
        log.info("Order fetched with status before cancel: {}",order.getOrderStatus().name());
        order.setOrderStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
        log.info("Order has been cancel successfully with status : {}",order.getOrderStatus().name());
        OrderResponse response = OrderResponse.builder()
                .id(order.getId())
                .merchantId(order.getMerchantId())
                .customerId(order.getCustomerId())
                .receipt(order.getReceipt())
                .amount(order.getAmount())
                .status(order.getOrderStatus())
                .attempts(order.getAttempts())
                .notes(order.getNotes())
                .expiresAt(order.getExpiresAt())
                .createdAt(LocalDateTime.now()) //TODO : after auditing
                .build();
        return response;
    }

    @Override
    public List<PaymentResponse> listPayments(UUID merchantId, UUID orderId) {

        log.info("Fetching the OrderId  : {} for the MerchantId : {}",orderId,merchantId);
        OrderRecord order = orderRepository.findByIdAndMerchantId(orderId, merchantId)
                .orElseThrow(() -> new ResourceNotFoundException(ExceptionsUtil.ORDER_NOT_EXISTS, "ORDER_ID", "Order not found"));

        List<Payment> paymentList = paymentRepository.findByOrderRecord(order);
        log.info("Fetched the paymentList :{} for  OrderId  : {}",paymentList,orderId);

//        List<PaymentResponse> responseList = paymentList.stream()
//                .map(payment -> paymentMapper.toPaymentResponse(payment))
//                .collect(Collectors.toList());

        List<PaymentResponse> responseList = paymentMapper.toResponseList(paymentList);
        return responseList;
    }
}
