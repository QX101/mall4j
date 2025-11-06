package com.yami.shop.common.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 库存预警事件
 * @author lgh
 */
@Getter
public class StockWarningEvent extends ApplicationEvent {

    /**
     * skuId
     */
    private final Long skuId;

    /**
     * 当前库存
     */
    private final Integer currentStock;

    /**
     * 预警阈值
     */
    private final Integer threshold;

    /**
     * 构造函数
     * @param source 事件源
     * @param skuId skuId
     * @param currentStock 当前库存
     * @param threshold 预警阈值
     */
    public StockWarningEvent(Object source, Long skuId, Integer currentStock, Integer threshold) {
        super(source);
        this.skuId = skuId;
        this.currentStock = currentStock;
        this.threshold = threshold;
    }
}
