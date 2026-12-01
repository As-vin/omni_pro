package com.as.ky.omniscient.common.utils.dataUtils;

import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * @ClassName StrUtils
 * @Description TODO  字符串工具类
 * @Author ***shenjinwen***
 * @Date 2025/12/19
 * @Version 1.0
 */

public class StrUtils extends StringUtils {
    /**
     * 生成UUID
     */
    public static String generateUUID() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 生成短UUID
     */
    public static String generateShortUUID() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }

    //去除字符串中的富文本标签
    private static final Pattern HTML_TAG_PATTERN = Pattern.compile("<[^>]+>");

    /**
     * MD5加密
     */
    public static String md5(String text) {
        if (!hasText(text)) {
            return null;
        }
        return DigestUtils.md5DigestAsHex(text.getBytes());
    }

    /**
     * 隐藏手机号中间4位
     */
    public static String maskPhone(String phone) {
        if (!hasText(phone) || phone.length() != 11) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }

    /**
     * 隐藏邮箱
     */
    public static String maskEmail(String email) {
        if (!hasText(email) || !email.contains("@")) {
            return email;
        }
        int atIndex = email.indexOf("@");
        if (atIndex <= 2) {
            return "***" + email.substring(atIndex);
        }
        return email.substring(0, 2) + "***" + email.substring(atIndex);
    }

    /**
     * 验证手机号格式
     */
    public static boolean isValidPhone(String phone) {
        if (!hasText(phone)) {
            return false;
        }
        String regex = "^1[3-9]\\d{9}$";
        return Pattern.matches(regex, phone);
    }

    /**
     * 验证邮箱格式
     */
    public static boolean isValidEmail(String email) {
        if (!hasText(email)) {
            return false;
        }
        String regex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        return Pattern.matches(regex, email);
    }

    /**
     * 判断是否为数字
     */
    public static boolean isNumeric(String str) {
        if (!hasText(str)) {
            return false;
        }
        return str.matches("-?\\d+(\\.\\d+)?");
    }

    /**
     * 根据身份证号判断性别
     *
     * @param idCard 身份证号（15位或18位）
     * @return 1-"男" 或 0-"女"，若无效则返回 null
     */
    public static String getGender(String idCard) {
        if (idCard == null || idCard.trim().isEmpty()) {
            return null;
        }
        idCard = idCard.trim();

        // 处理15位身份证：第15位奇偶判断
        if (idCard.length() == 15) {
            int genderBit = Character.getNumericValue(idCard.charAt(14));
            return (genderBit % 2 == 1) ? "1" : "0";
        }

        // 处理18位身份证：第17位（倒数第二位）奇偶判断
        if (idCard.length() == 18) {
            int genderBit = Character.getNumericValue(idCard.charAt(16));
            return (genderBit % 2 == 1) ? "1" : "0";
        }

        return null; // 非法长度
    }

    /**
     * 根据身份证号获取出生日期（格式：YYYY-MM-DD）
     *
     * @param idCard 身份证号
     * @return 出生日期字符串，如 "1990-01-01"；若无效则返回 null
     */
    public static String getBirthDate(String idCard) {
        if (idCard == null || idCard.trim().isEmpty()) {
            return null;
        }
        idCard = idCard.trim();

        String birthStr;
        if (idCard.length() == 15) {
            // 15位：6位地区 + 6位生日（YYMMDD）+ 3位顺序码
            birthStr = "19" + idCard.substring(6, 12); // 补全为19XX年
        } else if (idCard.length() == 18) {
            // 18位：6位地区 + 8位生日（YYYYMMDD）+ 4位顺序码 + 1位校验码
            birthStr = idCard.substring(6, 14);
        } else {
            return null;
        }

        // 校验日期是否合法
        try {
            LocalDate.parse(birthStr, DateTimeFormatter.ofPattern("yyyyMMdd"));
            return birthStr.substring(0, 4) + "-" +
                    birthStr.substring(4, 6) + "-" +
                    birthStr.substring(6, 8);
        } catch (Exception e) {
            return null; // 日期非法（如 19901399）
        }
    }

    /**
     * 根据身份证号计算当前年龄（周岁）
     *
     * @param idCard 身份证号
     * @return 年龄（整数），若无效则返回 -1
     */
    public static int getAge(String idCard) {
        String birthDateStr = getBirthDate(idCard);
        if (birthDateStr == null) {
            return -1;
        }

        try {
            LocalDate birthDate = LocalDate.parse(birthDateStr);
            LocalDate today = LocalDate.now();
            return Period.between(birthDate, today).getYears();
        } catch (Exception e) {
            return -1;
        }
    }

    /**
     * 下划线转驼峰
     */
    public static String underscoreToCamel(String underscore) {
        if (!hasText(underscore)) {
            return underscore;
        }
        StringBuilder result = new StringBuilder();
        String[] parts = underscore.split("_");
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i];
            if (i == 0) {
                result.append(part);
            } else {
                result.append(Character.toUpperCase(part.charAt(0)))
                        .append(part.substring(1).toLowerCase());
            }
        }
        return result.toString();
    }

    /**
     * 驼峰转下划线
     */
    public static String camelToUnderscore(String camel) {
        if (!hasText(camel)) {
            return camel;
        }
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < camel.length(); i++) {
            char c = camel.charAt(i);
            if (Character.isUpperCase(c) && i > 0) {
                result.append("_");
            }
            result.append(Character.toLowerCase(c));
        }
        return result.toString();
    }

    /**
     * 去除富文本标签
     * @param input
     * @return
     */
    public static String removeXmlTags(String input){
        if(input == null || input.isEmpty()){
            return input;
        }
        return HTML_TAG_PATTERN.matcher(input).replaceAll("");
    }
}
