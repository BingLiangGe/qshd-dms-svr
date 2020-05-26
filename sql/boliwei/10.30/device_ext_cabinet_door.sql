/*
 Navicat Premium Data Transfer

 Source Server         : 119.23.105.38
 Source Server Type    : MySQL
 Source Server Version : 50641
 Source Host           : 119.23.105.38:3306
 Source Schema         : qshd_test

 Target Server Type    : MySQL
 Target Server Version : 50641
 File Encoding         : 65001

 Date: 03/11/2018 17:34:27
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for device_ext_cabinet_door
-- ----------------------------
DROP TABLE IF EXISTS `device_ext_cabinet_door`;
CREATE TABLE `device_ext_cabinet_door`  (
  `mac` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '电池柜设备mac',
  `serial` tinyint(3) UNSIGNED NOT NULL COMMENT '门编号',
  `name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '站点名称',
  `door_enable` tinyint(3) DEFAULT NULL COMMENT '禁用的状态：0启用，1禁用',
  `utime` datetime(0) DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`mac`, `serial`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '电池柜门' ROW_FORMAT = Compact;

SET FOREIGN_KEY_CHECKS = 1;
