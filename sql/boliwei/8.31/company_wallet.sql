
SET FOREIGN_KEY_CHECKS=0;

-- ----------------------------
-- Table structure for company_wallet
-- ----------------------------
DROP TABLE IF EXISTS `company_wallet`;
CREATE TABLE `company_wallet` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键,自增长',
  `ctime` datetime NOT NULL COMMENT '添加时间',
  `utime` datetime DEFAULT NULL COMMENT '更新时间',
  `wallet_type` int(1) NOT NULL COMMENT '钱包类型，1，余额，2，押金, 3,赠送',
  `wallet_name` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '钱包名称,枚举中获取值',
  `money` double(12,2) NOT NULL DEFAULT '0.00' COMMENT '钱数',
  `username` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '所属用户',
  `sys_user_id` int(11) DEFAULT NULL COMMENT '用户所属的运营商，暂时只针对“押金”类型',
  `company_id` int(11) DEFAULT NULL COMMENT ' 企业用户id',
  `province` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '省',
  `city` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '市',
  PRIMARY KEY (`id`),
  KEY `idx_username` (`username`,`wallet_type`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=6352 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='企业钱包表';
