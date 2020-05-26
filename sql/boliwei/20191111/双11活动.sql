ALTER TABLE `user_wallet_charge_order`
ADD COLUMN `is_refund` bit(1) NULL DEFAULT b'1' COMMENT '能否退款，默认为1 true 可退款，不可退款标识为 0 false' AFTER `refund_time`;
ALTER TABLE `user_wallet_charge_order`
ADD COLUMN `coupon_id` int(11) NULL DEFAULT NULL COMMENT '优惠券id' AFTER `is_refund`;

ALTER TABLE `time_package_order`
ADD COLUMN `is_refund` bit(1) NULL DEFAULT b'1' COMMENT '能否退款，默认为1 true 可退款，不可退款标识为 0 false' AFTER `is_deleted`;
ALTER TABLE `user_wallet_charge_order`
ADD INDEX `idx_status`(`status`) USING BTREE,
ADD INDEX `idx_wallet_type`(`wallet_type`),
ADD INDEX `idx_pay_time`(`pay_time`),
ADD INDEX `idx_city`(`city`),
ADD INDEX `idx_bind_cabinet_sno`(`bind_cabinet_sno`),
ADD INDEX `idx_coupon_key`(`coupon_key`),
ADD INDEX `idx_is_refund`(`is_refund`);

ALTER TABLE `coupon`
ADD COLUMN `is_refund` bit(1) NULL DEFAULT b'1' COMMENT '能否退款，默认为1 true 可退款，不可退款标识为 0 false' AFTER `refuse_reason`;
ALTER TABLE `coupon`
ADD INDEX `idx_coupon_id`(`coupon_id`),
ADD INDEX `idx_city_province`(`city`, `province`),
ADD INDEX `idx_city`(`city`),
ADD INDEX `idx_status`(`status`),
ADD INDEX `idx_is_refund`(`is_refund`);


ALTER TABLE `coupon_data`
ADD COLUMN `is_refund` bit(1) NULL DEFAULT b'1' COMMENT '能否退款，默认为1 true 可退款，不可退款标识为 0 false' AFTER `operator`;
ALTER TABLE `coupon_data`
ADD INDEX `idx_is_refund`(`is_refund`),
ADD INDEX `idx_used`(`used`),
ADD INDEX `idx_coupon_id`(`coupon_id`),
ADD INDEX `idx_is_delete`(`is_delete`);

ALTER TABLE `coupon_key`
ADD COLUMN `is_refund` bit(1) NULL DEFAULT b'1' COMMENT '能否退款，默认为1 true 可退款，不可退款标识为 0 false' AFTER `free_flag`;
ALTER TABLE `coupon_key`
ADD INDEX `idx_is_refund`(`is_refund`),
ADD INDEX `idx_status`(`status`),
ADD INDEX `idx_type`(`type`);