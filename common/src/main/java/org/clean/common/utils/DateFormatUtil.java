package org.clean.common.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class DateFormatUtil {

    /**
     * 默认格式：yyyy-MM-dd HH:mm:ss
     *
     * @param dateTime 日期 + 时间
     * @return 返回yyyy-MM-dd HH:mm:ss字符串
     */
    public static String dateTime2Str(LocalDateTime dateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return formatter.format(dateTime);
    }

    /**
     * 自定义格式
     *
     * @param dateTime 日期 + 时间
     * @return 返回yyyy-MM-dd HH:mm:ss字符串
     */
    public static String dateTime2Str(LocalDateTime dateTime, String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        return formatter.format(dateTime);
    }

    /**
     * 默认格式：yyyyMMdd
     *
     * @param date 日期
     * @return 返回yyyyMMdd字符串
     */
    public static String date2Str(LocalDate date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        return formatter.format(date);
    }

    /**
     * 自定义格式
     *
     * @param date 日期
     * @return 返回日期字符串
     */
    public static String date2Str(LocalDate date, String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        return formatter.format(date);
    }

    /**
     * 自定义格式
     *
     * @param time 时间
     * @return 返回时间字符串
     */
    public static String time2Str(LocalTime time, String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        return formatter.format(time);
    }

    /**
     * 获取东八区时间戳
     *
     * @param localDateTime 日期 + 时间
     * @return 时间戳
     */
    public static Long dateTime2Timestamp(LocalDateTime localDateTime) {
        if (Objects.isNull(localDateTime)) {
            return 0L;
        }
        return localDateTime.toEpochSecond(ZoneOffset.ofHours(8));
    }

    /**
     * 获取某个时区的时间戳
     *
     * @param localDateTime 日期 + 时间
     * @param zoneOffset 时区偏移
     * @return 时间戳
     */
    public static Long dateTime2Timestamp(LocalDateTime localDateTime, int zoneOffset) {
        if (Objects.isNull(localDateTime)) {
            return 0L;
        }
        return localDateTime.toEpochSecond(ZoneOffset.ofHours(zoneOffset));
    }

    /**
     * 获取东八区时间戳
     * @param localDate 日期
     * @return 时间戳
     */
    public static Long date2Timestamp(LocalDate localDate) {
        if (Objects.isNull(localDate)) {
            return 0L;
        }
        return localDate.atStartOfDay().toEpochSecond(ZoneOffset.ofHours(8));
    }

    /**
     * 获取某个时区的时间戳
     * @param localDate 日期
     * @param zoneOffset 时区偏移
     * @return 时间戳
     */
    public static Long date2Timestamp(LocalDate localDate, int zoneOffset) {
        if (Objects.isNull(localDate)) {
            return 0L;
        }
        return localDate.atStartOfDay().toEpochSecond(ZoneOffset.ofHours(zoneOffset));
    }

	/**
	 * 字符串转日期 + 时间
	 */
    public static LocalDateTime strToDateTime(String dateTime) {
        if (null == dateTime) {
            return null;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return LocalDateTime.parse(dateTime, formatter);
    }

	/**
	 * 字符串转日期 + 时间, 自定义格式
	 */
    public static LocalDateTime strToDateTime(String dateTime, String pattern) {
        if (null == dateTime) {
            return null;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        return LocalDateTime.parse(dateTime, formatter);
    }
	/**
	 * 字符串转日期, 自定义格式
	 */
    public static LocalDate strToDate(String date, String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        return LocalDate.parse(date, formatter);
    }

	/**
	 * 时间戳转日期 + 时间 （默认东八区）
	 * @param timestamp 时间戳
	 * @return 日期
	 */
    public static LocalDateTime timestampToDateTime(long timestamp) {
        return LocalDateTime.ofEpochSecond(timestamp, 0, ZoneOffset.ofHours(8));
    }
	/**
	 * 时间戳转日期 + 时间 , 自定义时区
	 * @param timestamp 时间戳
	 * @return 日期
	 */
    public static LocalDateTime timestampToDateTime(long timestamp, int zoneOffset) {
        return LocalDateTime.ofEpochSecond(timestamp, 0, ZoneOffset.ofHours(zoneOffset));
    }
}
