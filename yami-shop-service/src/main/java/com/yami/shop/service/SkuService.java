/*
 * Copyright (c) 2018-2999 广州市蓝海创新科技有限公司 All rights reserved.
 *
 * https://www.mall4j.com/
 *
 * 未经允许，不可做商业用途！
 *
 * 版权所有，侵权必究！
 */

package com.yami.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yami.shop.bean.model.Sku;

import java.util.List;

/**
 *
 * @author lgh on 2018/09/29.
 */
public interface SkuService extends IService<Sku> {

	/**
	 * 根据商品id获取商品中的sku列表（将会被缓存起来）
	 * @param prodId 商品id
	 * @return sku列表
	 */
	List<Sku> listByProdId(Long prodId);

	/**
	 * 根据skuId获取sku信息（将会被缓存起来）
	 * @param skuId
	 * @return
	 */
	Sku getSkuBySkuId(Long skuId);

	/**
	 * 根据商品id和skuId删除缓存
	 * @param skuId
	 * @param prodId
	 */
	void removeSkuCacheBySkuId(Long skuId,Long prodId);

	/**
	 * 库存扣减
	 * @param skuId skuId
	 * @param num 扣减数量
	 * @param scene 扣减场景（如预售、秒杀、拼团等）
	 * @return 是否扣减成功
	 */
	boolean deductStock(Long skuId, Integer num, String scene);

	/**
	 * 库存返还
	 * @param skuId skuId
	 * @param num 返还数量
	 * @param scene 返还场景（如订单取消、支付失败等）
	 * @return 是否返还成功
	 */
	boolean returnStock(Long skuId, Integer num, String scene);

	/**
	 * 检查库存是否充足
	 * @param skuId skuId
	 * @param num 检查数量
	 * @return 是否充足
	 */
	boolean checkStock(Long skuId, Integer num);

	/**
	 * 获取当前库存
	 * @param skuId skuId
	 * @return 当前库存
	 */
	Integer getCurrentStock(Long skuId);

	/**
	 * 设置库存预警阈值
	 * @param skuId skuId
	 * @param threshold 预警阈值
	 */
	void setStockThreshold(Long skuId, Integer threshold);

	/**
	 * 获取库存预警阈值
	 * @param skuId skuId
	 * @return 预警阈值
	 */
	Integer getStockThreshold(Long skuId);
}
