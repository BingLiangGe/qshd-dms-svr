ALTER TABLE `device_ext_cabinet_door` ADD COLUMN `door_if_open` bit(1) DEFAULT b'0' COMMENT '仓门是否打开' AFTER `door_enable`;

ALTER TABLE `device_ext_cabinet_door` ADD COLUMN `bar_chip_highest_temp` int(10) DEFAULT NULL COMMENT '电芯最高温度' AFTER `barsn`;

ALTER TABLE `device_ext_cabinet_door` ADD COLUMN `opt_battery_type` int(3) DEFAULT NULL COMMENT '仓门里面电池出入操作类型' AFTER `charge_enable`;

ALTER TABLE `device_ext_cabinet_door` MODIFY COLUMN `barsn_operation` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '电池数据操作来源' AFTER `opt_battery_type`;


alter table device_ext_cabinet_door add column is_deleted int (1) default 0 comment '删除标识，0：未删除，1：已删除';
