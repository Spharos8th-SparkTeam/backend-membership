package com.spark.membership.adapter.persistence;

import com.spark.membership.application.MembershipStore;
import com.spark.membership.application.Subscription;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaMembershipStore implements MembershipStore {

    private final EntityManager entityManager;
    private final TransactionTemplate transaction;

    public JpaMembershipStore(EntityManager entityManager, PlatformTransactionManager manager) {
        this.entityManager = entityManager;
        this.transaction = new TransactionTemplate(manager);
    }

    @Override
    public Optional<Subscription> findActive(UUID memberUuid) {
        List<MembershipSubscriptionEntity> rows = entityManager.createQuery(
                        "select s from MembershipSubscriptionEntity s where s.memberUuid = :member and s.status = 'ACTIVE'",
                        MembershipSubscriptionEntity.class)
                .setParameter("member", memberUuid.toString())
                .setMaxResults(1)
                .getResultList();
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(rows.get(0).toSubscription());
    }

    @Override
    public Subscription insertActive(Subscription subscription, String eventId) {
        return transaction.execute(status -> {
            Long planId = entityManager.createQuery(
                            "select p.id from MembershipPlanEntity p where p.planCode = :code", Long.class)
                    .setParameter("code", subscription.planCode())
                    .getResultStream()
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("멤버십 상품이 없습니다."));
            MembershipSubscriptionEntity row = new MembershipSubscriptionEntity();
            row.apply(subscription, planId);
            entityManager.persist(row);
            entityManager.persist(new MembershipProcessedEventEntity(eventId, "SubscriptionActivated"));
            return subscription;
        });
    }
}
