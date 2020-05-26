package com.gizwits.lease.app.web;

import com.alibaba.fastjson.JSONObject;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.cabinet.service.CabinetPasswordService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.dms.device.dto.BatteryInOutCabinetResultDto;
import com.gizwits.lease.dms.dto.DeviceDto;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;

/**
 * @BelongsProject: dms
 * @BelongsPackage: com.qshd.dms.controller
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-05 17:51
 * @Description: ${Description}
 */
@RestController
@RequestMapping("/dms/device/cabinet")
@EnableSwagger2
@Api(description = "换电柜请求接口")
public class DeviceCabinetController extends BaseController {

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private CabinetPasswordService cabinetPasswordService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "放电取电结果上报", notes = "放电结果上报", consumes = "application/json")
    @PostMapping("/reportBatResult")
    public ResponseObject reportChangeResult(@RequestBody @Valid RequestObject<BatteryInOutCabinetResultDto> requestObject) {
        return  success(deviceService.reportBatteryInOutCabinetResult(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "小程序轮询验证放电或者取电是否成功", notes = "小程序轮询验证放电或者取电是否成功", consumes = "application/json")
    @PostMapping("/verificationDischarge")
    public ResponseObject verificationDischarge(@RequestBody @Valid RequestObject<DeviceDto> requestObject) {
        return  success(deviceService.verificationDischarge(requestObject.getData()));
    }

    @ApiOperation(value = "BD小程序请求柜子登陆密码，传参柜子的sno", notes = "BD小程序请求柜子登陆密码，传参柜子的sno")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/getCabinetLoginPassword", method = RequestMethod.POST)
    public @ResponseBody ResponseObject<JSONObject> getCabinetPassword(@RequestBody @Valid RequestObject<String> requestObject) {
        JSONObject jsonObject = cabinetPasswordService.getCabinetLoginPassword2 (requestObject.getData());
        return success(jsonObject);
    }

    @ApiOperation(value = "BD小程序完成巡检，传参柜子的sno", notes = "BD小程序完成巡检，传参柜子的sno")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/getCabinetLoginPasswordFinish", method = RequestMethod.POST)
    public @ResponseBody ResponseObject<String> getCabinetLoginPasswordFinish(@RequestBody @Valid RequestObject<JSONObject> requestObject) {
        cabinetPasswordService.getCabinetLoginPasswordFinish (requestObject.getData());
        return success();
    }





}
