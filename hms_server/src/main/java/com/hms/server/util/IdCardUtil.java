package com.hms.server.util;

/**
 * 身份证解析工具：年龄、性别
 */
public final class IdCardUtil {

    private IdCardUtil() {}

    private static final int ID_CARD_LENGTH = 18;

    /**
     * 从18位身份证号解析出生年份（第7-10位）
     */
    public static Integer parseBirthYear(String idCard) {
        if (idCard == null || idCard.length() != ID_CARD_LENGTH) {
            return null;
        }
        try {
            return Integer.parseInt(idCard.substring(6, 10));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 根据出生年份计算年龄（当前年 - 出生年）
     */
    public static Integer calcAge(String idCard) {
        Integer birthYear = parseBirthYear(idCard);
        if (birthYear == null) {
            return null;
        }
        return java.time.Year.now().getValue() - birthYear;
    }

    /**
     * 从18位身份证号解析性别：第17位（倒数第2位），奇数为男(1)，偶数为女(0)
     */
    public static Integer parseGender(String idCard) {
        if (idCard == null || idCard.length() != ID_CARD_LENGTH) {
            return null;
        }
        try {
            char c = idCard.charAt(16);
            int n = Character.isDigit(c) ? (c - '0') : 0;
            return (n % 2 == 1) ? 1 : 0;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 身份证脱敏：保留前6位和后4位，中间用 * 代替，如 110101********1234
     */
    public static String mask(String idCard) {
        if (idCard == null || idCard.length() != ID_CARD_LENGTH) {
            return idCard;
        }
        return idCard.substring(0, 6) + "********" + idCard.substring(14);
    }
}
