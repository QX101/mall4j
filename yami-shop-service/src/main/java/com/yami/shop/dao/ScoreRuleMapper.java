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
import com.yami.shop.bean.model.ScoreRule;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 积分规则Mapper
 * @author lh
 */
public interface ScoreRuleMapper extends BaseMapper<ScoreRule> {

    /**
     * 根据条件查询积分规则
     * @param ruleType 规则类型
     * @param status 状态
     * @return 积分规则列表
     */
    List<ScoreRule> selectByTypeAndStatus(@Param("ruleType") Integer ruleType, @Param("status") Integer status);

    /**
     * 根据积分类型查询启用的规则
     * @param scoreTypeId 积分类型ID
     * @param ruleType 规则类型
     * @return 积分规则列表
     */
    List<ScoreRule> selectValidRulesByType(@Param("scoreTypeId") Long scoreTypeId, @Param("ruleType") Integer ruleType);
}
