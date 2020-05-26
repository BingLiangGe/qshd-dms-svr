ALTER TABLE `fee_standard` ADD COLUMN `channel` tinyint(2) NOT NULL DEFAULT 0 COMMENT '渠道 0 骑士换电 1 美团' AFTER `service_type`;

ALTER TABLE `fee_standard` ADD COLUMN `purchase_limit` int(11) NOT NULL DEFAULT 0 COMMENT '购买限制    张/人   0代表不限购' AFTER `channel`;

ALTER TABLE `fee_standard` ADD COLUMN `cost_rule` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '费用规则   （前台直接展示）' AFTER `purchase_limit`;