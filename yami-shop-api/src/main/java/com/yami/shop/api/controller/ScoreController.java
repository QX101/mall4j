/*
 * Copyright (c) 2018-2999 广州市蓝海创新科技有限公司 All rights reserved.
 *
 * https://www.mall4j.com/
 *
 * 未经允许，不可做商业用途！
 *
 * 版权所有，侵权必究！
 */

package com.yami.shop.api.controller;

import com.yami.shop.bean.model.ScoreDetail;
import com.yami.shop.bean.model.ScoreRule;
import com.yami.shop.bean.model.ScoreType;
import com.yami.shop.bean.model.ThirdPartyScoreImport;
import com.yami.shop.common.response.ServerResponseEntity;
import com.yami.shop.service.ScoreService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 积分系统控制器
 * @author lh
 */
@RestController
@RequestMapping("/p/score")
@Api(tags = "积分系统")
public class ScoreController {

    @Autowired
    private ScoreService scoreService;

    @GetMapping("/available")
    @ApiOperation("获取用户可用积分")
    public ServerResponseEntity<BigDecimal> getAvailableScore(@RequestParam String userId) {
        BigDecimal availableScore = scoreService.getUserAvailableScore(userId);
        return ServerResponseEntity.success(availableScore);
    }

    @GetMapping("/available/type")
    @ApiOperation("获取用户可用积分（按积分类型）")
    public ServerResponseEntity<BigDecimal> getAvailableScoreByType(@RequestParam String userId, @RequestParam Long scoreTypeId) {
        BigDecimal availableScore = scoreService.getUserAvailableScoreByType(userId, scoreTypeId);
        return ServerResponseEntity.success(availableScore);
    }

    @PostMapping("/add")
    @ApiOperation("增加用户积分")
    public ServerResponseEntity<ScoreDetail> addScore(
            @RequestParam String userId,
            @RequestParam Long scoreTypeId,
            @RequestParam BigDecimal score,
            @RequestParam String source,
            @RequestParam(required = false) String bizId,
            @RequestParam(required = false) Date validStartTime,
            @RequestParam(required = false) Date validEndTime,
            @RequestParam(required = false) String remark) {
        ScoreDetail scoreDetail = scoreService.addScore(userId, scoreTypeId, score, source, bizId, validStartTime, validEndTime, remark);
        return ServerResponseEntity.success(scoreDetail);
    }

    @PostMapping("/reduce")
    @ApiOperation("减少用户积分")
    public ServerResponseEntity<ScoreDetail> reduceScore(
            @RequestParam String userId,
            @RequestParam Long scoreTypeId,
            @RequestParam BigDecimal score,
            @RequestParam String source,
            @RequestParam(required = false) String bizId,
            @RequestParam(required = false) String remark) {
        ScoreDetail scoreDetail = scoreService.reduceScore(userId, scoreTypeId, score, source, bizId, remark);
        return ServerResponseEntity.success(scoreDetail);
    }

    @PostMapping("/expire")
    @ApiOperation("处理积分过期")
    public ServerResponseEntity<List<ScoreDetail>> processScoreExpiration(@RequestParam String userId, @RequestParam Long scoreTypeId) {
        List<ScoreDetail> expiredScoreList = scoreService.processScoreExpiration(userId, scoreTypeId);
        return ServerResponseEntity.success(expiredScoreList);
    }

    @GetMapping("/calculate-deduct")
    @ApiOperation("计算可抵扣金额")
    public ServerResponseEntity<BigDecimal> calculateDeductAmount(
            @RequestParam String userId,
            @RequestParam BigDecimal orderAmount,
            @RequestParam BigDecimal useScore) {
        BigDecimal deductAmount = scoreService.calculateDeductAmount(userId, orderAmount, useScore);
        return ServerResponseEntity.success(deductAmount);
    }

    @GetMapping("/rules")
    @ApiOperation("获取积分规则")
    public ServerResponseEntity<List<ScoreRule>> getScoreRules(
            @RequestParam(required = false) Integer ruleType,
            @RequestParam(required = false) Integer status) {
        List<ScoreRule> scoreRules = scoreService.getScoreRules(ruleType, status);
        return ServerResponseEntity.success(scoreRules);
    }

    @GetMapping("/types")
    @ApiOperation("获取积分类型")
    public ServerResponseEntity<List<ScoreType>> getScoreTypes(
            @RequestParam(required = false) Integer source,
            @RequestParam(required = false) Integer status) {
        List<ScoreType> scoreTypes = scoreService.getScoreTypes(source, status);
        return ServerResponseEntity.success(scoreTypes);
    }

    @PostMapping("/import-third-party")
    @ApiOperation("导入第三方积分")
    public ServerResponseEntity<ThirdPartyScoreImport> importThirdPartyScore(
            @RequestParam String thirdPartyCode,
            @RequestParam String userId,
            @RequestParam String thirdPartyUserId,
            @RequestParam BigDecimal importScore,
            @RequestParam(required = false) Date validStartTime,
            @RequestParam(required = false) Date validEndTime) {
        ThirdPartyScoreImport importRecord = scoreService.importThirdPartyScore(thirdPartyCode, userId, thirdPartyUserId, importScore, validStartTime, validEndTime);
        return ServerResponseEntity.success(importRecord);
    }

    @PostMapping("/exchange")
    @ApiOperation("积分兑换")
    public ServerResponseEntity<ScoreDetail> exchangeScore(
            @RequestParam String userId,
            @RequestParam Long scoreTypeId,
            @RequestParam BigDecimal exchangeScore,
            @RequestParam String exchangeType,
            @RequestParam String exchangeTarget) {
        ScoreDetail scoreDetail = scoreService.exchangeScore(userId, scoreTypeId, exchangeScore, exchangeType, exchangeTarget);
        return ServerResponseEntity.success(scoreDetail);
    }
}
