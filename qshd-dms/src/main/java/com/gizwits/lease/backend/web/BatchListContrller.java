package com.gizwits.lease.backend.web;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.device.entity.*;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.dms.device.dto.DmsBatchListDto;
import com.gizwits.lease.dms.dto.RecordDto;
import com.gizwits.lease.dms.service.IDmsBatchListService;
import com.gizwits.lease.dms.service.IDmsBatteryService;
import com.gizwits.lease.dms.service.IDmsOutStockService;
import com.gizwits.lease.dms.service.IDmsReceiveService;
import com.gizwits.lease.exceptions.ExcelException;
import com.gizwits.lease.export.ExportHelper;
import com.gizwits.lease.utils.JxlExcelUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Objects;


@RestController
@RequestMapping("/dms/backend/batchList")
@EnableSwagger2
@Api(description = "入库出库批次列表")
public class BatchListContrller extends BaseController {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private IDmsBatchListService dmsBatchListService;

    @Autowired
    private IDmsReceiveService dmsReceiveService;

    @Autowired
    private IDmsBatteryService dmsBatteryService;

    @Autowired
    private IDmsOutStockService dmsOutStockService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "批次电池分页查询", notes = "批次电池分页查询", consumes = "application/json")
    @RequestMapping(value = "/batchBatteryPage" ,method = RequestMethod.POST)
    public ResponseObject<Page<DmsBatchListDto>> batchBatteryPage(@RequestBody @Valid RequestObject<Pageable<RecordDto>> requestObject) {
        Pageable<RecordDto> pageableQueryDto = requestObject.getData();
        Page<DmsBatchListDto> listPage = dmsBatchListService.batchBatteryPage(pageableQueryDto);
        return success(listPage);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "退货批次电池分页查询", notes = "退货批次电池分页查询", consumes = "application/json")
    @RequestMapping(value = "/retrunBatchBatteryPage" ,method = RequestMethod.POST)
    public ResponseObject<Page<DmsBatchListDto>> retrunBatchBatteryPage(@RequestBody @Valid RequestObject<Pageable<RecordDto>> requestObject) {
        Pageable<RecordDto> pageableQueryDto = requestObject.getData();
        Page<DmsBatchListDto> listPage = dmsBatchListService.retrunBatchBatteryPage(pageableQueryDto);
        return success(listPage);
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "撤销", notes = "撤销", consumes = "application/json")
    @RequestMapping(value = "/revoke" ,method = RequestMethod.POST)
    public ResponseObject revoke(@RequestBody @Valid RequestObject<DmsBatchList> requestObject) {
        DmsBatchList dmsBatchList = requestObject.getData();
        return success(dmsBatchListService.revoke(dmsBatchList));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "出库详情列表导出", consumes = "application/json")
    @PostMapping("/export")
    public void operator(@RequestBody @Valid RequestObject<ExportHelper<RecordDto, Integer>> requestObject, HttpServletResponse response) {
        ExportHelper<RecordDto, Integer> helper = requestObject.getData();
        Pageable<RecordDto> pageable = getPageable();
        pageable.setQuery(Objects.isNull(helper.getQuery()) ? new RecordDto() : helper.getQuery());
        pageable.getQuery().setIds(helper.getIds());
        Page<DmsBatchListDto> result = dmsBatchListService.batchBatteryPage(pageable);
        export("出库详情列表导出", helper, result.getRecords(), response);
    }

    private <T> Pageable<T> getPageable() {
        Pageable<T> pageable = new Pageable<>();
        pageable.setSize(getDefaultExportSize());
        return pageable;
    }

    private int getDefaultExportSize() {
        return SysConfigUtils.get(CommonSystemConfig.class).getDefaultExportSize();
    }

    private void export(String filename, ExportHelper<?, ?> helper, List<?> data, HttpServletResponse response) {
//        PoiExcelUtils.exportExcel(filename, null, helper.getTitles(), helper.getProperties(), data, response);
        try {
            JxlExcelUtils.listToExcel(data, helper.getTitles(), helper.getProperties(), filename, response);
        } catch (ExcelException e) {
            logger.error(e.getMessage());
        }
    }


}
