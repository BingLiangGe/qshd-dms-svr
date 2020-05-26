package com.gizwits.lease.job;


import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.utils.DateKit;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.cabinet.service.CabinetPasswordService;
import com.gizwits.lease.constant.DeviceOnlineStatus;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceExtCabinetPassword;
import com.gizwits.lease.device.service.DeviceExtCabinetPasswordService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.redis.RedisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RestController;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Author: jw
 * @CreateTime: 2020/1/8
 * @Description: 更新10分钟失效的密码
 */

@Component
@RestController
public class CabinetPasswordUpdateJob extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static SimpleDateFormat format_ymdhms = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");// HH:mm:ss

    @Autowired
    private DeviceExtCabinetPasswordService deviceExtCabinetPasswordService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private CabinetPasswordService cabinetPasswordService;

    @Autowired
    private RedisService redisService;

    @Scheduled(cron = "0 0/1 * * * ? ")
    public void makeData() {
        /**
         * 每一分钟执行一次
         */
        logger.info("CabinetPasswordUpdateJob 更新10分钟失效的密码开始时间：" + DateKit.getTimestampString(new Date()));
        //查询所有类型为7，并且创建时间大于10分钟的密码
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MINUTE, -10);
        List<DeviceExtCabinetPassword> deviceExtCabinetPasswords = deviceExtCabinetPasswordService.selectList(new EntityWrapper<DeviceExtCabinetPassword>().eq("type", 7).lt("ctime", calendar.getTime()));
        for(DeviceExtCabinetPassword deviceExtCabinetPassword:deviceExtCabinetPasswords){
            //根据sno取柜子
            Device device = deviceService.selectById(deviceExtCabinetPassword.getCabinetSno());
            if(ParamUtil.isNullOrEmptyOrZero(device)){
                logger.info("设备{}，{}", deviceExtCabinetPassword.getCabinetSno(), LeaseExceEnums.DEVICE_DONT_EXISTS.getMessage());
                continue;
            }

            //申请的密码设置为失效
            if(Objects.nonNull(deviceExtCabinetPassword)){
                deviceExtCabinetPassword.setType(8);
                deviceExtCabinetPasswordService.updateById(deviceExtCabinetPassword);
            }

            //清除Redis缓存中数据
            redisService.deleteCabinetLoginPasswordCache(device.getMac());

            //检查设备是否离线
            if(device.getOnlineStatus()== DeviceOnlineStatus.OFFLINE.getCode()){
                logger.info("设备{}，{}", deviceExtCabinetPassword.getCabinetSno(), LeaseExceEnums.DEVICE_OFFLINE.getMessage());
                continue;
            }
            cabinetPasswordService.sendCabinetLoginPassword(device, 1);
        }

        logger.info("CabinetPasswordUpdateJob 更新10分钟失效的密码结束时间：" + DateKit.getTimestampString(new Date()));
    }

}