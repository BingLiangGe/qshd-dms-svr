#电池丢失找回，字段补充完善
ALTER TABLE battery_loss_record`
MODIFY COLUMN `retrieve_time` datetime(0) NULL DEFAULT NULL COMMENT '电池找回时间，申请审核时间' AFTER `status`,
ADD COLUMN `deposit_order_nos` varchar(200) NULL COMMENT '扣除的押金订单号' AFTER `deposit`,
ADD COLUMN `cimpany_id` int(0) NULL COMMENT '企业ID' AFTER `deduct_time`,
ADD COLUMN `company_name` varchar(255) NULL COMMENT '企业名称' AFTER `cimpany_id`,
ADD COLUMN `loss_remake` varchar(255) NULL COMMENT '丢失原因' AFTER `status`,
ADD COLUMN `audit_status` tinyint(2) NULL COMMENT '审批退回状态 状态：1待审核，2审核通过，3审核不通过，4已退款' AFTER `retrieve_time`,
ADD COLUMN `audit_time` datetime(0) NULL COMMENT '审批时间' AFTER `audit_status`,
ADD COLUMN `audit_refund_no` varchar(200) NULL COMMENT '审批单号' AFTER `audit_time`;

#创建丢失找回审批表
CREATE TABLE `refund_loss_apply`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `refund_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT ''退款单id'',
  `bar_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT ''电池条码'',
  `status` int(2) NOT NULL DEFAULT 1 COMMENT ''状态：1待审核，2审核通过，3审核不通过，4已退款'',
  `loss_record_id` int(11) NOT NULL COMMENT ''对应的丢失记录表ID'',
  `amount` decimal(12, 2) NOT NULL DEFAULT 0.00 COMMENT ''退款金额，押金或者保证金'',
  `company_fee` decimal(12, 2) NOT NULL DEFAULT 0.00 COMMENT ''退回企业余额，则不生成券。'',
  `final_refund_fee` decimal(12, 2) NULL DEFAULT NULL COMMENT ''最终退回金额'',
  `overdue_fee` decimal(12, 2) NOT NULL DEFAULT 0.00 COMMENT ''应扣除的逾期金额'',
  `overdue_day` int(11) NOT NULL DEFAULT 0 COMMENT ''逾期的天数'',
  `card_day` int(5) NOT NULL DEFAULT 0 COMMENT ''退款月卡天数，自动生成对应的券给用户，默认0则不生成'',
  `user_id` int(11) NOT NULL COMMENT ''用户id'',
  `user_mobile` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT ''用户手机号'',
  `user_nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT ''用户昵称'',
  `user_real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT ''用户真实姓名'',
  `refund_reason` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT ''申请退款原因'',
  `audit_reason` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT ''审核原因'',
  `auditor_sys_id` int(11) NULL DEFAULT NULL COMMENT ''审核人id'',
  `auditor_sys_name` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT ''审核人账户'',
  `audit_time` datetime(0) NULL DEFAULT NULL COMMENT ''审核时间'',
  `refunder_sys_id` int(11) NULL DEFAULT NULL COMMENT ''退款人id'',
  `refunder_sys_name` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT ''操作人账户'',
  `refund_time` datetime(0) NULL DEFAULT NULL COMMENT ''退款时间'',
  `sys_user_id` int(11) NOT NULL COMMENT ''申请人id'',
  `sys_user_name` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT ''申请人账户'',
  `ctime` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT ''创建时间'',
  `utime` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT ''更新时间'',
  `deposit_order_nos` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT ''扣除的个人押金订单号'',
  `deposit_company_order_nos` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT ''扣除的企业保证金流水号'',
  `order_nos` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT ''扣除租金卡号的orderNo'',
  `order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT ''订单id'',
  `company_id` int(11) NULL DEFAULT NULL COMMENT ''企业ID'',
  `company_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT ''企业名称'',
  `province` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT ''省份'',
  `city` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT ''城市'',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_order_no`(`refund_no`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 14 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = ''电池丢失找回退款审核'' ROW_FORMAT = Compact;

#创建丢失审核上传图片表
CREATE TABLE `refund_loss_apply_img`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '图片地址',
  `loss_record_id` int(11) NOT NULL COMMENT '对应的丢失操作记录ID',
  `ctime` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `is_deleted` int(1) NULL DEFAULT NULL COMMENT '是否删除 0 未删除 1已删除',
  `type` int(2) NULL DEFAULT NULL COMMENT '0 申请',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '电池丢失找回退款审核，上传的图片' ROW_FORMAT = Compact;


ALTER TABLE `refund_loss_apply`
ADD COLUMN `refundable_amount` decimal(12, 2) NOT NULL DEFAULT 0 COMMENT '应退回押金或者保证金，计算为 退款金额-逾期金额=此字段数值，不可更改' AFTER `amount`;


ALTER TABLE `refund_loss_apply`
ADD COLUMN `card_day_info` varchar(255) NOT NULL DEFAULT "" COMMENT '退款月卡天数明细，分企业，优惠券，个人月租扣除的天数' AFTER `overdue_day`;