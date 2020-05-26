package com.gizwits.lease.backend.web;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.device.dto.*;
import com.gizwits.lease.dms.device.entity.DmsReturn;
import com.gizwits.lease.dms.service.IDmsReturnService;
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
@RequestMapping("/dms/backend/return")
@EnableSwagger2
@Api(description = "退货管理")
public class RetrunController extends BaseController {
    @Autowired
    private IDmsReturnService dmsReturnService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "分页查询", notes = "分页查询", consumes = "application/json")
    @RequestMapping(value = "/page" ,method = RequestMethod.POST)
    public ResponseObject<Page<ReturnDto>> planListPage(@RequestBody @Valid RequestObject<Pageable<ReturnQueryDto>> requestObject) {
        Pageable<ReturnQueryDto> pageableQueryDto = requestObject.getData();
        return success(dmsReturnService.pageList(pageableQueryDto));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "创建退库", notes = "创建退库", consumes = "application/json")
    @RequestMapping(value = "/addReturn" ,method = RequestMethod.POST)
    public ResponseObject<List<ScanBatteryResultDto>> addReturn(@RequestBody @Valid RequestObject<ReturnDto> requestObject) {
        ReturnDto returnDto = requestObject.getData();
        return success(dmsReturnService.createReturns(returnDto));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "确认退货", notes = "确认退货", consumes = "application/json")
    @RequestMapping(value = "/confirmReturn" ,method = RequestMethod.POST)
    public ResponseObject<Boolean> confirmReturn(@RequestBody @Valid RequestObject<ReturnDto> requestObject) {
        ReturnDto returnDto = requestObject.getData();
        return success(dmsReturnService.confirmReturn(returnDto));
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "更新", notes = "更新", consumes = "application/json")
    @RequestMapping(value = "/update" ,method = RequestMethod.POST)
    public ResponseObject<Boolean> update(@RequestBody @Valid RequestObject<DmsReturn> requestObject) {
        DmsReturn dmsReturn = requestObject.getData();
        return success(dmsReturnService.updateById(dmsReturn));
    }



}
