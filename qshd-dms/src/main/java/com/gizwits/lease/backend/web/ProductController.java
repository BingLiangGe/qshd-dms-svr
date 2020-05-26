package com.gizwits.lease.backend.web;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.device.dto.PlanQueryDto;
import com.gizwits.lease.dms.device.dto.PlanReturnDto;
import com.gizwits.lease.dms.device.dto.ProductQueryDto;
import com.gizwits.lease.dms.device.entity.DmsProduct;
import com.gizwits.lease.dms.device.entity.DmsSupplier;
import com.gizwits.lease.dms.service.IDmsProductService;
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

@RestController
@RequestMapping("/dms/backend/product")
@EnableSwagger2
@Api(description = "产品管理")
public class ProductController extends BaseController {
    @Autowired
    private IDmsProductService dmsProductService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "list集合", notes = "list集合", consumes = "application/json")
    @RequestMapping(value = "/list" ,method = RequestMethod.POST)
    public ResponseObject<List<DmsProduct>> list() {
        List<DmsProduct> list = dmsProductService.selectList(new EntityWrapper<DmsProduct>()
                .orderBy("ctime",false));
        return success(list);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "添加产品", notes = "添加产品", consumes = "application/json")
    @RequestMapping(value = "/add" ,method = RequestMethod.POST)
    public ResponseObject add(@RequestBody @Valid RequestObject<DmsProduct> requestObject) {
        DmsProduct dmsProduct = requestObject.getData();
        dmsProduct.setCtime(new Date());
        return success(dmsProductService.insert(dmsProduct));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "分页查询", notes = "分页查询", consumes = "application/json")
    @RequestMapping(value = "/page" ,method = RequestMethod.POST)
    public ResponseObject<Page<DmsProduct>> planListPage(@RequestBody @Valid RequestObject<Pageable<ProductQueryDto>> requestObject) {
        Pageable<ProductQueryDto> pageableQueryDto = requestObject.getData();
        return success(dmsProductService.pageList(pageableQueryDto));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "修改", notes = "修改", consumes = "application/json")
    @RequestMapping(value = "/update" ,method = RequestMethod.POST)
    public ResponseObject update(@RequestBody @Valid RequestObject<DmsProduct> requestObject) {
        DmsProduct dmsProduct = requestObject.getData();
        return success(dmsProductService.updateById(dmsProduct));
    }


}
