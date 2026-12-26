package com.tomato.tomato_live.dispatch.service;

import java.time.OffsetDateTime;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.tomato_live.dispatch.enums.OfferStatus;
import com.tomato.tomato_live.dispatch.repository.RiderOfferRepository;

@Component
public class OfferExpiryScheduler {

    private final RiderOfferRepository offerRepository;

    public OfferExpiryScheduler(RiderOfferRepository offerRepository) {
        this.offerRepository = offerRepository;
    }

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void expireOffers() {
    	int count = offerRepository.expirePendingOffers(
    	        OffsetDateTime.now(),
    	        OfferStatus.PENDING,
    	        OfferStatus.EXPIRED
    	);

        if (count > 0) {
            System.out.println(count + " rider offers expired");
        }
    }
}