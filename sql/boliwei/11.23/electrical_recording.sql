/*
 Navicat Premium Data Transfer

 Source Server         : 测试库
 Source Server Type    : MySQL
 Source Server Version : 50641
 Source Host           : 119.23.105.38:3306
 Source Schema         : qshd_test

 Target Server Type    : MySQL
 Target Server Version : 50641
 File Encoding         : 65001

 Date: 22/11/2018 19:56:52
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for electrical_recording
-- ----------------------------
DROP TABLE IF EXISTS `electrical_recording`;
CREATE TABLE `electrical_recording`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '用电记录主键',
  `sno` varchar(80) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '电池柜sno',
  `section` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '结算时间段',
  `is_newest` bit(2) NULL DEFAULT NULL COMMENT '是否是最近一条电费结算 0是 1不是',
  `electricity` decimal(64, 2) NULL DEFAULT NULL COMMENT '当前电量',
  `ctime` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `mac` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '柜子mac',
  `use_electricity` decimal(64, 2) NULL DEFAULT NULL COMMENT '使用电量',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 19 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Compact;

SET FOREIGN_KEY_CHECKS = 1;
