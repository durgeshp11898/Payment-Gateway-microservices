package com.durgesh.razorpay.merchant.repository;

import com.durgesh.razorpay.merchant.dto.response.ApiKeyResponse;
import com.durgesh.razorpay.merchant.entity.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ApiKeyRepository extends JpaRepository<ApiKey, UUID> {
    List<ApiKey> findByMerchantId(UUID merchantID);
    Optional<ApiKey> findByKeyId(String keyId);
}
