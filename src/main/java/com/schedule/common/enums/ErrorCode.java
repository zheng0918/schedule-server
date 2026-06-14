package com.schedule.common.enums;

/**
 * 业务错误码集中定义。
 *
 * <p>编码规则：5 位数字，第一段对齐 HTTP 大类，便于排查：
 * <ul>
 *   <li>400xx 客户端请求错误（参数 / 业务规则不符）</li>
 *   <li>401xx 未登录 / 登录失效</li>
 *   <li>404xx 资源不存在</li>
 *   <li>420xx AI / 异步任务相关</li>
 *   <li>430xx 资源占用 / 状态冲突</li>
 *   <li>500xx 服务端内部错误</li>
 * </ul>
 *
 * <p>错误码会原样下发到 {@code ApiResponse.code}，HTTP 状态码统一是 200（前端按 code 判断）。
 */
public enum ErrorCode {

    /** 参数校验或业务规则不通过（如 end < start）。 */
    BAD_REQUEST(40000, "请求参数错误"),

    /** 未带 token / token 无效 / 在黑名单。 */
    UNAUTHORIZED(40100, "未登录或登录已失效"),

    /** 目标资源不存在（或不属于当前用户）。两种情况统一返回避免侧信道。 */
    NOT_FOUND(40400, "资源不存在"),

    /** 服务端内部异常（已被 GlobalExceptionHandler 捕获并写日志）。 */
    INTERNAL(50000, "服务器内部错误"),

    /** AI 撤销快照已过期或被清理。 */
    SNAPSHOT_EXPIRED(42010, "撤销快照已过期"),

    /** 校区下仍有班级，禁止删除。 */
    CAMPUS_IN_USE(43001, "该校区下还有班级，无法删除"),

    /** 班级下仍有课表，禁止删除。 */
    KLASS_IN_USE(43002, "该班级下还有课表，无法直接删除"),

    /** 同用户下名称已被占用（依赖 DB 唯一键兜底）。 */
    NAME_DUPLICATE(43010, "名称已存在");

    /** 错误码数字。 */
    public final int code;

    /** 默认错误文案；BizException 可附加 detail。 */
    public final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
