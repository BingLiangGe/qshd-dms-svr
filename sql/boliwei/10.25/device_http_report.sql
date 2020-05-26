/*
 Navicat Premium Data Transfer

 Source Server         : 换电柜测试119.23.105.38
 Source Server Type    : MySQL
 Source Server Version : 50641
 Source Host           : 119.23.105.38:3306
 Source Schema         : qshd_test

 Target Server Type    : MySQL
 Target Server Version : 50641
 File Encoding         : 65001

 Date: 26/10/2018 17:30:37
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for device_http_report
-- ----------------------------
DROP TABLE IF EXISTS `device_http_report`;
CREATE TABLE `device_http_report`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '自增ID',
  `ctime` datetime(0) NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `utime` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `order_no` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '订单号',
  `cabinet_mac` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '柜子mac地址',
  `cabinet_doors` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '柜子仓门',
  `barcode` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '电池设备条码',
  `status` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '当前状态',
  `type` tinyint(2) NOT NULL COMMENT '上报类型 1、在柜子 2、不在柜子',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_id`(`id`) USING BTREE,
  INDEX `idx_ctime`(`ctime`) USING BTREE,
  INDEX `idx_cabinet_mac`(`cabinet_mac`) USING BTREE,
  INDEX `idx_cabinet_doors`(`cabinet_doors`) USING BTREE,
  INDEX `idx_barcode`(`barcode`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_utime`(`utime`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '电池设备HTTP上报' ROW_FORMAT = Compact;

SET FOREIGN_KEY_CHECKS = 1;
