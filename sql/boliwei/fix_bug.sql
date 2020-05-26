-- 城市可为空
ALTER TABLE device_launch_area MODIFY city varchar(20) COMMENT '市';

-- 纠正设备类型
update device set type = 2 where product_id = 36;
update device set type = 1 where product_id = 37;

-- 删除“经销商有但厂商没有”的权限
delete from sys_role_to_permission
where sys_user_id in (select id from sys_user where id = 201145 or tree_path like '%,201145,%')
and permission_id not in (select * from (
  select permission_id from sys_role_to_permission where role_id = (select role_id from sys_user_to_role where user_id = 201145
  )) tmp);