# backend-membership


회원당 활성 구독은 하나다. 결제 승인 자체는 결제 서비스가 가진다. 이 서비스는 구독 기간과 다음 결제일만 남기고 `SubscriptionActivated`를 발행한다.

판매 중인 상품 목록은 `membership:plans`에 30분 캐시한다. 활성 구독 조회는 `membership:active:{memberUuid}`에 두고 시작과 해지 때 지운다.

