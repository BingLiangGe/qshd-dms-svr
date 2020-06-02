package com.gizwits.lease.app.web;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.dms.service.IDmsBdAppUservice;
import com.gizwits.lease.dms.service.IDmsUserService;
import com.gizwits.lease.user.dto.TokenDto;
import com.gizwits.lease.user.dto.UserLoginDto;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;

/**
 * @author geliangbin
 * @Classname DmsBdAppUserLoginController
 * @Description BD运营小程序用户短信验证码登录接口
 * @Date 2020/5/27 17:10
 * @Created by gelaingbin
 */

@RestController
@RequestMapping("/dms/app/user/")
@EnableSwagger2
public class DmsBdAppUserLoginController extends BaseController {

    @Autowired
    IDmsBdAppUservice dmsBdAppUservice;

    @ApiOperation(value = "发送短信验证码", notes = "发送短信验证码",consumes = "application/json")
    @RequestMapping(value = "/sendMsgCode",method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject sendMsgCode(@RequestParam (value = "mobile",required = true) String mobile ) throws Exception {
        return success(dmsBdAppUservice.sendMsgCode(mobile));
    }


    @ApiOperation(value = "手机+验证码登录", notes = "手机+验证码登录",consumes = "application/json")
    @RequestMapping(value = "/loginByMobileAndValidateCode",method = RequestMethod.POST)
    public @ResponseBody
     ResponseObject loginByMobileAndValidateCode(@RequestParam (value = "mobile",required = true) String mobile,
                                       @RequestParam (value="code",required = true) String code) throws Exception {
        return success(dmsBdAppUservice.loginByMobileAndValidateCode(mobile,code));
    }
}


