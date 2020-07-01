package com.gizwits.lease.dms.service;

import com.baomidou.mybatisplus.service.IService;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.dms.user.entity.DmsUser;
import com.gizwits.lease.user.dto.TokenDto;
import com.gizwits.lease.user.dto.UserLoginDto;
import io.swagger.models.auth.In;

/**
 * 类名称:IDmsBdAppUservice
 * 类描述:BD APP小程序服务助手
 * 创建人:123
 * 创建时间:2020/5/27 20:23
 * Version 1.0
 */
public interface IDmsBdAppUservice extends IService<DmsUser> {

    /**
     * 短信验证码发送
     * @param mobile
     * @return
     */
    Boolean sendMsgCode(String mobile) throws Exception;


    /**
     * 校验验证码
     * @param mobile
     * @param code
     * @return
     */
    Boolean loginByMobileAndValidateCode(String mobile, String code) throws Exception;

}