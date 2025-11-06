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

import com.yami.shop.bean.model.ScoreDetail;
import com.yami.shop.common.config.ScoreConfig;
import com.yami.shop.service.ScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 积分定时任务
 * @author lh
 */
@Service
public class ScoreTaskServiceImpl {

    @Autowired
    private ScoreService scoreService;

    @Autowired
    private ScoreConfig scoreConfig;

    /**
     * 处理积分过期
     */
    @Scheduled(cron = "${yami.score.expiration-cron:0 0 0 * * ?}")
    public void processScoreExpiration() {
        if (!scoreConfig.getAutoProcessExpiration()) {
            return;
        }
        // 处理所有用户的积分过期
        scoreService.processScoreExpiration();
    }

}
