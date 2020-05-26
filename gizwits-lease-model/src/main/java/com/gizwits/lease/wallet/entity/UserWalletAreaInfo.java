package com.gizwits.lease.wallet.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gizwits.lease.packages.dto.TimePackageOrderList;
import com.gizwits.lease.packages.dto.UserTimePackageInfo;
import com.gizwits.lease.packages.entity.TimePackageOrder;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public class UserWalletAreaInfo {
	//省份
	private String province;
	//城市
	private String city;
	//押金金额
	private BigDecimal deposit;
	//押金支付年限  默认
	private Integer depositPayYear = 0;
	//月卡有效期
	private Date packageValidTime;

	private Date ctime;
/*
	List<UserTimePackageInfo> timePackageOrderList;*/

    /**
     * 自费押金
     */
    private Double ownDeposit;

	/**
	 * 用户绑定企业ID
	 */
	private Integer companyId;
	/**
	 * 用户绑定企业名称
	 */
	private String companyName;
	/**
	 * 是否自费押金
	 */
//	private String userlevername;

	/** 标识月卡是否冻结，0 未冻结 1 冻结 */
	private Integer isBlocked;
	/** 是否到月卡冻结功能开放的时段 */
	private boolean flag;

	/** 是否自动解冻 */
//	private boolean blockedValid;

	/** 同一地区月卡列表 */
	private List<TimePackageOrderList> userTimePackageOrderList;

	/** 月卡的剩余天数 */
	private Integer day;

    /**
     * 剩余 xx小时xx分钟
     */
    private String hourAndMinute;

    /**
     * 有效卡数量，给小程序标识是否有卡
     */
    private Integer card;

	/**
	 * 服务类型 0 单电  1 双电
	 */
	private Integer serviceType=0;

	/**
	 * 是否免押  0 不免押金  1 免押金
	 */
	private Integer free;

	public String getHourAndMinute() {
        return hourAndMinute;
    }

    public void setHourAndMinute(String hourAndMinute) {
        this.hourAndMinute = hourAndMinute;
    }

    public Integer getDay() {
        return day;
    }

    public void setDay(Integer day) {
        this.day = day;
    }

    public Integer getCard() {
        return card;
    }

    public void setCard(Integer card) {
        this.card = card;
    }

  /*  public List<UserTimePackageInfo> getTimePackageOrderList() {
		return timePackageOrderList;
	}

	public void setTimePackageOrderList(List<UserTimePackageInfo> timePackageOrderList) {
		this.timePackageOrderList = timePackageOrderList;
	}
*/
	public List<TimePackageOrderList> getUserTimePackageOrderList() {
		return userTimePackageOrderList;
	}

	public void setUserTimePackageOrderList(List<TimePackageOrderList> userTimePackageOrderList) {
		this.userTimePackageOrderList = userTimePackageOrderList;
	}

	public boolean isFlag() {
		return flag;
	}

	public void setFlag(boolean flag) {
		this.flag = flag;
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

	public BigDecimal getDeposit() {
		return deposit;
	}

	public void setDeposit(BigDecimal deposit) {
		this.deposit = deposit;
	}

	public Date getPackageValidTime() {
		return packageValidTime;
	}

	public void setPackageValidTime(Date packageValidTime) {
		this.packageValidTime = packageValidTime;
	}

	public Integer getCompanyId() {
		return companyId;
	}

	public void setCompanyId(Integer companyId) {
		this.companyId = companyId;
	}

	public String getCompanyName() {
		return companyName;
	}

	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}

	public Integer getIsBlocked() {
		return isBlocked;
	}

    public void setIsBlocked(Integer isBlocked) {
        this.isBlocked = isBlocked;
    }

    public Double getOwnDeposit() {
        return ownDeposit;
    }

    public void setOwnDeposit(Double ownDeposit) {
        this.ownDeposit = ownDeposit;
    }

	public Date getCtime() {
		return ctime;
	}

	public void setCtime(Date ctime) {
		this.ctime = ctime;
	}

	public Integer getServiceType() {
		return serviceType;
	}

	public void setServiceType(Integer serviceType) {
		this.serviceType = serviceType;
	}

	public Integer getFree() {
		return free;
	}

	public void setFree(Integer free) {
		this.free = free;
	}

	public Integer getDepositPayYear() {
		return depositPayYear;
	}

	public void setDepositPayYear(Integer depositPayYear) {
		this.depositPayYear = depositPayYear;
	}
}
