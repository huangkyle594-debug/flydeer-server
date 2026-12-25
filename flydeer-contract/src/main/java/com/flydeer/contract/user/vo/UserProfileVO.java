package com.flydeer.contract.user.vo;

public record UserProfileVO(
        Long userId, String channel, String name, String avatarUrl, String bio, Boolean verified, String phone) {}
