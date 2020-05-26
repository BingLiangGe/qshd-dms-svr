CREATE TABLE `order_base_command_log`  (
  `order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '订单号',
  `ctime` datetime(0) NULL DEFAULT NULL COMMENT '上报时间',
  `cabinet_mac` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上报的柜子Mac地址',
  `cabinet_door` int(4) NULL DEFAULT NULL COMMENT '上报的柜子单元仓编号',
  `bar_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上报的电池条码',
  `type` tinyint(2) NULL DEFAULT NULL COMMENT '上报类型 借/还 操作',
  `err_code` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '错误码',
  `message` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '异常上报内容',
  `data_info` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '上报原始数据内容',
  INDEX `idx_order_no`(`order_no`) USING BTREE,
  INDEX `idx_cabinet_mac`(`cabinet_mac`) USING BTREE,
  INDEX `idx_bar_code`(`bar_code`) USING BTREE,
  INDEX `idx_cabinet_door`(`cabinet_door`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '订单表command，用户操作日志' ROW_FORMAT = Compact;

