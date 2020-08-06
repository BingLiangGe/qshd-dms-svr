package com.gizwits.lease.device.entity.dto;

import com.gizwits.lease.boliwei.BoliweiCtrlDoorStateRParam;
import com.gizwits.lease.device.entity.DeviceImage;
import com.gizwits.lease.device.entity.DeviceLaunchArea;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author Micheal.chen
 * @date 2018-10-25
 */
public class DeviceExtCabinetDoorDto {

	/**
	 * 电池柜设备序列号
	 */
	private String cabinetSno;

	/**
	 * 柜子mac 地址
	 */
	private String mac;
	/**
	 * 门编号
	 */
	private Integer serial;

	/**
	 * 0=启用，1=禁用，2=整柜禁用, 3=整柜启用,当ctrl_type为2和3时可不发doors内容
	 */
	private Integer ctrlType;
	// 禁用并断充判断   0 开启充电且解除禁用   1 禁用且断充
	private Integer chargeCtrlType;

	private List<BoliweiCtrlDoorStateRParam.Doors> doors;


	/**
	 * 状态，0：正常，1：故障
	 */
	private Integer status;
	/**
	 * 是否有电池，1：有，0：没有
	 */
	private Integer isBatteryInside;
	/**
	 * 单元仓门锁状态   0=已关上    1=已打开
	 */
	private Integer doorLock;
	/**
	 * 电池锁状态       0=已锁上    1=已打开
	 */
	private Integer batteryLock;
	/**
	 * 行程开关锁状态   0=已锁上    1=已打开
	 */
	private Integer strokeLock;

	@ApiModelProperty("电池条码")
	private String barCode;

	private Integer power;

	/**
	 * 原因
	 * 禁用或者启用
	 */
	private String reason;

	/**
	 * 设备序列号
	 */
	private String sno;

	/**
	 * 柜子名称
	 */
	private String name;

	/**
	 * 操作人
	 */
	private String userName;

	/**
	 * 禁用的状态：0启用，1禁用
	 */
	private Integer doorEnable;

	private Integer charge;//充电状态 0 = 无充电 1 = 充电中

	private Integer chargeEnable;//单元仓充电使能状态 0 = 充电功能能关闭 1 = 充电功能开启


	/**
	 * 仓门版本号
	 */
	private String cabinet_door_version;

	private DeviceLaunchArea deviceLaunchArea;

	/**
	 * 柜子图片url
	 */
	private List<DeviceImage> imgs;

	private Boolean empty;   //是否空仓  true 空仓，false 非空仓

	/**
	 *最大电池压差
	 */
	private Integer volumeDiff;

	/**是否突变*/
	private Boolean ifSuddenChange;


	public String getCabinetSno() {
		return cabinetSno;
	}

	public void setCabinetSno(String cabinetSno) {
		this.cabinetSno = cabinetSno;
	}

	public String getMac() {
		return mac;
	}

	public void setMac(String mac) {
		this.mac = mac;
	}

	public Integer getSerial() {
		return serial;
	}

	public void setSerial(Integer serial) {
		this.serial = serial;
	}

	public Integer getCtrlType() {
		return ctrlType;
	}

	public void setCtrlType(Integer ctrlType) {
		this.ctrlType = ctrlType;
	}

	public Integer getChargeCtrlType() {
		return chargeCtrlType;
	}

	public void setChargeCtrlType(Integer chargeCtrlType) {
		this.chargeCtrlType = chargeCtrlType;
	}

	public List<BoliweiCtrlDoorStateRParam.Doors> getDoors() {
		return doors;
	}

	public void setDoors(List<BoliweiCtrlDoorStateRParam.Doors> doors) {
		this.doors = doors;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Integer getIsBatteryInside() {
		return isBatteryInside;
	}

	public void setIsBatteryInside(Integer isBatteryInside) {
		this.isBatteryInside = isBatteryInside;
	}

	public Integer getDoorLock() {
		return doorLock;
	}

	public void setDoorLock(Integer doorLock) {
		this.doorLock = doorLock;
	}

	public Integer getBatteryLock() {
		return batteryLock;
	}

	public void setBatteryLock(Integer batteryLock) {
		this.batteryLock = batteryLock;
	}

	public Integer getStrokeLock() {
		return strokeLock;
	}

	public void setStrokeLock(Integer strokeLock) {
		this.strokeLock = strokeLock;
	}

	public String getBarCode() {
		return barCode;
	}

	public void setBarCode(String barCode) {
		this.barCode = barCode;
	}

	public Integer getPower() {
		return power;
	}

	public void setPower(Integer power) {
		this.power = power;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public String getSno() {
		return sno;
	}

	public void setSno(String sno) {
		this.sno = sno;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public Integer getDoorEnable() {
		return doorEnable;
	}

	public void setDoorEnable(Integer doorEnable) {
		this.doorEnable = doorEnable;
	}

	public Integer getCharge() {
		return charge;
	}

	public void setCharge(Integer charge) {
		this.charge = charge;
	}

	public Integer getChargeEnable() {
		return chargeEnable;
	}

	public void setChargeEnable(Integer chargeEnable) {
		this.chargeEnable = chargeEnable;
	}

	public String getCabinet_door_version() {
		return cabinet_door_version;
	}

	public void setCabinet_door_version(String cabinet_door_version) {
		this.cabinet_door_version = cabinet_door_version;
	}

	public DeviceLaunchArea getDeviceLaunchArea() {
		return deviceLaunchArea;
	}

	public void setDeviceLaunchArea(DeviceLaunchArea deviceLaunchArea) {
		this.deviceLaunchArea = deviceLaunchArea;
	}

	public List<DeviceImage> getImgs() {
		return imgs;
	}

	public void setImgs(List<DeviceImage> imgs) {
		this.imgs = imgs;
	}

	public Boolean getEmpty() {
		return empty;
	}

	public void setEmpty(Boolean empty) {
		this.empty = empty;
	}

	public Integer getVolumeDiff() {
		return volumeDiff;
	}

	public void setVolumeDiff(Integer volumeDiff) {
		this.volumeDiff = volumeDiff;
	}

	public Boolean getIfSuddenChange() {
		return ifSuddenChange;
	}

	public void setIfSuddenChange(Boolean ifSuddenChange) {
		this.ifSuddenChange = ifSuddenChange;
	}
}
