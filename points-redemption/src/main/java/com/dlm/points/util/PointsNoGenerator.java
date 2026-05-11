package com.dlm.points.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 单号生成工具。
 */
public final class PointsNoGenerator {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private PointsNoGenerator() {
    }

    /**
     * 生成订单号。
     *
     * @return 订单号
     */
    public static String generateOrderNo() {
        return generate("ORD");
    }

    /**
     * 生成流水号。
     *
     * @return 流水号
     */
    public static String generateTransactionNo() {
        return generate("TXN");
    }

    private static String generate(String prefix) {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        return prefix + FORMATTER.format(LocalDateTime.now()) + suffix;
    }
}
