update time_package_order set active_status = 2 where order_no in
(select order_no from time_package_blocked where is_blocked = 1 )

备注:
    如果一个用户存在多张使用中月卡,以上sql会存在问题,导致新的月卡冻结错误.