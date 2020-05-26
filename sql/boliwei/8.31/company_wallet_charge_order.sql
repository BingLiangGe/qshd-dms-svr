
SET FOREIGN_KEY_CHECKS=0;

-- ----------------------------
-- Table structure for company_wallet_charge_order
-- ----------------------------
DROP TABLE IF EXISTS `company_wallet_charge_order`;
CREATE TABLE `company_wallet_charge_order` (
  `charge_order_no` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '主键,充值单号',
  `ctime` datetime NOT NULL COMMENT '添加时间',
  `utime` datetime DEFAULT NULL COMMENT '更新时间',
  `wallet_type` int(1) NOT NULL COMMENT '钱包ID',
  `fee` double(12,2) NOT NULL COMMENT '操作金额',
  `balance` double(12,2) NOT NULL DEFAULT '0.00' COMMENT ' 余额',
  `status` int(1) NOT NULL COMMENT '充值状态：1：创建，2：支付中，3：支付完成，4：支付失败，5：订单完成，6：订单失败',
  `username` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '所属用户',
  `wallet_name` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `pay_time` datetime DEFAULT NULL,
  `pay_type` int(2) DEFAULT NULL,
  `discount_money` double(12,2) DEFAULT '0.00' COMMENT '用户的充值赠送金额,此部分的金额说明money中有多少金额是优惠金额',
  `company_id` int(11) DEFAULT NULL COMMENT '企业id',
  `province` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '省',
  `city` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '市',
  PRIMARY KEY (`charge_order_no`),
  KEY `idx_username` (`username`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='企业钱包充值提现表';
