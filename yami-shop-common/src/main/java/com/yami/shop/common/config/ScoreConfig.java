/*
 * Copyright (c) 2018-2999 广州市蓝海创新科技有限公司 All rights reserved.
 *
 * https://www.mall4j.com/
 *
 * 未经允许，不可做商业用途！
 *
 * 版权所有，侵权必究！
 */

package com.yami.shop.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 积分系统配置
 * @author lh
 */
@Data
@Component
@ConfigurationProperties(prefix = "yami.score")
public class ScoreConfig {

    /**
     * 默认积分类型ID
     */
    private Long defaultScoreTypeId = 1L;

    /**
     * 积分有效期（天）
     */
    private Integer validDays = 365;

    /**
     * 每积分抵扣金额
     */
    private BigDecimal scoreToAmount = new BigDecimal("0.01");

    /**
     * 最低使用积分
     */
    private BigDecimal minScore = new BigDecimal("100");

    /**
     * 最高使用积分
     */
    private BigDecimal maxScore = new BigDecimal("5000");

    /**
     * 最低订单金额
     */
    private BigDecimal minOrderAmount = new BigDecimal("100");

    /**
     * 是否自动处理积分过期
     */
    private Boolean autoProcessExpiration = true;

    /**
     * 积分过期处理时间（ cron 表达式）
     */
    private String expirationCron = "0 0 0 * * ?";
}
