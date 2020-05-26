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
import com.gizwits.lease.dms.device.entity.DmsPlan;
import com.gizwits.lease.dms.enums.TerminalEnums;
import com.gizwits.lease.dms.service.IDmsPlanService;
import com.gizwits.lease.dms.service.IDmsUserService;
import com.gizwits.lease.dms.user.entity.DmsUser;
import com.gizwits.lease.enums.DmsPlanStatus;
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
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 *dms采购计划 后台控制器
 */
@RestController
@RequestMapping("/dms/backend/plan")
@EnableSwagger2
@Api(description = "管理后台-采购计划接口")
public class PlanController extends BaseController {

    @Autowired
    private IDmsPlanService dmsPlanService;

    @Autowired
    private IDmsUserService dmsUserService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "分页查询", notes = "分页查询", consumes = "application/json")
    @RequestMapping(value = "/list" ,method = RequestMethod.POST)
    public ResponseObject<Page<PlanReturnDto>> planListPage(@RequestBody @Valid RequestObject<Pageable<PlanQueryDto>> requestObject) {
        Pageable<PlanQueryDto> pageableQueryDto = requestObject.getData();
        return success(dmsPlanService.list(pageableQueryDto));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "创建采购计划", notes = "创建采购计划", consumes = "application/json")
    @RequestMapping(value = "/add" ,method = RequestMethod.POST)
    public ResponseObject add(@RequestBody @Valid RequestObject<DmsPlan> requestObject) {
        DmsPlan dmsPlan = requestObject.getData();
        DmsUser dmsUser = dmsUserService.getCurrentUser();
        dmsPlan.setCtime(new Date());
        dmsPlan.setStatus(DmsPlanStatus.STAY.getType());
        dmsPlan.setUserId(dmsUser.getId());
        dmsPlan.setUserName(dmsUser.getUsername());
        dmsPlan.setDepotId(dmsUser.getDepotId());
        return success(dmsPlanService.insert(dmsPlan));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "更新采购计划", notes = "更新采购计划", consumes = "application/json")
    @RequestMapping(value = "/update" ,method = RequestMethod.POST)
    public ResponseObject update(@RequestBody @Valid RequestObject<DmsPlan> requestObject) {
        DmsPlan dmsPlan = requestObject.getData();
            DmsUser dmsUser = dmsUserService.getCurrentUser();
            if(dmsUser.getTerminal().equals(TerminalEnums.FINANCE.getCode())){
                dmsPlan.setApproverId(dmsUser.getId());
                dmsPlan.setApproverName(dmsUser.getUsername());
                dmsPlan.setApproverDate(new Date());
            }
            if(dmsUser.getTerminal().equals(10) && dmsPlan.getApproverDate() == null){
                dmsPlan.setApproverId(dmsUser.getId());
                dmsPlan.setApproverName(dmsUser.getUsername());
                dmsPlan.setApproverDate(new Date());
            }
        return success(dmsPlanService.updateById(dmsPlan));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "下拉列表", notes = "下拉列表", consumes = "application/json")
    @RequestMapping(value = "/downList" ,method = RequestMethod.POST)
    public ResponseObject<List<DmsPlan>> downList(@RequestBody @Valid RequestObject<PlanQueryDto> requestObject) {
        List<DmsPlan> list = dmsPlanService.selectList(new EntityWrapper<DmsPlan>()
                .eq("status",DmsPlanStatus.PASS.getType()));
        List<DmsPlan> reomList = new ArrayList<>();
        for(DmsPlan dmsPlan : list){
            if(dmsPlan.getAlreadyNum().equals(dmsPlan.getApprovalNum())){
                reomList.add(dmsPlan);
                dmsPlan.setStatus(DmsPlanStatus.COMPLETED.getType());
                dmsPlanService.updateById(dmsPlan);
            }
        }
        for(DmsPlan dmsPlan : reomList){
            list.remove(dmsPlan);
        }
        return success(list);
    }


}
