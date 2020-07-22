package com.gizwits.lease.warning.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.boliwei.BoliweiCtrlService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.dto.DeviceExtCabinetDto;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.dms.device.entity.DmsBattery;
import com.gizwits.lease.dms.device.entity.DmsDepot;
import com.gizwits.lease.dms.enums.BatteryStatus;
import com.gizwits.lease.dms.enums.TerminalEnums;
import com.gizwits.lease.dms.enums.WarningMsgStatusEnums;
import com.gizwits.lease.dms.enums.WarningParameterEnums;
import com.gizwits.lease.dms.service.IDmsBatteryService;
import com.gizwits.lease.dms.service.IDmsDepotService;
import com.gizwits.lease.dms.service.IDmsUserBindCabinetService;
import com.gizwits.lease.dms.service.IDmsUserService;
import com.gizwits.lease.dms.user.entity.DmsUser;
import com.gizwits.lease.dms.user.entity.DmsUserBindCabinet;
import com.gizwits.lease.enums.WarningEarlyLevelEnum;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.util.CommonUtil;
import com.gizwits.lease.util.HttpUtils;
import com.gizwits.lease.warning.dao.WarningEarlyConfigDao;
import com.gizwits.lease.warning.dao.WarningEarlyInfoDao;
import com.gizwits.lease.warning.dao.WarningPhoneCallNoticeConfigDao;
import com.gizwits.lease.warning.dto.*;
import com.gizwits.lease.warning.entity.WarningEarlyBatteryGizwitsInfo;
import com.gizwits.lease.warning.entity.WarningEarlyConfig;
import com.gizwits.lease.warning.entity.WarningEarlyInfo;
import com.gizwits.lease.warning.service.WarningEarlyConfigService;
import com.gizwits.lease.warning.service.WarningEarlyInfoService;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * 预警信息记录 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2019-05-31
 */
@Slf4j
@Service
public class WarningEarlyInfoServiceImpl extends ServiceImpl<WarningEarlyInfoDao, WarningEarlyInfo> implements WarningEarlyInfoService {

    @Autowired
    private RedisService redisService;
    @Autowired
    private WarningEarlyInfoDao warningEarlyInfoDao;
    @Autowired
    private WarningEarlyConfigDao warningEarlyConfigDao;
    @Autowired
    private IDmsDepotService dmsDepotService;
    private Gson gson = new Gson();
    @Autowired
    private WarningEarlyConfigService warningEarlyConfigService;
    @Autowired
    private OrderBaseService orderBaseService;
    @Autowired
    private IDmsUserService dmsUserService;
    @Autowired
    private IDmsBatteryService dmsBatteryService;
    @Autowired
    private IDmsUserBindCabinetService dmsUserBindCabinetService;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private BoliweiCtrlService boliweiCtrlService;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private WarningPhoneCallNoticeConfigDao warningPhoneCallNoticeConfigDao;


    /**
     * 预警记录列表
     *
     * @param pageable
     * @return
     */
    @Override
    public Page<WarningEarlyInfoListDto> list(Pageable<WarningEarlyInfoQueryDto> pageable) {
        Page<WarningEarlyInfoListDto> page = new Page<>();
        WarningEarlyInfoQueryDto queryDto = pageable.getQuery();
        if (queryDto == null) {
            queryDto = new WarningEarlyInfoQueryDto();
        } else {
            if (Objects.nonNull(queryDto.getIsAsc())) {
                if (queryDto.getIsAsc() > 0) {
                    queryDto.setIsAsc(1);
                } else {
                    queryDto.setIsAsc(0);
                }
            }
        }
        Integer pagesize = pageable.getSize();
        Integer current = pageable.getCurrent();
        Integer start = (current - 1) * pagesize;
        queryDto.setPagesize(pagesize);
        queryDto.setStart(start);
        List<WarningEarlyInfoListDto> listDtos = warningEarlyInfoDao.getWarningInfoList(queryDto);
        for (WarningEarlyInfoListDto dto : listDtos) {
            dto.setMsgStatusName(WarningMsgStatusEnums.get(dto.getMsgStatus()).getDesc());
            dto.setLevelName(WarningEarlyLevelEnum.get(dto.getLevel()).getDesc());
            dto.setParameter(WarningParameterEnums.get(dto.getParameter()).getDesc());
        }
        Integer total = warningEarlyInfoDao.getListCount(queryDto);
        BeanUtils.copyProperties(pageable, page);
        page.setRecords(listDtos);
        page.setTotal(total);
        return page;
    }

    @Override
    public Page<WarningEarlyInfoListDto> listExport(Pageable<WarningEarlyInfoQueryDto> pageable) {
        Page<WarningEarlyInfoListDto> page = new Page<>();
        WarningEarlyInfoQueryDto queryDto = pageable.getQuery();
        if (queryDto == null) {
            queryDto = new WarningEarlyInfoQueryDto();
        } else {
            if (Objects.nonNull(queryDto.getIsAsc())) {
                if (queryDto.getIsAsc() > 0) {
                    queryDto.setIsAsc(1);
                } else {
                    queryDto.setIsAsc(0);
                }
            }
        }
        Integer pagesize = pageable.getSize();
        Integer current = pageable.getCurrent();
        Integer start = (current - 1) * pagesize;
        queryDto.setPagesize(pagesize);
        queryDto.setStart(start);
        List<WarningEarlyInfoListDto> listDtos = warningEarlyInfoDao.getWarningInfoListExport(queryDto);
        for (WarningEarlyInfoListDto dto : listDtos) {
            dto.setMsgStatusName(WarningMsgStatusEnums.get(dto.getMsgStatus()).getDesc());
            dto.setLevelName(WarningEarlyLevelEnum.get(dto.getLevel()).getDesc());
            dto.setParameter(WarningParameterEnums.get(dto.getParameter()).getDesc());
        }
        BeanUtils.copyProperties(pageable, page);
        page.setRecords(listDtos);
        //page.setTotal(total);
        return page;
    }
    /**
     * 计算不同类型预警总数
     *
     * @param pageable
     * @return
     */
    @Override
    public List<WarningEarlyInfoLevelDto> getLevelNum(Pageable<WarningEarlyInfoQueryDto> pageable) {
        Page<WarningEarlyInfoLevelDto> page = new Page<>();
        WarningEarlyInfoQueryDto queryDto = pageable.getQuery();
        if (queryDto == null) {
            queryDto = new WarningEarlyInfoQueryDto();
        }
        Integer pagesize = pageable.getSize();
        Integer current = pageable.getCurrent();
        Integer start = (current - 1) * pagesize;
        queryDto.setPagesize(pagesize);
        queryDto.setStart(start);
        List<WarningEarlyInfoLevelDto> listDtos = warningEarlyInfoDao.getWarningLevelNum(queryDto);
        return listDtos;
    }

