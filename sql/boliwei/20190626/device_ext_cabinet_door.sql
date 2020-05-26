alter table device_ext_cabinet_door add column barsn varchar(32) comment '电池条码';
alter table device_ext_cabinet_door add column electricity int(5) comment '电池电量';
alter table device_ext_cabinet_door add column barutime datetime comment '电池更新时间';
alter table device_ext_cabinet_door add column charge_enable int(5) comment '单元仓充电状态  0 = 关闭充电 1 = 开启充电';
alter table device add column borrow_bar_value Int(3) comment '柜子借出电池电量的阀值,默认是90';
alter table device_ext_cabinet_door add column barsn_operation varchar (60) comment '电池数据操作来源';

alter table device add column hw_ver varchar(5)  comment '硬件版本' after version;

/**2019-7-9 16:14:34 新增字段，修正字段描述**/
ALTER TABLE device_ext_cabinet_door
MODIFY COLUMN `charge_enable` int(5) NULL DEFAULT NULL COMMENT '单元仓充电使能状态 0 = 充电功能能关闭 1 = 充电功能开启' AFTER `barutime`,
ADD COLUMN `charge_status` int(5) NULL COMMENT '单元仓充电状态  0 = 关闭充电 1 = 开启充电' AFTER `barutime`;