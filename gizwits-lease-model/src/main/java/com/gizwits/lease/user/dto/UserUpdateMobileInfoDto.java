package com.gizwits.lease.user.dto;

import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

/**
 * Created by GaGi on 2017/8/18.
 */
@Data
public class UserUpdateMobileInfoDto {

    /**
     * 设备品牌
     */
    private String mBrand;
    /**
     * 设备型号
     */
    private String mModel;
    /**
     * 系统版本
     */
    private String mSystemVersion;
    /**
     * 微信版本号
     */
    private String mWxVersion;
    /**
     * 设备像素比
     */
    private String mPixelRatio;
    /**
     * 屏幕分辨率
     */
    private String mScreen;
    /**
     * 设备性能等级（仅Android小游戏）。取值为：-2 或 0（该设备无法运行小游戏），-1（性能未知），>=1（设备性能值，该值越高，设备性能越好，目前最高不到50）
     */
    private String mBenchmarkLevel;
    /**
     * 地理位置的系统开关
     */
    private String mLocationEnabled;
    /**
     * 允许微信使用定位的开关
     */
    private String mLocationAuthorized;
}
