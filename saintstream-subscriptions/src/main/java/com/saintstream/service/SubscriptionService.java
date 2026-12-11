package com.saintstream.service;

import com.saintstream.dto.MySubscriptionDto;
import com.saintstream.dto.PlanDto;
import com.saintstream.dto.SubscribeRequest;
import com.saintstream.dto.SubscriptionDto;
import com.saintstream.exception.ApiException;
import com.saintstream.repository.PlanRepository;
import com.saintstream.repository.SubscriptionRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class SubscriptionService {

    private final PlanRepository planRepository;
    private final SubscriptionRepository subscriptionRepository;

    public SubscriptionService(PlanRepository planRepository,
                               SubscriptionRepository subscriptionRepository) {
        this.planRepository = planRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    public List<PlanDto> getPlans(String billing) {
        if (billing == null || billing.isBlank()) {
            billing = "monthly";
        }
        validateBillingCycle(billing);
        return planRepository.findAllWithFeatures(billing);
    }

    @Transactional
    public SubscriptionDto subscribe(int userId, SubscribeRequest request) {
        if (request.planId() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "planId is required");
        }
        validateBillingCycle(request.billingCycle());
        if (!planRepository.existsById(request.planId())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Plan not found");
        }

        subscriptionRepository.archiveExpired(userId);
        if (subscriptionRepository.findActive(userId).isPresent()) {
            throw alreadySubscribed();
        }

        boolean isTrial = Boolean.TRUE.equals(request.isTrial());
        int days = isTrial ? 7 : request.billingCycle().equals("yearly") ? 365 : 30;
        // DATETIME saniyəyə qədər saxlayır
        LocalDateTime startedAt = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);

        try {
            return subscriptionRepository.insert(userId, request.planId(), request.billingCycle(),
                    isTrial, isTrial ? "trial" : "active", startedAt, startedAt.plusDays(days));
        } catch (DuplicateKeyException e) {
            // Eyni anda iki sorğu gəlsə, UNIQUE(user_id) ikincini dayandırır
            throw alreadySubscribed();
        }
    }

    public MySubscriptionDto getMySubscription(int userId) {
        return subscriptionRepository.findActive(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No active subscription"));
    }

    // Transactional: üç addımdan biri alınmasa, heç biri yadda qalmır
    @Transactional
    public void cancel(int userId) {
        int id = getMySubscription(userId).id();
        subscriptionRepository.markCancelled(id);
        subscriptionRepository.copyToHistory(id);
        subscriptionRepository.delete(id);
    }

    private void validateBillingCycle(String billingCycle) {
        if (!"monthly".equals(billingCycle) && !"yearly".equals(billingCycle)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "billingCycle must be 'monthly' or 'yearly'");
        }
    }

    private ApiException alreadySubscribed() {
        return new ApiException(HttpStatus.CONFLICT, "You already have an active subscription");
    }
}
