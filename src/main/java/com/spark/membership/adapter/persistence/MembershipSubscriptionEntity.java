package com.spark.membership.adapter.persistence;

import com.spark.membership.application.Subscription;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "subscription")
public class MembershipSubscriptionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "subscription_uuid", nullable = false, length = 36)
    private String subscriptionUuid;

    @Column(name = "member_uuid", nullable = false, length = 36)
    private String memberUuid;

    @Column(name = "plan_id", nullable = false)
    private Long planId;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "current_period_start", nullable = false)
    private LocalDateTime currentPeriodStart;

    @Column(name = "current_period_end", nullable = false)
    private LocalDateTime currentPeriodEnd;

    @Column(name = "next_billing_at")
    private LocalDateTime nextBillingAt;

    protected MembershipSubscriptionEntity() {
    }

    public void apply(Subscription subscription, Long planId) {
        this.subscriptionUuid = subscription.subscriptionUuid().toString();
        this.memberUuid = subscription.memberUuid().toString();
        this.planId = planId;
        this.status = "ACTIVE";
        this.currentPeriodStart = local(subscription.periodStart());
        this.currentPeriodEnd = local(subscription.periodEnd());
        this.nextBillingAt = local(subscription.nextBillingAt());
    }

    public Subscription toSubscription() {
        return new Subscription(
                UUID(),
                java.util.UUID.fromString(memberUuid),
                "",
                instant(currentPeriodStart),
                instant(currentPeriodEnd),
                instant(nextBillingAt));
    }

    private java.util.UUID UUID() {
        return java.util.UUID.fromString(subscriptionUuid);
    }

    private static LocalDateTime local(Instant instant) {
        return LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
    }

    private static Instant instant(LocalDateTime value) {
        return value.toInstant(ZoneOffset.UTC);
    }
}
