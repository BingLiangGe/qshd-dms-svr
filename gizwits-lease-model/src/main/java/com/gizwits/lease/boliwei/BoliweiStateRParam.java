package com.gizwits.lease.boliwei;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;


public class BoliweiStateRParam {

	//总电量，单位：kwh
	private BigDecimal energy;
	//可借用数量
	private Integer borrow_avail;
	//可还数量
	private Integer repay_avail;
	// 充电柜状态：
	// fault -> 故障,
	// disable -> 停用,
	// normal -> 正常
	private String status;
	//各柜门状态
	private List<Door> doors;


	public static class Door{
		// 序号
		private Integer index;
		// 工作状态：
		// fault -> 故障,
		// normal -> 正常
		private String status;
		// 门锁状态:
		// open -> 门锁打开
		// close -> 门锁锁上
		private String d_locker;
		// 柜门内电池的sn
		// 若无电池，值为“null”
		private String sn;
		// 电池锁状态：
		// open -> 电池锁打开
		// close -> 电池锁锁上
		private String b_locker;
		// 电池电压, 单位：V
		private BigDecimal vol;
		// 电池容量, 单位：mAh
		private BigDecimal cap;
		// 电池剩余电量, 单位: %
		private BigDecimal energy_left;

		private Integer banstat; //禁用状态 0 = 启用 1 = 禁用
		//充电状态 0 = 无充电 1 = 充电中
		private Integer charge;

		private Integer charge_en;//单元仓充电使能状态 0 = 充电功能能关闭 1 = 充电功能开启

		private String box_ver ;// 1.x 单元仓版本号

		private Integer battery_lock;//电池锁状态    0=已锁上    1=已打开
		private Integer stroke_lock;//行程开关锁状态  0=已锁上    1=已打开
		private Integer door_lock;//单元仓门锁状态    0=已关上    1=已打开
		/**
		 * 电池压差 单位mV
		 */
		private Integer volume_diff;

		/**
		 * true 表示当前正常活跃状态  false 表示掉仓，或者仓门已挂
		 */
		private Boolean if_active;

		/**
		 * true 表示行程开关关闭  false 行程开关打开
		 */
		private Boolean if_switch_close;

		/**
		 * true因为接解硬件仓门突变、有电池到无电池情况
		 */
		private Boolean if_sudden_change;

		public Integer getIndex() {
			return index;
		}

		public void setIndex(Integer index) {
			this.index = index;
		}

		public String getStatus() {
			return status;
		}

		public void setStatus(String status) {
			this.status = status;
		}

		public String getD_locker() {
			return d_locker;
		}

		public void setD_locker(String d_locker) {
			this.d_locker = d_locker;
		}

		public String getSn() {
			return sn;
		}

		public void setSn(String sn) {
			this.sn = sn;
		}

		public String getB_locker() {
			return b_locker;
		}

		public void setB_locker(String b_locker) {
			this.b_locker = b_locker;
		}

		public BigDecimal getVol() {
			return vol;
		}

		public void setVol(BigDecimal vol) {
			this.vol = vol;
		}

		public BigDecimal getCap() {
			return cap;
		}

		public void setCap(BigDecimal cap) {
			this.cap = cap;
		}

		public BigDecimal getEnergy_left() {
			return energy_left;
		}

		public void setEnergy_left(BigDecimal energy_left) {
			this.energy_left = energy_left;
		}

		public Integer getBanstat() {
			return banstat;
		}

		public void setBanstat(Integer banstat) {
			this.banstat = banstat;
		}

		public Integer getCharge() {
			return charge;
		}

		public void setCharge(Integer charge) {
			this.charge = charge;
		}

		public Integer getCharge_en() {
			return charge_en;
		}

		public void setCharge_en(Integer charge_en) {
			this.charge_en = charge_en;
		}

		public String getBox_ver() {
			return box_ver;
		}

		public void setBox_ver(String box_ver) {
			this.box_ver = box_ver;
		}

		public Integer getBattery_lock() {
			return battery_lock;
		}

		public void setBattery_lock(Integer battery_lock) {
			this.battery_lock = battery_lock;
		}

		public Integer getStroke_lock() {
			return stroke_lock;
		}

		public void setStroke_lock(Integer stroke_lock) {
			this.stroke_lock = stroke_lock;
		}

		public Integer getDoor_lock() {
			return door_lock;
		}

		public void setDoor_lock(Integer door_lock) {
			this.door_lock = door_lock;
		}

		public Boolean getIf_active() {
			return if_active;
		}

		public void setIf_active(Boolean if_active) {
			this.if_active = if_active;
		}

		public Boolean getIf_switch_close() {
			return if_switch_close;
		}

		public void setIf_switch_close(Boolean if_switch_close) {
			this.if_switch_close = if_switch_close;
		}

		public Integer getVolume_diff() {
			return volume_diff;
		}

		public void setVolume_diff(Integer volume_diff) {
			this.volume_diff = volume_diff;
		}

		public Boolean getIf_sudden_change() {
			return if_sudden_change;
		}

		public void setIf_sudden_change(Boolean if_sudden_change) {
			this.if_sudden_change = if_sudden_change;
		}
	}

	public BigDecimal getEnergy() {
		return energy;
	}

	public void setEnergy(BigDecimal energy) {
		this.energy = energy;
	}

	public Integer getBorrow_avail() {
		return borrow_avail;
	}

	public void setBorrow_avail(Integer borrow_avail) {
		this.borrow_avail = borrow_avail;
	}

	public Integer getRepay_avail() {
		return repay_avail;
	}

	public void setRepay_avail(Integer repay_avail) {
		this.repay_avail = repay_avail;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public List<Door> getDoors() {
		return doors;
	}

	public void setDoors(List<Door> doors) {
		this.doors = doors;
	}
}
