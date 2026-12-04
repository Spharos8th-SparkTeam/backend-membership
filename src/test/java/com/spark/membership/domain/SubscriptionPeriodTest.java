package com.spark.membership.domain;

import com.spark.membership.application.MembershipService;
import com.spark.membership.application.MembershipStore;
import com.spark.membership.application.Subscription;
import com.spark.membership.common.cache.MemoryTtlCache;
import com.spark.membership.common.error.BusinessException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SubscriptionPeriodTest {

    @Test
    void secondActiveSubscriptionIsRejected() {
        UUID memberId = UUID.randomUUID();
        MembershipStore store = new MembershipStore() {
            private Subscription active;

            public Optional<Subscription> findActive(UUID memberUuid) {
                return Optional.ofNullable(active);
            }

            public Subscription insertActive(Subscription subscription, String eventId) {
                active = subscription;
                return subscription;
            }
        };
        MembershipService service = new MembershipService(store, new MemoryTtlCache());
        Instant start = Instant.parse("2026-12-04T00:00:00Z");
        Subscription first = service.activate(memberId, "SELLER_MONTHLY", start, start.plusSeconds(86400), "evt-1");
        assertThat(first.nextBillingAt()).isEqualTo(first.periodEnd());
        assertThatThrownBy(() -> service.activate(memberId, "SELLER_MONTHLY", start, start.plusSeconds(86400), "evt-2"))
                .isInstanceOf(BusinessException.class);
    }
}
