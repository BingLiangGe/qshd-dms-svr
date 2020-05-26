#城市分账新增表
CREATE TABLE `stat_day_user_timepack` (
  `id`        int(0)         NOT NULL,
  `user_id`   int(0)         NOT NULL
  COMMENT '用户ID',
  `user_name` varchar(64)    NULL
  COMMENT '用户昵称',
  `money`     decimal(11, 2) NULL
  COMMENT '每日收入金额',
  `ctime`     datetime(0)    NULL
  COMMENT '创建时间',
  `province`  varchar(32)    NULL
  COMMENT '省份',
  `city`      varchar(32)    NULL
  COMMENT '城市',
  PRIMARY KEY (`id`),
  INDEX `idx_user_id`(`user_id`),
  INDEX `idx_user_name`(`user_name`),
  INDEX `idx_ctime`(`ctime`)
);

ALTER TABLE `stat_day_user_timepack`
  MODIFY COLUMN `id` int(11) NOT NULL AUTO_INCREMENT
  FIRST,
  MODIFY COLUMN `money` decimal(11, 2) NOT NULL DEFAULT 0
  COMMENT '每日收入金额'
  AFTER `user_name`;

ALTER TABLE `stat_user_day_timepack`
  ADD COLUMN `from_type` tinyint(2) NOT NULL
COMMENT '统计来源类型'
  AFTER `city`,
  ADD COLUMN `order_no` varchar(20) NOT NULL
COMMENT '统计的time_package_order订单号'
  AFTER `from_type`,
  ADD INDEX `idx_order_no`(`order_no`);