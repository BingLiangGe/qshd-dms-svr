package com.gizwits.lease.user.dto;

import com.gizwits.boot.validators.Mobile;

import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotBlank;

import java.io.Serializable;

import javax.validation.constraints.Pattern;

/**
 * 微信用户登录Dto
 * Created by yinhui on 2017/8/11.
 */
public class UserLoginDto implements Serializable{
    @NotBlank(message ="请输入手机号码!")
    private String mobile ;
    @NotBlank(message ="请输入密码!")
    @Pattern(regexp = "^[0-9a-zA-Z\\-_%`~!@#\\u0024\\u005E&\\u002A\\u0028\\u0029\\u002B=]+$", message = "参数格式错误")
    @Length(min = 6, max = 18)
    private String password ;

    private String openid; //最好不要前端传openid到后台，不安全！后面修改掉
    /** 登录的code，后端取openid */
    private String code;

    public String getOpenid() {
        return openid;
    }

    public void setOpenid(String openid) {
        this.openid = openid;
    }

    public String getMobile() {return mobile;}

    public void setMobile(String mobile) {this.mobile = mobile;}

    public String getPassword() {return password;}

    public void setPassword(String password) {this.password = password;}

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
