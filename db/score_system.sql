-- ----------------------------
-- 积分类型表
-- ----------------------------
DROP TABLE IF EXISTS `tz_score_type`;
CREATE TABLE `tz_score_type` (
  `score_type_id` bigint(20) NOT NULL COMMENT '积分类型ID',
  `score_type_name` varchar(50) NOT NULL COMMENT '积分类型名称',
  `score_type_code` varchar(50) NOT NULL COMMENT '积分类型编码',
  `source` tinyint(1) NOT NULL DEFAULT '0' COMMENT '积分来源 0:平台 1:第三方',
  `third_party_code` varchar(50) DEFAULT NULL COMMENT '第三方平台标识',
  `status` tinyint(1) NOT NULL DEFAULT '1' COMMENT '状态 1:启用 0:禁用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`score_type_id`),
  UNIQUE KEY `uk_score_type_code` (`score_type_code`),
  UNIQUE KEY `uk_third_party_code` (`third_party_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分类型表';

-- ----------------------------
-- 积分变动明细表
-- ----------------------------
DROP TABLE IF EXISTS `tz_score_detail`;
CREATE TABLE `tz_score_detail` (
  `score_detail_id` bigint(20) NOT NULL COMMENT '积分明细ID',
  `user_id` varchar(32) NOT NULL COMMENT '用户ID',
  `score_type_id` bigint(20) NOT NULL COMMENT '积分类型ID',
  `change_type` tinyint(1) NOT NULL COMMENT '变动类型 1:增加 2:减少 3:过期',
  `change_score` decimal(10,2) NOT NULL COMMENT '变动积分值',
  `before_score` decimal(10,2) NOT NULL COMMENT '变动前积分',
  `after_score` decimal(10,2) NOT NULL COMMENT '变动后积分',
  `source` varchar(50) NOT NULL COMMENT '积分来源/用途',
  `biz_id` varchar(32) DEFAULT NULL COMMENT '关联业务ID',
  `valid_start_time` datetime DEFAULT NULL COMMENT '积分有效期开始时间',
  `valid_end_time` datetime DEFAULT NULL COMMENT '积分有效期结束时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `remark` varchar(200) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`score_detail_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_score_type_id` (`score_type_id`),
  KEY `idx_valid_end_time` (`valid_end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分变动明细表';

-- ----------------------------
-- 积分规则表
-- ----------------------------
DROP TABLE IF EXISTS `tz_score_rule`;
CREATE TABLE `tz_score_rule` (
  `rule_id` bigint(20) NOT NULL COMMENT '规则ID',
  `rule_name` varchar(50) NOT NULL COMMENT '规则名称',
  `rule_type` tinyint(1) NOT NULL COMMENT '规则类型 1:消费抵扣 2:积分兑换 3:导入规则',
  `score_type_id` bigint(20) NOT NULL COMMENT '积分类型ID',
  `min_score` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '最低使用积分',
  `max_score` decimal(10,2) NOT NULL DEFAULT '999999.99' COMMENT '最高使用积分',
  `deduct_ratio` decimal(4,2) DEFAULT NULL COMMENT '抵扣比例 0.01代表1%',
  `score_to_amount` decimal(4,2) NOT NULL DEFAULT '0.01' COMMENT '每积分抵扣金额',
  `min_order_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '最低订单金额',
  `status` tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否启用 1:启用 0:禁用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(200) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`rule_id`),
  KEY `idx_rule_type` (`rule_type`),
  KEY `idx_score_type_id` (`score_type_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分规则表';

-- ----------------------------
-- 第三方积分导入表
-- ----------------------------
DROP TABLE IF EXISTS `tz_third_party_score_import`;
CREATE TABLE `tz_third_party_score_import` (
  `import_id` bigint(20) NOT NULL COMMENT '导入记录ID',
  `third_party_code` varchar(50) NOT NULL COMMENT '第三方平台编码',
  `user_id` varchar(32) NOT NULL COMMENT '用户ID',
  `third_party_user_id` varchar(50) NOT NULL COMMENT '第三方用户标识',
  `import_score` decimal(10,2) NOT NULL COMMENT '导入积分值',
  `valid_start_time` datetime DEFAULT NULL COMMENT '积分有效期开始时间',
  `valid_end_time` datetime DEFAULT NULL COMMENT '积分有效期结束时间',
  `status` tinyint(1) NOT NULL DEFAULT '1' COMMENT '导入状态 1:成功 2:失败',
  `fail_reason` varchar(200) DEFAULT NULL COMMENT '失败原因',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`import_id`),
  KEY `idx_third_party_code` (`third_party_code`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_third_party_user_id` (`third_party_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='第三方积分导入表';

-- ----------------------------
-- 初始化数据
-- ----------------------------
-- 积分类型初始化
INSERT INTO `tz_score_type` (`score_type_id`, `score_type_name`, `score_type_code`, `source`, `third_party_code`, `status`) VALUES
(1, '平台积分', 'PLATFORM_SCORE', 0, NULL, 1),
(2, '微信积分', 'WECHAT_SCORE', 1, 'wechat', 1),
(3, '支付宝积分', 'ALIPAY_SCORE', 1, 'alipay', 1);

-- 积分规则初始化
INSERT INTO `tz_score_rule` (`rule_id`, `rule_name`, `rule_type`, `score_type_id`, `min_score`, `max_score`, `deduct_ratio`, `score_to_amount`, `min_order_amount`, `status`, `remark`) VALUES
(1, '默认消费抵扣规则', 1, 1, 100.00, 5000.00, NULL, 0.01, 100.00, 1, '每100积分抵扣1元，订单金额满100元可用，最多抵扣5000积分');
