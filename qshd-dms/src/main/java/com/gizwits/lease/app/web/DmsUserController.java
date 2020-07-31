package com.gizwits.lease.app.web;



import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.dms.service.IDmsUserService;
import com.gizwits.lease.station.dto.StationTokenDto;
import com.gizwits.lease.user.dto.TokenDto;
import com.gizwits.lease.user.dto.UserLoginDto;
import com.gizwits.lease.user.dto.UserLoginDto2;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;

/**
 * <p>
 * 用户表,不要前缀,因为用户模块计划抽象成通用功能 前端控制器
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-04
 */
@RestController
@RequestMapping("/dms/app/user")
@EnableSwagger2
@Api(description = "微信app 请求接口")
public class DmsUserController extends BaseController {

    @Autowired
    IDmsUserService dmsUserSysService;

    Logger logger = LoggerFactory.getLogger(DmsUserController.class);

    @ApiOperation(value = "用户登录", notes = "用户登录",consumes = "application/json")
    @RequestMapping(value = "/login",method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject<TokenDto> login(@RequestBody @Valid RequestObject<UserLoginDto> requestObject ){
        return success(dmsUserSysService.login(requestObject.getData()));
    }

    @ApiOperation(value = "根据手机号与验证码进行登录", notes = "根据手机号与验证码进行登录",consumes = "application/json")
    @RequestMapping(value = "/loginByMobileAndCode",method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject<TokenDto> loginByMobileAndCode(@RequestBody @Valid RequestObject<UserLoginDto2> requestObject ){
        return success(dmsUserSysService.loginByMobileAndCode(requestObject.getData()));
    }

    @ApiOperation(value = "用户根据openid登录", notes = "用户根据openid登录",consumes = "application/json")
    @RequestMapping(value = "/login/auto",method = RequestMethod.POST)
    public @ResponseBody ResponseObject<TokenDto> loginByOpenid(@RequestBody @Valid RequestObject<String> requestObject ){
        String code = requestObject.getData();
        TokenDto tokenDto = dmsUserSysService.loginByOpenid(code);
        return success(tokenDto);
    }

    @ApiOperation(value = "用户解除绑定", notes = "用户解除绑定",consumes = "application/json")
    @RequestMapping(value = "/login/unbind",method = RequestMethod.POST)
    public @ResponseBody
    ResponseObject<Object> unbind(@RequestBody @Valid RequestObject<UserLoginDto2> requestObject ){
        return success(dmsUserSysService.unbind(requestObject.getData()));
    }

}

