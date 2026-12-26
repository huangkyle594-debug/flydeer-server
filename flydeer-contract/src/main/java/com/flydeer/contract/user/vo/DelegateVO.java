package com.flydeer.contract.user.vo;

import java.time.Instant;

public record DelegateVO(
        Long id,
        Long delegatorId,
        String delegatorName,
        Long delegatedId,
        String delegatedName,
        String status,
        Instant updatedAt) {}
