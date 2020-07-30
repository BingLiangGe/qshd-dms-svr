package com.gizwits.lease.user.dto;

import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.Pattern;
import java.io.Serializable;

/**
 * 微信用户登录Dto
 * Created by yinhui on 2017/8/11.
 */
public class UserLoginDto2 implements Serializable{
    private String mobile ;

    private String openid; //最好不要前端传openid到后台，不安全！后面修改掉
    /** 登录的code，后端取openid */
    private String code;

    /**手机验证码code*/
    private String mobileCode;

    public String getOpenid() {
        return openid;
    }

    public void setOpenid(String openid) {
        this.openid = openid;
    }

    public String getMobile() {return mobile;}

    public void setMobile(String mobile) {this.mobile = mobile;}

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMobileCode() {
        return mobileCode;
    }

    public void setMobileCode(String mobileCode) {
        this.mobileCode = mobileCode;
    }
}
