package com.gizwits.lease.device.entity.dto;

public class BatteryRestartDTO {
    /**
     * imei 电池唯一标识
     */
    private String barCode;   // 可能要改为电池条码，看后面情况调整
    /**
     * 重启类型 1 ： 重启2g模块 2 ：重启BMS
     */
    private Integer type;

    public String getBarCode() {
        return barCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

}
