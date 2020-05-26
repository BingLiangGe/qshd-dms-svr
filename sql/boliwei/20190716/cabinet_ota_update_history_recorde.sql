/*
 Navicat Premium Data Transfer

 Source Server         : 预发布换电47.107.165.239
 Source Server Type    : MySQL
 Source Server Version : 50639
 Source Host           : 47.107.165.239:3306
 Source Schema         : qshduat

 Target Server Type    : MySQL
 Target Server Version : 50639
 File Encoding         : 65001

 Date: 25/07/2019 15:28:03
*/

SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for cabinet_ota_update_history_recorde
-- ----------------------------
DROP TABLE IF EXISTS `cabinet_ota_update_history_recorde`;
CREATE TABLE `cabinet_ota_update_history_recorde`  (
  `id` int(10) NOT NULL AUTO_INCREMENT,
  `ctime` datetime(0) DEFAULT NULL COMMENT '创建时间',
  `cabinet_mac` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '柜子的mac',
  `cabinet_apk_version` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '柜子的版本号',
  `ota_package_id` int(10) DEFAULT NULL COMMENT '升级包id',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_cabinet_mac`(`cabinet_mac`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '柜子升级的历史记录' ROW_FORMAT = Compact;

SET FOREIGN_KEY_CHECKS = 1;
