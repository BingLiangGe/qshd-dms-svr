package com.gizwits.lease.dms.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.api.SmsApi;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.utils.*;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.dms.dao.DmsUserMapper;
import com.gizwits.lease.dms.service.IDmsBdAppUservice;
import com.gizwits.lease.dms.service.IDmsUserService;
import com.gizwits.lease.dms.user.entity.DmsUser;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.util.HttpUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tomcat.util.net.TLSClientHelloExtractor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.net.URLEncoder;
import java.util.*;

/**
 * @Classname DmsBdAppUserviceImpl
 * @Description DmsAPP小程序服务接口实现类
 * @Date 2020/5/27 20:26
 * @Created by geliangbin
 */
@Service
public class DmsBdAppUserviceImpl extends ServiceImpl<DmsUserMapper, DmsUser> implements IDmsBdAppUservice {

    public static final Log logger = LogFactory.getLog(DmsBdAppUserviceImpl.class);

    @Autowired
    IDmsUserService dmsUserService;

    @Autowired
    RedisService redisService;

    /**
     * 短信验证码发送
     *
     * @param mobile
     * @return
     */
    @Override
    public Boolean sendMsgCode(String mobile) {

        if (mobile == null || "".equals(mobile) || StringUtils.isBlank(mobile)) {
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_NOT_NULL);
        }

       /* if (!PhoneNumberUtil.isPhone(mobile)) {
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_ILLEGAL);
        }
       */

        DmsUser user = dmsUserService.getUserByMobile(mobile);

        if(Objects.isNull(user)){
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }

        int code = ValidateCodeUtil.getRandomNumber(100000, 999999);

        logger.info("发送短信验证码,mobile=" + mobile + "验证码=" + code);
        //调用发送短信API
        //构建参数值
        List<String> phone = new ArrayList<String>();
        phone.add(mobile);
        List<String> parm = new ArrayList<String>();
        parm.add(String.valueOf(code));
        Map<String, Object> paramsMap = new HashMap<>();

        String url = SysConfigUtils.get(CommonSystemConfig.class).getMessageServer();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("type", 1);
        jsonObject.put("mobileList", phone);
        jsonObject.put("params", parm);
        jsonObject.put("source", "dmsAppLogin");
        boolean flag = false;
        try {
            String resultInfo = HttpUtils.sendPost(url, jsonObject.toJSONString());
            JSONObject object = JSONObject.parseObject(resultInfo);
            if (object.containsKey("code")) {
                String code1 = (String) object.get("code");
                if (Objects.nonNull(code) && Objects.equals(code1, "0")) {
                    flag = true;
                    logger.info("发送短信,mobile=" + mobile + "短息报文=" + resultInfo);
                    //缓存验证码到redis
                    redisService.cacheBindMessageCode(mobile, String.valueOf(code), (long) (10 * 60));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return flag;
    }


    /**
     * 手机号与验证码登录
     *
     * @param mobile
     * @param code
     * @return
     */
    @Override
    public Boolean loginByMobileAndValidateCode(String mobile, String code) throws Exception {

        if ("".equals(mobile) ||mobile == null|| StringUtils.isBlank(mobile)) {
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_NOT_NULL);
        }
        if (!PhoneNumberUtil.isPhone(mobile)) {
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_ILLEGAL);
        }

        DmsUser user = dmsUserService.getUserByMobile(mobile);
        if (user.getMobile() == null) {
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_NOT_ADD);
        }

        String msgCode = redisService.getBindMessageCode(mobile);
        if (!code.equals(msgCode) || "".equals(msgCode) || StringUtils.isBlank(msgCode)) {
            LeaseException.throwSystemException(LeaseExceEnums.MOBILE_CODE_ERROR_OR_EXPIRE);
        }

        if (code.equals(msgCode)) {
            return true;
        }
        return false;
    }
}
