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
import com.yami.shop.bean.model.ThirdPartyScoreImport;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 第三方积分导入Mapper
 * @author lh
 */
public interface ThirdPartyScoreImportMapper extends BaseMapper<ThirdPartyScoreImport> {

    /**
     * 根据第三方平台和用户查询导入记录
     * @param thirdPartyCode 第三方平台编码
     * @param thirdPartyUserId 第三方用户标识
     * @return 导入记录列表
     */
    List<ThirdPartyScoreImport> selectByThirdPartyInfo(@Param("thirdPartyCode") String thirdPartyCode, @Param("thirdPartyUserId") String thirdPartyUserId);

    /**
     * 根据状态查询导入记录
     * @param status 状态
     * @return 导入记录列表
     */
    List<ThirdPartyScoreImport> selectByStatus(@Param("status") Integer status);
}
