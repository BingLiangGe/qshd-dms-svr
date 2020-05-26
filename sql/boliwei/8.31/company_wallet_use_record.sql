
SET FOREIGN_KEY_CHECKS=0;

-- ----------------------------
-- Table structure for company_wallet_use_record
-- ----------------------------
DROP TABLE IF EXISTS `company_wallet_use_record`;
CREATE TABLE `company_wallet_use_record` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键,自增长',
  `trade_no` varchar(31) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '交易号',
  `ctime` datetime NOT NULL COMMENT '添加时间',
  `utime` datetime DEFAULT NULL COMMENT '更新时间',
  `wallet_type` int(1) NOT NULL COMMENT '钱包类型，1，余额，2，押金',
  `wallet_name` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '钱包名称,枚举中获取值',
  `fee` double(12,2) NOT NULL COMMENT '操作金额',
  `balance` double(12,2) NOT NULL DEFAULT '0.00' COMMENT ' 余额',
  `operation_type` int(1) NOT NULL COMMENT '操作类型：1,充值，2,消费',
  `username` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '所属用户',
  `company_id` int(11) DEFAULT NULL COMMENT '企业id',
  PRIMARY KEY (`id`),
  KEY `idx_username` (`username`) USING BTREE,
  KEY `index_trade_no` (`trade_no`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=3040 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='企业钱包操作记录表';
