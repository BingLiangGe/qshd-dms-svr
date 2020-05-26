alter table order_base add column bar_sn_return varchar(64) comment '用户经过pin 码换电的之后存在匹配不上的归还电池sn 记录'
alter table cabinet_pin_key add column consume_time datetime comment '用户领用pin码的时间'