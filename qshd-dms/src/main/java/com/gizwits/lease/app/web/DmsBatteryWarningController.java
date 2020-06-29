package com.gizwits.lease.app.web;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.dms.enums.WarningMsgStatusEnums;
import com.gizwits.lease.dms.service.IDmsUserService;
import com.gizwits.lease.dms.user.entity.DmsUser;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.util.CommonUtil;
import com.gizwits.lease.util.DateUtil;
import com.gizwits.lease.warning.dto.WarningEarlyBatteryMsgdto;
import com.gizwits.lease.warning.dto.WarningEarlyInfoDmsEditDto;
import com.gizwits.lease.warning.dto.WarningEarlyInfoListDto;
import com.gizwits.lease.warning.dto.WarningEarlyInfoQueryDto;
import com.gizwits.lease.warning.entity.WarningEarlyBatteryInfo;
import com.gizwits.lease.warning.entity.WarningEarlyInfo;
import com.gizwits.lease.warning.service.WarningEarlyBatteryInfoService;
import com.gizwits.lease.warning.service.WarningEarlyInfoService;
import com.google.gson.Gson;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 电池预警通知
 * </p>
 *
 * @author fuzball
 * @since 2019-6-3 10:58:41
 */
@Slf4j
@RestController
@EnableSwagger2
@RequestMapping("/dms/batteryWarning")
@Api(description = "电池预警通知")
public class DmsBatteryWarningController extends BaseController {

