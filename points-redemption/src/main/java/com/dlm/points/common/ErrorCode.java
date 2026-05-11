package com.dlm.points.common;

/**
 * 统一错误码。
 */
public enum ErrorCode {

    SUCCESS("0", "success"),
    INVALID_PARAM("40000", "请求参数不合法"),
    NOT_FOUND("40400", "资源不存在"),
    ACCOUNT_NOT_FOUND("40401", "司机积分账户不存在"),
    GOODS_NOT_AVAILABLE("40010", "兑换商品不存在或未启用"),
    INSUFFICIENT_POINTS("40011", "司机可用积分不足"),
    ECARD_NOT_AVAILABLE("40012", "电子卡库存不足"),
    BALANCE_NOT_ENOUGH("40013", "司机积分余额不足"),
    GRANT_FAILED("40014", "积分发放失败"),
    EXPIRE_FAILED("40015", "积分余额过期处理失败"),
    INTERNAL_ERROR("50000", "系统内部错误");

    private final String code;
    private final String message;

    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
