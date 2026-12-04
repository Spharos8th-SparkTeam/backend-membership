package com.spark.membership.application;

import java.time.Instant;
import java.util.UUID;

public record Subscription(UUID subscriptionUuid, UUID memberUuid, String planCode, Instant periodStart, Instant periodEnd, Instant nextBillingAt) {
    public String text() {
        return subscriptionUuid + "|" + memberUuid + "|" + planCode + "|" + periodStart + "|" + periodEnd + "|" + nextBillingAt;
    }

    public static Subscription parse(String raw) {
        String[] parts = raw.split("\\|", 6);
        return new Subscription(UUID.fromString(parts[0]), UUID.fromString(parts[1]), parts[2],
                Instant.parse(parts[3]), Instant.parse(parts[4]), Instant.parse(parts[5]));
    }
}
