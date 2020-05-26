alter table device_ext_cabinet_door add column ver integer(100)  comment '单元仓的的版本号' after serial;
alter table device add column fire_dev_ver integer(100)  comment '消防板的版本号' after version;