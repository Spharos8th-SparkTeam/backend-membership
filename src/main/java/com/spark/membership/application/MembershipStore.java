package com.spark.membership.application;

import java.util.Optional;
import java.util.UUID;

public interface MembershipStore {
    Optional<Subscription> findActive(UUID memberUuid);
    Subscription insertActive(Subscription subscription, String eventId);
}
