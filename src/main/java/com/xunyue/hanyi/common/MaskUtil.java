package com.xunyue.hanyi.common;

/**
 * 敏感信息脱敏工具类。
 * <p>
 * 辅导员、管理员查看学生列表或申请详情时，需要对手机号、身份证、
 * 家庭地址、银行卡号等字段做部分隐藏，防止无关人员看到完整隐私信息。
 * 学生本人查看自己的资料时不做脱敏。
 * </p>
 */
public final class MaskUtil {

    /**
     * 手机号脱敏：保留前 3 位和后 4 位，中间用星号代替。
     * 示例：13812345678 → 138****5678
     *
     * @param phone 原始手机号，可为 null
     * @return 脱敏后的字符串；长度过短或 null 时原样返回
     */
    public static String phone(String phone) {
        if (phone == null || phone.length() < 7) return phone;
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    /**
     * 身份证号脱敏：保留前 6 位（地区码）和后 4 位，中间用星号代替。
     *
     * @param idCard 原始身份证号，可为 null
     * @return 脱敏后的字符串；长度过短或 null 时原样返回
     */
    public static String idCard(String idCard) {
        if (idCard == null || idCard.length() < 10) return idCard;
        return idCard.substring(0, 6) + "********" + idCard.substring(idCard.length() - 4);
    }

    /**
     * 家庭地址脱敏：只显示前 6 个字符，其余用星号代替。
     *
     * @param address 原始家庭地址，可为 null
     * @return 脱敏后的字符串；长度不超过 6 或 null 时原样返回
     */
    public static String address(String address) {
        if (address == null || address.length() <= 6) return address;
        return address.substring(0, 6) + "****";
    }

    /**
     * 银行卡号脱敏：只显示后 4 位，前面用星号代替。
     *
     * @param card 原始银行卡号，可为 null
     * @return 脱敏后的字符串；长度过短或 null 时原样返回
     */
    public static String bankCard(String card) {
        if (card == null || card.length() < 8) return card;
        return "****" + card.substring(card.length() - 4);
    }

    /** 工具类禁止实例化 */
    private MaskUtil() {}
}
