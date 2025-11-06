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
 * 积分规则表
 * @author lh
 */
@Data
@TableName("tz_score_rule")
@ApiModel(description = "积分规则表")
public class ScoreRule implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("规则ID")
    @TableId(type = IdType.ASSIGN_ID)
    private Long ruleId;

    @ApiModelProperty("规则名称")
    private String ruleName;

    @ApiModelProperty("规则类型 1:消费抵扣 2:积分兑换 3:导入规则")
    private Integer ruleType;

    @ApiModelProperty("积分类型ID")
    private Long scoreTypeId;

    @ApiModelProperty("最低使用积分")
    private BigDecimal minScore;

    @ApiModelProperty("最高使用积分")
    private BigDecimal maxScore;

    @ApiModelProperty("抵扣比例 0.01代表1%")
    private BigDecimal deductRatio;

    @ApiModelProperty("每积分抵扣金额")
    private BigDecimal scoreToAmount;

    @ApiModelProperty("最低订单金额")
    private BigDecimal minOrderAmount;

    @ApiModelProperty("是否启用 1:启用 0:禁用")
    private Integer status;

    @ApiModelProperty("创建时间")
    private Date createTime;

    @ApiModelProperty("更新时间")
    private Date updateTime;

    @ApiModelProperty("备注")
    private String remark;
}
