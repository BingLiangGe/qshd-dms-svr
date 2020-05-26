package com.gizwits.lease.app.web;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetDoorQueryDto;
import com.gizwits.lease.device.service.DeviceExtCabinetDoorService;
import com.gizwits.lease.dms.device.dto.BatteryForQueryDto;
import com.gizwits.lease.dms.device.dto.DmsUserBindCabinetDto;
import com.gizwits.lease.dms.service.IDmsUserBindCabinetService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;

/**
 * <p>
 *  站点
 * </p>
 *
 * @author CH.Wang
 * @since 2019-11-19
 */
@RestController
@RequestMapping("/dms/app/cabinet")
@EnableSwagger2
@Api(description = "微信app 请求接口")
public class DmsUserBindCabinetController extends BaseController {

    @Autowired
    private IDmsUserBindCabinetService userBindCabinetService;

    @Autowired
    private DeviceExtCabinetDoorService deviceExtCabinetDoorService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "我的绑定站点列表", notes = "我的绑定站点列表", consumes = "application/json")
    @RequestMapping(value = "/myCabinet",method = RequestMethod.POST)
    public ResponseObject myCabinet(@RequestBody @Valid RequestObject<Pageable<DmsUserBindCabinetDto>> requestObject) {
        Pageable<DmsUserBindCabinetDto> dmsUserBindCabinetDto = requestObject.getData();
        return  success(userBindCabinetService.myCabinet(dmsUserBindCabinetDto));
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "柜门列表", consumes = "application/json")
    @PostMapping("/doors")
    public ResponseObject listDoors(@RequestBody @Valid RequestObject<Pageable<DeviceExtCabinetDoorQueryDto>> requestObject) {
        return success(deviceExtCabinetDoorService.list(requestObject.getData()));
    }

}
