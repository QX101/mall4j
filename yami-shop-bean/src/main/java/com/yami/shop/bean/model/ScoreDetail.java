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
 * 积分变动明细表
 * @author lh
 */
@Data
@TableName("tz_score_detail")
@ApiModel(description = "积分变动明细表")
public class ScoreDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("积分明细ID")
    @TableId(type = IdType.ASSIGN_ID)
    private Long scoreDetailId;

    @ApiModelProperty("用户ID")
    private String userId;

    @ApiModelProperty("积分类型ID")
    private Long scoreTypeId;

    @ApiModelProperty("变动类型 1:增加 2:减少 3:过期")
    private Integer changeType;

    @ApiModelProperty("变动积分值")
    private BigDecimal changeScore;

    @ApiModelProperty("变动前积分")
    private BigDecimal beforeScore;

    @ApiModelProperty("变动后积分")
    private BigDecimal afterScore;

    @ApiModelProperty("积分来源/用途")
    private String source;

    @ApiModelProperty("关联业务ID")
    private String bizId;

    @ApiModelProperty("积分有效期开始时间")
    private Date validStartTime;

    @ApiModelProperty("积分有效期结束时间")
    private Date validEndTime;

    @ApiModelProperty("创建时间")
    private Date createTime;

    @ApiModelProperty("备注")
    private String remark;
}
