/*
 * Copyright (c) 2018-2999 广州市蓝海创新科技有限公司 All rights reserved.
 *
 * https://www.mall4j.com/
 *
 * 未经允许，不可做商业用途！
 *
 * 版权所有，侵权必究！
 */

package com.yami.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yami.shop.bean.model.ScoreDetail;
import com.yami.shop.bean.model.ScoreRule;
import com.yami.shop.bean.model.ScoreType;
import com.yami.shop.bean.model.ThirdPartyScoreImport;
import com.yami.shop.bean.model.User;
import com.yami.shop.common.util.Arith;
import com.yami.shop.dao.ScoreDetailMapper;
import com.yami.shop.dao.ScoreRuleMapper;
import com.yami.shop.dao.ScoreTypeMapper;
import com.yami.shop.dao.ThirdPartyScoreImportMapper;
import com.yami.shop.dao.UserMapper;
import com.yami.shop.service.ScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 积分服务实现类
 * @author lh
 */
@Service
public class ScoreServiceImpl extends ServiceImpl<ScoreDetailMapper, ScoreDetail> implements ScoreService {

    @Autowired
    private ScoreDetailMapper scoreDetailMapper;

    @Autowired
    private ScoreTypeMapper scoreTypeMapper;

    @Autowired
    private ScoreRuleMapper scoreRuleMapper;

    @Autowired
    private ThirdPartyScoreImportMapper thirdPartyScoreImportMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public BigDecimal getUserAvailableScore(String userId) {
        return scoreDetailMapper.getAvailableScoreSum(userId);
    }

