package com.durgesh.razorpay.operations.entity;


import jakarta.persistence.Embeddable;

import java.util.UUID;

@Embeddable
public class SettlementPaymentId {

    private UUID settlementPaymentId;

    private UUID paymentId;
}
