package com.schedule.vo;

public record LoginVO(String token, long expiresIn, UserInfo user) {

    public record UserInfo(long id, String nickname, String avatarUrl) {
    }
}
