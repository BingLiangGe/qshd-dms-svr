#创建一个触发器，当order_base表更新之后，触发更新疑似电池丢失表相关数据

CREATE TRIGGER `up_battery_loss` AFTER UPDATE ON `order_base` FOR EACH ROW BEGIN
IF (new.order_status=5)
THEN
DELETE FROM battery_doubt_loss WHERE order_no = new.order_no;
END IF;
IF (new.order_status>4)
THEN
UPDATE battery_doubt_loss SET order_status=new.order_status,order_remark=new.remark,order_commad=new.command,utime=new.utime WHERE order_no = new.order_no;
END IF;
END;