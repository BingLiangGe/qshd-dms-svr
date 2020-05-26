/*
SQLyog Ultimate v11.3 (64 bit)
MySQL - 5.6.41 
*********************************************************************
*/
/*!40101 SET NAMES utf8 */;

DROP TABLE IF EXISTS `battery_loss_record`;
CREATE TABLE `battery_loss_record`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键，自增',
  `ctime` datetime(0) NOT NULL COMMENT '添加时间',
  `sno` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '设备序列号',
  `sys_user_id` int(11) NOT NULL COMMENT '归属系统用户id',
  `deposit` double(12, 2) NOT NULL COMMENT '扣除押金金额',
  `order_nos` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '扣除租金卡号的orderNo',
  `user_id` int(11) NOT NULL COMMENT '租借人',
  `order_no` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '订单id',
  `deduct_time` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '扣除租金的月卡时间',
  `is_company` tinyint(1) DEFAULT NULL COMMENT '是否扣除企业用户',
  `fee` double(12, 2) DEFAULT NULL COMMENT '扣除月卡金额',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 63 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Compact;

SET FOREIGN_KEY_CHECKS = 1;


ALTER TABLE `qshd_test`.`device`
  ADD COLUMN `settlement_day` INT(11) NULL  COMMENT '电池柜结算日'
  ADD COLUMN `lose_time` datetime NULL  COMMENT '电池丢失时间'
