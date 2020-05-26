package com.gizwits.lease.backend.web;


import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.dms.device.dto.BatteryDetailDto;
import com.gizwits.lease.dms.device.dto.BatteryForQueryDto;
import com.gizwits.lease.dms.device.dto.ScanBatteryDto;
import com.gizwits.lease.dms.device.dto.UnableToReadSnQueryDto;
import com.gizwits.lease.dms.dto.BatteryListDto;
import com.gizwits.lease.dms.service.IDmsBatteryService;
import com.gizwits.lease.dms.service.impl.DmsBatteryImportServiceImpl;
import com.gizwits.lease.exceptions.ExcelException;
import com.gizwits.lease.export.ExportHelper;
import com.gizwits.lease.utils.JxlExcelUtils;
import com.gizwits.lease.xls.ImportUtil;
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
import java.io.IOException;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * dms电池设备表 后台控制器
 * </p>
 *
 * @author Micheal.chen
 * @since 2019-01-10
 */
@RestController
@RequestMapping("/dms/backend/battery")
@EnableSwagger2
@Api(description = "管理后台-电池管理接口")
public class BatteryController extends BaseController {

    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private IDmsBatteryService dmsBatteryService;

    @Autowired
    private DmsBatteryImportServiceImpl dmsBatteryImportService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "扫码枪操作电池出入库",notes = "ctrlType:1入库，2出库")
    @RequestMapping(value = "/scan", method = RequestMethod.POST)
    public ResponseObject addBattery(@RequestBody RequestObject<ScanBatteryDto> requestObject) {
        return success(dmsBatteryService.batteryInOrOutWareHouse(requestObject.getData()));
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "dms电池详情",notes = "dms电池详情")
    @RequestMapping(value = "/detail", method = RequestMethod.POST)
    public ResponseObject detail(@RequestBody RequestObject<ScanBatteryDto> requestObject){
        ScanBatteryDto scanBatteryDto = requestObject.getData();
        return success(dmsBatteryService.detail(scanBatteryDto.getBarCode()));
    }


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "首次入库",notes = "首次入库")
    @RequestMapping(value = "/first", method = RequestMethod.POST)
    public ResponseObject first(@RequestBody RequestObject<ScanBatteryDto> requestObject) {
        return success(dmsBatteryService.batteryInOrOutWareHouse(requestObject.getData()));
    }



    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "电池列表", notes = "分页查询", consumes = "application/json")
    @RequestMapping(value = "/list" ,method = RequestMethod.POST)
    public ResponseObject<Page<BatteryListDto>> batteryListPage(@RequestBody @Valid RequestObject<Pageable<BatteryForQueryDto>> requestObject) {
        Pageable<BatteryForQueryDto> pageableQueryDto = requestObject.getData();
        return success(dmsBatteryService.page(pageableQueryDto));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "电池列表导出", consumes = "application/json")
    @PostMapping("/export")
    public void operator(@RequestBody @Valid RequestObject<ExportHelper<BatteryForQueryDto, Integer>> requestObject, HttpServletResponse response) {
        ExportHelper<BatteryForQueryDto, Integer> helper = requestObject.getData();
        Pageable<BatteryForQueryDto> pageable = getPageable();
        pageable.setQuery(Objects.isNull(helper.getQuery()) ? new BatteryForQueryDto() : helper.getQuery());
        pageable.getQuery().setIds(helper.getIds());
        Page<BatteryListDto> result = dmsBatteryService.page(pageable);
        export("电池列表", helper, result.getRecords(), response);

    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "柜子无法读取电池条码的接口列表", consumes = "application/json")
    @PostMapping("/unableToReadSn")
    public ResponseObject<Page> unableToReadSnList(@RequestBody @Valid RequestObject<Pageable<UnableToReadSnQueryDto>> requestObject) {
        Pageable<UnableToReadSnQueryDto> unableToReadSnPageable = requestObject.getData();
        return success(dmsBatteryService.unableToReadBatSnPage(unableToReadSnPageable));
    }




//    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
//    @ApiOperation(value = "下载导入模板", notes = "下载导入模板")
//    @GetMapping("/template")
//    public void downloadTemplate(HttpServletResponse response) throws IOException {
//        ImportUtil.downloadTemplate(response, "dms_device_battery", "电池导入模板");
//    }
//
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "下载导入模板", notes = "下载导入模板")
    @GetMapping("/template")
    public void downloadTemplate(HttpServletResponse response) throws IOException {
        ImportUtil.downloadTemplate(response, "dms_device_battery", "电池导入模板");
    }

//    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
//    @ApiOperation(value = "设备导入", notes = "设备导入，只能导入一个文件，表单名为file，导入前请先下载导入模板")
//    @PostMapping("/upload")
//    public ResponseObject upload(@RequestParam("file") MultipartFile file) throws IOException, InvalidFormatException {
//        ImportUtil.checkSuffix(file.getOriginalFilename());
//
//        DataImportResult dataImportResult = dmsBatteryImportService.importVehicle(file.getInputStream());
//        if (dataImportResult.getFail() > 0) {
//            return ImportUtil.transformResult(dataImportResult);
//        }
//        return success();
//    }

//    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
//    @ApiOperation(value = "电池批量返厂导入", notes = "设备导入，只能导入一个文件，表单名为file，导入前请先下载导入模板")
//    @PostMapping("/uploadReturnToFactory")
//    public ResponseObject uploadReturnToFactory(@RequestParam("file") MultipartFile file) throws IOException, InvalidFormatException {
//        ImportUtil.checkSuffix(file.getOriginalFilename());
//        DataImportResult dataImportResult = dmsBatteryService.importVehicle(file.getInputStream());
//        if (dataImportResult.getFail() > 0) {
//            return ImportUtil.transformResult(dataImportResult);
//        }
//        return success();
//    }

    private <T> Pageable<T> getPageable() {
        Pageable<T> pageable = new Pageable<>();
        pageable.setSize(getDefaultExportSize());
        return pageable;
    }

    private void export(String filename, ExportHelper<?, ?> helper, List<?> data, HttpServletResponse response) {
        //PoiExcelUtils.exportExcel(filename, null, helper.getTitles(), helper.getProperties(), data, response);
        try {
            JxlExcelUtils.listToExcel(data, helper.getTitles(), helper.getProperties(), filename, response);
        } catch (ExcelException e) {
            logger.error(e.getMessage());
        }
    }


    private int getDefaultExportSize() {
        return SysConfigUtils.get(CommonSystemConfig.class).getDefaultExportSize();
    }


}