    @Override
    public BigDecimal getUserAvailableScoreByType(String userId, Long scoreTypeId) {
        return scoreDetailMapper.getAvailableScoreSumByType(userId, scoreTypeId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ScoreDetail addScore(String userId, Long scoreTypeId, BigDecimal score, String source, String bizId, Date validStartTime, Date validEndTime, String remark) {
        // 获取当前用户积分
        BigDecimal currentScore = scoreDetailMapper.getAvailableScoreSum(userId);
        if (currentScore == null) {
            currentScore = BigDecimal.ZERO;
        }

        // 计算变动后积分
        BigDecimal afterScore = Arith.add(currentScore, score);

        // 创建积分变动记录
        ScoreDetail scoreDetail = new ScoreDetail();
        scoreDetail.setUserId(userId);
        scoreDetail.setScoreTypeId(scoreTypeId);
        scoreDetail.setChangeType(1); // 增加
        scoreDetail.setChangeScore(score);
        scoreDetail.setBeforeScore(currentScore);
        scoreDetail.setAfterScore(afterScore);
        scoreDetail.setSource(source);
        scoreDetail.setBizId(bizId);
        scoreDetail.setValidStartTime(validStartTime);
        scoreDetail.setValidEndTime(validEndTime);
        scoreDetail.setCreateTime(new Date());
        scoreDetail.setRemark(remark);

        // 保存积分变动记录
        scoreDetailMapper.insert(scoreDetail);

        // 更新用户表中的积分
        updateUserScore(userId, afterScore);

        return scoreDetail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ScoreDetail reduceScore(String userId, Long scoreTypeId, BigDecimal score, String source, String bizId, String remark) {
        // 验证积分是否足够
        BigDecimal availableScore = scoreDetailMapper.getAvailableScoreSum(userId);
        if (availableScore == null || availableScore.compareTo(score) < 0) {
            throw new RuntimeException("积分不足");
        }

        // 获取可用于抵扣的积分列表（按有效期从近到远排序）
        List<ScoreDetail> deductibleScoreList = scoreDetailMapper.getDeductibleScoreList(userId, score);

        // 计算变动后积分
        BigDecimal afterScore = Arith.sub(availableScore, score);

        // 创建积分变动记录
        ScoreDetail scoreDetail = new ScoreDetail();
        scoreDetail.setUserId(userId);
        scoreDetail.setScoreTypeId(scoreTypeId);
        scoreDetail.setChangeType(2); // 减少
        scoreDetail.setChangeScore(score.negate()); // 负数表示减少
        scoreDetail.setBeforeScore(availableScore);
        scoreDetail.setAfterScore(afterScore);
        scoreDetail.setSource(source);
        scoreDetail.setBizId(bizId);
        scoreDetail.setCreateTime(new Date());
        scoreDetail.setRemark(remark);

        // 保存积分变动记录
        scoreDetailMapper.insert(scoreDetail);

        // 更新用户表中的积分
        updateUserScore(userId, afterScore);

        return scoreDetail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<ScoreDetail> processScoreExpiration(String userId, Long scoreTypeId) {
        // 获取过期积分列表
        List<ScoreDetail> expiredScoreList = scoreDetailMapper.getExpiredScoreList(userId, new Date());
        if (expiredScoreList.isEmpty()) {
            return expiredScoreList;
        }

        // 计算过期积分总和
        BigDecimal expiredScoreSum = expiredScoreList.stream()
                .map(ScoreDetail::getChangeScore)
                .reduce(BigDecimal.ZERO, Arith::add);

        // 获取当前可用积分
        BigDecimal currentScore = scoreDetailMapper.getAvailableScoreSum(userId);
        if (currentScore == null) {
            currentScore = BigDecimal.ZERO;
        }

        // 计算过期后积分
        BigDecimal afterScore = Arith.sub(currentScore, expiredScoreSum);

        // 创建积分过期记录
        ScoreDetail scoreDetail = new ScoreDetail();
        scoreDetail.setUserId(userId);
        scoreDetail.setScoreTypeId(scoreTypeId);
        scoreDetail.setChangeType(3); // 过期
        scoreDetail.setChangeScore(expiredScoreSum.negate()); // 负数表示减少
        scoreDetail.setBeforeScore(currentScore);
        scoreDetail.setAfterScore(afterScore);
        scoreDetail.setSource("积分过期");
        scoreDetail.setCreateTime(new Date());
        scoreDetail.setRemark("积分过期自动扣除");

        // 保存积分过期记录
        scoreDetailMapper.insert(scoreDetail);

        // 更新用户表中的积分
        updateUserScore(userId, afterScore);

        return expiredScoreList;
    }

    @Override
    public BigDecimal calculateDeductAmount(String userId, BigDecimal orderAmount, BigDecimal useScore) {
        // 获取积分抵扣规则
        List<ScoreRule> scoreRules = scoreRuleMapper.selectByTypeAndStatus(1, 1); // 1:消费抵扣，1:启用
        if (scoreRules.isEmpty()) {
            return BigDecimal.ZERO;
        }

        // 简单实现：取第一条规则
        ScoreRule scoreRule = scoreRules.get(0);

        // 验证订单金额是否满足最低要求
        if (orderAmount.compareTo(scoreRule.getMinOrderAmount()) < 0) {
            return BigDecimal.ZERO;
        }

        // 验证使用积分是否在范围内
        BigDecimal actualUseScore = useScore;
        if (actualUseScore.compareTo(scoreRule.getMinScore()) < 0) {
            actualUseScore = scoreRule.getMinScore();
        }
        if (actualUseScore.compareTo(scoreRule.getMaxScore()) > 0) {
            actualUseScore = scoreRule.getMaxScore();
        }

        // 计算可抵扣金额
        return Arith.mul(actualUseScore, scoreRule.getScoreToAmount());
    }

    @Override
    public List<ScoreRule> getScoreRules(Integer ruleType, Integer status) {
        return scoreRuleMapper.selectByTypeAndStatus(ruleType, status);
    }

    @Override
    public List<ScoreType> getScoreTypes(Integer source, Integer status) {
        return scoreTypeMapper.selectBySourceAndStatus(source, status);
    }

    @Override
    public void processScoreExpiration() {
        // 这里需要实现处理所有用户积分过期的逻辑
        // 由于没有提供批量处理的Mapper方法，暂时只做示例
        // 实际实现中需要查询所有有积分的用户，然后逐个处理
        // 或者在数据库层面实现批量处理
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ThirdPartyScoreImport importThirdPartyScore(String thirdPartyCode, String userId, String thirdPartyUserId, BigDecimal importScore, Date validStartTime, Date validEndTime) {
        // 创建第三方积分导入记录
        ThirdPartyScoreImport importRecord = new ThirdPartyScoreImport();
        importRecord.setThirdPartyCode(thirdPartyCode);
        importRecord.setUserId(userId);
        importRecord.setThirdPartyUserId(thirdPartyUserId);
        importRecord.setImportScore(importScore);
        importRecord.setValidStartTime(validStartTime);
        importRecord.setValidEndTime(validEndTime);
        importRecord.setCreateTime(new Date());

        try {
            // 获取第三方积分类型
            ScoreType scoreType = scoreTypeMapper.selectByThirdPartyCode(thirdPartyCode);
            if (scoreType == null) {
                throw new RuntimeException("未配置该第三方平台的积分类型");
            }

            // 增加用户积分
            addScore(userId, scoreType.getScoreTypeId(), importScore, "第三方积分导入", null, validStartTime, validEndTime, "导入" + thirdPartyCode + "平台积分");

            // 更新导入记录状态为成功
            importRecord.setStatus(1);
            thirdPartyScoreImportMapper.insert(importRecord);
        } catch (Exception e) {
            // 更新导入记录状态为失败
            importRecord.setStatus(2);
            importRecord.setFailReason(e.getMessage());
            thirdPartyScoreImportMapper.insert(importRecord);
            throw e;
        }

        return importRecord;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ScoreDetail exchangeScore(String userId, Long scoreTypeId, BigDecimal exchangeScore, String exchangeType, String exchangeTarget) {
        // 验证积分是否足够
        BigDecimal availableScore = scoreDetailMapper.getAvailableScoreSumByType(userId, scoreTypeId);
        if (availableScore == null || availableScore.compareTo(exchangeScore) < 0) {
            throw new RuntimeException("积分不足");
        }

        // 减少用户积分
        return reduceScore(userId, scoreTypeId, exchangeScore, "积分兑换", exchangeTarget, "兑换" + exchangeType + ":" + exchangeTarget);
    }

    /**
     * 更新用户表中的积分
     * @param userId 用户ID
     * @param score 积分值
     */
    private void updateUserScore(String userId, BigDecimal score) {
        User user = new User();
        user.setUserId(userId);
        user.setScore(score.intValue()); // 注意：这里假设User表中的score字段是Integer类型，如果是BigDecimal需要修改
        userMapper.updateById(user);
    }
}
