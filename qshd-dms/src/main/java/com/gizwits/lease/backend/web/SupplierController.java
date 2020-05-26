package com.gizwits.lease.backend.web;


import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.device.dto.ProductQueryDto;
import com.gizwits.lease.dms.device.dto.SupplierQueryDto;
import com.gizwits.lease.dms.device.entity.DmsProduct;
import com.gizwits.lease.dms.device.entity.DmsSupplier;
import com.gizwits.lease.dms.service.IDmsSupplierService;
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
import java.util.Date;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/dms/backend/supplier")
@EnableSwagger2
@Api(description = "供应商管理")
public class SupplierController extends BaseController{
    @Autowired
    IDmsSupplierService dmsSupplierService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "list集合", notes = "list集合", consumes = "application/json")
    @RequestMapping(value = "/list" ,method = RequestMethod.POST)
    public ResponseObject<List<DmsSupplier>> list(@RequestBody @Valid RequestObject<DmsSupplier> requestObject) {
        EntityWrapper<DmsSupplier> entityWrapper = new EntityWrapper<>();
        if(Objects.nonNull(requestObject.getData().getType())){
            entityWrapper.eq("type",requestObject.getData().getType());
        }
        List<DmsSupplier> list = dmsSupplierService.selectList(entityWrapper);
        return success(list);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "添加供应商", notes = "添加供应商", consumes = "application/json")
    @RequestMapping(value = "/add" ,method = RequestMethod.POST)
    public ResponseObject add(@RequestBody @Valid RequestObject<DmsSupplier> requestObject) {
        DmsSupplier dmsSupplier = requestObject.getData();
        dmsSupplier.setCtime(new Date());
        return success(dmsSupplierService.insert(dmsSupplier));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "分页查询", notes = "分页查询", consumes = "application/json")
    @RequestMapping(value = "/page" ,method = RequestMethod.POST)
    public ResponseObject<Page<DmsSupplier>> planListPage(@RequestBody @Valid RequestObject<Pageable<SupplierQueryDto>> requestObject) {
        Pageable<SupplierQueryDto> pageableQueryDto = requestObject.getData();
        return success(dmsSupplierService.pageList(pageableQueryDto));
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "修改供应商", notes = "修改供应商", consumes = "application/json")
    @RequestMapping(value = "/update" ,method = RequestMethod.POST)
    public ResponseObject update(@RequestBody @Valid RequestObject<DmsSupplier> requestObject) {
        DmsSupplier dmsSupplier = requestObject.getData();
        return success(dmsSupplierService.updateById(dmsSupplier));
    }
}
