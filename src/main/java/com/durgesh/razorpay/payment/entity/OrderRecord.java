package com.durgesh.razorpay.payment.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "order_record")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class OrderRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    //no FK due to cross Service Boundry, we will use UUID to link the merchant and customer
    @Column(name = "merchant_id", nullable = false)
    private UUID merchantId;

    @Column(nullable = false,name="customer_id")
    private UUID customerId;

    @Embedded
    private Money amount;

    @Column(length = 100)
    private String receipt;

}
