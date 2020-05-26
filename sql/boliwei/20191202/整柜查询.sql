ALTER TABLE `device_ext_cabinet_door`
ADD COLUMN `battery_lock` int(3) NULL DEFAULT 0 COMMENT '电池锁状态   0=已锁上    1=已打开' AFTER `bar_chip_highest_temp`,
ADD COLUMN `stroke_lock` int(3) NULL DEFAULT 0 COMMENT '行程开关锁状态   0=已锁上    1=已打开' AFTER `battery_lock`,
ADD COLUMN `door_lock` int(3) NULL DEFAULT 0 COMMENT '单元仓门锁状态   0=已关上    1=已打开' AFTER `stroke_lock`;