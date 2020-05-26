CREATE TABLE `refund_feedback` (
`id`  int NOT NULL AUTO_INCREMENT COMMENT '自增ID' ,
`user_id`  int NOT NULL COMMENT '用户ID' ,
`ctime`  datetime NULL ,
`reason_id`  int NULL COMMENT '问题反馈编号' ,
`reason_context`  varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '文字反馈' ,
`pay_time`  datetime NULL COMMENT '最近缴纳押金时间' ,
PRIMARY KEY (`id`),
INDEX `idx_id` (`id`, `user_id`) USING BTREE
)
COMMENT='退款原因反馈'
;

