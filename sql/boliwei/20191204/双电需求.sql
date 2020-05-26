ALTER TABLE `fee_standard` ADD COLUMN `service_type` tinyint(1) NOT NULL DEFAULT 0 COMMENT '服务类型 0 单电  1 双电';
ALTER TABLE `user_wallet` ADD COLUMN `service_type` tinyint(1) NOT NULL DEFAULT 0 COMMENT '服务类型 0 单电  1 双电';
ALTER TABLE `user_wallet_charge_order` ADD COLUMN `service_type` tinyint(1) NOT NULL DEFAULT 0 COMMENT '服务类型 0 单电  1 双电';
ALTER TABLE `company_wallet_charge_order` ADD COLUMN `service_type` tinyint(1) NOT NULL DEFAULT 0 COMMENT '服务类型 0 单电  1 双电';
ALTER TABLE `time_package_order` ADD COLUMN `service_type` tinyint(1) NOT NULL DEFAULT 0 COMMENT '服务类型 0 单电  1 双电';


ALTER TABLE `cabinet_pin_order` ADD COLUMN `bind_order_no` varchar(64) NULL COMMENT 'PIN码绑定的要换的订单号，为空则默认时间长的电池' AFTER `is_online`;