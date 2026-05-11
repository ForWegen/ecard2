package com.dlm.points.constant;

/**
 * 积分业务常量。
 */
public final class PointsBusinessConstants {

    /** 商品状态：启用。 */
    public static final int GOODS_STATUS_ENABLED = 1;

    /** 冻结类型：兑换冻结。 */
    public static final int FREEZE_TYPE_REDEEM = 1;

    /** 冻结类型：释放冻结。 */
    public static final int FREEZE_TYPE_RELEASE = 2;

    /** 冻结类型：确认扣减。 */
    public static final int FREEZE_TYPE_CONFIRM = 3;

    /** 流水类型：积分发放。 */
    public static final int TRANSACTION_TYPE_GRANT = 1;

    /** 流水类型：积分兑换。 */
    public static final int TRANSACTION_TYPE_REDEEM = 2;

    /** 流水类型：积分过期。 */
    public static final int TRANSACTION_TYPE_EXPIRE = 3;

    /** 积分来源：人工发放。 */
    public static final int POINTS_SOURCE_MANUAL = 1;

    /** 积分来源：兑换订单。 */
    public static final int POINTS_SOURCE_REDEEM = 2;

    /** 积分来源：余额过期。 */
    public static final int POINTS_SOURCE_EXPIRE = 3;

    /** 余额状态：可用。 */
    public static final int BALANCE_STATUS_ACTIVE = 1;

    /** 余额状态：已用尽。 */
    public static final int BALANCE_STATUS_USED = 2;

    /** 余额状态：已过期。 */
    public static final int BALANCE_STATUS_EXPIRED = 3;

    /** 电子卡状态：可分配。 */
    public static final int ECARD_STATUS_AVAILABLE = 1;

    /** 电子卡状态：已分配。 */
    public static final int ECARD_STATUS_ALLOCATED = 2;

    /** 电子卡状态：已领取。 */
    public static final int ECARD_STATUS_RECEIVED = 3;

    /** 电子卡日志类型：兑换分配。 */
    public static final int ECARD_LOG_TYPE_REDEEM = 1;

    /** 领取记录状态：待领取。 */
    public static final int RECEIVE_STATUS_PENDING = 1;

    /** 订单流转状态：已完成。 */
    public static final int FLOW_STATUS_COMPLETED = 2;

    /** 订单状态：已完成。 */
    public static final int ORDER_STATUS_COMPLETED = 2;

    private PointsBusinessConstants() {
    }
}
