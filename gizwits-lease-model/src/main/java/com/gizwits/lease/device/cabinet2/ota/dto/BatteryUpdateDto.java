package com.gizwits.lease.device.cabinet2.ota.dto;

import java.util.Date;

/**
 *
 */

public class BatteryUpdateDto {

    /** 下载包的地址 */
    private String downLoadUrl;
    /** 0  验证升级 1 通知升级*/
    private Integer otaType;
    /** 版本号 */
    private String version;
    /** 电池条码 */
    private String barCode;
    /** 升级包id */
    private Integer packageId;
    /** 执行计划的开始时间 */
    private Date otaRuleBeginTime;

    public String getDownLoadUrl() {
        return downLoadUrl;
    }

    public void setDownLoadUrl(String downLoadUrl) {
        this.downLoadUrl = downLoadUrl;
    }

    public Integer getOtaType() {
        return otaType;
    }

    public void setOtaType(Integer otaType) {
        this.otaType = otaType;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getBarCode() {
        return barCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }

    public Integer getPackageId() {
        return packageId;
    }

    public void setPackageId(Integer packageId) {
        this.packageId = packageId;
    }

    public Date getOtaRuleBeginTime() {
        return otaRuleBeginTime;
    }

    public void setOtaRuleBeginTime(Date otaRuleBeginTime) {
        this.otaRuleBeginTime = otaRuleBeginTime;
    }
}
