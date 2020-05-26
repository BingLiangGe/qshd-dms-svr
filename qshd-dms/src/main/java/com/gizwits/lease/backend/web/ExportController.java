package com.gizwits.lease.backend.web;

import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.dto.Pageable;

import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.common.version.DefaultVersion;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.dms.device.dto.UnableToReadSnCabinetListDto;
import com.gizwits.lease.dms.device.dto.UnableToReadSnQueryDto;
import com.gizwits.lease.dms.service.IDmsBatteryService;
import com.gizwits.lease.exceptions.ExcelException;
import com.gizwits.lease.export.ExportHelper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import com.gizwits.lease.utils.JxlExcelUtils;


/**
 * Controller - 导出
 *
 * @author zsy
 * @date 2019/2/28
 */
@Api(description = "导出")
@Controller
@RequestMapping
public class ExportController extends BaseController {

    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private IDmsBatteryService dmsBatteryService;


    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "异常电池导出",notes = "异常电池导出", consumes = "application/json")
    @PostMapping("dms/backend/battery/unableToReadSn/export")
    @DefaultVersion
    public void refundOrder(@RequestBody @Valid RequestObject<ExportHelper<UnableToReadSnQueryDto, String>> requestObject, HttpServletResponse response) {
        ExportHelper<UnableToReadSnQueryDto,String> helper = requestObject.getData();
        Pageable<UnableToReadSnQueryDto> pageable = getPageable();
        pageable.setQuery(Objects.isNull(helper.getQuery()) ? new UnableToReadSnQueryDto() : helper.getQuery());
        pageable.getQuery().setIds(helper.getIds());
        pageable.getQuery().setStatus("0");
        Page<UnableToReadSnCabinetListDto> result = dmsBatteryService.unableToReadBatSnPage(pageable);
        export("异常电池", helper, result.getRecords(), response);
    }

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
