package com.gizwits.lease.backend.web;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.device.dto.*;
import com.gizwits.lease.dms.device.entity.DmsBatchList;
import com.gizwits.lease.dms.device.entity.DmsBatteryLifeRecord;
import com.gizwits.lease.dms.device.entity.DmsReceive;
import com.gizwits.lease.dms.dto.RecordDto;
import com.gizwits.lease.dms.service.IDmsBatchListService;
import com.gizwits.lease.dms.service.IDmsBatteryLifeRecordService;
import com.gizwits.lease.dms.service.IDmsBatteryService;
import com.gizwits.lease.dms.service.IDmsReceiveService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/dms/backend/receive")
@EnableSwagger2
@Api(description = "入库管理")
public class ReceiveController extends BaseController {

    @Autowired
    IDmsReceiveService dmsReceiveService;

    @Autowired
    IDmsBatteryService dmsBatteryService;

    @Autowired
    IDmsBatteryLifeRecordService dmsBatteryLifeRecordService;

    @Autowired
    IDmsBatchListService dmsBatchListService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "分页查询", notes = "分页查询", consumes = "application/json")
    @RequestMapping(value = "/page" ,method = RequestMethod.POST)
    public ResponseObject<Page<DmsReceiveReturnDto>> planListPage(@RequestBody @Valid RequestObject<Pageable<DmsReceiveQueryDto>> requestObject) {
        Pageable<DmsReceiveQueryDto> pageableQueryDto = requestObject.getData();
        return success(dmsReceiveService.pageList(pageableQueryDto));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "修改", notes = "修改", consumes = "application/json")
    @RequestMapping(value = "/update" ,method = RequestMethod.POST)
    public ResponseObject update(@RequestBody @Valid RequestObject<DmsReceive> requestObject) {
        DmsReceive dmsReceive = requestObject.getData();
        return success(dmsReceiveService.updateById(dmsReceive));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "首次入库", notes = "首次入库", consumes = "application/json")
    @RequestMapping(value = "/first" ,method = RequestMethod.POST)
    public ResponseObject<List<ScanBatteryResultDto>> first(@RequestBody @Valid RequestObject<ScanBatteryDto> requestObject) {
        ScanBatteryDto scanBatteryDto = requestObject.getData();
        return success(dmsBatteryService.first(scanBatteryDto));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "总仓返厂入库", notes = "总仓返厂入库", consumes = "application/json")
    @RequestMapping(value = "/totalRework" ,method = RequestMethod.POST)
    public ResponseObject<List<ScanBatteryResultDto>> totalRework(@RequestBody @Valid RequestObject<ScanBatteryDto> requestObject) {
        ScanBatteryDto scanBatteryDto = requestObject.getData();
        return success(dmsBatteryService.totalRework(scanBatteryDto));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "分仓返厂入库", notes = "分仓返厂入库", consumes = "application/json")
    @RequestMapping(value = "/subRepair" ,method = RequestMethod.POST)
    public ResponseObject<List<ScanBatteryResultDto>> subRepair(@RequestBody @Valid RequestObject<ScanBatteryDto> requestObject) {
        ScanBatteryDto scanBatteryDto = requestObject.getData();
        return success(dmsBatteryService.subRepair(scanBatteryDto));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "添加电池", notes = "添加电池", consumes = "application/json")
    @RequestMapping(value = "/addBattery" ,method = RequestMethod.POST)
    public ResponseObject<List<ScanBatteryResultDto>> addBattery(@RequestBody @Valid RequestObject<ScanBatteryDto> requestObject) {
        ScanBatteryDto scanBatteryDto = requestObject.getData();
        return success(dmsBatteryService.addBattery(scanBatteryDto));
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "确认入库", notes = "确认入库", consumes = "application/json")
    @RequestMapping(value = "/confirm" ,method = RequestMethod.POST)
    public ResponseObject<List<ScanBatteryResultDto>> confirm(@RequestBody @Valid RequestObject<ScanBatteryDto> requestObject) {
        ScanBatteryDto scanBatteryDto = requestObject.getData();
        return success(dmsBatteryService.confirm(scanBatteryDto));
    }









}
