#企业新流程

ALTER TABLE `company_wallet_use_record`
ADD COLUMN `sys_user_id` int(11) NULL DEFAULT NULL COMMENT '系统管理账户id' AFTER `company_id`,
ADD COLUMN `sys_user_name` varchar(64) NULL COMMENT '系统管理账户名称' AFTER `sys_user_id`,
ADD COLUMN `sys_utime` datetime(0) NULL COMMENT '系统管理操作时间' AFTER `sys_user_name`;



ALTER TABLE `company_wallet_charge_order`
ADD COLUMN `sys_user_id` int(11) NULL DEFAULT NULL COMMENT '系统管理账户id' AFTER `city`,
ADD COLUMN `sys_user_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '系统管理账户名称' AFTER `sys_user_id`,
ADD COLUMN `sys_utime` datetime(0) NULL DEFAULT NULL COMMENT '系统管理操作时间' AFTER `sys_user_name`;


ALTER TABLE `company`
ADD COLUMN `deposit_single` decimal(11, 2) NULL DEFAULT 200 COMMENT '企业员工单人押金金额' AFTER `daily_price`,
ADD COLUMN `deposit_user_num` int(11) NULL DEFAULT 0 COMMENT '押金总人数' AFTER `deposit_single`,
ADD COLUMN `deposit_lose` decimal(11, 2) NULL DEFAULT 1000 COMMENT '电池丢失，单次扣除保证金金额' AFTER `deposit_user_num`,
ADD COLUMN `deposit_mininum` decimal(11, 2) NULL DEFAULT 10000 COMMENT '最低保证金金额' AFTER `deposit_lose`;


ALTER TABLE `user`
ADD COLUMN `company_id` int(0) NULL DEFAULT 0 COMMENT '绑定企业ID' AFTER `is_deleted`,
ADD COLUMN `company_name` varchar(64) NULL COMMENT '绑定企业名称' AFTER `company_id`;


ALTER TABLE `user_wallet`
ADD COLUMN `company_id` int(0) NULL DEFAULT 0 COMMENT '绑定企业ID' AFTER `city`,
ADD COLUMN `company_name` varchar(64) NULL COMMENT '绑定企业名称' AFTER `company_id`;