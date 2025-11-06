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
import java.util.Date;

/**
 * 积分类型表
 * @author lh
 */
@Data
@TableName("tz_score_type")
@ApiModel(description = "积分类型表")
public class ScoreType implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("积分类型ID")
    @TableId(type = IdType.ASSIGN_ID)
    private Long scoreTypeId;

    @ApiModelProperty("积分类型名称")
    private String scoreTypeName;

    @ApiModelProperty("积分类型编码")
    private String scoreTypeCode;

    @ApiModelProperty("积分来源 0:平台 1:第三方")
    private Integer source;

    @ApiModelProperty("第三方平台标识")
    private String thirdPartyCode;

    @ApiModelProperty("状态 1:启用 0:禁用")
    private Integer status;

    @ApiModelProperty("创建时间")
    private Date createTime;

    @ApiModelProperty("更新时间")
    private Date updateTime;
}
