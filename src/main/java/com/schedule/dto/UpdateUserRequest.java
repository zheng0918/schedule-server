package com.schedule.dto;

import lombok.Data;

@Data
public class UpdateUserRequest {

    private String nickname;

    private String avatarUrl;

    private String phone;
}
