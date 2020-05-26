package com.gizwits.lease.order.dto;

import com.baomidou.mybatisplus.annotations.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * @Auther: Micheal.chen
 * @Date: 2019-09-18 17:55
 * @Description:
 */
@Data
public class MeituanUserOrderResultDto {
    /**
     * 订单号
     */
    private String order_no;
    /**
     * 租借地点
     */
    private String borrow_site_name;


    /**
     * 租借时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date borrow_time;

    /**
     * 归还地点
     */
    private String return_site_name;

    /**
     * 归还时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date return_time;

    /**
     * 电池条码
     */
    private String battery_sn;

    /**
     * 电池电量
     */
    private String battery_soc;

    /**
     * 订单状态描述
     */
    private String order_status_desc;

    /**
     * 电池mac
     */
    private String battery_mac;

    /**
     * 是否蓝牙电池
     */
    private boolean bluetooth;

    /**
     * 预警伐值
     */
    private Integer earlyWarning;

    /**
     * 服务类型 0 单电  1 双电
     */
    private Integer serviceType = 0;

    /**
     * 当前订单状态
     */
    private Integer orderStatus;

    /**
     * 电柜sno
     */
    private String sno;
}


