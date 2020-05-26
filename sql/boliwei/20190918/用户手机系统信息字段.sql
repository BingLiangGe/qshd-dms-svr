ALTER TABLE `user`
ADD COLUMN `m_brand` varchar(255) NULL COMMENT '设备品牌' AFTER `real_name_time`,
ADD COLUMN `m_model` varchar(255) NULL COMMENT '设备型号' AFTER `m_brand`,
ADD COLUMN `m_system_version` varchar(255) NULL COMMENT '系统版本' AFTER `m_model`,
ADD COLUMN `m_wx_version` varchar(255) NULL COMMENT '微信版本号' AFTER `m_system_version`,
ADD COLUMN `m_pixel_ratio` varchar(255) NULL COMMENT '设备像素比' AFTER `m_wx_version`,
ADD COLUMN `m_screen` varchar(255) NULL COMMENT '屏幕分辨率' AFTER `m_pixel_ratio`,
ADD COLUMN `m_benchmark_level` varchar(255) NULL COMMENT '设备性能等级（仅Android小游戏）。取值为：-2 或 0（该设备无法运行小游戏），-1（性能未知），>=1（设备性能值，该值越高，设备性能越好，目前最高不到50）' AFTER `m_screen`,
ADD COLUMN `m_location_enabled` varchar(255) NULL COMMENT '地理位置的系统开关' AFTER `m_benchmark_level`,
ADD COLUMN `m_location_authorized` varchar(255) NULL COMMENT '允许微信使用定位的开关' AFTER `m_location_enabled`;