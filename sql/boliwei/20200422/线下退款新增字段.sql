CREATE TABLE `meituan_refund_charge_order_log`  (
`id` int(11) NOT NULL AUTO_INCREMENT,
`ctime` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
`charge_order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '充值单号  user_wallet_charge_order表',
`refund_charge_order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '系统接口调用生成线下企业付款单号',
`result_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '退款状态，SUCCESS/FAIL，注意：当状态为FAIL时，存在业务结果未明确的情况，所以如果状态为FAIL，请务必通过查询接口确认此次付款的结果（关注错误码err_code字段）。如果要继续进行这笔付款，请务必用原商户订单号和原参数来重入此接口。',
`err_code_des` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '错误码信息',
`refund_value` decimal(10, 2) NULL DEFAULT NULL COMMENT '退款金额',
`payment_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '微信企业付款单号,代付成功后，返回的内部业务单号',
`cmms_amt` decimal(11, 2) NULL DEFAULT NULL COMMENT '手续费金额 RMB：元',
`info` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '原始返回信息',
PRIMARY KEY (`id`) USING BTREE,
INDEX `charge_order_no`(`charge_order_no`) USING BTREE,
INDEX `refund_charge_order_no`(`refund_charge_order_no`) USING BTREE,
INDEX `result_code`(`result_code`) USING BTREE,
INDEX `payment_no`(`payment_no`) USING BTREE,
INDEX `refund_value`(`refund_value`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 37 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '线下 退款操作原始日志记录' ROW_FORMAT = Compact;


ALTER TABLE `meituan_refund_charge_order` COMMENT = '线下退款订单记录';

ALTER TABLE `meituan_refund_charge_order` ADD COLUMN `refund_charge_order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '系统接口调用生成线下企业付款单号' AFTER `charge_order_no`;

ALTER TABLE `meituan_refund_charge_order` ADD COLUMN `bank_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '银行卡所在开户行编号' AFTER `card_num`;

ALTER TABLE `meituan_refund_charge_order` ADD COLUMN `payment_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '微信企业付款单号,代付成功后，返回的内部业务单号' AFTER `apply_status_desc`;

ALTER TABLE `meituan_refund_charge_order` ADD COLUMN `cmms_amt` decimal(11, 2) NULL DEFAULT NULL COMMENT '手续费金额 RMB：元' AFTER `payment_no`;

