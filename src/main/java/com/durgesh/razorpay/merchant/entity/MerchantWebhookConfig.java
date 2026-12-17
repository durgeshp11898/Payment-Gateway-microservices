package com.durgesh.razorpay.merchant.entity;

import com.durgesh.razorpay.common.entity.BaseEntity;
import jakarta.persistence.*;

import java.util.UUID;

@Table(name = "merchant_webhook_config", indexes = {
        @Index(name = "idx_webhook_merchant_id", columnList ="merchant_id,enabled" )
})
@Entity
public class MerchantWebhookConfig extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;

    @Column(name = "target_url", nullable = false, length = 200)
    private String targetUrl;

    @Column(name = "event_type_filter", length = 200)
    private String eventTypeFilter;

    @Column(length = 255, name="webhook_secret")
    private String webhookSecret;

    @Column(nullable = false)
    private Boolean enabled = true;

    @Column(length = 255, name="event_types")
    private String eventTypes;

}
