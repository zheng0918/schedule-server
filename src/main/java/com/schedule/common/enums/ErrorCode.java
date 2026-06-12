package com.schedule.common.enums;

public enum ErrorCode {

    BAD_REQUEST(40000, "请求参数错误"),
    UNAUTHORIZED(40100, "未登录或登录已失效"),
    NOT_FOUND(40400, "资源不存在"),
    INTERNAL(50000, "服务器内部错误"),
    SNAPSHOT_EXPIRED(42010, "撤销快照已过期"),
    CAMPUS_IN_USE(43001, "该校区下还有班级，无法删除"),
    KLASS_IN_USE(43002, "该班级下还有课表，无法直接删除"),
    NAME_DUPLICATE(43010, "名称已存在");

    public final int code;
    public final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
