package com.spark.membership.application;

import com.spark.membership.common.cache.TtlCache;
import com.spark.membership.common.error.BusinessException;
import com.spark.membership.common.error.ErrorCode;
import com.spark.membership.domain.SubscriptionPeriod;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class MembershipService {

    private final MembershipStore store;
    private final TtlCache cache;

    public MembershipService(MembershipStore store, TtlCache cache) {
        this.store = store;
        this.cache = cache;
    }

            public Optional<Subscription> active(UUID memberUuid) {
                String raw = cache.get("membership:active:" + memberUuid, Duration.ofMinutes(5), () ->
                        store.findActive(memberUuid).map(Subscription::text).orElse(""));
                if (raw == null || raw.isBlank()) {
                    return Optional.empty();
                }
                return Optional.of(Subscription.parse(raw));
            }

            public Subscription activate(UUID memberUuid, String planCode, Instant start, Instant end, String eventId) {
        try {
            SubscriptionPeriod.check(start, end);
        } catch (IllegalArgumentException exception) {
            throw new BusinessException(ErrorCode.INVALID_INPUT);
        }
        if (store.findActive(memberUuid).isPresent()) {
            throw new BusinessException(ErrorCode.ACTIVE_SUBSCRIPTION_EXISTS);
        }
        Subscription saved = store.insertActive(
                new Subscription(UUID.randomUUID(), memberUuid, planCode, start, end, end), eventId);
        cache.evict("membership:active:" + memberUuid);
        return saved;
    }
}
