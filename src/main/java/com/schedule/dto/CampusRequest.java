package com.schedule.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 校区新增 / 修改请求体 —— 对应 {@code POST /api/campus} 与 {@code PUT /api/campus/{id}}。
 *
 * <p>同一用户下校区名唯一（受 DB {@code uk_campus_user_name} 保证）；
 * 重名时 Service 抛 {@code ErrorCode.NAME_DUPLICATE}。
 */
@Data
public class CampusRequest {

    /** 校区名，必填，最长 64。 */
    @NotBlank
    @Size(max = 64)
    private String name;

    /** 校区地址，可选，最长 256。 */
    @Size(max = 256)
    private String address;

    /** 校区备注，可选，最长 256。 */
    @Size(max = 256)
    private String remark;
}