    /**
     * 更新配置项下预警数量统计
     *
     * @param id
     */
    @Async(value = "threadPoolTaskExecutor")
    @Override
    public void updateByWarningCount(Integer id) {
        redisService.lock(WarningEarlyConfig.class, id, () -> {
            WarningEarlyConfig config = warningEarlyConfigService.selectById(id);
            if (Objects.isNull(config)) {
                return 0;
            }
            Integer msgCount = warningEarlyConfigDao.getMsgCount(id);//总数
            Integer msgIsComplet = warningEarlyConfigDao.getMsgIsComplet(id);//已处理
            Integer msgUntreated = warningEarlyConfigDao.getMsgUntreated(id);//未处理
            config.setMsgCount(msgCount);
            config.setMsgIsComplet(msgIsComplet);
            config.setMsgUntreated(msgUntreated);
            warningEarlyConfigService.updateById(config);
            return 0;
        });
    }
    /**
     * 电池预警通知
     *
     * @param batteryMsgdto
     * @return
     */
    @Async(value = "threadPoolTaskExecutor")
    @Override
    public void findWarningBatteryToDmsUser(WarningEarlyBatteryMsgdto batteryMsgdto) {
        log.info("###findWarningBatteryToDmsUser   电池预警通知   入参 = {}", JSONObject.toJSONString(batteryMsgdto));
        /**
         * 2、匹配预警名称
         * 3、匹配该电池预警记录，有没有已通知
         * 3、查找电池最新状态，有无使用中的订单，没有则查询dms_battery
         * 4、查找责任人，优先查电池绑定人，再查柜子
         * 5、写入预警并发送短信通知
         */
        redisService.lock(WarningEarlyInfo.class, batteryMsgdto.getParameter() + "_" + batteryMsgdto.getSn(), () -> {
            try {
                //是否插入预警记录 -- 默认插入（满足条件的重复预警不插入）
                boolean isInsertWarningEarlyInfo = Boolean.TRUE;

                /**
                 * 匹配预警规则
                 */
                WarningEarlyInfo earlyInfo = new WarningEarlyInfo();
                //2.匹配预警名称
                EntityWrapper<WarningEarlyConfig> warningEarlyConfigEntityWrapper = new EntityWrapper<>();
                warningEarlyConfigEntityWrapper.eq("parameter", batteryMsgdto.getParameter()).eq("is_deleted",0).orderBy("number", false);
                List<WarningEarlyConfig> warningEarlyConfigList = warningEarlyConfigService.selectList(warningEarlyConfigEntityWrapper);
                WarningEarlyConfig warningEarlyConfig = null;
                for (WarningEarlyConfig config : warningEarlyConfigList) {
                    if (config.isReq()) {//true 为 大于
                        if (config.getNumber() <= batteryMsgdto.getReportNumber()) {
                            warningEarlyConfig = config;
                            break;
                        }
                    } else {
                        if (config.getNumber() >= batteryMsgdto.getReportNumber()) {
                            warningEarlyConfig = config;
                            break;
                        }
                    }

                }

                if (!CommonUtil.isNullOrEmpty(warningEarlyConfig)) {


                    /**
                     * 查询预警记录
                     */
                    List<Integer> msgList = new ArrayList<>();
                    msgList.add(WarningMsgStatusEnums.PROCESSING_WAIT.getCode());
                    msgList.add(WarningMsgStatusEnums.PROCESSING_IN.getCode());
                    WarningEarlyInfo warningEarlyInfo = findWarningToDevice(batteryMsgdto.getSn(), batteryMsgdto.getParameter(), msgList);
                    if (!CommonUtil.isNullOrEmpty(warningEarlyInfo)) {
                        log.warn("该设备{}已经有预警：{}，当前：{}", warningEarlyInfo.getSn(), warningEarlyInfo.getWarningName(), WarningMsgStatusEnums.get(warningEarlyInfo.getMsgStatus()).getDesc());
                        warningEarlyInfo.setUtime(batteryMsgdto.getCtime());
                        //warningEarlyInfo.setReportNumber(batteryMsgdto.getReportNumber());

                        Integer warningCount = warningEarlyInfo.getWarningCount();
                        if(warningCount==null){
                            warningCount = 1;
                        }
                        warningEarlyInfo.setWarningCount((warningCount.intValue()+1));
                        updateById(warningEarlyInfo);

                        //判断是否为高温预警
                        if( WarningParameterEnums.check_error_CELL_TEMP.getCode().equals(batteryMsgdto.getParameter()) ||
                                WarningParameterEnums.BATTERY_CELL_HIGHEST_AND_LOWEST_TEMP.getCode().equals(batteryMsgdto.getParameter()) ||
                                WarningParameterEnums.BATTERY_CELL_HIGHEST_TEMP.getCode().equals(batteryMsgdto.getParameter()) ){
                            //同一个高温预警工单最大可预警次数
                            String maxTempWarningCount = SysConfigUtils.get(CommonSystemConfig.class).getMaxTempWarningCount();
                            if( warningCount >= Integer.parseInt(maxTempWarningCount)){
                                //预警次数已大于等于配置数、直接跳出
                                log.info("###findWarningBatteryToDmsUser 电池预警通知  电池高温预警次数已大于等于配置数={}、直接跳出", maxTempWarningCount);
                                return 0;
                            }
                            isInsertWarningEarlyInfo = Boolean.FALSE;

                        }else{
                            //非高温预警的、如果存在未处理的工单、直接跳出
                            return 0;
                        }
                    }



                    earlyInfo.setWarningName(warningEarlyConfig.getWarningName());//预警名称
                    earlyInfo.setWarningId(warningEarlyConfig.getId());//预警ID
                    earlyInfo.setCtime(batteryMsgdto.getCtime());//预警上报的时间，以记录时间为准
                    earlyInfo.setUtime(new Date());
                    earlyInfo.setParameter(warningEarlyConfig.getParameter());//参数名称
                    earlyInfo.setReportNumber(batteryMsgdto.getReportNumber());//预警上报数值
                    earlyInfo.setWarningNumber(warningEarlyConfig.getNumber());//预警阈值
                    earlyInfo.setWarningType(batteryMsgdto.getWarningType());//告警类型  1 硬件  2软件
                    earlyInfo.setLevel(warningEarlyConfig.getLevel());//告警级别
                    earlyInfo.setSn(batteryMsgdto.getSn());//设置电池条码
                    earlyInfo.setCabinetMac(batteryMsgdto.getCabinetMac());

                    //3、查找电池最新状态，有无使用中的订单，没有则查询dms_battery
                    EntityWrapper<OrderBase> orderBaseEntityWrapper = new EntityWrapper<>();
                    orderBaseEntityWrapper.eq("bar_sn", batteryMsgdto.getSn()).eq("order_status", OrderStatus.USING.getCode());
                    OrderBase usingOrder = orderBaseService.selectOne(orderBaseEntityWrapper);
                    //4、查找责任人，优先查电池绑定人，再查柜子
                    earlyInfo = this.getCabinetResponsible(batteryMsgdto, usingOrder, earlyInfo);
                    if (Objects.isNull(earlyInfo)) {
                        return 0;
                    }
                    earlyInfo.setInformUser(warningEarlyConfig.getInformUser());//额外通知人
                    earlyInfo.setInformUserMobile(warningEarlyConfig.getInformUserMobile());//额外通知人手机号
                    earlyInfo.setMsgForm(warningEarlyConfig.getMsgForm());//消息通知方式 0 全部  1  短信   2 钉钉

                    earlyInfo.setMsgStatus(0);//消息处理状态
                    earlyInfo.setCauses(batteryMsgdto.getCauses());
                    if (Objects.nonNull(warningEarlyConfig.getLockout())) {
                        if (warningEarlyConfig.getLockout().equals(1)) {
                            //加入缓存监控电池
                            // 电池条码不是ES开头（铁锂）
                            String sn = batteryMsgdto.getSn();
                            if(Objects.nonNull(sn) && !sn.startsWith("ES")){
                                this.cacheWarningBattery(earlyInfo.getCabinetMac(), sn);
                            }

                        }
                    }
                    String msgResult = "";
                    if (Objects.nonNull(warningEarlyConfig.getMsgForm())) {
                        earlyInfo.setIsMsg(1);
                        String[] msgForm = warningEarlyConfig.getMsgForm().split(",");
                        for (String form : msgForm) {// 1  短信   2 钉钉
                            if (form.equals("1")) {
                                msgResult += this.sendToMobile(warningEarlyConfig.getInformUserMobile(), earlyInfo);
                            } else if (form.equals("2")) {
                                msgResult += this.sendToDingTalk(earlyInfo, warningEarlyConfig, batteryMsgdto.getParameter());
                            }else if(form.equals("3")){
                                msgResult += this.callPhoneToAliyun(earlyInfo);
                            }
                        }
                    }
                    earlyInfo.setMsgResult(msgResult);
                    if (Objects.nonNull(msgResult)) {
                        earlyInfo.setMsgTime(new Date());//填充消息通知时间
                    }
                    if(isInsertWarningEarlyInfo){
                        //保存预警记录
                        insert(earlyInfo);
                    }
                    this.updateByWarningCount(earlyInfo.getWarningId());
                } else {
                    log.warn("没有匹配预警：{}", batteryMsgdto.getParameter());
                }
            } catch (Exception ex) {
                log.error("预警记录插入失败：{}" + ex.getMessage(), ex);
            }
            return 0;
        });

    }

