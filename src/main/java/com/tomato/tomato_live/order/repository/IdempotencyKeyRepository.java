package com.tomato.tomato_live.order.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.tomato.tomato_live.order.entity.IdempotencyKey;

public interface IdempotencyKeyRepository
        extends JpaRepository<IdempotencyKey, Long> {

    Optional<IdempotencyKey> findByUserIdAndIdempotencyKey(
            Long userId, String idempotencyKey);

    @Modifying
    @Query(value = """
        INSERT INTO idempotency_keys
            (user_id, idempotency_key, request_hash)
        VALUES
            (:userId, :key, :hash)
        ON CONFLICT (user_id, idempotency_key) DO NOTHING
        """, nativeQuery = true)
    int insertIfAbsent(
            @Param("userId") Long userId,
            @Param("key") String key,
            @Param("hash") String hash);
}