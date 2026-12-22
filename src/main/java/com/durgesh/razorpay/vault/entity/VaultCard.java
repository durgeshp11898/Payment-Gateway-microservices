package com.durgesh.razorpay.vault.entity;

import com.durgesh.razorpay.common.entity.BaseEntity;
import com.durgesh.razorpay.common.enums.CardBrand;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "vault_cards")
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class VaultCard extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "last_four", length = 6, nullable = false)
    private String lastFour;

    @Column(name = "bin", length = 8, nullable = false)
    private String bin;

    @Column(name = "encrypted_pan", nullable = false)
    private byte[] encryptedPan;

    @Column(name = "encrypted_dek", nullable = false)
    private byte[] encryptedDek;

    @Column(name = "brand", length = 50, nullable = false)
    private CardBrand brand;

    @Column(name = "expiry_month", length = 2, nullable = false)
    private String expiryMonth;

    @Column(name = "expiry_year", length = 4, nullable = false)
    private String expiryYear;

    @Column(name = "card_holder_name", length = 100, nullable = false)
    private String cardHolderName;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}
