alter table time_package_order add column cabinet_sno VARCHAR(160);
alter table order_base add column agent_id int(11);
alter table company add column daily_price DOUBLE(12,2) default 10 COMMENT '日使用单价';
alter table company add column day_flag int default 10 COMMENT '按天收费的阈值，超过这个天数之后用户退租直接扣除月卡费用';