package com.gizwits.lease.backend.web;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.device.dto.DepotDto;
import com.gizwits.lease.dms.device.entity.DmsDepot;
import com.gizwits.lease.dms.service.IDmsDepotService;
import com.gizwits.lease.enums.IsTrueEnum;
import com.gizwits.lease.manager.dto.OperatorForQueryDto;
import com.gizwits.lease.manager.entity.Agent;
import com.gizwits.lease.manager.entity.Operator;
import com.gizwits.lease.manager.service.AgentService;
import com.gizwits.lease.manager.service.OperatorService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/dms/backend/depot")
@EnableSwagger2
@Api(description = "管理后台-仓库管理")
public class DepotController extends BaseController {

    @Autowired
    private IDmsDepotService dmsDepotService;

    @Autowired
    private OperatorService operatorService;

    @Autowired
    private AgentService agentService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "分页查询", notes = "分页查询", consumes = "application/json")
    @RequestMapping(value = "/pageList" ,method = RequestMethod.POST)
    public ResponseObject<Page<DmsDepot>> pageList(@RequestBody @Valid RequestObject<Pageable<DepotDto>> requestObject) {
        Pageable<DepotDto> pageableQueryDto = requestObject.getData();
        return success(dmsDepotService.list(pageableQueryDto));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "创建仓库", notes = "创建仓库", consumes = "application/json")
    @RequestMapping(value = "/add" ,method = RequestMethod.POST)
    public ResponseObject add(@RequestBody @Valid RequestObject<DmsDepot> requestObject) {
        DmsDepot depot = requestObject.getData();
        depot.setCtime(new Date());
        depot.setUtime(new Date());
        return success(dmsDepotService.insert(depot));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "使用中的仓库", notes = "使用中的仓库", consumes = "application/json")
    @RequestMapping(value = "/list" ,method = RequestMethod.POST)
    public ResponseObject<List<DmsDepot>> list(@RequestBody @Valid RequestObject<DepotDto> dtoRequestObject) {
        DepotDto depotDto = dtoRequestObject.getData();
        List<DmsDepot> list = dmsDepotService.selectList(new EntityWrapper<DmsDepot>()
                .eq("status", IsTrueEnum.FALSE.getCode()).eq("depot_type",depotDto.getType()));
        return success(list);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "修改", notes = "修改", consumes = "application/json")
    @RequestMapping(value = "/update" ,method = RequestMethod.POST)
    public ResponseObject update(@RequestBody @Valid RequestObject<DmsDepot> requestObject) {
        DmsDepot depot = requestObject.getData();
        depot.setUtime(new Date());
        return success(dmsDepotService.updateById(depot));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "运营商下拉列表", notes = "运营商下拉列表", consumes = "application/json")
    @PostMapping(value = "/dmsOperatorlist")
    public ResponseObject<List<Operator>> dmsOperatorlist() {
        EntityWrapper<Operator> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("is_deleted",0);
        List<Operator> list = operatorService.selectList(entityWrapper);
        return success(list);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "代理商下拉列表", notes = "代理商下拉列表", consumes = "application/json")
    @PostMapping(value = "/dmsAgentlist")
    public ResponseObject<List<Agent>> dmsAgentlist() {
        EntityWrapper<Agent> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("is_deleted",0);
        List<Agent> list = agentService.selectList(entityWrapper);
        return success(list);
    }

}
