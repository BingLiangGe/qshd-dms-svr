CREATE TABLE `device_ext_cabinet_password` (
`id`  int NOT NULL ,
`cabinet_sno`  varchar(64) NOT NULL COMMENT '柜子设备序列号' ,
`cabinet_mac`  varchar(32) NOT NULL ,
`ctime`  datetime NOT NULL COMMENT '上报时间' ,
`return_cabinet_password`  text NOT NULL COMMENT '上报返回的最近一条密码' ,
PRIMARY KEY (`id`),
INDEX `idx_cabinet_sno` (`cabinet_sno`) ,
INDEX `idx_cabinet_mac` (`cabinet_mac`)
)
;

ALTER TABLE `device_ext_cabinet_password`
COMMENT='电池柜扩展信息-上报最近修改过的密码';

ALTER TABLE `device_ext_cabinet_password`
ADD COLUMN `type`  tinyint(2) NOT NULL DEFAULT 2 COMMENT '日志类型，1下发，2 上报数据' AFTER `return_cabinet_password`;


