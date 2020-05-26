package com.gizwits.lease.backend.web;


import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.dto.RecordDto;
import com.gizwits.lease.dms.service.IDmsBatteryLifeRecordService;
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

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-16
 */
@RestController
@RequestMapping("/dms/backend/record")
@EnableSwagger2
@Api(description = "管理后台-流转管理接口")
public class BatteryLifeRecordController extends BaseController {
    @Autowired
    IDmsBatteryLifeRecordService dmsBatteryLifeRecordService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "流转记录", notes = "流转记录", consumes = "application/json")
    @RequestMapping(value = "/list" ,method = RequestMethod.POST)
    public ResponseObject<Page<RecordDto>> list(@RequestBody @Valid RequestObject<Pageable<RecordDto>> requestObject) {
        Pageable<RecordDto> pageableQueryDto = requestObject.getData();
        return success(dmsBatteryLifeRecordService.page(pageableQueryDto));
    }
}

