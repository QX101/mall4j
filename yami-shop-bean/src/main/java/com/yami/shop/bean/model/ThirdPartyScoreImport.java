/*
 * Copyright (c) 2018-2999 广州市蓝海创新科技有限公司 All rights reserved.
 *
 * https://www.mall4j.com/
 *
 * 未经允许，不可做商业用途！
 *
 * 版权所有，侵权必究！
 */

package com.yami.shop.bean.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 第三方积分导入表
 * @author lh
 */
@Data
@TableName("tz_third_party_score_import")
@ApiModel(description = "第三方积分导入表")
public class ThirdPartyScoreImport implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("导入记录ID")
    @TableId(type = IdType.ASSIGN_ID)
    private Long importId;

    @ApiModelProperty("第三方平台编码")
    private String thirdPartyCode;

    @ApiModelProperty("用户ID")
    private String userId;

    @ApiModelProperty("第三方用户标识")
    private String thirdPartyUserId;

    @ApiModelProperty("导入积分值")
    private BigDecimal importScore;

    @ApiModelProperty("积分有效期开始时间")
    private Date validStartTime;

    @ApiModelProperty("积分有效期结束时间")
    private Date validEndTime;

    @ApiModelProperty("导入状态 1:成功 2:失败")
    private Integer status;

    @ApiModelProperty("失败原因")
    private String failReason;

    @ApiModelProperty("创建时间")
    private Date createTime;

    @ApiModelProperty("更新时间")
    private Date updateTime;
}
