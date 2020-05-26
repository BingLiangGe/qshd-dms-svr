package com.gizwits.lease.backend.web;

import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.dms.service.IDmsBatteryService;
import com.gizwits.lease.xls.ImportUtil;
import com.gizwits.lease.xls.bean.DataImportResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import java.io.IOException;

@RestController
@RequestMapping("/dms/backend/removal")
@EnableSwagger2
@Api(description = "管理后台-电池管理去重接口")
public class BatteryDuplicateRemovalController extends BaseController {

    @Autowired
    private IDmsBatteryService dmsBatteryService;

    //导入电池  与库里电池做匹配


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "批量验证电池是否存在", notes = "设备导入，只能导入一个文件，表单名为file，导入前请先下载导入模板")
    @PostMapping("/uploadReturnToFactory")
    public ResponseObject uploadReturnToFactory(@RequestParam("file") MultipartFile file) throws IOException, InvalidFormatException {
        ImportUtil.checkSuffix(file.getOriginalFilename());
        DataImportResult dataImportResult = dmsBatteryService.importVehicle(file.getInputStream());
        if (dataImportResult.getFail() > 0) {
            return ImportUtil.transformResult(dataImportResult);
        }
        return success();
    }

}
