package com.gizwits.lease.coupon.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.QueryResolverUtils;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.app.utils.LeaseUtil;
import com.gizwits.lease.company.dto.CompanyFinanceDepositDto;
import com.gizwits.lease.company.entity.CompanyUser;
import com.gizwits.lease.company.service.CompanyUserService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.*;
import com.gizwits.lease.coupon.dto.*;
import com.gizwits.lease.coupon.entity.Coupon;
import com.gizwits.lease.coupon.entity.CouponData;
import com.gizwits.lease.coupon.dao.CouponDataDao;
import com.gizwits.lease.coupon.entity.CouponKey;
import com.gizwits.lease.coupon.service.CouponDataService;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.lease.coupon.service.CouponService;
import com.gizwits.lease.enums.CouponDataUsed;
import com.gizwits.lease.enums.CouponType;
import com.gizwits.lease.constant.TimePackOrderFromType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.packages.dao.TimePackageOrderDao;
import com.gizwits.lease.packages.entity.TimePackageOrder;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.TestUserService;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.AesEncodeUtil;
import com.gizwits.lease.util.AesTools;
import com.gizwits.lease.util.DateUtil;
import com.gizwits.lease.util.PageUtil;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.gizwits.lease.wallet.service.UserWalletChargeOrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * 优惠券-用户领取使用情况 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2018-08-09
 */
@Service
public class CouponDataServiceImpl extends ServiceImpl<CouponDataDao, CouponData> implements CouponDataService {

    protected final static Logger logger = LoggerFactory.getLogger("COUPON_LOGGER");
    private final static Integer validFlag = -1;  //标识永久有效


    @Autowired
    private UserService userService;

    @Autowired
    private UserWalletChargeOrderService userWalletChargeOrderService;

    @Autowired
    private TimePackageOrderService timePackageOrderService;
    @Autowired
    private TestUserService testUserService;
    @Autowired
    private CompanyUserService companyUserService;

    @Autowired
    private CouponDataDao couponDataDao;

    @Autowired
    private CouponService couponService;
    @Autowired
    private FeeStandardService feeStandardService;
    @Autowired
    private TimePackageOrderDao timePackageOrderDao;



