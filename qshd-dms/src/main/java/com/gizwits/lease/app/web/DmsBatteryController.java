package com.gizwits.lease.app.web;


import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.cabinet.service.CabinetPasswordService;
import com.gizwits.lease.common.version.DefaultVersion;
import com.gizwits.lease.device.battery.dto.CabinetReportBatDto;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.dms.device.dto.BatteryForQueryDto;
import com.gizwits.lease.dms.device.dto.MyBatteryQueryDto;
import com.gizwits.lease.dms.device.entity.DmsBattery;
import com.gizwits.lease.dms.dto.BatteryListDto;
import com.gizwits.lease.dms.dto.DeviceDto;
import com.gizwits.lease.dms.dto.DmsDBUserDto;
import com.gizwits.lease.dms.service.IDmsBatteryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;
import javax.validation.Valid;

/**
 * <p>
 * dms电池设备表 前端控制器
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-10
 */
@RestController
@RequestMapping("/dms/app/dmsBattery")
@EnableSwagger2
@Api(description = "小程序电池请求接口")
public class DmsBatteryController extends BaseController {

    Logger logger = LoggerFactory.getLogger(DmsBatteryController.class);

    @Autowired
    private IDmsBatteryService dmsBatteryService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private CabinetPasswordService cabinetPasswordService;

    @ApiOperation("用户领取电池")
    @RequestMapping(value = "/getBat", method = RequestMethod.POST)
    public ResponseObject getBat(@RequestBody RequestObject<DeviceDto> requestObject) {
        return success(dmsBatteryService.getBat(requestObject.getData()));
    }

    @ApiOperation("电池信息更新")
    @RequestMapping(value = "/update" ,method = RequestMethod.POST)
    public ResponseObject batteryDevice(@RequestBody RequestObject<CabinetReportBatDto> requestObject){
        dmsBatteryService.updateBatteryStatus(requestObject.getData());
        return  success();
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "获取当前柜子仓门数", notes = "获取当前柜子仓门数", consumes = "application/json")
    @PostMapping("/getDoor")
    public ResponseObject getDoor(@RequestBody @Valid RequestObject<DeviceDto> requestObject) {
        return  success(deviceService.getDoor(requestObject.getData()));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "小程序开仓", notes = "小程序开仓,ctrlType1:开空仓2:开有电池的仓", consumes = "application/json")
    @PostMapping("/openCabinet")
    public ResponseObject openCabinet(@RequestBody @Valid RequestObject<DeviceDto> requestObject) {
        return  success(deviceService.openCabinet(requestObject.getData()));
    }

//    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
//    @ApiOperation(value = "查看仓门是否禁用", notes = "查看仓门是否禁用", consumes = "application/json")
//    @PostMapping("/doorInspection")
//    public ResponseObject doorInspection(@RequestBody @Valid RequestObject<DeviceDto> requestObject) {
//        return  success(deviceService.doorInspection(requestObject.getData()));
//    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "小程获取异常电池", notes = "柜子上报过来barCode为空的异常电池列表", consumes = "application/json")
    @RequestMapping(value = "/findCodeByNull",method = RequestMethod.POST)
    public ResponseObject findCodeByNull() {
        return  success(dmsBatteryService.findCodeByNull());
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "更新上报记录bar_code", notes = "更新上报记录", consumes = "application/json")
    @RequestMapping(value = "/updatebarCode",method = RequestMethod.POST)
    public ResponseObject updatebarCode(@RequestBody @Valid RequestObject<BatteryListDto> requestObject) {
        return  success(dmsBatteryService.updatebarCode(requestObject.getData()));
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "我的领用电池列表", notes = "我的领用电池列表", consumes = "application/json")
    @RequestMapping(value = "/myBattery",method = RequestMethod.POST)
    public ResponseObject myBattery(@RequestBody @Valid RequestObject<Pageable<BatteryForQueryDto>> requestObject) {
        return  success(dmsBatteryService.myBattery(requestObject.getData()));
    }

    /*@ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "我的电池barCode为null,用户更新电池barCode", notes = "我的电池barCode为null,用户更新电池barCode", consumes = "application/json")
    @RequestMapping(value = "/updateNullBarCode",method = RequestMethod.POST)
    public ResponseObject updateNullBarCode(@RequestBody @Valid RequestObject<DeviceDto> requestObject) {
    
	    return  success(dmsBatteryService.updatebarCode(requestObject.getData()));

    }*/


    @ApiOperation(value = "App请求柜子登陆密码，传参柜子的sno", notes = "App请求柜子登陆密码，传参柜子的sno")
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @RequestMapping(value = "/getCabinetLoginPassword", method = RequestMethod.POST)
    @DefaultVersion
    public
    @ResponseBody
    ResponseObject<String> getCabinetPassword(@RequestBody @Valid RequestObject<String> requestObject) {
        String password = cabinetPasswordService.getCabinetLoginPassword (requestObject.getData());
        return success(password);
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "我的电池列表", notes = "我的电池列表，包括补充、返修", consumes = "application/json")
    @RequestMapping(value = "/myallbattery",method = RequestMethod.POST)
    public ResponseObject myAllBattery(@RequestBody @Valid RequestObject<Pageable<MyBatteryQueryDto>> requestObject) {
        return  success(dmsBatteryService.myAllBattery(requestObject.getData()));
    }

}

