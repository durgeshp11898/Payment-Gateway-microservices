package com.durgesh.razorpay.payment.entity;

import com.durgesh.razorpay.common.entity.BaseEntity;
import com.durgesh.razorpay.common.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "order_record", indexes = {
        @Index(name="idx_order_record_merchant_id", columnList = "id,merchant_id"),
        @Index(name="idx_merchant_id", columnList = "merchant_id")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderRecord  extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    //no FK due to cross Service Boundry, we will use UUID to link the merchant and customer
    @Column(name = "merchant_id", nullable = false)
    private UUID merchantId;

    @Column(nullable = true,name="customer_id")
    private UUID customerId;

    @Embedded
    private Money amount;

    @Column(length = 100)
    private String receipt;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", nullable = false, length = 20)
    @Builder.Default
    private OrderStatus orderStatus = OrderStatus.CREATED;

    @Column(nullable = false)
    @Builder.Default
    private Integer attempts = 0;

    @JdbcTypeCode(org.hibernate.type.SqlTypes.JSON) //help us convert json to Map<String, Object> and vice versa
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> notes;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

}
