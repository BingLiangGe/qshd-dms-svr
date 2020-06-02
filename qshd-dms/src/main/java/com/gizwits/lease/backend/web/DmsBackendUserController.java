package com.gizwits.lease.backend.web;


import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.LoginDto;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.device.entity.OperationRecord;
import com.gizwits.lease.device.entity.dto.OperationRecordDto;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.device.service.IOperationRecordService;
import com.gizwits.lease.dms.device.dto.CabinetDeviceQueryDto;
import com.gizwits.lease.dms.dto.*;
import com.gizwits.lease.dms.enums.TerminalEnums;
import com.gizwits.lease.dms.service.IDmsUserService;
import com.gizwits.lease.dms.service.IDmsUserSysService;
import com.gizwits.lease.dms.user.entity.DmsUser;
import com.gizwits.lease.dms.user.entity.DmsUserBindCabinet;
import com.gizwits.lease.enums.IsTrueEnum;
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
import java.util.List;
import java.util.Objects;

/**
 * @BelongsProject: dms
 * @BelongsPackage: com.qshd.dms.controller.backend
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-08 10:16
 * @Description: ${Description}
 */
@RestController
@RequestMapping("/dms/backend/user")
@EnableSwagger2
@Api(description = "管理后台-用户管理请求接口")
public class DmsBackendUserController extends BaseController {

    @Autowired
    IDmsUserSysService dmsUserSysService;

    @Autowired
    IDmsUserService dmsUserService;

    @Autowired
    DeviceService cabinetDeviceService;

    @Autowired
    private IOperationRecordService operationRecordService;


    @ApiOperation(value = "登陆", notes = "登陆", consumes = "application/json")
    @RequestMapping(value = "/login", method = RequestMethod.POST)
    public ResponseObject<WebTokenDto> login(@RequestBody @Valid RequestObject<LoginDto> requestObject) {
        LoginDto loginDto = requestObject.getData();
        WebTokenDto tokenDto = dmsUserSysService.login(loginDto);
        return success(tokenDto);
    }


