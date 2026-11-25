package com.pet.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 日期时间工具类
 *
 * <p>提供常用的日期时间格式化、解析和获取方法，统一项目中的日期处理逻辑。</p>
 *
 * <p>支持的日期格式：</p>
 * <ul>
 *   <li>日期时间格式：yyyy-MM-dd HH:mm:ss（例：2026-03-17 10:30:00）</li>
 *   <li>日期格式：yyyy-MM-dd（例：2026-03-17）</li>
 * </ul>
 *
 * @author pet
 */
public class DateUtils {

    /** 日期时间格式：年-月-日 时:分:秒 */
    private static final String DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    /** 日期格式：年-月-日 */
    private static final String DATE_PATTERN = "yyyy-MM-dd";

    /**
     * 私有构造方法，防止外部实例化工具类
     */
    private DateUtils() {
    }

    /**
     * 将日期对象格式化为日期时间字符串
     *
     * <p>输出格式：yyyy-MM-dd HH:mm:ss</p>
     *
     * @param date 需要格式化的日期对象
     * @return 格式化后的日期时间字符串；如果传入 null 则返回 null
     */
    public static String formatDateTime(Date date) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DATETIME_PATTERN);
        return sdf.format(date);
    }

    /**
     * 将日期对象格式化为日期字符串（不含时间部分）
     *
     * <p>输出格式：yyyy-MM-dd</p>
     *
     * @param date 需要格式化的日期对象
     * @return 格式化后的日期字符串；如果传入 null 则返回 null
     */
    public static String formatDate(Date date) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_PATTERN);
        return sdf.format(date);
    }

    /**
     * 将日期时间字符串解析为日期对象
     *
     * <p>输入格式：yyyy-MM-dd HH:mm:ss</p>
     *
     * @param str 需要解析的日期时间字符串
     * @return 解析后的日期对象；如果传入 null 或空字符串则返回 null
     * @throws RuntimeException 当字符串格式不正确时抛出运行时异常
     */
    public static Date parseDateTime(String str) {
        if (str == null || str.trim().isEmpty()) {
            return null;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(DATETIME_PATTERN);
            return sdf.parse(str.trim());
        } catch (ParseException e) {
            throw new RuntimeException("日期格式解析失败，期望格式：" + DATETIME_PATTERN + "，实际值：" + str, e);
        }
    }

    /**
     * 获取当前系统时间
     *
     * @return 当前时间的 Date 对象
     */
    public static Date getCurrentTime() {
        return new Date();
    }
}
