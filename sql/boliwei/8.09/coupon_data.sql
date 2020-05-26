
SET FOREIGN_KEY_CHECKS=0;

-- ----------------------------
-- Table structure for coupon_data
-- ----------------------------
DROP TABLE IF EXISTS `coupon_data`;
CREATE TABLE `coupon_data` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `coupon_key` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '优惠券SN兑换码',
  `coupon_id` int(11) NOT NULL COMMENT '优惠券编号',
  `valid_time` datetime NOT NULL COMMENT '有效期',
  `ctime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `utime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  `user_id` int(11) DEFAULT NULL COMMENT '用户id',
  `type` int(2) DEFAULT NULL COMMENT '优惠券类型 1:兑换月卡 2:赠送余额',
  `used` int(2) DEFAULT '1' COMMENT '使用状态： 1：已领取  2:已使用   7 失效',
  `is_delete` bit(1) DEFAULT b'0' COMMENT '状态 0 正常    1  已删除',
  `city` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '适用城市',
  `province` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '省份',
  `unit` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '单位',
  `num` int(11) NOT NULL COMMENT '数量',
  PRIMARY KEY (`id`),
  KEY `idx_coupon_key` (`coupon_key`) USING BTREE,
  KEY `idx_user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=57 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='优惠券-用户领取使用情况';
