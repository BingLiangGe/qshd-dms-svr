ALTER TABLE `time_package_order`
CHANGE COLUMN `form_type` `from_type` tinyint(2) NULL DEFAULT 0 COMMENT '来源类型：0 自费 ，1 优惠券，2 企业代缴,5 冻结月卡返' AFTER `num`,
ADD COLUMN `active_status` tinyint NOT NULL DEFAULT -1 COMMENT '月卡激活状态 -1 已失效 0未激活 1激活使用 2冻结' AFTER `refund_fee`,
ADD COLUMN `active_time` datetime(0) NULL COMMENT '月卡激活时间' AFTER `active_status`;




ALTER TABLE `user_wallet_charge_order`
ADD COLUMN `remake` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '退款成功或失败原因' AFTER `coupon_key`,
ADD COLUMN `result_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '退款状态code:SUCCESS/FAIL' AFTER `remake`,
ADD COLUMN `reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '退款理由' AFTER `result_code`;