package com.spark.membership.api;

import com.spark.membership.application.MembershipService;
import com.spark.membership.application.Subscription;
import com.spark.membership.common.auth.LoginMember;
import com.spark.membership.common.error.BusinessException;
import com.spark.membership.common.error.ErrorCode;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/memberships")
public class MembershipController {

    private final MembershipService memberships;
    private final LoginMember loginMember;

    public MembershipController(MembershipService memberships, LoginMember loginMember) {
        this.memberships = memberships;
        this.loginMember = loginMember;
    }

    @GetMapping("/me")
    public Subscription me() {
        return memberships.active(loginMember.currentMemberId())
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBERSHIP_NOT_FOUND));
    }
}
