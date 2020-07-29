package com.gizwits.lease.dms.device.dto;


import com.gizwits.lease.boliwei.BoliweiStateRParam;

import java.util.List;

public class DmsUserBindCabinetDto {
    private Integer userId;

    private long begin;
    private long pageSize;

    /**
     * 站点名称
     */
    private String name;

    /**
     * 可还电池数
     */
    private Integer repayAvail;

    /**
     * 电池数据
     */
    private Integer batterys;

    /**
     * 禁用数
     */
    private Integer doorEnable;

    /**
     * 在线状态
     */
    private Integer onlineStatus;

    /** 省 */
    private String province;

    /** 市 */
    private String city;

    /** 区 */
    private String area;

    /**
     *最大电池压差
     */
    private Integer volumeDiff;

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public long getBegin() {
        return begin;
    }

    public void setBegin(long begin) {
        this.begin = begin;
    }

    public long getPageSize() {
        return pageSize;
    }

    public void setPageSize(long pageSize) {
        this.pageSize = pageSize;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getRepayAvail() {
        return repayAvail;
    }

    public void setRepayAvail(Integer repayAvail) {
        this.repayAvail = repayAvail;
    }


    public void setBatterys(Integer batterys) {
        this.batterys = batterys;
    }

    public Integer getDoorEnable() {
        return doorEnable;
    }

    public void setDoorEnable(Integer doorEnable) {
        this.doorEnable = doorEnable;
    }

    public Integer getOnlineStatus() {
        return onlineStatus;
    }

    public void setOnlineStatus(Integer onlineStatus) {
        this.onlineStatus = onlineStatus;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public Integer getBatterys() {
        return batterys;
    }

    public Integer getVolumeDiff() {
        return volumeDiff;
    }

    public void setVolumeDiff(Integer volumeDiff) {
        this.volumeDiff = volumeDiff;
    }

    @Override
    public String toString() {
        return "DmsUserBindCabinetDto{" +
                "userId=" + userId +
                ", begin=" + begin +
                ", pageSize=" + pageSize +
                ", name='" + name + '\'' +
                ", repayAvail=" + repayAvail +
                ", batterys=" + batterys +
                ", doorEnable=" + doorEnable +
                ", onlineStatus=" + onlineStatus +
                ", province='" + province + '\'' +
                ", city='" + city + '\'' +
                ", area='" + area + '\'' +
                ", volumeDiff=" + volumeDiff +
                '}';
    }
}