    /**
     *  DMS入口分析
     * @param requestObject
     * @return
     */

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "用户注册", notes = "后台注册用户账号,terminal为0:所有终端,1:小程序账号,2:web 端账号", consumes = "application/json")
    @RequestMapping(value = "/register" ,method = RequestMethod.POST)
    public ResponseObject registeredUser(@RequestBody @Valid RequestObject<UserForRegisterDto> requestObject) {
        UserForRegisterDto  userForRegisterDto = requestObject.getData();
        return success(dmsUserService.registeredUser(userForRegisterDto));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "用户详情", notes = "用户详情", consumes = "application/json")
    @RequestMapping(value = "/details" ,method = RequestMethod.POST)
    public ResponseObject details(@RequestBody @Valid RequestObject<DmsUser> requestObject) {
        DmsUser dmsUser = requestObject.getData();
        return success(dmsUserService.details(dmsUser));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "用户更新修改", notes = "用户更新修改", consumes = "application/json")
    @RequestMapping(value = "/saveUser" ,method = RequestMethod.POST)
    public ResponseObject saveUser(@RequestBody @Valid RequestObject<UserForRegisterDto> requestObject) {
        UserForRegisterDto userForRegisterDto = requestObject.getData();
        return success(dmsUserService.saveUser(userForRegisterDto));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "用户列表", notes = "分页查询", consumes = "application/json")
    @RequestMapping(value = "/list" ,method = RequestMethod.POST)
    public ResponseObject<Page<DmsUser>> userListPage(@RequestBody @Valid RequestObject<Pageable<UserForQueryDto>> requestObject) {
        Pageable<UserForQueryDto> pageableQueryDto = requestObject.getData();
        return success(dmsUserService.page(pageableQueryDto));
    }

    @ApiOperation(value = "注销用户", notes = "注销用户", consumes = "application/json")
    @RequestMapping(value = "/user" ,method = RequestMethod.DELETE)
    public ResponseObject deleteUser(@RequestBody @Valid RequestObject<UserForRegisterDto> requestObject) {
        UserForRegisterDto  userForRegisterDto = requestObject.getData();
        return success(dmsUserService.deleteUser(userForRegisterDto));
    }

    @ApiOperation(value = "重置用户密码", notes = "重置用户密码", consumes = "application/json")
    @RequestMapping(value = "/user" ,method = RequestMethod.PATCH)
    public ResponseObject modifyUserPassWord(@RequestBody @Valid RequestObject<UserForRegisterDto> requestObject) {
        UserForRegisterDto  userForRegisterDto = requestObject.getData();
        return success(dmsUserService.modifyUserPassWord(userForRegisterDto));
    }

    @ApiOperation(value = "运维人员绑定或解绑站点", notes = "运维是人员绑定解绑站点", consumes = "application/json")
    @RequestMapping(value = "/bindOrUnBindCabinet" ,method = RequestMethod.POST)
    public ResponseObject bindOrUnBindCabinet(@RequestBody @Valid RequestObject<UserBindCabinetDto> requestObject) {
        UserBindCabinetDto  userBindCabinetDto = requestObject.getData();
        return success(dmsUserService.userBindOrUnBindCabinet(userBindCabinetDto));
    }

    @ApiOperation(value = "运维人员已绑定的站点", notes = "运维人员已绑定的站点", consumes = "application/json")
    @RequestMapping(value = "/bindCabinetList" ,method = RequestMethod.POST)
    public ResponseObject<List<DmsUserBindCabinet>> bindCabinetList(@RequestBody @Valid RequestObject<UserBindCabinetDto> requestObject) {
        UserBindCabinetDto pageableQueryDto = requestObject.getData();
        return success(dmsUserService.bindCabinetPage(pageableQueryDto));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "获取站点信息根据区域", notes = "获取站点信息根据区域", consumes = "application/json")
    @RequestMapping(value = "/cabinetList" ,method = RequestMethod.POST)
    public ResponseObject getAllCabinetDevice(@RequestBody @Valid RequestObject<CabinetDeviceQueryDto> requestObject) {
        CabinetDeviceQueryDto cabinetDeviceQueryDto = requestObject.getData();
        return success(cabinetDeviceService.getCabinetDeviceByArea(cabinetDeviceQueryDto));
    }

    @ApiOperation(value = "运维人员已绑定的站点", notes = "运维人员已绑定的站点", consumes = "application/json")
    @RequestMapping(value = "/dbList" ,method = RequestMethod.POST)
    public ResponseObject<List<DmsUser>> bindCabinetList() {
        List<DmsUser> list = dmsUserService.selectList(new EntityWrapper<DmsUser>()
                .eq("is_deleted", IsTrueEnum.FALSE.getCode())
                .eq("terminal", TerminalEnums.WX_APP.getCode()));
        return success(list);
    }

    @ApiOperation(value = "代理商/运营商下拉框", notes = "代理商/运营商下拉框", consumes = "application/json")
    @RequestMapping(value = "/agentAndOperator" ,method = RequestMethod.POST)
    public ResponseObject getAgentAndOperator() {
        List<DmsUserDropDownBoxDto> list = dmsUserService.getAgentOrOperatorList();
        return success(list);
    }


//    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
//    @ApiOperation(value = "运维资产列表", notes = "运维资产列表", consumes = "application/json")
//    @RequestMapping(value = "/getDBList",method = RequestMethod.POST)
//    public ResponseObject getDBList(@RequestBody @Valid RequestObject<Pageable<DmsDBUserDto>> requestObject) {
//        return  success(dmsUserService.getDBList(requestObject.getData()));
//    }


//    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
//    @ApiOperation(value = "故障仓分页列表", notes = "故障仓分页列表", consumes = "application/son")
//    @RequestMapping(value = "/listRecord", method = RequestMethod.POST)
//    public ResponseObject<Page> listRecord(@RequestBody @Valid RequestObject<Pageable<OperationRecordDto>> requestObject) {
//        Pageable<OperationRecordDto> pageable = requestObject.getData();
//        if (Objects.isNull(pageable.getQuery())) {
//            pageable.setQuery(new OperationRecordDto());
//        }
//        Page<OperationRecord> page = operationRecordService.listPage(pageable);
//        return success(page);
//    }


}
