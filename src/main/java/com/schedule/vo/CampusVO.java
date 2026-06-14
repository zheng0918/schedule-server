package com.schedule.vo;

/**
 * 校区响应 VO —— 用于校区列表 / 详情。
 *
 * @param id 校区 ID
 * @param name 校区名
 * @param address 地址（可能为 null）
 * @param remark 备注（可能为 null）
 */
public record CampusVO(long id, String name, String address, String remark) {
}
