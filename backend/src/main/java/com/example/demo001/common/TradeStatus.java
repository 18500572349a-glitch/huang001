package com.example.demo001.common;

/**
 * 交易相关状态常量。
 * 使用常量代替魔法数字，便于阅读代码，也方便在答辩时说明业务状态流转。
 */
public final class TradeStatus {

    private TradeStatus() {
    }

    /** 商品状态：待审核，用户发布或编辑后先进入该状态。 */
    public static final int PRODUCT_PENDING_AUDIT = 0;
    /** 商品状态：在售，管理员审核通过后才会进入前台列表。 */
    public static final int PRODUCT_ON_SALE = 1;
    /** 商品状态：已售出，订单完成后进入该状态。 */
    public static final int PRODUCT_SOLD = 2;
    /** 商品状态：已下架，用户下架或管理员拒绝审核时使用。 */
    public static final int PRODUCT_OFF_SHELF = 3;

    /** 订单状态：待付款。 */
    public static final int ORDER_WAIT_PAY = 0;
    /** 订单状态：待发货。 */
    public static final int ORDER_WAIT_SHIP = 1;
    /** 订单状态：待收货。 */
    public static final int ORDER_WAIT_RECEIVE = 2;
    /** 订单状态：已完成。 */
    public static final int ORDER_FINISHED = 3;
    /** 订单状态：已取消。 */
    public static final int ORDER_CANCELED = 4;

    /** 议价状态：待卖家处理。 */
    public static final int OFFER_PENDING = 0;
    /** 议价状态：卖家已接受，并生成待付款订单。 */
    public static final int OFFER_ACCEPTED = 1;
    /** 议价状态：卖家已拒绝。 */
    public static final int OFFER_REJECTED = 2;

    /** 退款/纠纷状态：待处理。 */
    public static final int REFUND_PENDING = 0;
    /** 退款/纠纷状态：同意退款或已解决。 */
    public static final int REFUND_APPROVED = 1;
    /** 退款/纠纷状态：已拒绝。 */
    public static final int REFUND_REJECTED = 2;
    /** 退款/纠纷状态：管理员介入后关闭。 */
    public static final int REFUND_RESOLVED = 3;
    /** 退款/纠纷状态：申请人取消。 */
    public static final int REFUND_CANCELED = 4;

    /** 举报目标：商品。 */
    public static final int REPORT_TARGET_PRODUCT = 1;

    /** 举报状态：待处理。 */
    public static final int REPORT_PENDING = 0;
    /** 举报状态：已处理。 */
    public static final int REPORT_HANDLED = 1;
    /** 举报状态：已驳回。 */
    public static final int REPORT_REJECTED = 2;
}