    /**
     * 机智云上报预警通知
     *
     * @param kv
     * @return
     */
    //@Async(value = "threadPoolTaskExecutor")
    @Override
    public void findWarningBatteryGziwitsToDmsUser(JSONObject kv) {
        // 电池条码
        String barCode = "";
        Integer battery_soh = 0;
        Integer battery_soc = 0;
        Integer Cycle_Counter = 0;
        Integer PackVoltage = 0;
        String battery_alarm = "";
        String battery_error = "";
        Integer bat_temp = 0;
        try {
            barCode = kv.getString("sn");
            battery_soh = kv.getIntValue("battery_soh");
            battery_soc = kv.getIntValue("battery_soc");
            Cycle_Counter = kv.getIntValue("Cycle_Counter");
            PackVoltage = kv.getIntValue("PackVoltage");
            battery_alarm = kv.getString("battery_alarm");
            battery_error = kv.getString("battery_error");
            bat_temp = kv.getIntValue("bat_temp");
            byte[] bytes = Hex.decodeHex(barCode.toCharArray());
            barCode = new String(bytes).trim();
        } catch (Exception e) {
            log.error("电池预警异常，KV={}",kv.toJSONString());
            log.error("电池预警：电池条码解析错误={}", e);
            return;
        }
        if (barCode.isEmpty()) {
            log.error("电池预警：电池条码为空：" + kv.toJSONString());
            return;
        }
        WarningEarlyConfig warningEarlyConfigCache = null;
        String cacheConfig = redisService.getWarningEarlyCofig(WarningParameterEnums.check_error_CELL_TEMP.getCode());
        if (CommonUtil.isNullOrEmpty(cacheConfig)) {
            return;
        }
        warningEarlyConfigCache = gson.fromJson(cacheConfig, WarningEarlyConfig.class);
        if (bat_temp > warningEarlyConfigCache.getNumber()) {
            WarningEarlyBatteryGizwitsInfo gizwitsInfo = new WarningEarlyBatteryGizwitsInfo();
            gizwitsInfo.setCtime(new Date());
            gizwitsInfo.setBatterySoh(battery_soh);
            gizwitsInfo.setBatterySoc(battery_soc);
            gizwitsInfo.setCycleCounter(Cycle_Counter);
            gizwitsInfo.setPackVoltage(PackVoltage);
            gizwitsInfo.setBatteryAlarm(battery_alarm);
            gizwitsInfo.setSn(barCode);
            gizwitsInfo.setBatteryError(battery_error);
            gizwitsInfo.setBatTemp(bat_temp);
            gizwitsInfo.insert();
            WarningEarlyBatteryMsgdto batteryMsgdto = new WarningEarlyBatteryMsgdto();
            batteryMsgdto.setParameter(WarningParameterEnums.check_error_CELL_TEMP.getCode());
            batteryMsgdto.setSn(barCode);
            batteryMsgdto.setCtime(new Date());
            batteryMsgdto.setReportNumber(bat_temp.doubleValue());
            batteryMsgdto.setWarningType(1);
            batteryMsgdto.setBatteryInfo(gizwitsInfo);
            /**
             * 2、匹配预警名称
             * 3、匹配该电池预警记录，有没有已通知
             * 3、查找电池最新状态，有无使用中的订单，没有则查询dms_battery
             * 4、查找责任人，优先查电池绑定人，再查柜子
             * 5、写入预警并发送短信通知
             */
            String lockId= redisService.generateLockId(WarningEarlyBatteryGizwitsInfo.class,batteryMsgdto.getParameter() + "_" + batteryMsgdto.getSn());
            boolean islock = redisService.lock(lockId,true);
            if(!islock) {
                log.error("预警检测【Redis】 获取锁失败：{}", lockId);
                return;
            }
            //redisService.lock(WarningEarlyBatteryGizwitsInfo.class, batteryMsgdto.getParameter() + "_" + batteryMsgdto.getSn(), () -> {
            try {
                //是否插入预警记录 -- 默认插入（满足条件的重复预警不插入）
                boolean isInsertWarningEarlyInfo = Boolean.TRUE;

                /**
                 * 匹配预警规则
                 **/
                WarningEarlyInfo earlyInfo = new WarningEarlyInfo();
                //2.匹配预警名称
                EntityWrapper<WarningEarlyConfig> warningEarlyConfigEntityWrapper = new EntityWrapper<>();
                warningEarlyConfigEntityWrapper.eq("parameter", batteryMsgdto.getParameter()).orderBy("number", false);
                List<WarningEarlyConfig> warningEarlyConfigList = warningEarlyConfigService.selectList(warningEarlyConfigEntityWrapper);
                WarningEarlyConfig warningEarlyConfig = null;
                for (WarningEarlyConfig config : warningEarlyConfigList) {
                    if (config.isReq()) {//true 为 大于
                        if (config.getNumber() <= batteryMsgdto.getReportNumber()) {
                            warningEarlyConfig = config;
                            break;
                        }
                    } else {
                        if (config.getNumber() >= batteryMsgdto.getReportNumber()) {
                            warningEarlyConfig = config;
                            break;
                        }
                    }

                }


                if (!CommonUtil.isNullOrEmpty(warningEarlyConfig)) {


                    /**
                     * 查询预警记录
                     **/
                    List<Integer> msgList = new ArrayList<>();
                    msgList.add(WarningMsgStatusEnums.PROCESSING_WAIT.getCode());
                    msgList.add(WarningMsgStatusEnums.PROCESSING_IN.getCode());
                    WarningEarlyInfo warningEarlyInfo = findWarningToDevice(batteryMsgdto.getSn(), batteryMsgdto.getParameter(), msgList);
                    if (!CommonUtil.isNullOrEmpty(warningEarlyInfo)) {
                        log.warn("该设备{}已经有预警：{}，当前：{}", warningEarlyInfo.getSn(), warningEarlyInfo.getWarningName(), WarningMsgStatusEnums.get(warningEarlyInfo.getMsgStatus()).getDesc());
                        warningEarlyInfo.setUtime(batteryMsgdto.getCtime());

                        Integer warningCount = warningEarlyInfo.getWarningCount();
                        if(warningCount==null){
                            warningCount = 1;
                        }
                        warningEarlyInfo.setWarningCount((warningCount.intValue()+1));
                        updateById(warningEarlyInfo);

                        //判断是否为高温预警
                        if( WarningParameterEnums.check_error_CELL_TEMP.getCode().equals(batteryMsgdto.getParameter()) ||
                                WarningParameterEnums.BATTERY_CELL_HIGHEST_AND_LOWEST_TEMP.getCode().equals(batteryMsgdto.getParameter()) ||
                                WarningParameterEnums.BATTERY_CELL_HIGHEST_TEMP.getCode().equals(batteryMsgdto.getParameter()) ){
                            //同一个高温预警工单最大可预警次数
                            String maxTempWarningCount = SysConfigUtils.get(CommonSystemConfig.class).getMaxTempWarningCount();
                            if( warningCount >= Integer.parseInt(maxTempWarningCount)){
                                //预警次数已大于等于配置数、直接跳出
                                log.info("###findWarningBatteryGziwitsToDmsUser 机智云上报预警通知  电池高温预警次数已大于等于配置数={}、直接跳出", maxTempWarningCount);
                                return;
                            }
                            isInsertWarningEarlyInfo = Boolean.FALSE;

                        }else{
                            //非高温预警的、如果存在未处理的工单、直接跳出
                            return;
                        }
                    }


                    earlyInfo.setWarningName(warningEarlyConfig.getWarningName());//预警名称
                    earlyInfo.setWarningId(warningEarlyConfig.getId());//预警ID
                    earlyInfo.setCtime(batteryMsgdto.getCtime());//预警上报的时间，以记录时间为准
                    earlyInfo.setUtime(new Date());
                    earlyInfo.setParameter(warningEarlyConfig.getParameter());//参数名称
                    earlyInfo.setReportNumber(batteryMsgdto.getReportNumber());//预警上报数值
                    earlyInfo.setWarningNumber(warningEarlyConfig.getNumber());//预警阈值
                    earlyInfo.setWarningType(batteryMsgdto.getWarningType());//告警类型  1 硬件  2软件
                    earlyInfo.setLevel(warningEarlyConfig.getLevel());//告警级别
                    earlyInfo.setSn(batteryMsgdto.getSn());//设置电池条码
                    earlyInfo.setCabinetMac(batteryMsgdto.getCabinetMac());

                    //3、查找电池最新状态，有无使用中的订单，没有则查询dms_battery
                    EntityWrapper<OrderBase> orderBaseEntityWrapper = new EntityWrapper<>();
                    orderBaseEntityWrapper.eq("bar_sn", batteryMsgdto.getSn()).eq("order_status", OrderStatus.USING.getCode());
                    OrderBase usingOrder = orderBaseService.selectOne(orderBaseEntityWrapper);
                    //4、查找责任人，优先查电池绑定人，再查柜子
                    earlyInfo = this.getCabinetResponsible(batteryMsgdto, usingOrder, earlyInfo);
                    if (Objects.isNull(earlyInfo)) {
                        return;
                    }
                    earlyInfo.setInformUser(warningEarlyConfig.getInformUser());//额外通知人
                    earlyInfo.setInformUserMobile(warningEarlyConfig.getInformUserMobile());//额外通知人手机号
                    earlyInfo.setMsgForm(warningEarlyConfig.getMsgForm());//消息通知方式 0 全部  1  短信   2 钉钉

                    earlyInfo.setMsgStatus(0);//消息处理状态
                    earlyInfo.setCauses(batteryMsgdto.getCauses());
                    if (Objects.nonNull(warningEarlyConfig.getLockout())) {
                        if (warningEarlyConfig.getLockout().equals(1)) {
                            //加入缓存监控电池
                            this.cacheWarningBattery(earlyInfo.getCabinetMac(),batteryMsgdto.getSn());
                        }
                    }
                    String msgResult = "";
                    if (Objects.nonNull(warningEarlyConfig.getMsgForm())) {
                        earlyInfo.setIsMsg(1);
                        String[] msgForm = warningEarlyConfig.getMsgForm().split(",");
                        for (String form : msgForm) {// 1  短信   2 钉钉
                            if (form.equals("1")) {
                                msgResult += this.sendToMobile(warningEarlyConfig.getInformUserMobile(), earlyInfo);
                            } else if (form.equals("2")) {
                                msgResult += this.sendToDingTalk(earlyInfo, warningEarlyConfig, batteryMsgdto.getParameter());
                            }else if(form.equals("3")){
                                msgResult += this.callPhoneToAliyun(earlyInfo);
                            }
                        }
                    }
                    earlyInfo.setMsgResult(msgResult);
                    if (Objects.nonNull(msgResult)) {
                        earlyInfo.setMsgTime(new Date());//填充消息通知时间
                    }
                    if(isInsertWarningEarlyInfo){
                        insert(earlyInfo);
                    }
                    this.updateByWarningCount(earlyInfo.getWarningId());
                } else {
                    log.warn("没有匹配预警：{}", batteryMsgdto.getParameter());
                }
            } catch (Exception ex) {
                log.error("预警记录插入失败：{}" + ex.getMessage(), ex);
            }
            return;
            // });
        }
    }


