CREATE TABLE `company` (
`id`  int NOT NULL AUTO_INCREMENT ,
`company_name`  varchar(30) NOT NULL COMMENT '企业名称' ,
`company_username`  varchar(20) NOT NULL COMMENT '企业联系人' ,
`company_mobile`  varchar(20) NOT NULL COMMENT '企业联系方式' ,
`province`  varchar(32) NOT NULL COMMENT '省份' ,
`city`  varchar(32) NOT NULL COMMENT '城市' ,
`address`  varchar(255) NULL COMMENT '详细地址' ,
`sys_user_id`  int NOT NULL COMMENT '后台系统用户ID' ,
`ctime`  datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ,
`utime`  datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ,
`is_deleted`  bit(1) NOT NULL DEFAULT 0 COMMENT '是否删除' ,
PRIMARY KEY (`id`),
INDEX `idx_company_name` (`company_name`) ,
INDEX `idx_company_username` (`company_username`) ,
INDEX `idx_company_mobile` (`company_mobile`) ,
INDEX `idx_sys_user_id` (`sys_user_id`)
)
;