    @Autowired
    private RedisService redisService;
    private Gson gson = new Gson();
    @Autowired
    private IDmsUserService dmsUserService;
    @Autowired
    private WarningEarlyInfoService warningEarlyInfoService;
    @Autowired
    private WarningEarlyBatteryInfoService batteryInfoService;

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "获取用户当前预警通知列表", notes = "获取用户当前预警通知列表", consumes = "application/json")
    @PostMapping("/getWarningInfoList")
    public ResponseObject<Page<WarningEarlyInfoListDto>> getWarningEarlyInfoList(@RequestBody @Valid RequestObject<Pageable<WarningEarlyInfoQueryDto>> requestObject) {
        DmsUser dmsUser = dmsUserService.getCurrentUser();
        Pageable<WarningEarlyInfoQueryDto> pageable = requestObject.getData();
        WarningEarlyInfoQueryDto queryDto = pageable.getQuery();
        queryDto.setDmsUserId(dmsUser.getId());
        pageable.setQuery(queryDto);
        return success(warningEarlyInfoService.list(pageable));
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "获取单个预警详细", notes = "获取单个预警详细", consumes = "application/json")
    @PostMapping("/getWarningInfoDetail")
    public ResponseObject<WarningEarlyInfo> getWarningInfoDetail(@RequestBody @Valid RequestObject<Integer> requestObject) {
        DmsUser dmsUser = dmsUserService.getCurrentUser();
        Integer infoID = requestObject.getData();
        EntityWrapper<WarningEarlyInfo> earlyInfoEntityWrapper = new EntityWrapper<>();
        earlyInfoEntityWrapper.eq("id", infoID);
        WarningEarlyInfo warningEarlyInfo = warningEarlyInfoService.selectOne(earlyInfoEntityWrapper);
        if (Objects.isNull(warningEarlyInfo)) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        //标识给预警已读
        if(Objects.equals(warningEarlyInfo.getIsLook(),"0") || Objects.isNull(warningEarlyInfo.getIsLook())){
            warningEarlyInfo.setIsLook(1);
            warningEarlyInfo.setUtime(new Date());
            warningEarlyInfo.updateById();
        }
        if (!warningEarlyInfo.getDmsUserId().equals(dmsUser.getId())) {
            LeaseException.throwSystemException(LeaseExceEnums.WORK_ORDER_MAINTAINER_NOT_MATCH);
        }
        return success(warningEarlyInfo);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "接受处理预警", notes = "接受处理预警", consumes = "application/json")
    @PostMapping("/acceptWarninghandle")
    public ResponseObject<WarningEarlyInfo> acceptWarninghandle(@RequestBody @Valid RequestObject<WarningEarlyInfoDmsEditDto> requestObject) {
        DmsUser dmsUser = dmsUserService.getCurrentUser();
        WarningEarlyInfoDmsEditDto infoDmsEditDto = requestObject.getData();
        EntityWrapper<WarningEarlyInfo> earlyInfoEntityWrapper = new EntityWrapper<>();
        earlyInfoEntityWrapper.eq("id", infoDmsEditDto.getId());
        WarningEarlyInfo warningEarlyInfo = warningEarlyInfoService.selectOne(earlyInfoEntityWrapper);
        if (Objects.isNull(warningEarlyInfo)) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        if (!warningEarlyInfo.getDmsUserId().equals(dmsUser.getId())) {
            LeaseException.throwSystemException(LeaseExceEnums.WORK_ORDER_MAINTAINER_NOT_MATCH);
        }
        if (!warningEarlyInfo.getMsgStatus().equals(WarningMsgStatusEnums.PROCESSING_WAIT.getCode())) {
            LeaseException.throwSystemException(LeaseExceEnums.WORK_ORDER_STATUS_WRONG);
        }
        warningEarlyInfo.setConfirmCtime(new Date());
        warningEarlyInfo.setMsgStatus(WarningMsgStatusEnums.PROCESSING_IN.getCode());
        warningEarlyInfoService.updateById(warningEarlyInfo);
        warningEarlyInfoService.updateByWarningCount(warningEarlyInfo.getWarningId());
        return success(warningEarlyInfo);
    }

    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME)
    @ApiOperation(value = "完成预警处理", notes = "完成预警处理", consumes = "application/json")
    @PostMapping("/completeWarninghandle")
    public ResponseObject<WarningEarlyInfo> completeWarninghandle(@RequestBody @Valid RequestObject<WarningEarlyInfoDmsEditDto> requestObject) {
        DmsUser dmsUser = dmsUserService.getCurrentUser();
        WarningEarlyInfoDmsEditDto infoDmsEditDto = requestObject.getData();
        EntityWrapper<WarningEarlyInfo> earlyInfoEntityWrapper = new EntityWrapper<>();
        earlyInfoEntityWrapper.eq("id", infoDmsEditDto.getId());
        WarningEarlyInfo warningEarlyInfo = warningEarlyInfoService.selectOne(earlyInfoEntityWrapper);
        if (Objects.isNull(warningEarlyInfo)) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }
        if (!warningEarlyInfo.getDmsUserId().equals(dmsUser.getId())) {
            LeaseException.throwSystemException(LeaseExceEnums.WORK_ORDER_MAINTAINER_NOT_MATCH);
        }
        //判断状态
        if (!warningEarlyInfo.getMsgStatus().equals(WarningMsgStatusEnums.PROCESSING_IN.getCode())) {
            LeaseException.throwSystemException(LeaseExceEnums.WORK_ORDER_STATUS_WRONG);
        }
        Date endTime = new Date();
        Date startTime = warningEarlyInfo.getConfirmCtime();
        Double msgDuration = DateUtil.DateSubtraction(startTime, endTime);//计算时间差
        warningEarlyInfo.setConfirmEndtime(endTime);
        warningEarlyInfo.setMsgDuration(msgDuration);
        warningEarlyInfo.setMsgStatus(WarningMsgStatusEnums.PROCESSING_COMPLETED.getCode());
        if (Objects.nonNull(infoDmsEditDto.getCauses())) {
            //故障原因
            warningEarlyInfo.setCauses(infoDmsEditDto.getCauses());
        }
        if (Objects.nonNull(infoDmsEditDto.getResult())) {
            //处理结果
            warningEarlyInfo.setResult(infoDmsEditDto.getResult());
        }
        if (Objects.nonNull(infoDmsEditDto.getProposal())) {
            //建议
            warningEarlyInfo.setProposal(infoDmsEditDto.getProposal());
        }
        warningEarlyInfoService.updateById(warningEarlyInfo);
        warningEarlyInfoService.updateByWarningCount(warningEarlyInfo.getWarningId());
        return success(warningEarlyInfo);
    }

    @ApiImplicitParam(paramType = "header")
    @ApiOperation(value = "接收电池推送过来的预警信息", notes = "预警信息通知", consumes = "application/json")
    @PostMapping("/warningInfoMsgBattery")
    public ResponseObject<String> warningInfoMsgBattery(@RequestBody @Valid String requestObject) {
        log.info("###warningInfoMsgBattery  接收电池推送过来的预警信息  入参 = {}", requestObject);
        WarningEarlyBatteryMsgdto batteryMsgdto=null;
        try{
            batteryMsgdto = JSONObject.parseObject(requestObject.trim(), WarningEarlyBatteryMsgdto.class);
        }catch (Exception exception){
            log.error("无法解析的数据请求:{}", requestObject);
          
        }

        if (Objects.isNull(batteryMsgdto)){
            try {
                batteryMsgdto = new Gson().fromJson(requestObject.trim(),WarningEarlyBatteryMsgdto.class);
            }catch (Exception exception){
                log.error("再次解析无法解析的数据请求！！！",exception);

            }

        }


        if (!CommonUtil.isNullOrEmpty(batteryMsgdto)) {
            /**
             * 1、先保存预警日志数据
             * 2、匹配预警名称
             * 3、查找电池最新状态，有无使用中的订单，没有则查询dms_battery
             * 4、查找责任人，优先查电池绑定人，再查柜子
             * 5、写入预警并发送短信通知
             */
            //1.先保存预警日志数据
            WarningEarlyBatteryInfo earlyBatteryInfo = new WarningEarlyBatteryInfo();
            earlyBatteryInfo = JSONObject.parseObject(batteryMsgdto.getBatteryInfo().toString().trim(), WarningEarlyBatteryInfo.class);
            log.error("BatteryInfo------:{}", earlyBatteryInfo.getLogid());
            batteryInfoService.saveEarlyInfo(earlyBatteryInfo);

            //数据内容不为空,没有预警
            warningEarlyInfoService.findWarningBatteryToDmsUser(batteryMsgdto);

        }

        return success();
    }

    @ApiImplicitParam(paramType = "header")
    @ApiOperation(value = "接收柜子推送过来的预警信息", notes = "预警信息通知", consumes = "application/json")
    @PostMapping("/warningInfoMsgCabinet")
    public ResponseObject<String> warningInfoMsgCabinet(@RequestBody @Valid String requestObject) {
        WarningEarlyBatteryMsgdto batteryInfo = gson.fromJson(requestObject, WarningEarlyBatteryMsgdto.class);
        return success();
    }

    @ApiImplicitParam(paramType = "header")
    @ApiOperation(value = "新增一条预警信息", notes = "预警信息通知", consumes = "application/json")
    @PostMapping("/warningInfoMsgAdd")
    public ResponseObject<String> warningInfoMsgAdd(@RequestBody @Valid String requestObject) {
        WarningEarlyInfo warningEarlyInfo = gson.fromJson(requestObject, WarningEarlyInfo.class);
        return success();
    }
}