    /**
     * 通过openId查询我的优惠券
     * @param pageable
     * @param used
     * @return
     */
    @Override
    public Page<CouponDataDto> listPage(Pageable<CouponDataDto> pageable, Integer used) {
        Page<CouponData> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        User user = userService.getCurrentUser();
        if (ParamUtil.isNullOrEmptyOrZero(user)) {
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
        Integer userId = user.getId();
        logger.info("查询用户的优惠券记录：userId="+userId);
        //TODO 查询该用户，且未删除的优惠券
        EntityWrapper<CouponData> wrapper = new EntityWrapper<CouponData>();
        wrapper.eq("user_id", userId).eq("is_delete", 0)
                .orderBy("used").orderBy("ctime",false).eq("is_give",0);
        if(Objects.nonNull(pageable.getQuery())){
            if( pageable.getQuery().getUsed() != null){
                //搜索已使用
                wrapper.eq("used",pageable.getQuery().getUsed());
            }
            if(pageable.getQuery().getType() != null){
                wrapper.eq("type",pageable.getQuery().getType());
            }
        }

        Page<CouponData> dataPage = selectPage(page,QueryResolverUtils.parse(pageable.getQuery(),wrapper));

        List<CouponData> dataList = dataPage.getRecords();
        List<CouponDataDto> dataDtos = new ArrayList<>();
        Page<CouponDataDto> resultDto = new Page<>();
        for(CouponData couponData : dataList ){
            //过期显示失效
            if( !CouponDataUsed.CONSUMED.getUsed().equals(couponData.getUsed()) &&
                    !CouponDataUsed.INVALID.getUsed().equals(couponData.getUsed()) &&
                    !validFlag.equals(couponData.getPermanentValidity()) &&

                    new Date().after(couponData.getValidTime())){
                couponData.setUsed(CouponDataUsed.INVALID.getUsed());
                couponData.updateById();
            }
            CouponDataDto couponDataDto = getCouponDataDto(couponData);
            dataDtos.add(couponDataDto);
        }
        BeanUtils.copyProperties(dataPage, resultDto);
        resultDto.setRecords(dataDtos);
        logger.info("翻页记录：userId="+userId+" used="+used +"  pageable="+pageable);
        //List<CouponDataDto> couponDataDtos = baseMapper.listCouponDataPage(pageable,userId,used);
        return resultDto;
    }

    //  注意 有加密id
    public CouponDataDto getCouponDataDto(CouponData couponData){
        CouponDataDto dto = new CouponDataDto();
        dto.setCity(couponData.getCity());
        dto.setCouponKey(couponData.getCouponKey());
        dto.setCtime(couponData.getCtime());

        //加密id
        String encrypt = AesTools.encrypt(couponData.getId() + "");

        dto.setId(couponData.getId());
        dto.setEncryId(encrypt);
        dto.setProvince(couponData.getProvince());
        dto.setType(couponData.getType());
        dto.setUsed(couponData.getUsed());
        dto.setUserId(couponData.getUserId());
        dto.setValidTime(couponData.getValidTime());
        dto.setNum(couponData.getNum());
        dto.setFree(couponData.getFree());
        dto.setUnit(couponData.getUnit());
        dto.setFreeFlag(couponData.getFreeFlag());
        dto.setPermanentValidity(couponData.getPermanentValidity());
        dto.setGiveType(couponData.getGive());
        //是否可分享
        Coupon coupon = couponService.selectById(couponData.getCouponId());
        if(Objects.nonNull(coupon)){
            dto.setGiveType(coupon.getGiveType());
        }
        return dto;
    }
    /** 使用优惠券
     * @param couponDataDto
     * @return
     */
    @Override
    public boolean used(CouponDataDto couponDataDto) {

        User user = userService.getCurrentUser();
        if (ParamUtil.isNullOrEmptyOrZero(user)) {
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
        String couponKey = couponDataDto.getCouponKey();

        Integer userId = user.getId();
        logger.info("查询用户的优惠券记录：userId={},优惠券：{}",userId,couponDataDto.getCouponKey());
        //TODO 查询该用户，且未删除的优惠券
        EntityWrapper<CouponData> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("user_id", userId).eq("is_delete", 0).eq("coupon_key",couponDataDto.getCouponKey());
        CouponData couponData = selectOne(entityWrapper);
        if(couponData == null){
            //map.put("used",LeaseExceEnums.COUPONDATA_SELECT_NULL_ERROR.getMessage());
            //map.put("status","-1");
            LeaseException.throwSystemException(LeaseExceEnums.COUPONDATA_SELECT_NULL_ERROR);
            //return map;
        }

        //判断红包是否已分享被领取(用分享放红包红，被别人领取，在页面未刷新数据，然后使用红包情况)
        if(Objects.nonNull(couponData.getGive()) && couponData.getGive() == 1 ){
            entityWrapper = new EntityWrapper<>();
            entityWrapper.eq("user_id", userId).eq("is_delete", 0).eq("coupon_key",couponDataDto.getCouponKey()).eq("is_give", 0);
            CouponData newCouponData = selectOne(entityWrapper);
            if(Objects.isNull(newCouponData)){
                LeaseException.throwSystemException(LeaseExceEnums.COUPON_NOT_GIVE);
            }
            //如果用户红包已被领取，就判断是否有改红包最新的领取数据，有的话覆盖老数据（场景：红包分享别人领取后，那个人有分享给自己并领取（产品允许这样））
            couponData = newCouponData;

        }

        //TODO 判断优惠券是否到期

        if( !validFlag.equals(couponData.getPermanentValidity()) && couponData.getValidTime().before(new Date())){
            //map.put("used",LeaseExceEnums.COUPONDATA_VALIDTIME_ERROR.getMessage());
            //map.put("status","-1");
            couponData.setUsed(CouponDataUsed.INVALID.getUsed());
            updateById(couponData);
            LeaseException.throwSystemException(LeaseExceEnums.COUPONDATA_VALIDTIME_ERROR);
            //return map;
        }

        Integer used = couponData.getUsed();
        boolean is_used =false;
        switch (used){
            case 1://未使用
                // TODO 执行领取
                logger.info("执行领取");

                is_used= couponDataByTypeReceive(couponData);
                break;
            case 2:
                logger.info("优惠券："+CouponDataUsed.CONSUMED.getMessage());
                break;
            default:
                logger.info("优惠券："+CouponDataUsed.DEFAUILT.getMessage());
                break;
        }

        return is_used;
    }

    public boolean couponDataByTypeReceive(CouponData couponData){

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Map<String,String> map = new HashMap<>();
        //TODO 先查询有无交过押金
        EntityWrapper<UserWalletChargeOrder> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("user_id", couponData.getUserId())
                .eq("status", UserWalletChargeOrderType.FINISH.getCode())
                .eq("wallet_type", WalletEnum.DEPOSIT.getCode())
                .eq("city",couponData.getCity())
                .eq("province",couponData.getProvince())
                .last("limit 1");
        UserWalletChargeOrder userWalletOrder = userWalletChargeOrderService.selectOne(entityWrapper);
        if(Objects.isNull(userWalletOrder)){
            User user = userService.getUserByIdOrOpenidOrMobile(couponData.getUserId()+"");
            userWalletOrder = new UserWalletChargeOrder();

            logger.info("开始检查企业免押用户：{}", user.getId());
            //TODO 企业免押用户 2018-9-3 14:24:05 fzr
            CompanyUser companyUser = companyUserService.getCompanyUser(user.getId());
            //判断地区是否相同，不相同报跳else
            if (companyUser != null && companyUser.getCity().equals(couponData.getCity())) {
                logger.info("押金查询，查找到{}企业用户：{}，套餐有效期到{}", companyUser.getCompanyName(), user.getNickname(), companyUser.getTimePackageValidTime());
                userWalletOrder.setFee(companyUser.getFee().doubleValue());
                userWalletOrder.setProvince(companyUser.getProvince());
                userWalletOrder.setCity(companyUser.getCity());
                userWalletOrder.setUserId(companyUser.getUserId());
            } else {
                logger.error("未查询到{}押金", couponData.getCity());
                /*map.put("used","您需要先缴纳"+couponData.getCity()+"押金");
                map.put("status","-1");*/
                LeaseException.throwSystemException(LeaseExceEnums.BOLIWEI_NO_DEPOSIT, couponData.getCity());

            }
        }
        logger.info("用户押金情况 ChargeOrderNo:{},userID:{},Status:{},Fee:{}",userWalletOrder.getChargeOrderNo(),userWalletOrder.getUserId(),userWalletOrder.getStatus() ,userWalletOrder.getFee());
//        //TODO 交过押金，查询有无该城市月卡订单，如没有月卡订单，则创建月卡，如果有月卡订单，则叠加计时
//        logger.info("查询城市：{}，省份：{}",couponData.getCity(),couponData.getProvince());
//        EntityWrapper<TimePackageOrder> packageOrderEntityWrapper = new EntityWrapper<TimePackageOrder>();
//        packageOrderEntityWrapper.eq("user_id", couponData.getUserId())
//                .eq("status", UserWalletChargeOrderType.PAYED.getCode())
//                .eq("city",couponData.getCity())
//                .eq("province",couponData.getProvince())
//                .gt("valid_time",new Date())
//                .orderBy("valid_time",false)
//                .last("limit 1");
//        //TODO 没有有效的月卡下，直接创建新的月卡订单
//        boolean isCreatetimepackOrder = true;

//        TimePackageOrder timePackageOrder = timePackageOrderService.selectOne(packageOrderEntityWrapper);
//        if(Objects.nonNull(timePackageOrder)){
//            isCreatetimepackOrder = false;
//            logger.info("用户月卡情况 OrderNo:{},user_id:{}，ValidTime：{}",timePackageOrder.getOrderNo(),timePackageOrder.getUserId() ,sdf.format(timePackageOrder.getValidTime()));
//        }

        //判断用户是否满足使用条件 包括 用户类型、产品类型（优惠券分享需求）
        Coupon coupon = couponService.selectById(couponData.getCouponId());
        Integer productType = coupon.getProductType(); //产品类型 0 单电；1 双电
        if(Objects.nonNull(productType)){    // 天数券规则是必须有地区
            //取地区单双电
            FeeStandard feeStandard = feeStandardService.getFeeStandard(couponData.getCity());
            if(Objects.nonNull(feeStandard)){
                Integer serviceType = feeStandard.getServiceType();
                if(productType != serviceType){
                    LeaseException.throwSystemException(LeaseExceEnums.UNUSE_COUPON);
                }
            }
        }
        Integer userType = coupon.getUserType(); //用户类型  0 全部用户；1 新用户；2 活跃用户；3  非活跃用户；4 回流用户
        if(Objects.nonNull(userType)){
            Integer day = 0;
            Integer userId = couponData.getUserId();
            Date ctime = couponData.getCtime();
            TimePackageOrder timePackageOrder = null;
            switch (userType){
                case 0 :
                    break;
                case 1:
                    timePackageOrder = timePackageOrderService.selectOne(new EntityWrapper<TimePackageOrder>().eq("user_id", userId).last("limit 1"));
                    if(Objects.nonNull(timePackageOrder)){
                        LeaseException.throwSystemException(LeaseExceEnums.NEW_USER_COUPON);
                    }
                    break;
                /*case 2 :
                    day = SysConfigUtils.get(CommonSystemConfig.class).getActiveUser();
                    Date ctime = couponData.getCtime();  // 领取时间
                    if(){

                    }
                    break;*/
                case 3:
                    day = SysConfigUtils.get(CommonSystemConfig.class).getInactiveUser();
                    Date startDay = DateUtil.addDay(ctime, -day);
                    timePackageOrder = timePackageOrderDao.getTimePackageOrder(userId, startDay, ctime);
                    if(Objects.nonNull(timePackageOrder)){
                        LeaseException.throwSystemException(LeaseExceEnums.NEW_USER_COUPON);
                    }

                    break;
                case 4 :
                    day = SysConfigUtils.get(CommonSystemConfig.class).getRecurringUser();
                    Date recDay = DateUtil.addDay(ctime, -day);
                    TimePackageOrder oldTimePackageOrder = timePackageOrderService.selectOne(new EntityWrapper<TimePackageOrder>().eq("user_id", userId).lt("valid_time", recDay).last("limit 1"));
                    if(Objects.isNull(oldTimePackageOrder) ){
                        LeaseException.throwSystemException(LeaseExceEnums.BACKFLOW_USER_COUPON);
                    }
                    TimePackageOrder useTimePackageOrder = timePackageOrderService.selectOne(new EntityWrapper<TimePackageOrder>().eq("user_id", userId).gt("active_time", recDay).lt("active_time", ctime));
                    if(Objects.isNull(useTimePackageOrder)){
                        LeaseException.throwSystemException(LeaseExceEnums.BACKFLOW_USER_COUPON);
                    }

                    break;
            }
        }


        String orderNO = null;
        if(couponData.getUsed() == 1){
            Integer type = couponData.getType();
            // TODO 根据type类型，进行 增加月卡到期时间，或 增加钱包余额  优惠券类型 0:美团反惠 1:兑换月卡 2:赠送余额

                switch (type){
//                    case 0 :
                    case 1 :
                        couponData.setUsed(CouponDataUsed.CONSUMED.getUsed());
                        couponData.setUtime(new Date());
                        TimePackageOrder timePackageOrder =timePackageOrderService.createNewTimePackageCard(LeaseUtil.generateOrderNo(TradeOrderType.TIME_PACKAGE.getCode())
                                ,userWalletOrder.getUserId()
                                ,"--",BigDecimal.ZERO
                                ,couponData.getNum(),couponData.getUnit(),userWalletOrder.getProvince()
                                , userWalletOrder.getCity(), PayType.WX_JSAPI.getCode(), TimePackOrderFromType.COUPON.getType(), TimePackOrderFromType.COUPON.getTypeName(),couponData.getIsrefund(), OpenCityType.NOT_OPEN_CITY.getType());
//                        if(isCreatetimepackOrder){
//                            orderNO = timePackageOrderService.presentToCoupon(userWalletOrder.getUserId(), couponData.getNum(),
//                                userWalletOrder.getProvince(), userWalletOrder.getCity(),couponData.getUnit());
//                        }else{
//                            orderNO = timePackageOrderService.presentToCoupon(userWalletOrder.getUserId(), couponData.getNum(),
//                                    userWalletOrder.getProvince(), userWalletOrder.getCity(),couponData.getUnit(),timePackageOrder);
//                        }

                        break;
                    case 2:
                        //
                        break;
                }

        }else {
            LeaseException.throwSystemException(LeaseExceEnums.COUPONDATA_STATUS_RECEIVE_ERROR);
        }

        logger.info("优惠券使用成功，生成月卡单号：{}",orderNO);
        return updateById(couponData);
    }

    /** 通过openId查询我的优惠券
     * @param pageable
     * @return
     */
    @Override
    public Page<CouponDataDto> listPage(Pageable<CouponDataDto> pageable) {

        return  listPage(pageable , null);
    }


    @Override
    public Integer couponRtrunCount(CouponDataDto couponDataDto) {
        return couponDataDao.getCouponDataCount(couponDataDto);
    }

    @Override
    public HashMap<String, Object> couponReturnList(CouponDataDto couponDataDto) {
        //取出优惠券，判断用户类型(这个类型很蛋痛，根券发放时间关联)（红包分享需求）（产品类型在sql判断）
        EntityWrapper<FeeStandard> wrapper = new EntityWrapper<>();
        wrapper.like("city",couponDataDto.getCity()).eq("is_deleted",0);
        wrapper.orderBy("ctime",false);
        wrapper.last("limit 1");
        FeeStandard feeStandard = feeStandardService.selectOne(wrapper);
        couponDataDto.setProductType(feeStandard.getServiceType());
        List<CouponData> couponDatas = couponDataDao.getCouponData(couponDataDto);
        int count = 0;
        if(Objects.nonNull(couponDatas) && couponDatas.size()>0){
            List<CouponData> rmList = new ArrayList<>();
            Integer userId = couponDataDto.getUserId();
            for (CouponData data : couponDatas){
                Integer userType = getUserType(userId, data.getCtime());
                Coupon coupon = couponService.selectOne(new EntityWrapper<Coupon>().eq("coupon_id",data.getCouponId()));
                if( !Objects.equals(coupon.getUserType(), userType) && coupon.getUserType() != 0){
                    rmList.add(data);
                }
            }
            if(Objects.nonNull(rmList) && rmList.size() > 0){
                for(CouponData couponData : rmList){
                    Integer id = couponData.getId();
                    for(int i = couponDatas.size() - 1; i > 0; i--){
                        if(Objects.equals(couponDatas.get(i).getId(), id)){
                            couponDatas.remove(i);
                            continue;
                        }
                    }
                }
            }
            count = couponDatas.size();
        }
        HashMap<String, Object> map = new HashMap<>();
        map.put("list", couponDatas);
        map.put("count", count);
        return map;
    }

    /**
     * 取用户使用优惠券类型
     * @param userId
     * @param ctime  优惠券发放日期
     * @return
     */
    public Integer getUserType(Integer userId, Date ctime){

        // 0 全部用户；1 新用户；2 活跃用户(产品说运营不定时间，去掉)；3  非活跃用户；4 回流用户
        TimePackageOrder timePackageOrder = timePackageOrderService.selectOne(new EntityWrapper<TimePackageOrder>().eq("user_id", userId).last("limit 1"));
        if(Objects.nonNull(timePackageOrder)){
            return 1;
        }

        Integer day = SysConfigUtils.get(CommonSystemConfig.class).getInactiveUser();
        Date startDay = DateUtil.addDay(ctime, -day);
        timePackageOrder = timePackageOrderDao.getTimePackageOrder(userId, startDay, ctime);
        if(Objects.nonNull(timePackageOrder)){
            return 3;
        }

        day = SysConfigUtils.get(CommonSystemConfig.class).getRecurringUser();
        Date recDay = DateUtil.addDay(ctime, -day);
        TimePackageOrder oldTimePackageOrder = timePackageOrderService.selectOne(new EntityWrapper<TimePackageOrder>().eq("user_id", userId).lt("valid_time", recDay).last("limit 1"));
        if(Objects.isNull(oldTimePackageOrder) ){
            TimePackageOrder useTimePackageOrder = timePackageOrderService.selectOne(new EntityWrapper<TimePackageOrder>().eq("user_id", userId).gt("active_time", recDay).lt("active_time", ctime));
            if(Objects.isNull(useTimePackageOrder)){
                return 4;
            }
        }
        return 0;
    }

    @Override
    public boolean generateCouponData(CouponKey couponKey,String reason,String userName) {
        CouponData couponData = new CouponData();
        couponData.setCouponKey(couponKey.getCouponKey());
        couponData.setCouponId(couponKey.getCouponId());
        couponData.setValidTime(couponKey.getValidTime());
        couponData.setCtime(couponKey.getCtime());
        couponData.setUtime(couponKey.getUtime());
        couponData.setUserId(couponKey.getUserId());
        couponData.setType(couponKey.getType());
        couponData.setUsed(CouponDataUsed.NORMAL.getUsed());
        couponData.setIsDelete(false);
        couponData.setCity(couponKey.getCity());
        couponData.setProvince(couponKey.getProvince());
        couponData.setUnit(couponKey.getUnit());
        couponData.setNum(couponKey.getNum());
        couponData.setFree(couponKey.getFree());
        couponData.setName(couponKey.getName());
        couponData.setPermanentValidity(couponKey.getPermanentValidity());
        couponData.setFreeFlag(couponKey.getFreeFlag());
        couponData.setRemarks(reason);
        //2019-11-5 17:30:10添加是否可退
        couponData.setIsrefund(couponKey.getIsrefund());
        //操作人
        couponData.setOperator(userName);
        couponData.setGive(0);
        return insert(couponData);
    }

    @Override
    public Integer getCouponCount(Integer couponId,Integer userId) {
        EntityWrapper<CouponData> wrapper = new EntityWrapper<>();
        wrapper.eq("coupon_id",couponId);
        wrapper.eq("user_id",userId);
        return selectCount(wrapper);
    }

    @Override
    public Integer getTypeCount(Integer couponID) {
        Integer count = couponDataDao.getCouponCount(couponID);
        return count;
    }

    @Override
    public Page<CouponDataDetailDto> getDetailPage(Pageable<CouponDataQueryDto> pageable) {
        int current = pageable.getCurrent();
        int size = pageable.getSize();
        List<CouponDataUpDto> detailPage = couponDataDao.getDetailPage(pageable, pageable.getQuery());
        List<CouponDataDetailDto> list = new ArrayList<>();
        for(CouponDataUpDto couponDataUpDto : detailPage){
            //过期显示失效
            if( !CouponDataUsed.CONSUMED.getUsed().equals(couponDataUpDto.getUsed()) &&
                    !CouponDataUsed.INVALID.getUsed().equals(couponDataUpDto.getUsed()) &&
                    !validFlag.equals(couponDataUpDto.getPermanentValidity()) &&
                    couponDataUpDto.getValidTime().before(new Date())){
                couponDataUpDto.setUsed(CouponDataUsed.INVALID.getUsed());
                CouponData couponData = new CouponData();
                couponData.setId(couponDataUpDto.getId());
                couponData.setCouponKey(couponDataUpDto.getCouponKey());
                couponData.setUsed(CouponDataUsed.INVALID.getUsed());
                couponData.updateById();
            }
            //使用时间相等，set null
            if(couponDataUpDto.getCtime().getTime() == couponDataUpDto.getUtime().getTime()){
                couponDataUpDto.setUtime(null);
            }
            CouponDataDetailDto couponDataDetailDto = new CouponDataDetailDto();
            BeanUtils.copyProperties(couponDataUpDto, couponDataDetailDto);
            //set 面额,分天数券和金额券
            //判断优惠券是天数卷还是现金卷
            //查询模板
            Coupon coupon = couponService.selectOne(new EntityWrapper<Coupon>().eq("coupon_id", pageable.getQuery().getCouponId()));
            String denomination = null;
            if(CouponType.ACTIVITY.getCode().equals(coupon.getType())){  //满减现金卷
                denomination = couponDataUpDto.getFree() + couponDataUpDto.getUnit();
            } else if (CouponType.IMMEDIATE.getCode().equals(coupon.getType())){ //天数卷
                denomination = couponDataUpDto.getNum() + couponDataUpDto.getUnit();
            }
            couponDataDetailDto.setDenomination(denomination);
            list.add(couponDataDetailDto);
        }
        Page<CouponDataDetailDto> noticePageDtoPage = PageUtil.buildPageData(pageable, list, pageable.getTotal());

        if(size != 10){
            noticePageDtoPage.setCurrent(current);
            noticePageDtoPage.setSize(size);
        }
        return noticePageDtoPage;
    }

    @Override
    public CouponRecord getCouponRecord(Integer couponId) {
        //查询模板
        Coupon coupon = couponService.selectOne(new EntityWrapper<Coupon>().eq("coupon_id", couponId));
        Double unitPrice = coupon.getUnitPrice(); //折算单价
        Double num = coupon.getNum();
        Date nowDate = new Date();
        SimpleDateFormat simpleFormat = new SimpleDateFormat("yyyy-MM-dd");
        String nowFormat = simpleFormat.format(nowDate);
        CouponRecord couponRecord = new CouponRecord();
        /** 累计发放 */
        EntityWrapper<CouponData> wrapper = new EntityWrapper<>();
        wrapper.eq("coupon_id",couponId);
        int totalGrant = selectCount(wrapper);
        couponRecord.setTotalGrant(totalGrant);
        /** 累计使用 */
        wrapper.eq("used",CouponDataUsed.CONSUMED.getUsed());
        int totalUse = selectCount(wrapper);
        couponRecord.setTotalUse(totalUse);
        /** 本日使用 */
        wrapper.like("utime",nowFormat);
        int todayUse = selectCount(wrapper);
        couponRecord.setTodayUse(todayUse);
        /** 本日发放 */
        wrapper = new EntityWrapper<>();
        wrapper.eq("coupon_id",couponId).like("ctime",nowFormat);
        int todayGrent = selectCount(wrapper);
        couponRecord.setTodayGrent(todayGrent);
        if(Objects.nonNull(unitPrice)){
            //计算财务折算区分天数券和金额券
            Double financialConversion = 0d;
            Double todayFinancialConversion = 0d;
            if(CouponType.ACTIVITY.getCode().equals(coupon.getType())){ //现金券
                /** 财务折算 */
                financialConversion = unitPrice * totalUse;
                /** 本日财务折算 */
                todayFinancialConversion = unitPrice * todayUse;
            } else if (CouponType.IMMEDIATE.getCode().equals(coupon.getType())){  //天数卷 算整张券
                /** 财务折算 */
                financialConversion = unitPrice * totalUse * num;
                /** 本日财务折算 */
                todayFinancialConversion = unitPrice * todayUse * num;
            }
            String financialConversionStr = String.format("%.2f", financialConversion);
            couponRecord.setFinancialConversion(financialConversionStr);
            String todayFinancialConversionStr = String.format("%.2f", todayFinancialConversion);
            couponRecord.setTodayFinancialConversion(todayFinancialConversionStr);

        }
        /** 使用转化率 */
        Integer conversionRate = (int)Math.round((double)totalUse / totalGrant * 100);
        couponRecord.setConversionRate(conversionRate + "%");
        /** 本日使用转化率 */
        Integer todayConversionRate = (int)Math.round((double)todayUse / todayGrent * 100);
        couponRecord.setTodayConversionRate(todayConversionRate + "%");
        return couponRecord;
    }

    @Override
    public List<CouponData> appCouponReturnList(CouponDataDto couponDataDto) {
        //取出优惠券，判断用户类型(这个类型很蛋痛，根券发放时间关联)（红包分享需求）（产品类型在sql判断）
        EntityWrapper<FeeStandard> wrapper = new EntityWrapper<>();
        wrapper.like("city",couponDataDto.getCity()).eq("is_deleted",0);
        wrapper.orderBy("ctime",false);
        wrapper.last("limit 1");
        FeeStandard feeStandard = feeStandardService.selectOne(wrapper);
        if(Objects.nonNull(feeStandard)){
            couponDataDto.setProductType(feeStandard.getServiceType());
        }
        List<CouponData> couponDatas = couponDataDao.getCouponData(couponDataDto);
        return couponDatas;
    }

    @Override
    public CouponData insertCouponData(CouponKey couponKey,String reason,String userName) {
        CouponData couponData = new CouponData();
        couponData.setCouponKey(couponKey.getCouponKey());
        couponData.setCouponId(couponKey.getCouponId());
        couponData.setValidTime(couponKey.getValidTime());
        couponData.setCtime(couponKey.getCtime());
        couponData.setUtime(couponKey.getUtime());
        couponData.setUserId(couponKey.getUserId());
        couponData.setType(couponKey.getType());
        couponData.setUsed(CouponDataUsed.NORMAL.getUsed());
        couponData.setIsDelete(false);
        couponData.setCity(couponKey.getCity());
        couponData.setProvince(couponKey.getProvince());
        couponData.setUnit(couponKey.getUnit());
        couponData.setNum(couponKey.getNum());
        couponData.setFree(couponKey.getFree());
        couponData.setName(couponKey.getName());
        couponData.setPermanentValidity(couponKey.getPermanentValidity());
        couponData.setFreeFlag(couponKey.getFreeFlag());
        couponData.setRemarks(reason);
        //2019-11-5 17:30:10添加是否可退
        couponData.setIsrefund(couponKey.getIsrefund());
        //操作人
        couponData.setOperator(userName);
        couponData.setGive(0);
        boolean flag = insert(couponData);
        if(flag){
            return couponData;
        }
        return null;

    }
}
