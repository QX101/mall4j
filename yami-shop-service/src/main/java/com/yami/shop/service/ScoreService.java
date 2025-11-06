/*
 * Copyright (c) 2018-2999 广州市蓝海创新科技有限公司 All rights reserved.
 *
 * https://www.mall4j.com/
 *
 * 未经允许，不可做商业用途！
 *
 * 版权所有，侵权必究！
 */

package com.yami.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yami.shop.bean.model.ScoreDetail;
import com.yami.shop.bean.model.ScoreRule;
import com.yami.shop.bean.model.ScoreType;
import com.yami.shop.bean.model.ThirdPartyScoreImport;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 积分服务接口
 * @author lh
 */
public interface ScoreService extends IService<ScoreDetail> {

    /**
     * 获取用户可用积分
     * @param userId 用户ID
     * @return 可用积分
     */
    BigDecimal getUserAvailableScore(String userId);

    /**
     * 获取用户可用积分（按积分类型）
     * @param userId 用户ID
     * @param scoreTypeId 积分类型ID
     * @return 可用积分
     */
    BigDecimal getUserAvailableScoreByType(String userId, Long scoreTypeId);

    /**
     * 增加用户积分
     * @param userId 用户ID
     * @param scoreTypeId 积分类型ID
     * @param score 积分值
     * @param source 积分来源
     * @param bizId 关联业务ID
     * @param validStartTime 有效期开始时间
     * @param validEndTime 有效期结束时间
     * @param remark 备注
     * @return 积分变动记录
     */
    ScoreDetail addScore(String userId, Long scoreTypeId, BigDecimal score, String source, String bizId, Date validStartTime, Date validEndTime, String remark);

    /**
     * 减少用户积分
     * @param userId 用户ID
     * @param scoreTypeId 积分类型ID
     * @param score 积分值
     * @param source 积分用途
     * @param bizId 关联业务ID
     * @param remark 备注
     * @return 积分变动记录
     */
    ScoreDetail reduceScore(String userId, Long scoreTypeId, BigDecimal score, String source, String bizId, String remark);

    /**
     * 积分过期处理
     * @param userId 用户ID
     * @param scoreTypeId 积分类型ID
     * @return 过期积分记录列表
     */
    List<ScoreDetail> processScoreExpiration(String userId, Long scoreTypeId);

    /**
     * 处理所有用户的积分过期
     */
    void processScoreExpiration();

    /**
     * 计算可抵扣金额
     * @param userId 用户ID
     * @param orderAmount 订单金额
     * @param useScore 使用积分
     * @return 可抵扣金额
     */
    BigDecimal calculateDeductAmount(String userId, BigDecimal orderAmount, BigDecimal useScore);

    /**
     * 获取积分规则
     * @param ruleType 规则类型
     * @param status 状态
     * @return 积分规则列表
     */
    List<ScoreRule> getScoreRules(Integer ruleType, Integer status);

    /**
     * 获取积分类型
     * @param source 积分来源
     * @param status 状态
     * @return 积分类型列表
     */
    List<ScoreType> getScoreTypes(Integer source, Integer status);

    /**
     * 导入第三方积分
     * @param thirdPartyCode 第三方平台编码
     * @param userId 用户ID
     * @param thirdPartyUserId 第三方用户标识
     * @param importScore 导入积分值
     * @param validStartTime 有效期开始时间
     * @param validEndTime 有效期结束时间
     * @return 导入记录
     */
    ThirdPartyScoreImport importThirdPartyScore(String thirdPartyCode, String userId, String thirdPartyUserId, BigDecimal importScore, Date validStartTime, Date validEndTime);

    /**
     * 积分兑换
     * @param userId 用户ID
     * @param scoreTypeId 积分类型ID
     * @param exchangeScore 兑换积分
     * @param exchangeType 兑换类型
     * @param exchangeTarget 兑换目标
     * @return 积分变动记录
     */
    ScoreDetail exchangeScore(String userId, Long scoreTypeId, BigDecimal exchangeScore, String exchangeType, String exchangeTarget);
}
