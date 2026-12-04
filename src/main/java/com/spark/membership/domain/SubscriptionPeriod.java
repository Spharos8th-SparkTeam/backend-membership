package com.spark.membership.domain;

import java.time.Instant;

public final class SubscriptionPeriod {
    private SubscriptionPeriod() {
    }

    public static void check(Instant start, Instant end) {
        if (start == null || end == null || !end.isAfter(start)) {
            throw new IllegalArgumentException("구독 종료는 시작보다 뒤여야 합니다.");
        }
    }
}