    public WarningEarlyInfo getCabinetResponsible(WarningEarlyBatteryMsgdto batteryMsgdto, OrderBase usingOrder, WarningEarlyInfo warningEarlyInfo) {
        WarningEarlyInfo earlyInfo = warningEarlyInfo;
        DmsUser dmsUser = null;
        String address = "";
        try {
            if (CommonUtil.isNullOrEmpty(usingOrder)) {
                //没有订单，查询dms_battery
                DmsBattery dmsBattery = dmsBatteryService.selectOne(new EntityWrapper<DmsBattery>().eq("bar_code", batteryMsgdto.getSn()));
                if (Objects.nonNull(dmsBattery)) {
                    if (!dmsBattery.getStatus().equals(BatteryStatus.SERVICE_CABINET.getCode())) {
                        address += BatteryStatus.get(dmsBattery.getStatus()).getDesc() + "";
                    }

                    earlyInfo.setProvince(dmsBattery.getProvince());
                    earlyInfo.setCity(dmsBattery.getCity());

                    if(!StringUtils.isEmpty(dmsBattery.getCabinetMac())){
                        earlyInfo.setCabinetMac(dmsBattery.getCabinetMac());//从dms_battery取柜子Mac
                    }
                    if(dmsBattery.getCabinetDoor()!=null){
                        earlyInfo.setCabinetIdx(String.valueOf(dmsBattery.getCabinetDoor()));//从dms_battery取单元仓
                    }

                    if (Objects.nonNull(dmsBattery.getUserId()) || Objects.nonNull(dmsBattery.getCabinetMac())) {  //满足柜子Mac和user 一个就进入条件
                        if (Objects.nonNull(dmsBattery.getUserId())) {
                            dmsUser = dmsUserService.selectById(dmsBattery.getUserId());
                            address += TerminalEnums.get(dmsUser.getTerminal()).getDesc();
                            if (Objects.nonNull(dmsUser.getDepotId())) {
                                DmsDepot dmsDepot = dmsDepotService.selectById(dmsUser.getDepotId());
                                address += "-" + dmsDepot.getDepotName();
                            }

                        } else {
                            DmsUserBindCabinet dmsUserBindCabinet = dmsUserBindCabinetService.selectOne(
                                    new EntityWrapper<DmsUserBindCabinet>().eq("cabinet_mac", dmsBattery.getCabinetMac()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
                            if (Objects.nonNull(dmsUserBindCabinet)) {
                                earlyInfo.setCabinetName(dmsUserBindCabinet.getCabinetName());//从绑定的柜子取柜子名称

                                dmsUser = dmsUserService.selectById(dmsUserBindCabinet.getUserId());

                            } else {
                                log.error("没有找到对应的柜子绑定库存电池：{}", batteryMsgdto.getSn());
                            }
                        }
                    } else {
                        log.error("没有找到对应的DMS电池绑定责任人：{}", batteryMsgdto.getSn());
                    }

                    if(StringUtils.isEmpty(earlyInfo.getCabinetName())){
                        //获取站点名称
                        DeviceExtCabinetDto deviceExtCabinetDto = deviceService.getCabinetDeviceInfo(earlyInfo.getCabinetMac());
                        if(deviceExtCabinetDto!=null){
                            earlyInfo.setCabinetName(deviceExtCabinetDto.getName());
                            earlyInfo.setProvince(deviceExtCabinetDto.getProvince());
                            earlyInfo.setCity(deviceExtCabinetDto.getCity());
                            address = deviceExtCabinetDto.getAddress();
                        }
                    }

                } else {
                    log.error("没有找到对应的DMS库存电池：{},不记录", batteryMsgdto.getSn());
                    return null;
                }
            } else {
                //有订单的处理
                earlyInfo.setOrderNo(usingOrder.getOrderNo());
                earlyInfo.setCabinetMac(usingOrder.getRentalCabinetMac());
                earlyInfo.setCabinetName(usingOrder.getRentalCabinetName());
                earlyInfo.setCabinetIdx(usingOrder.getRentalCabinetIndex().toString());
                address = BatteryStatus.SERVICE_ORDER.getDesc();
                //找订单中借出的柜子
                DmsUserBindCabinet dmsUserBindCabinet = dmsUserBindCabinetService.selectOne(
                        new EntityWrapper<DmsUserBindCabinet>().eq("cabinet_mac", usingOrder.getRentalCabinetMac()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
                if (Objects.nonNull(dmsUserBindCabinet)) {
                    dmsUser = dmsUserService.selectById(dmsUserBindCabinet.getUserId());
                } else {
                    log.error("没有找到使用中订单的柜子绑定责任人：{}", usingOrder.getRentalCabinetName());
                }
            }

            if (Objects.nonNull(dmsUser)) {//填充DMS user 用户信息
                earlyInfo.setCabinetResponsible(dmsUser.getUsername());
                earlyInfo.setCabinetResponsibleMobile(dmsUser.getMobile());
                earlyInfo.setDmsUserId(dmsUser.getId());
            }else{
                earlyInfo.setCabinetResponsible("未绑定责任人");
            }

            /*if (Objects.nonNull(earlyInfo.getCabinetMac())) {//如果有柜子信息，取柜子地址
                DeviceExtCabinetDto deviceExtCabinetDto = deviceService.getCabinetDeviceInfo(earlyInfo.getCabinetMac());
                earlyInfo.setProvince(deviceExtCabinetDto.getProvince());
                earlyInfo.setCity(deviceExtCabinetDto.getCity());
                //earlyInfo.setAddress(deviceExtCabinetDto.getAddress());
            }*/

            earlyInfo.setAddress(address);
        } catch (Exception ex) {
            log.error("查询责任人信息异常", ex);
        }
        return earlyInfo;
    }
    /**
     * 查找有无预警信息
     *
     * @param sn
     * @param parameter  参数标识
     * @param msgStatus
     * @return
     */
    @Override
    public WarningEarlyInfo findWarningToDevice(String sn, String parameter, List<Integer> msgStatus) {
        //判断有没有该电池预警，已经有预警了，就不再处理，只更新时间
        EntityWrapper<WarningEarlyInfo> earlyInfoEntityWrapper = new EntityWrapper<>();
        List<Integer> msgList = new ArrayList<>();
        msgList.add(WarningMsgStatusEnums.PROCESSING_WAIT.getCode());
        msgList.add(WarningMsgStatusEnums.PROCESSING_IN.getCode());
        earlyInfoEntityWrapper.eq("sn", sn).eq("parameter", parameter).in("msg_status", msgStatus);
        WarningEarlyInfo warningEarlyInfo = selectOne(earlyInfoEntityWrapper);
        return warningEarlyInfo;
    }

    /**
     * 缓存，并且根据实际情况，下发整柜查询，实时禁用仓门
     *
     * @param cabinetMac
     * @param sn
     */
    private void cacheWarningBattery(String cabinetMac, String sn) {
        try {
            redisService.cacheWarningDevice(sn);
            //判断是否在柜子
            if (Objects.nonNull(cabinetMac)) {
                Device device = deviceService.getDeviceByMac(cabinetMac);
                if (Objects.nonNull(device)) {
                    boliweiCtrlService.sendFindCabinetDoors(device);
                    log.info("预警-发送查询整柜信息");
                }
            }
        } catch (Exception ex) {
            log.error("缓存预警设备监控异常:{}", ex);
        }
    }
    /**
     * 发送短信提醒预警
     *
     * @param inFormUserMobile
     * @param earlyInfo
     * @return
     */
    public String sendToMobile(String inFormUserMobile, WarningEarlyInfo earlyInfo) {
        String msgResult = "短信推送：";

        //发送的手机号
        List<String> listMobile = new ArrayList<>();
        if (Objects.nonNull(earlyInfo.getCabinetResponsibleMobile())) {
            listMobile.add(earlyInfo.getCabinetResponsibleMobile());//添加柜子处理人的电话
        }
        if(!StringUtils.isEmpty(inFormUserMobile)){
            String[] inFormUser = inFormUserMobile.split(",");
            for (String userMobile : inFormUser) {
                if(!StringUtils.isEmpty(userMobile)){
                    listMobile.add(userMobile);
                }
            }
        }

        if(CollectionUtils.isEmpty(listMobile)){
            return msgResult+"没有可通知的手机号码 ";
        }

        String cabinet = StringUtils.isEmpty(earlyInfo.getCabinetName()) ? "--" : earlyInfo.getCabinetName()
                + (StringUtils.isEmpty(earlyInfo.getCabinetIdx()) ? "" : " - " + earlyInfo.getCabinetIdx() + "号仓");

        //{$var}预警通知！{$var}发生{$var}预警，请立刻处理。
        //预警短信模板变量
        List<String> params = new ArrayList<>();
        params.add(WarningEarlyLevelEnum.get(earlyInfo.getLevel()).getDesc()+" ");
        params.add(cabinet+" ");
        params.add(earlyInfo.getWarningName());

        //短信发送参数
        JSONObject sendMsgParamDTO = new JSONObject();
        sendMsgParamDTO.put("type", "6");//6=预警通知
        sendMsgParamDTO.put("mobileList", listMobile);
        sendMsgParamDTO.put("params", params);
        sendMsgParamDTO.put("source", "dms_warning_notice");
        //获取消息服务-短信发送接口地址
        String msgUrl = SysConfigUtils.get(CommonSystemConfig.class).getMessageServerHost();
        msgUrl += "/message-server/sendSmsMsg";
        log.info("###sendToMobile  发送短信消息至消息服务   入参 = "+JSONObject.toJSONString(sendMsgParamDTO));
        ResponseEntity<ResponseObject> sendResult= restTemplate.postForEntity(msgUrl, sendMsgParamDTO, ResponseObject.class);
        log.info("###sendToMobile  发送短信消息至消息服务   出参 = "+JSONObject.toJSONString(sendResult));
        if(sendResult!=null && sendResult.getBody() != null && "0".equals(sendResult.getBody().getCode())){
            //发送成功
            msgResult += "发送成功 ";
        }else{
            if(sendResult!=null && sendResult.getBody() != null){
                msgResult += sendResult.getBody().getMessage();
            }else{
                msgResult += "发送失败 ";
            }
        }
        msgResult = msgResult.length() > 200 ? msgResult.substring(0, 200) : msgResult;
        return msgResult;
    }

    /**
     * 推送消息至 钉钉
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/06/09 17:28
     * @param earlyInfo
     * @param earlyConfig
     * @param parameter
     * @return java.lang.String
     **/
    public String sendToDingTalk(WarningEarlyInfo earlyInfo, WarningEarlyConfig earlyConfig, String parameter) {
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(earlyInfo.getCtime());
        String msg = "钉钉推送：";
        String cabinet = StringUtils.isEmpty(earlyInfo.getCabinetName()) ? "--" : earlyInfo.getCabinetName() + (StringUtils.isEmpty(earlyInfo.getCabinetIdx()) ? "" : " - " + earlyInfo.getCabinetIdx() + "号仓");
        String addres = StringUtils.isEmpty(earlyInfo.getAddress()) ? "" : earlyInfo.getAddress();
        String city = StringUtils.isEmpty(earlyInfo.getProvince()) ? "" : earlyInfo.getProvince() + (StringUtils.isEmpty(earlyInfo.getCity()) ? "" : earlyInfo.getCity());
        if (StringUtils.isEmpty(addres) && StringUtils.isEmpty(city)) {
            city = "--";
        }
        String orderNo = StringUtils.isEmpty(earlyInfo.getOrderNo()) ? "--" : earlyInfo.getOrderNo();
        String userName = "";
        if (Objects.nonNull(earlyInfo.getCabinetResponsible())) {
            userName = earlyInfo.getCabinetResponsible();
            if (!StringUtils.isEmpty(earlyInfo.getCabinetResponsibleMobile())) {
                userName += " [ " + earlyInfo.getCabinetResponsibleMobile() + " ]";
            }
        }
        String userName2 = "--";
        if (!StringUtils.isEmpty(earlyInfo.getInformUser())) {
            userName2 = earlyInfo.getInformUser();
            if (!StringUtils.isEmpty(earlyInfo.getInformUserMobile())) {
                userName2 += " [ " + earlyInfo.getInformUserMobile() + " ]";
            }
        }

        //判断是否加入 火 的表情图案
        String fire = "";
        if( WarningParameterEnums.check_error_CELL_TEMP.getCode().equals(parameter) ||
                WarningParameterEnums.BATTERY_CELL_HIGHEST_AND_LOWEST_TEMP.getCode().equals(parameter) ||
                WarningParameterEnums.BATTERY_CELL_HIGHEST_TEMP.getCode().equals(parameter) ){
            fire = "[火][火][火]";
        }

        //预警模板
        /*
            {级别}【{预警标题}】
            SN：{设备编码}
            站点：{站点名称}-{舱门编号}
            时间：{预警时间}
            订单：{订单编号}
            处理人：{当前流转负责人}
            通知人：{额外通知人}
            位置：{站点详细地址}
            -------------------------
            原因：{参数}{条件}{阈值}
        */
        StringBuffer content = new StringBuffer();
        content.append(WarningEarlyLevelEnum.get(earlyInfo.getLevel()).getDesc());
        content.append("【").append(fire).append(earlyInfo.getWarningName()).append("】\n");
        content.append("SN：").append(earlyInfo.getSn()).append("\n");
        content.append("站点：").append(cabinet).append("\n");
        content.append("时间：").append(time).append("\n");
        content.append("订单：").append(orderNo).append("\n");
        content.append("处理人：").append(userName).append("\n");
        content.append("通知人：").append(userName2).append("\n");
        content.append("位置：").append(city + addres).append("\n");
        content.append("-------------------------").append("\n");
        content.append("原因：").append(StringUtils.isEmpty(earlyInfo.getCauses()) ? "--" : earlyInfo.getCauses().replaceAll("\\n", " "));

        //消息内容
        JSONObject jsonContent = new JSONObject();
        jsonContent.put("content", content.toString());
        JSONArray jsonArr = new JSONArray();
        jsonArr.add(jsonContent);

        try {
            String pushType = SysConfigUtils.get(CommonSystemConfig.class).getPushTodingdingType();
            String url = HttpUtils.WEBHOOK_TOKEN_TEST;
            if(!StringUtils.isEmpty(fire)){
                //高温电池预警推送群
                if ("prod".equals(pushType)) {
                    url = SysConfigUtils.get(CommonSystemConfig.class).getDmsHighTempWarningDDUrl();
                }else{
                    url = SysConfigUtils.get(CommonSystemConfig.class).getPushDDForTestUrl();
                }
            }else{
                //普通预警推送群
                if ("prod".equals(pushType)) {
                    //判断配置消息URL是否有填写，没有填写则推送默认群
                    if (StringUtils.isEmpty(earlyConfig.getMsgUrl())) {
                        //没有填写，取默认配置
                        url = SysConfigUtils.get(CommonSystemConfig.class).getPushDDBatteryInfoWarningEarly();
                    } else {
                        if (earlyConfig.getMsgUrl().length() > 5) {
                            url = earlyConfig.getMsgUrl();
                        }else{
                            //长度不够也取默认配置
                            url = SysConfigUtils.get(CommonSystemConfig.class).getPushDDBatteryInfoWarningEarly();
                        }
                    }
                } else {
                    url = SysConfigUtils.get(CommonSystemConfig.class).getPushDDForTestUrl();
                }
            }
            if (StringUtils.isEmpty(url)) {
                return "没有配置推送地址 ";
            }

            //消息参数
            JSONObject sendMsgParamDTO = new JSONObject();
            sendMsgParamDTO.put("type", "1");//1=文本消息
            sendMsgParamDTO.put("url", url);
            sendMsgParamDTO.put("content", jsonArr);
            sendMsgParamDTO.put("source", "dms_warning_notice");
            //获取消息服务-短信发送接口地址
            String msgUrl = SysConfigUtils.get(CommonSystemConfig.class).getMessageServerHost();
            msgUrl += "/message-server/sendDingDingMsg";
            log.info("###sendToDingTalk  发送钉钉消息至消息服务   入参 = "+JSONObject.toJSONString(sendMsgParamDTO));
            ResponseEntity<ResponseObject> sendResult= restTemplate.postForEntity(msgUrl, sendMsgParamDTO, ResponseObject.class);
            log.info("###sendToDingTalk  发送钉钉消息至消息服务   出参 = "+JSONObject.toJSONString(sendResult));
            if(sendResult!=null && sendResult.getBody() != null && "0".equals(sendResult.getBody().getCode())){
                //发送成功
                msg += "发送成功 ";
            }else{
                if(sendResult!=null && sendResult.getBody() != null){
                    msg += sendResult.getBody().getMessage();
                }else{
                    msg += "发送失败 ";
                }
            }
        } catch (Exception e) {
            log.error("###sendToDingTalk  推送钉钉消息  异常", e);
        }
        msg = msg.length() > 200 ? msg.substring(0, 200) : msg;
        return msg;
    }



    /**
     * 语音通知
     *
     * @Author 胡剑波（Bruce）
     * @Date  2020/06/09 16:13
     * @param earlyInfo
     * @return java.lang.String
     **/
     private String callPhoneToAliyun(WarningEarlyInfo earlyInfo){
        String msg = "拨打电话：";

        Device device = deviceService.getDeviceByMac (earlyInfo.getCabinetMac());
        if (Objects.isNull ( device)){
            return msg +"没有找到设备信息 ";
        }

        //获取地区通知人员名单
        List<WarningPhoneCallNoticeConfigDto> phoneCallNoticeList = warningPhoneCallNoticeConfigDao.queryListByCity(device.getCity());
        if(CollectionUtils.isEmpty(phoneCallNoticeList)){
            return msg + device.getCity() + "没有配置电话通知人员名单 ";
        }

        String cabinet = device.getName();
        if(cabinet.lastIndexOf("站") == (cabinet.length()-1) ){
            //最后一个字符是站的、去掉
            cabinet = cabinet.substring(0, cabinet.length()-1);
        }

        List<String> mobileList = new ArrayList<>();
        phoneCallNoticeList.forEach(dto -> {
            mobileList.add(dto.getMobileNo());
        });

        //骑士换电紧急预警通知！${site}站，发生${warning}预警，请立刻处理。
        //预警模板变量
         Map<String, String> params = new HashMap<>();
         params.put("site", cabinet);
         params.put("warning", earlyInfo.getWarningName());

        //消息参数
        JSONObject sendMsgParamDTO = new JSONObject();
        sendMsgParamDTO.put("type", "1");//1：预警通知
        sendMsgParamDTO.put("mobileList", mobileList);
        sendMsgParamDTO.put("params", params);
        sendMsgParamDTO.put("source", "dms_warning_notice");
        //获取消息服务-语音发送接口地址
        String msgUrl = SysConfigUtils.get(CommonSystemConfig.class).getMessageServerHost();
        msgUrl += "/message-server/sendVoicePhone";
        log.info("###sendToDingTalk  发送语音消息至消息服务   入参 = "+JSONObject.toJSONString(sendMsgParamDTO));
        ResponseEntity<ResponseObject> sendResult= restTemplate.postForEntity(msgUrl, sendMsgParamDTO, ResponseObject.class);
        log.info("###sendToDingTalk  发送语音消息至消息服务   出参 = "+JSONObject.toJSONString(sendResult));
        if(sendResult!=null && sendResult.getBody() != null && "0".equals(sendResult.getBody().getCode())){
            //发送成功
            msg += "发送成功 ";
        }else{
            if(sendResult!=null && sendResult.getBody() != null){
                msg += sendResult.getBody().getMessage();
            }else{
                msg += "发送失败 ";
            }
        }
        msg = msg.length() > 200 ? msg.substring(0, 200) : msg;
        return msg;
    }



}
