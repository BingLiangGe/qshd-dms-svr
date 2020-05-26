create table `fee_standard`(
  id int(11) auto_increment,
  name varchar(128) not null comment '收费名称',
  type tinyint(2) not null default 1 comment '收费类型：1包天，2按次',
  province varchar(64) not null comment '省',
  city varchar(64) not null comment '市',
  deposit decimal(8,2) not null comment '押金金额',
  price decimal(8,2) not null comment '单价',
  unit varchar(32) not null comment '单位',
  discount_type tinyint(2) not null default 0 comment '优惠类型：0无，1促销，2满赠',
  sys_user_id int(11) not null,
  ctime datetime not null default now(),
  utime datetime not null default now(),
  is_deleted bit(1) not null default 0,
  primary key(id)
)comment '收费模式';

create table `fee_standard_promotion`(
  id int(11) auto_increment,
  fee_standard_id int(11) not null,
  fee decimal(8,2) not null comment '价格',
  num int(11) not null comment '数量',
  primary key(id)
)comment '促销优惠';

create table `fee_standard_give`(
  id int(11) auto_increment,
  fee_standard_id int(11) not null,
  full_num int(11) not null comment '满多少',
  give_num int(11) not null comment '送多少',
  primary key(id)
)comment '满赠优惠';

alter table `user_wallet` add column `province` varchar(64) comment '省',add column `city` varchar(64) comment '市';
alter table `user_wallet_charge_order` add column `province` varchar(64) comment '省',add column `city` varchar(64) comment '市';
alter table `time_package_order` add column `province` varchar(64) comment '省',
drop column `packageId`, drop column `days`,
add column `unit` varchar(32) not null comment '单位',
add column `num` int(11) not null comment '数量';
alter table `test_user` add column `province` varchar(64) comment '省',add column `city` varchar(64) comment '市';


update device d inner join device_launch_area a on d.launch_area_id = a.id set d.province = a.province, d.city = a.city;
update user set province = '广东省' where city like '广州%' or city like '东莞%' or city like '深圳%';
update user_wallet w inner join user u on u.id = w.user_id set w.province = u.province, w.city = u.city where w.wallet_type = 2;
update user_wallet_charge_order w inner join user u on u.id = w.user_id set w.province = u.province, w.city = u.city;
update time_package_order t inner join user u on u.id = t.user_id set t.province = u.province, t.city = u.city;