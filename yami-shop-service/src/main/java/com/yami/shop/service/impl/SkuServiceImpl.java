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

import java.util.List;
import java.util.UUID;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import com.yami.shop.bean.model.Sku;
import com.yami.shop.common.event.StockWarningEvent;
import com.yami.shop.common.util.RedisUtil;
import com.yami.shop.dao.SkuMapper;
import com.yami.shop.service.SkuService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.beans.factory.annotation.Autowired;

/**
 *
 * @author lgh on 2018/09/29.
 */
@Slf4j
@Service
public class SkuServiceImpl extends ServiceImpl<SkuMapper, Sku> implements SkuService {

    @Autowired
    private SkuMapper skuMapper;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

	@Override
	@Cacheable(cacheNames = "skuList", key = "#prodId")
	public List<Sku> listByProdId(Long prodId) {
		return skuMapper.listByProdId(prodId);
	}

	@Override
	@Cacheable(cacheNames = "sku", key = "#skuId")
	public Sku getSkuBySkuId(Long skuId) {
		return skuMapper.selectById(skuId);
	}

	@Override
	@Caching(evict = {
			@CacheEvict(cacheNames = "sku", key = "#skuId"),
			@CacheEvict(cacheNames = "skuList", key = "#prodId")
	})
	public void removeSkuCacheBySkuId(Long skuId,Long prodId) {

	}

	@Override
	public boolean deductStock(Long skuId, Integer num, String scene) {
		// 从缓存获取sku信息
		Sku sku = getSkuBySkuId(skuId);
		if (sku == null || sku.getStocks() < num) {
			return false;
		}

		String lockKey = "sku:lock:" + skuId;
		String lockValue = UUID.randomUUID().toString();
		long expireTime = 30; // 锁过期时间30秒

		try {
			// 获取Redis分布式锁
			if (!RedisUtil.lock(lockKey, lockValue, expireTime)) {
				return false;
			}

			// 再次检查库存（防止锁等待期间库存变化）
			sku = getSkuBySkuId(skuId);
			if (sku == null || sku.getStocks() < num) {
				return false;
			}

			// 更新库存
			Sku updateSku = new Sku();
			updateSku.setSkuId(skuId);
			updateSku.setStocks(num); // 传递要扣减的数量
			int result = skuMapper.updateStocks(updateSku);

			if (result > 0) {
				// 清除缓存，下次查询会重新加载最新数据
				removeSkuCacheBySkuId(skuId, sku.getProdId());
				// 检查库存是否低于预警阈值
				checkStockThreshold(skuId, sku.getStocks() - num);
				return true;
			}
			return false;
		} finally {
			// 释放锁
			RedisUtil.unlock(lockKey, lockValue);
		}
	}

	@Override
	public boolean returnStock(Long skuId, Integer num, String scene) {
		Sku sku = getSkuBySkuId(skuId);
		if (sku == null) {
			return false;
		}

		String lockKey = "sku:lock:" + skuId;
		String lockValue = UUID.randomUUID().toString();
		long expireTime = 30;

		try {
			if (!RedisUtil.lock(lockKey, lockValue, expireTime)) {
				return false;
			}

			// 创建map传递给returnStock方法
			java.util.Map<Long, Integer> skuCollect = new java.util.HashMap<>();
			skuCollect.put(skuId, num);

			// 调用returnStock方法添加库存
			skuMapper.returnStock(skuCollect);

			// 清除缓存
			removeSkuCacheBySkuId(skuId, sku.getProdId());
			return true;
		} finally {
			// 释放锁
			RedisUtil.unlock(lockKey, lockValue);
		}
	}

	@Override
	public boolean checkStock(Long skuId, Integer num) {
		Sku sku = getSkuBySkuId(skuId);
		return sku != null && sku.getStocks() >= num;
	}

	@Override
	public Integer getCurrentStock(Long skuId) {
		Sku sku = getSkuBySkuId(skuId);
		return sku != null ? sku.getStocks() : 0;
	}

	@Override
	public void setStockThreshold(Long skuId, Integer threshold) {
		String key = "sku:threshold:" + skuId;
		RedisUtil.set(key, threshold);
	}

	@Override
	public Integer getStockThreshold(Long skuId) {
		String key = "sku:threshold:" + skuId;
		return RedisUtil.get(key);
	}

	/**
	 * 检查库存是否低于预警阈值
	 * @param skuId skuId
	 * @param currentStock 当前库存
	 */
	private void checkStockThreshold(Long skuId, Integer currentStock) {
		Integer threshold = getStockThreshold(skuId);
		if (threshold != null && currentStock <= threshold) {
			// 发布库存预警事件
			eventPublisher.publishEvent(new StockWarningEvent(this, skuId, currentStock, threshold));
			log.warn("库存预警: skuId={}, 当前库存={}, 预警阈值={}", skuId, currentStock, threshold);
		}
	}

}
