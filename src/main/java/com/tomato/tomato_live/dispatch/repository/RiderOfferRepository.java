package com.tomato.tomato_live.dispatch.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.time.OffsetDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
import com.tomato.tomato_live.dispatch.entity.RiderOffer;
import com.tomato.tomato_live.dispatch.enums.OfferStatus;
import java.time.OffsetDateTime;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface RiderOfferRepository extends JpaRepository<RiderOffer, Long> {
	
	@Modifying
	@Query("""
	    UPDATE RiderOffer o
	    SET o.status = :expired,
	        o.respondedAt = :now
	    WHERE o.status = :pending
	      AND o.expiresAt <= :now
	""")
	int expirePendingOffers(
	        @Param("now") OffsetDateTime now,
	        @Param("pending") OfferStatus pending,
	        @Param("expired") OfferStatus expired
	);

    List<RiderOffer> findByRiderIdAndStatus(Long riderId, OfferStatus status);

    boolean existsByOrderIdAndRiderId(Long orderId, Long riderId);
    boolean existsByOrderIdAndRiderIdAndStatus(
            Long orderId,
            Long riderId,
            OfferStatus status
    );
    Optional<RiderOffer> findByOrderIdAndRiderId(
            Long orderId,
            Long riderId
    );
    
    List<RiderOffer> findByRiderIdAndStatusAndExpiresAtAfter(
            Long riderId,
            OfferStatus status,
            OffsetDateTime now
    );

    boolean existsByOrderIdAndStatusAndExpiresAtAfter(
            Long orderId,
            OfferStatus status,
            OffsetDateTime now
    );
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM RiderOffer o WHERE o.id = :offerId")
    Optional<RiderOffer> findByIdForUpdate(
            @Param("offerId") Long offerId
    );
    Optional<RiderOffer> findById(Long id);
}