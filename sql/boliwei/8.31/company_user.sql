SET FOREIGN_KEY_CHECKS=0;

-- ----------------------------
-- Table structure for company_user
-- ----------------------------
DROP TABLE IF EXISTS `company_user`;
CREATE TABLE `company_user` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `company_id` int(11) NOT NULL COMMENT '关联企业ID',
  `company_name` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '企业名称',
  `user_id` int(11) NOT NULL COMMENT '用户id',
  `nickname` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '昵称（支持正则）',
  `fee` decimal(8,2) DEFAULT NULL COMMENT '已交费用',
  `join_time` datetime NOT NULL COMMENT '参加内测的时间',
  `time_package_valid_time` datetime NOT NULL COMMENT '套餐到期时间',
  `ctime` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `is_deleted` bit(1) DEFAULT b'0' COMMENT '是否删除',
  `remark` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '备注',
  `province` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '省',
  `city` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '市',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_nickname` (`nickname`)
) ENGINE=InnoDB AUTO_INCREMENT=60 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='内测用户';
