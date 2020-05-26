package com.gizwits.lease.backend.web;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.device.dto.*;
import com.gizwits.lease.dms.device.entity.DmsOutStock;
import com.gizwits.lease.dms.service.IDmsOutStockService;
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

/**
 *dms 出库管理接口
 */
@RestController
@RequestMapping("/dms/backend/out")
@EnableSwagger2
@Api(description = "管理后台-出库管理接口")
public class OutStockController extends BaseController {

    @Autowired
    private IDmsOutStockService dmsOutStockService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "分页查询", notes = "分页查询", consumes = "application/json")
    @RequestMapping(value = "/page" ,method = RequestMethod.POST)
    public ResponseObject<Page<OutSockReturnDto>> planListPage(@RequestBody @Valid RequestObject<Pageable<OutSockDto>> requestObject) {
        Pageable<OutSockDto> outSockDtoPageable = requestObject.getData();
        return success(dmsOutStockService.pageList(outSockDtoPageable));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "扫码or选码入库", notes = "扫码or选码入库", consumes = "application/json")
    @RequestMapping(value = "/outSock" ,method = RequestMethod.POST)
    public ResponseObject<List<ScanBatteryResultDto>> outSock(@RequestBody @Valid RequestObject<OutSockDto> requestObject) {
        OutSockDto outSockDto = requestObject.getData();
        return success(dmsOutStockService.outSock(outSockDto));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "更新", notes = "更新", consumes = "application/json")
    @RequestMapping(value = "/update" ,method = RequestMethod.POST)
    public ResponseObject update(@RequestBody @Valid RequestObject<DmsOutStock> requestObject) {
        DmsOutStock outStock = requestObject.getData();
        return success(dmsOutStockService.updateById(outStock));
    }




}
