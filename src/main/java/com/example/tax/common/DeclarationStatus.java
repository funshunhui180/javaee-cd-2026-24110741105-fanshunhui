package com.example.tax.common;

/**
 * 申报单状态常量与展示文案。
 * <p>状态取值：0 待审核 / 1 已通过 / 2 已驳回。只有待审核状态允许审核；
 * 已通过、已驳回为终态，被驳回后需重新提交新的申报单（生成新的待审核记录）才能再次审核。</p>
 */
public final class DeclarationStatus {

    /** 待审核：允许审核 */
    public static final int PENDING = 0;

    /** 已通过：终态，不允许再次审核 */
    public static final int APPROVED = 1;

    /** 已驳回：终态，不允许再次审核，需重新提交 */
    public static final int REJECTED = 2;

    private DeclarationStatus() {
    }

    /**
     * 状态中文名称（用于提示信息）。
     */
    public static String label(Integer status) {
        if (status == null) {
            return "未知状态";
        }
        switch (status) {
            case PENDING:
                return "待审核";
            case APPROVED:
                return "已通过";
            case REJECTED:
                return "已驳回";
            default:
                return "未知状态";
        }
    }

    /**
     * 只有待审核(0)允许进入审核流转。
     */
    public static boolean isPending(Integer status) {
        return status != null && status == PENDING;
    }
}
