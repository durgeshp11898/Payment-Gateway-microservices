package com.durgesh.razorpay.payment.service.serviceimpl;

import com.durgesh.razorpay.common.enums.OrderStatus;
import com.durgesh.razorpay.common.exceptions.DuplicateResourceException;
import com.durgesh.razorpay.common.utils.ExceptionsUtil;
import com.durgesh.razorpay.payment.dto.request.CreateOrderRequest;
import com.durgesh.razorpay.payment.dto.response.OrderResponse;
import com.durgesh.razorpay.payment.entity.OrderRecord;
import com.durgesh.razorpay.payment.repository.OrderRepository;
import com.durgesh.razorpay.payment.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;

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
}
