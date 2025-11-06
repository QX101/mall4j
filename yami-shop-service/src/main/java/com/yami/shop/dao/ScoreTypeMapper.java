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
import com.yami.shop.bean.model.ScoreType;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 积分类型Mapper
 * @author lh
 */
public interface ScoreTypeMapper extends BaseMapper<ScoreType> {

    /**
     * 根据条件查询积分类型
     * @param source 积分来源
     * @param status 状态
     * @return 积分类型列表
     */
    List<ScoreType> selectBySourceAndStatus(@Param("source") Integer source, @Param("status") Integer status);

    /**
     * 根据编码查询积分类型
     * @param scoreTypeCode 积分类型编码
     * @return 积分类型
     */
    ScoreType selectByCode(@Param("scoreTypeCode") String scoreTypeCode);

    /**
     * 根据第三方平台编码查询积分类型
     * @param thirdPartyCode 第三方平台编码
     * @return 积分类型
     */
    ScoreType selectByThirdPartyCode(@Param("thirdPartyCode") String thirdPartyCode);
}
