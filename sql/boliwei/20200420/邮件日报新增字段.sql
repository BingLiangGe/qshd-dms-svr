ALTER TABLE `stat_user_day_timepack_card`
    ADD COLUMN `day_timepack_card_expire_renew_one_total` int(11) NULL COMMENT '今日过期且续费用户数' AFTER `day_timepack_card_purchase_additions_total`,
    ADD COLUMN `day_timepack_card_expire_renew_two_total` int(11) NULL DEFAULT 0 COMMENT '2日内过期且今日续费用户数' AFTER `day_timepack_card_expire_renew_one_total`,
    ADD COLUMN `day_timepack_card_expire_renew_three_total` int(11) NULL DEFAULT 0 COMMENT '3日内过期且今日续费用户数' AFTER `day_timepack_card_expire_renew_two_total`,
    ADD COLUMN `day_number_of_registered_user` int(11) NULL DEFAULT 0 COMMENT '今日注册用户数(无法统计区分城市的数据，暂不统计)' AFTER `day_timepack_card_expire_renew_three_total`,
    ADD COLUMN `day_number_of_first_pay_user` int(11) NULL COMMENT '今日首次付费购买月卡用户数' AFTER `day_number_of_registered_user`,
    ADD COLUMN `day_number_of_first_free_user` varchar(255) NULL COMMENT '今日首次免费购买月卡用户数' AFTER `day_number_of_first_pay_user`,
    ADD COLUMN `day_timepack_card_expire_two_total` int(11) NULL COMMENT '2日内到期月卡总数，包含自费，优惠券，企业等等' AFTER `day_timepack_card_expire_total`,
    ADD COLUMN `day_timepack_card_expire_three_total` int(11) NULL DEFAULT 0 COMMENT '3日内到期月卡总数，包含自费，优惠券，企业等等' AFTER `day_timepack_card_expire_two_total`;

ALTER TABLE `stat_user_day_timepack_card`
    ADD INDEX `ctime`(`ctime`),
    ADD INDEX `city`(`city`),
    ADD INDEX `province`(`province`),
    ADD INDEX `stat_cycle`(`stat_cycle`);


ALTER TABLE `stat_user_day_timepack_card`
    MODIFY COLUMN `day_timepack_card_expire_two_total` int(11) NULL DEFAULT 0 COMMENT '2日内到期月卡总数，包含自费，优惠券，企业等等' AFTER `day_timepack_card_expire_total`,
    MODIFY COLUMN `ten_timepack_card_refund_total` int(11) NULL DEFAULT 0 COMMENT '10天内退款月卡总数，包含自费，企业等等' AFTER `stat_cycle`,
    MODIFY COLUMN `thirty_timepack_card_refund_total` int(11) NULL DEFAULT 0 COMMENT '30天内退款月卡总数，包含自费，企业等等' AFTER `ten_timepack_card_refund_total`,
    MODIFY COLUMN `sixty_timepack_card_refund_total` int(11) NULL DEFAULT 0 COMMENT '60天内退款月卡总数，包含自费，企业等等' AFTER `thirty_timepack_card_refund_total`,
    MODIFY COLUMN `ninety_timepack_card_refund_total` int(11) NULL DEFAULT 0 COMMENT '90天内退款月卡总数，包含自费，企业等等' AFTER `sixty_timepack_card_refund_total`,
    MODIFY COLUMN `half_timepack_card_refund_total` int(11) NULL DEFAULT 0 COMMENT '180天内退款月卡总数，包含自费，企业等等' AFTER `ninety_timepack_card_refund_total`,
    MODIFY COLUMN `day_timepack_card_purchase_additions_total` int(11) NULL DEFAULT 0 COMMENT '今日净新增月卡总数' AFTER `half_timepack_card_refund_total`,
    MODIFY COLUMN `day_timepack_card_expire_renew_one_total` int(11) NULL DEFAULT 0 COMMENT '今日过期且续费用户数' AFTER `day_timepack_card_purchase_additions_total`,
    MODIFY COLUMN `day_number_of_first_pay_user` int(11) NULL DEFAULT 0 COMMENT '今日首次付费购买月卡用户数' AFTER `day_number_of_registered_user`,
    MODIFY COLUMN `day_number_of_first_free_user` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 0 COMMENT '今日首次免费购买月卡用户数' AFTER `day_number_of_first_pay_user`;