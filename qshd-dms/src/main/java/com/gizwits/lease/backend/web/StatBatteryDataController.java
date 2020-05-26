package com.gizwits.lease.backend.web;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.common.version.DefaultVersion;
import com.gizwits.lease.common.version.Version;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.dms.dto.*;
import com.gizwits.lease.dms.service.DeviceBatteryService;
import com.gizwits.lease.manager.entity.Agent;
import com.gizwits.lease.manager.service.AgentService;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.report.service.DeviceHttpReportService;
import com.gizwits.lease.stat.dto.StatDeviceDto;
import com.gizwits.lease.stat.service.StatDeviceOrderWidgetService;
import com.gizwits.lease.stat.vo.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * dms首页数据看板数据统计表 前端控制器
 * </p>
 *
 * @author zsyx
 */
@EnableSwagger2
@Api(description = "设备看板，订单看板，告警设备看板")
@RestController
@RequestMapping("/dms/stat/StatBatteryData")
public class StatBatteryDataController extends BaseController {

    @Autowired
    private DeviceBatteryService deviceBatteryService;


    @ApiOperation(value = "首页下拉框数据")
    @RequestMapping(value = "/boxData", method = RequestMethod.POST)
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    public ResponseObject getDropDownBox() {
        HashMap<String, Object> map = deviceBatteryService.dropdownBox();
        return success(map);
    }

    @ApiOperation(value = "首页第一排数据")
    @RequestMapping(value = "/index/data", method = RequestMethod.POST)
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    public ResponseObject getIndexBatteryData(@RequestBody @Valid RequestObject<IndexDataQueryDto> requestObject) {
        IndexDataQueryDto data = requestObject.getData();
        BatteryStatDataDto indexBatteryData = deviceBatteryService.getIndexBatteryData(data);
        return success(indexBatteryData);
    }


//    @ApiOperation(value = "电池地理分布图")
//    @RequestMapping(value = "/battery/data", method = RequestMethod.POST)
//    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
//    public ResponseObject getBatteryGeographyData(@RequestBody @Valid RequestObject<IndexDataQueryDto> requestObject) {
//        IndexDataQueryDto data = requestObject.getData();
//        List<PositionDto> list = deviceBatteryService.getBatteryGeographyData(data);
//        return success(list);
//    }

    @ApiOperation(value = "市 电池地理分布  列表")
    @RequestMapping(value = "/battery/list", method = RequestMethod.POST)
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    public ResponseObject getBatteryGeographyListData(@RequestBody @Valid RequestObject<IndexDataQueryDto> requestObject) {
        IndexDataQueryDto data = requestObject.getData();
        List<BatteryPositionDto> list = deviceBatteryService.getBatteryGeographyListData(data);
        return success(list);
    }

    @ApiOperation(value = "省 电池地理分布  列表，默认返回省，如果搜索，则返回市")
    @RequestMapping(value = "/battery/province/list", method = RequestMethod.POST)
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    public ResponseObject getProvinceBatteryGeographyListData(@RequestBody @Valid RequestObject<IndexDataQueryDto> requestObject) {
        IndexDataQueryDto data = requestObject.getData();
        List<BatteryPositionDto> list = deviceBatteryService.getProvinceBatteryGeographyListData(data);
        return success(list);
    }


    @ApiOperation(value = "电柜地理分布图")
    @RequestMapping(value = "/cabinet/data", method = RequestMethod.POST)
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    public ResponseObject getCabinetGeographyData(@RequestBody @Valid RequestObject<IndexDataQueryDto> requestObject) {
        IndexDataQueryDto data = requestObject.getData();
        List<GeographyPositionDto> list = deviceBatteryService.getCabinetGeographyData(data);
        return success(list);
    }

    @ApiOperation(value = "电柜地理分布列表")
    @RequestMapping(value = "/cabinet/list", method = RequestMethod.POST)
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    public ResponseObject gettCabinetGeographyListData(@RequestBody @Valid RequestObject<IndexDataQueryDto> requestObject) {
        IndexDataQueryDto data = requestObject.getData();
        List<BatteryPositionDto> dto = deviceBatteryService.getCabinetGeographyListData(data);
        return success(dto);
    }


    @ApiOperation(value = "电池状态分布扇形图")
    @RequestMapping(value = "/batteryState/data", method = RequestMethod.POST)
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    public ResponseObject getBatteryStateDistributionData(@RequestBody @Valid RequestObject<IndexDataQueryDto> requestObject) {
        IndexDataQueryDto data = requestObject.getData();
        List<BatteryFanChartDto> dto = deviceBatteryService.getBatteryStateDistributionData(data);
        return success(dto);
    }
    @ApiOperation(value = "电池状态分布折线图")
    @RequestMapping(value = "/batteryState/list", method = RequestMethod.POST)
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    public ResponseObject getBatteryStateDistributionListData(@RequestBody @Valid RequestObject<IndexDataQueryDto> requestObject) {
        IndexDataQueryDto data = requestObject.getData();
        List<BatteryStateVo> list = deviceBatteryService.getBatteryStateDistributionListData(data);
        return success(list);
    }

    @ApiOperation(value = "电池折旧分布")
    @RequestMapping(value = "/depreciation/data", method = RequestMethod.POST)
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    public ResponseObject getBatteryDepreciationData(@RequestBody @Valid RequestObject<IndexDataQueryDto> requestObject) {
        IndexDataQueryDto data = requestObject.getData();
        List<BatteryFanChartDto> list = deviceBatteryService.getDepreciation(data);
        return success(list);
    }

    @ApiOperation(value = "故障电池趋势图")
    @RequestMapping(value = "/fault/trend/data", method = RequestMethod.POST)
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    public ResponseObject getFaultBatteryData(@RequestBody @Valid RequestObject<IndexDataQueryDto> requestObject) {
        IndexDataQueryDto data = requestObject.getData();
        // 返回 RentUserDto
        List<BatteryStateVo> vo = deviceBatteryService.getFaultBatteryTrendListData(data);
        return success(vo);
    }



}
