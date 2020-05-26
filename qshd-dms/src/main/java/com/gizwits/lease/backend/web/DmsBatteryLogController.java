package com.gizwits.lease.backend.web;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.device.dto.DmsBatchListDto;
import com.gizwits.lease.dms.dto.RecordDto;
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

//@RestController
//@RequestMapping("/dms/backend/batchList")
//@EnableSwagger2
//@Api(description = "电池日志控制器")
public class DmsBatteryLogController extends BaseController {

//    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
//    @ApiOperation(value = "批次电池分页查询", notes = "批次电池分页查询", consumes = "application/json")
//    @RequestMapping(value = "/batchBatteryPage" ,method = RequestMethod.POST)
//    public ResponseObject<Page<DmsBatchListDto>> batchBatteryPage(@RequestBody @Valid RequestObject<Pageable<RecordDto>> requestObject) {
//        Pageable<RecordDto> pageableQueryDto = requestObject.getData();
//
//        return success();
//    }
}
