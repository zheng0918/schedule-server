package com.schedule.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CampusRequest {

    @NotBlank
    @Size(max = 64)
    private String name;

    @Size(max = 256)
    private String address;

    @Size(max = 256)
    private String remark;
}
