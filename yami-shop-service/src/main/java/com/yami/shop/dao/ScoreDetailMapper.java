/*
 * Copyright (c) 2018-2999 广州市蓝海创新科技有限公司 All rights reserved.
 *
 * https://www.mall4j.com/
 *
 * 未经允许，不可做商业用途！
 *
 * 版权所有，侵权必究！
 */

package com.yami.shop.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yami.shop.bean.model.ScoreDetail;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 积分变动明细Mapper
 * @author lh
 */
public interface ScoreDetailMapper extends BaseMapper<ScoreDetail> {

    /**
     * 获取用户可用积分总和
     * @param userId 用户ID
     * @return 可用积分总和
     */
    BigDecimal getAvailableScoreSum(@Param("userId") String userId);

    /**
     * 获取用户可用积分总和（按积分类型）
     * @param userId 用户ID
     * @param scoreTypeId 积分类型ID
     * @return 可用积分总和
     */
    BigDecimal getAvailableScoreSumByType(@Param("userId") String userId, @Param("scoreTypeId") Long scoreTypeId);

    /**
     * 获取用户过期积分列表
     * @param userId 用户ID
     * @param currentDate 当前日期
     * @return 过期积分列表
     */
    List<ScoreDetail> getExpiredScoreList(@Param("userId") String userId, @Param("currentDate") Date currentDate);

    /**
     * 获取用户可用于抵扣的积分列表（按有效期排序）
     * @param userId 用户ID
     * @param maxScore 需要的积分数量
     * @return 可用于抵扣的积分列表
     */
    List<ScoreDetail> getDeductibleScoreList(@Param("userId") String userId, @Param("maxScore") BigDecimal maxScore);

    /**
     * 获取有过期积分的用户ID列表
     * @param scoreTypeId 积分类型ID
     * @return 用户ID列表
     */
    List<String> selectUserIdsWithExpiredScores(@Param("scoreTypeId") Long scoreTypeId);
}
