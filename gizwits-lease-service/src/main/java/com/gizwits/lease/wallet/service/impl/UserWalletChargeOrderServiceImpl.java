package com.gizwits.lease.wallet.service.impl;

import com.alibaba.druid.util.StringUtils;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.gizwits.boot.dto.Pageable;
import com.gizwits.boot.exceptions.SysExceptionEnum;
import com.gizwits.boot.exceptions.SystemException;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.sys.entity.SysUserExt;
import com.gizwits.boot.sys.service.SysUserExtService;
import com.gizwits.boot.sys.service.SysUserService;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.boot.utils.QueryResolverUtils;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.activity.dto.ActivityLotteryRecordDto;
import com.gizwits.lease.app.utils.LeaseUtil;
import com.gizwits.lease.company.service.CompanyWalletChargeOrderService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.*;
import com.gizwits.lease.enums.OrderServiceType;
import com.gizwits.lease.exceptions.LeaseExceEnums;
import com.gizwits.lease.exceptions.LeaseException;
import com.gizwits.lease.fee.entity.FeeStandard;
import com.gizwits.lease.fee.service.FeeStandardService;
import com.gizwits.lease.manager.entity.Agent;
import com.gizwits.lease.manager.service.AgentService;
import com.gizwits.lease.meituan.entity.MeituanRefundChargeOrder;
import com.gizwits.lease.meituan.service.MeituanRefundChargeOrderService;
import com.gizwits.lease.meituan.vo.MeituanRefundChargeOrderVo;
import com.gizwits.lease.order.dao.OrderBaseDao;
import com.gizwits.lease.order.dto.ChargeOrderDto;
import com.gizwits.lease.order.dto.DepositOrderDto;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.packages.service.TimePackageOrderService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.refund.dto.RefundDepositListDto;
import com.gizwits.lease.refund.dto.RefundOfflineDto;
import com.gizwits.lease.refund.dto.RefundOfflineUpdateDto;
import com.gizwits.lease.refund.service.RefundFeedbackService;
import com.gizwits.lease.trade.service.TradeWeixinService;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.service.UserService;
import com.gizwits.lease.util.AreaUtil;
import com.gizwits.lease.util.CommonUtil;
import com.gizwits.lease.util.PageUtil;
import com.gizwits.lease.utils.TimeUtils;
import com.gizwits.lease.wallet.dao.UserWalletChargeOrderDao;
import com.gizwits.lease.wallet.dto.*;
import com.gizwits.lease.wallet.entity.RechargeMoney;
import com.gizwits.lease.wallet.entity.UserWallet;
import com.gizwits.lease.wallet.entity.UserWalletChargeOrder;
import com.gizwits.lease.wallet.service.RechargeMoneyService;
import com.gizwits.lease.wallet.service.UserWalletChargeOrderService;
import com.gizwits.lease.wallet.service.UserWalletService;
import com.gizwits.lease.wallet.service.UserWalletUseRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;


/**
 * <p>
 * 用户钱包充值单表 服务实现类
 * </p>
 *
 * @author yinhui
 * @since 2017-07-31
 */
@Service
public class UserWalletChargeOrderServiceImpl extends ServiceImpl<UserWalletChargeOrderDao, UserWalletChargeOrder> implements UserWalletChargeOrderService {


    private static Logger logger = LoggerFactory.getLogger("ORDER_LOGGER");

    @Autowired
    private UserService userService;
    @Autowired
    private UserWalletService userWalletService;
    @Autowired
    private SysUserService sysUserService;
    @Autowired
    private SysUserExtService sysUserExtService;

    @Autowired
    private RechargeMoneyService rechargeMoneyService;

    @Autowired
    private UserWalletChargeOrderDao userWalletChargeOrderDao;

    @Autowired
    private TradeWeixinService tradeWeixinService;

    @Autowired
    private RedisService redisService;

	@Autowired
	private TimePackageOrderService timePackageOrderService;

	@Autowired
	private OrderBaseService orderBaseService;

    @Autowired
    private MeituanRefundChargeOrderService meituanRefundChargeOrderService;

    @Autowired
    private OrderBaseDao orderBaseDao;
    @Autowired
    private RefundFeedbackService refundFeedbackService;

    @Autowired
    private CompanyWalletChargeOrderService companyWalletChargeOrderService;

    @Autowired
    private AgentService agentService;

    @Autowired
    private FeeStandardService feeStandardService;

    @Autowired
    private UserWalletUseRecordService userWalletUseRecordService;

    public UserWalletChargeOrderServiceImpl() {
    }

    @Override
    public UserWalletChargeOrder createRechargeOrder(ChargeOrderDto chargeOrderDto) {
        User user = userService.getCurrentUser();

        // if (Objects.isNull(user)) {
        //     LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        // }

        UserWalletChargeOrder userWalletChargeOrder = new UserWalletChargeOrder();
        Double fee = 0.0;
        if (!ParamUtil.isNullOrEmptyOrZero(chargeOrderDto.getFee())) {
            fee = chargeOrderDto.getFee();
        }
        double discountMoney = 0;
//        if (ParamUtil.isNullOrEmptyOrZero(fee)) {
        //判断表示rechargeId不为空
        if (ParamUtil.isNullOrEmptyOrZero(chargeOrderDto.getRechargeId())) {
            LeaseException.throwSystemException(LeaseExceEnums.INPUT_FEE);
        }
//        ChargeSetting chargeSetting = chargeSettingService.selectById(chargeOrderDto.getRechargeId());
//        fee = chargeSetting.getMoney();
        RechargeMoney rechargeMoney = rechargeMoneyService.selectById(chargeOrderDto.getRechargeId());
        //固定充值额
        if(rechargeMoney.getType()==1){
            fee = rechargeMoney.getChargeMoney();
            discountMoney = rechargeMoney.getDiscountMoney();
        }
       /* } else {
            BigDecimal r = rechargeMoneyService.getRate(chargeOrderDto.getProjectId());
            if (!Objects.isNull(r)) {
                discountMoney = new BigDecimal(fee).multiply(r).doubleValue();
            }
        }*/
        logger.info("创建充值单：fee=" + fee + ",rechargeId=" + chargeOrderDto.getRechargeId());
        userWalletChargeOrder.setFee(fee);
        userWalletChargeOrder.setChargeOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.CHARGE.getCode()));
        userWalletChargeOrder.setWalletType(WalletEnum.BALENCE.getCode());
        userWalletChargeOrder.setWalletName(WalletEnum.BALENCE.getName());
        userWalletChargeOrder.setCtime(new Date());
        userWalletChargeOrder.setDiscountMoney(discountMoney);
        //余额
        UserWallet balance = userWalletService.selectUserWallet(user.getId(), WalletEnum.BALENCE.getCode());
        userWalletChargeOrder.setBalance(balance.getMoney() + fee);
        userWalletChargeOrder.setUsername(user.getNickname());
        userWalletChargeOrder.setUserId(user.getId());
        userWalletChargeOrder.setStatus(UserWalletChargeOrderType.INIT.getCode());
        insert(userWalletChargeOrder);
        return userWalletChargeOrder;
    }

        public UserWalletChargeOrder createDepositOrder(DepositOrderDto depositOrderDto, Integer serviceType) {
        User user = userService.getCurrentUser();

        BigDecimal fee = depositOrderDto.getMoney();
        if(fee == null) fee = new BigDecimal(SysConfigUtils.get(CommonSystemConfig.class).getDeposit());

        UserWalletChargeOrder userWalletChargeOrder = new UserWalletChargeOrder();
        userWalletChargeOrder.setChargeOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.CHARGE.getCode()));
        userWalletChargeOrder.setWalletType(WalletEnum.DEPOSIT.getCode());
        userWalletChargeOrder.setWalletName(WalletEnum.DEPOSIT.getName());
        userWalletChargeOrder.setCtime(new Date());
        userWalletChargeOrder.setFee(fee.doubleValue());
        userWalletChargeOrder.setUsername(user.getNickname());
        userWalletChargeOrder.setUserId(user.getId());
        userWalletChargeOrder.setStatus(UserWalletChargeOrderType.INIT.getCode());
        userWalletChargeOrder.setProvince(depositOrderDto.getProvince());
        userWalletChargeOrder.setCity(depositOrderDto.getCity());
        userWalletChargeOrder.setServiceType(serviceType);
        insert(userWalletChargeOrder);

        return userWalletChargeOrder;
    }

    public UserWalletChargeOrder createDepositOrderByFree(DepositOrderDto depositOrderDto, Integer serviceType) {
        User user = userService.getCurrentUser();

        UserWalletChargeOrder userWalletChargeOrder = new UserWalletChargeOrder();
        userWalletChargeOrder.setChargeOrderNo(LeaseUtil.generateOrderNo(TradeOrderType.CHARGE.getCode()));
        userWalletChargeOrder.setWalletType(WalletEnum.DEPOSIT.getCode());
        userWalletChargeOrder.setWalletName(WalletEnum.DEPOSIT.getName());
        userWalletChargeOrder.setCtime(new Date());
        userWalletChargeOrder.setUtime(new Date());
        userWalletChargeOrder.setPayTime(new Date());
        userWalletChargeOrder.setFee(depositOrderDto.getMoney().doubleValue());
        userWalletChargeOrder.setUsername(user.getNickname());
        userWalletChargeOrder.setUserId(user.getId());
        userWalletChargeOrder.setStatus(UserWalletChargeOrderType.FINISH.getCode());
        userWalletChargeOrder.setProvince(depositOrderDto.getProvince());
        userWalletChargeOrder.setCity(depositOrderDto.getCity());
        userWalletChargeOrder.setServiceType(serviceType);
        insert(userWalletChargeOrder);

        UserWallet userWallet = userWalletService.selectUserWallet(user.getId(), WalletEnum.DEPOSIT.getCode(), depositOrderDto.getProvince(), depositOrderDto.getCity());
        userWallet.setMoney(userWallet.getMoney() + depositOrderDto.getMoney().doubleValue());
        userWallet.setServiceType(serviceType);
        userWallet.setFree(1);
        userWalletService.updateById(userWallet);
        userWalletUseRecordService.insertUserWalletUseRecord(userWallet, depositOrderDto.getMoney().doubleValue(), UserWalletUseEnum.DEPOSIT.getCode(), userWalletChargeOrder.getChargeOrderNo());

        return userWalletChargeOrder;
    }

    @Override
    public void updateChargeOrderStatus(String chargeOrderNo, Integer toStatus) {
        if (StringUtils.isEmpty(chargeOrderNo)) {
            LeaseException.throwSystemException(LeaseExceEnums.CHARGE_ORDER_NOT_EXIST);
        }
        UserWalletChargeOrder chargeOrder = selectById(chargeOrderNo);
        updateChargeOrderStatus(chargeOrder, toStatus);
    }

    @Override
    public void updateChargeOrderStatus(UserWalletChargeOrder userWalletChargeOrder, Integer toStatus) {
        if (Objects.isNull(userWalletChargeOrder) || Objects.isNull(toStatus)) {
            LeaseException.throwSystemException(LeaseExceEnums.CHARGE_ORDER_NOT_EXIST);
        }
        Boolean flag = false;
        UserChargeStatusMap map = new UserChargeStatusMap();
        List<Integer> statusList = map.get(userWalletChargeOrder.getStatus());
        for (Integer status : statusList) {
            if (status.equals(toStatus)) {
                //记录订单状态流向
                logger.info("订单:" + userWalletChargeOrder.getChargeOrderNo() + "从" + OrderStatus.getOrderStatus(userWalletChargeOrder.getStatus()) + "修改成" + OrderStatus.getOrderStatus(status));
                userWalletChargeOrder.setStatus(toStatus);
                //增加操作更新时间
                userWalletChargeOrder.setUtime(new Date());
                if(OrderStatus.REFUNDED.getCode().equals(toStatus) || OrderStatus.LOSE_REMAND.getCode().equals(toStatus)){
                    userWalletChargeOrder.setRefundTime(new Date());
                }

                updateById(userWalletChargeOrder);
                flag = true;
                break;
            }
        }
        if (!flag) {
            LeaseException.throwSystemException(LeaseExceEnums.CHARGE_ORDER_CHANGE_STATUS_FAIL);
        }
    }

    @Override
    public Page<UserWalletChargeListDto> list(Pageable<UserWalletChargeOrderQueryDto> pageable) {

        SysUser sysUser = sysUserService.getCurrentUserOwner();
        UserWalletChargeOrderQueryDto queryDto = pageable.getQuery();
        if (Objects.isNull(queryDto)) {
            queryDto = new UserWalletChargeOrderQueryDto();
        }
        /*List<Integer> sysUserIds = sysUserService.resolveSysUserAllSubIds(sysUser);
        List<Integer> userList =
                userService.selectList(new EntityWrapper<User>().in("sys_user_id", sysUserIds))
                        .stream().map(User::getId).collect(Collectors.toList());

        queryDto.setUserIds(userList);*/
        List<Integer> status = new LinkedList<>();
        status.add(OrderStatus.USING.getCode());
        status.add(OrderStatus.FINISH.getCode());
        status.add(OrderStatus.PAYED.getCode());
        status.add(OrderStatus.REFUNDING.getCode());
        queryDto.setStatus(status);

        Page<UserWalletChargeOrder> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        Page<UserWalletChargeListDto> result = new Page<>();
        Page<UserWalletChargeOrder> page1 = selectPage(page,
                QueryResolverUtils.parse(queryDto, new EntityWrapper<>()));
        List<UserWalletChargeOrder> chargeOrders = page1.getRecords();
        List<UserWalletChargeListDto> listDtos = new ArrayList<>(chargeOrders.size());
        for (UserWalletChargeOrder chargeOrder : chargeOrders) {
            UserWalletChargeListDto listDto = new UserWalletChargeListDto();
            listDto.setChargeNo(chargeOrder.getChargeOrderNo());
            listDto.setFee(chargeOrder.getFee());
            listDto.setPayTime(chargeOrder.getPayTime());
            listDto.setPayType(PayType.getName(chargeOrder.getPayType()));
            listDto.setWalletType(WalletEnum.getWalletEnumm(chargeOrder.getWalletType()).getName());
            listDto.setStatus(UserWalletChargeOrderType.get(chargeOrder.getStatus()).getName());
            listDto.setNickName(chargeOrder.getUsername());
            listDto.setUserId(chargeOrder.getUserId());
            listDto.setUserId(chargeOrder.getUserId());
            listDto.setDiscountMoney(chargeOrder.getDiscountMoney());
            listDto.setActivityName(chargeOrder.getActivityName());
            BigDecimal b1 = new BigDecimal(chargeOrder.getFee().toString());
            BigDecimal b2 = new BigDecimal(chargeOrder.getDiscountMoney().toString());
            listDto.setOiginalprice(new Double(b1.add(b2).doubleValue()));
            listDtos.add(listDto);
        }

        BeanUtils.copyProperties(page1, result);
        result.setRecords(listDtos);
        return result;
    }


    @Override
    public Page<DepositListDto> listDeposit(Pageable<DepositQueryDto> pageable) {
        //SysUser sysUser = sysUserService.getCurrentUserOwner();
        //List<Integer> ids = userService.selectList(new EntityWrapper<User>().in("sys_user_id", sysUserService.resolveSysUserAllSubAdminIds(sysUser))).stream().map(User::getId).collect(Collectors.toList());
        DepositQueryDto queryDto = pageable.getQuery();
        if (queryDto == null) {
            queryDto = new DepositQueryDto();
        }
        /*if (!ParamUtil.isNullOrEmptyOrZero(ids)) {
            queryDto.setUserIds(ids);
        }else {
            return new Page<>();
        }*/
        queryDto.setOrderStatus(new ArrayList<>());
        //钱包类型为押金
        queryDto.setWalletType(WalletEnum.DEPOSIT.getCode());
        if (!ParamUtil.isNullOrEmptyOrZero(queryDto.getStatus())) {
            if (queryDto.getStatus() == 1) {
                queryDto.setStatus(OrderStatus.FINISH.getCode());
            } else if (queryDto.getStatus() == 2) {
                queryDto.setStatus(null);
                queryDto.getOrderStatus().add(OrderStatus.REFUNDING.getCode());
                queryDto.getOrderStatus().add(OrderStatus.REFUNDED.getCode());
            } else if (queryDto.getStatus() == 3){
                queryDto.setStatus(OrderStatus.LOSE.getCode());
            }else if (queryDto.getStatus() == 4){
                queryDto.setStatus(OrderStatus.REFUND_FAIL.getCode());
            }
        }
       /* Page<UserWalletChargeOrder> page = new Page<>();
        BeanUtils.copyProperties(pageable, page);
        Page<UserWalletChargeOrder> page1 = selectPage(page,
                QueryResolverUtils.parse(pageable.getQuery(), new EntityWrapper<UserWalletChargeOrder>()));
*/
        Page<DepositListDto> result = new Page<>();
        Integer pagesize = pageable.getSize();
        Integer current = pageable.getCurrent();
        Integer start = (current - 1) * pagesize;
        queryDto.setPagesize(pagesize);
        queryDto.setStart(start);
        SysUser SystemUser = sysUserService.getCurrentUser();
        Agent agent = agentService.getAgentBySysAccountId(SystemUser.getId());
        if(Objects.nonNull(agent)){
            queryDto.setCity(agent.getCity());
        }
        List<DepositListDto> listDtos = userWalletChargeOrderDao.listDeposit(queryDto);
        for (DepositListDto listDto : listDtos) {
            if (!ParamUtil.isNullOrEmptyOrZero(listDto.getPayType())) {
                listDto.setPayType(PayType.getName(Integer.parseInt(listDto.getPayType())));
            }
            listDto.setStatusDesc(OrderStatus.getMsg(listDto.getStatus()));
            Object serviceType = listDto.getServiceType();
            if(serviceType instanceof Boolean){
                Boolean b = (Boolean)serviceType;
                listDto.setServiceType(OrderServiceType.getName(b ? 1 : 0));
            } else if(serviceType instanceof Integer){
                listDto.setServiceType(OrderServiceType.getName((Integer)serviceType));
            }

        }
        BeanUtils.copyProperties(pageable, result);
        result.setRecords(listDtos);
        result.setTotal(userWalletChargeOrderDao.countNum(queryDto));
        result.setCurrent(current);
        result.setSize(pageable.getSize());
        return result;
    }

    @Override
    public DepositListDto depositDetail(String chargeOrderNo) {
        DepositListDto depositListDto = new DepositListDto();
        UserWalletChargeOrder chargeOrder = selectById(chargeOrderNo);
        if (chargeOrder == null) {
            LeaseException.throwSystemException(LeaseExceEnums.CHARGE_ORDER_NOT_EXIST);
        }
        depositListDto.setUserId(chargeOrder.getUserId());
        depositListDto.setChargeOrderNo(chargeOrder.getChargeOrderNo());
        depositListDto.setMoney(chargeOrder.getFee());
        depositListDto.setPayTime(chargeOrder.getPayTime());
        depositListDto.setPayType(PayType.getName(chargeOrder.getPayType()));
        if (ParamUtil.isNullOrEmptyOrZero(chargeOrder.getPayType())) {
            depositListDto.setPayType(PayType.getName(chargeOrder.getPayType()));
        }
        User user = userService.selectById(chargeOrder.getUserId());
        if (user == null) {
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }

        depositListDto.setMobile(user.getMobile());
        depositListDto.setNickName(user.getNickname());
        return depositListDto;
    }

    @Override
    public RefundDto refundInfo(String chargeOrderNo) {
        RefundDto refundDto = new RefundDto();
        UserWalletChargeOrder chargeOrder = selectById(chargeOrderNo);
        if (Objects.isNull(chargeOrder)) {
            LeaseException.throwSystemException(LeaseExceEnums.CHARGE_ORDER_NOT_EXIST);
        }
        User user = userService.getUserByIdOrOpenidOrMobile(chargeOrder.getUserId() + "");
        SysUserExt sysUserExt = sysUserExtService.selectOne(new EntityWrapper<SysUserExt>().eq("wx_id", user.getWxId()));

        refundDto.setUsername(user.getNickname());
        BigDecimal money = new BigDecimal(chargeOrder.getFee()).setScale(2, BigDecimal.ROUND_HALF_UP);
        refundDto.setMoney(money);
        refundDto.setOrderNo(chargeOrderNo);
        refundDto.setPayAccount(sysUserExt.getWxParenterId());
        return refundDto;
    }

    /**
     * 美团退款押金处理
     * @param chargeOrderNo
     * @return
     */
    @Override
    public boolean refundMeituan(String chargeOrderNo) {
        UserWalletChargeOrder chargeOrder = selectById(chargeOrderNo);
        if (Objects.isNull(chargeOrder)) {
            return false;
        }
        UserWallet userWallet = userWalletService.selectUserWallet(chargeOrder.getUserId(),WalletEnum.DEPOSIT.getCode(),chargeOrder.getProvince(),chargeOrder.getCity());
        if (!ParamUtil.isNullOrEmptyOrZero(userWallet)&&userWallet.getMoney().compareTo(chargeOrder.getFee())>=0) {
            userWalletService.updateMeituanMoney(userWallet.getUserId(), chargeOrder.getFee(), 0d, UserWalletUseEnum.REFUND.getCode(), chargeOrder.getChargeOrderNo());
            logger.info("美团退款，更新钱包余额 userWallet：[{}],balance :[{}]", userWallet.getId(), userWallet.getMoney());
            chargeOrder.setStatus(OrderStatus.REFUNDED.getCode());
           return chargeOrder.updateById();
        }
        return false;
    }
    /**
     * 押金单退款申请 需要后台审核后发起退款
     *
     * @param chargeOrderNo
     */
    @Override
    public boolean refund(String chargeOrderNo) {
        if (ParamUtil.isNullOrEmptyOrZero(chargeOrderNo)) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }

        logger.info("====>>> 订单:{},执行退款申请操作", chargeOrderNo);
        //目前只有微信退款
        return tradeWeixinService.handleChargeRefund(chargeOrderNo);
    }

    /**
     * 押金单部分退款申请 需要后台审核后发起退款,不会进行钱包金额变更
     *
     * @param chargeOrderNo
     */
    @Override
    public boolean refundPart(String chargeOrderNo,BigDecimal refundFee,boolean isZhaohui) {
        if (ParamUtil.isNullOrEmptyOrZero(chargeOrderNo)||ParamUtil.isNullOrEmptyOrZero(refundFee)) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }

        logger.info("====>>> 订单:{},执行退款申请操作", chargeOrderNo);
        //目前只有微信退款
        return tradeWeixinService.handleChargeRefundPart(chargeOrderNo,refundFee, isZhaohui);
    }
    @Override
    public Integer getCountAll() {
        return userWalletChargeOrderDao.getCountAll()+companyWalletChargeOrderService.getCompanyWalletChargeOrderListAllCount();
    }

    @Override
    public Integer getThereIsNoRent() {
        return userWalletChargeOrderDao.getThereIsNoRent();
    }

    @Override
    public Integer getNewDepositUsersToday() {
        return userWalletChargeOrderDao.getNewDepositUsersToday();
    }

    @Override
    public Integer getUserRefundToday() {
        return userWalletChargeOrderDao.getUserRefundToday();
    }



    //TODO 退回押金
    @Override
    public void refundDepositeApply(RefundDepositeOrderDto dto) {
        User user = userService.getUserByIdOrOpenidOrMobile(dto.getUserId() + "");
        //判断是否为空
        if (ParamUtil.isNullOrEmptyOrZero(user)) {
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
        //判断用户是否在黑名单
        if (user.getStatus().equals(UserStatus.BLACK.getCode())) {
            LeaseException.throwSystemException(LeaseExceEnums.USER_IN_BLACK);
        }
        //判断用户是否有该城市使用中的订单
        if (orderBaseDao.getUsingOrderByCity(user.getId(), AreaUtil.cutSuffix(dto.getProvince()), AreaUtil.cutSuffix(dto.getCity())) != null) {
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_IN_USING_REPEAT_FOR_APP);
        }
        //判断验证码
        if (!dto.getMessageCode().equals(redisService.getBindMessageCode(dto.getMobile()))) {
            throw new SystemException(SysExceptionEnum.MESSAGE_ERROR.getCode(), SysExceptionEnum.MESSAGE_ERROR.getMessage());
        }
        //查找支付 订单完成，退款中，退款失败 的订单
        Wrapper<UserWalletChargeOrder> wrapper = new EntityWrapper<UserWalletChargeOrder>().eq("user_id", user.getId())
                .eq("wallet_type", WalletEnum.DEPOSIT.getCode()).in("status",
                        Arrays.asList(OrderStatus.FINISH.getCode(), OrderStatus.REFUNDING.getCode(),
                                OrderStatus.REFUND_FAIL.getCode()));
        //加入 城市，省份
        AreaUtil.wrapLike(wrapper, dto.getProvince(), dto.getCity());
        //根据条件 查询该城市 多个支付订单
        List<UserWalletChargeOrder> userWalletChargeOrders = selectList(wrapper);

        for (UserWalletChargeOrder userWalletChargeOrder : userWalletChargeOrders) {
            //计算年限
            if(Objects.nonNull(userWalletChargeOrder.getPayTime())) {
                int year = TimeUtils.getDiffYear(userWalletChargeOrder.getPayTime(), new Date());
                if (year > 0) {
                    LeaseException.throwSystemException(LeaseExceEnums.REFUND_LONGTIME_FAIL);
                }
            }
        }
        for (UserWalletChargeOrder userWalletChargeOrder : userWalletChargeOrders) {
            if (refund(userWalletChargeOrder.getChargeOrderNo())) {
                //退押金后，将对应的退款原因写入
                logger.info("写入退款原因：{},其他：{}",dto.getReason_id(),dto.getReason_context());
                logger.error("=======status:" + userWalletChargeOrder.getStatus());
                UserWalletChargeOrder chargeOrder = selectById(userWalletChargeOrder.getChargeOrderNo());
                logger.error("=======查询 status:" + chargeOrder.getStatus());
                refundFeedbackService.add(dto, chargeOrder);
                //退押金后，清除对应城市的套餐
                // timePackageOrderService.invalidateOrder(user.getId(), userWalletChargeOrder.getProvince(), userWalletChargeOrder.getCity());
            }
        }
    }

    @Transactional
    public Boolean checkAndUpdateChargeOrder(Double totalFee, String orderNo, Integer payType, String tradeNo) {
        logger.info("充值押金单 处理 chargeOrderNo : [{}]", orderNo);
        if (ParamUtil.isNullOrEmptyOrZero(totalFee) ||
                ParamUtil.isNullOrEmptyOrZero(orderNo) ||
                ParamUtil.isNullOrEmptyOrZero(tradeNo) ||
                ParamUtil.isNullOrEmptyOrZero(payType)) {
            LeaseException.throwSystemException(LeaseExceEnums.PARAMS_ERROR);
        }

        UserWalletChargeOrder userWalletOrder = selectById(orderNo);
        if (userWalletOrder == null) {
            logger.error("====>>>>> 订单orderNo[" + userWalletOrder.getChargeOrderNo() + "]在系统中未找到");
            return false;
        }

        //检查订单的状态是否是未支付
        if (userWalletOrder.getPayTime() != null || UserWalletChargeOrderType.PAYED.getCode().equals(userWalletOrder.getStatus())) {
            logger.warn("====>>>> 订单tradeNo[" + tradeNo + "]的状态为已支付,本次支付回调不做处理");
            return false;
        }

        //检查订单金额是否一致,注:微信回调中的金额单位是分,需要转换为元
        if (!totalFee.equals(userWalletOrder.getFee())) {
            logger.error("====>>>>> 订单tradeNo[" + tradeNo + "]的金额为[" + userWalletOrder.getFee() + "]与支付回调的金额[" + totalFee + "]的金额不匹配,本次支付回调不做处理");
            return false;
        }

        Date now = new Date();
        userWalletOrder.setPayTime(now);
        userWalletOrder.setPayType(payType);
        //修改订单状态和修改订单支付时间
        updateChargeOrderStatus(userWalletOrder, UserWalletChargeOrderType.PAYED.getCode());
        //充值
        userWalletService.updateMoney(userWalletOrder.getUserId(),
                userWalletOrder.getFee(),
                userWalletOrder.getDiscountMoney(),
                UserWalletUseEnum.RECHARGE.getCode(), tradeNo);
        //修改订单状态和修改订单支付时间
        updateChargeOrderStatus(userWalletOrder, UserWalletChargeOrderType.USING.getCode());
        updateChargeOrderStatus(userWalletOrder, UserWalletChargeOrderType.FINISH.getCode());


	    // 第一次使用的用户，赠送30天
	    try {
	        timePackageOrderService.present(userWalletOrder.getUserId(), SysConfigUtils.get(CommonSystemConfig.class).getBoliweiFirstGiveNum(),
                    userWalletOrder.getProvince(), userWalletOrder.getCity());
	    }catch (Exception e){
	    	e.printStackTrace();
	    }
        return true;
    }

    @Override
    public Page<ActivityPaymentDto> getActivityPayment(Pageable<ActivityPaymentDto> pageable) {
        int size = pageable.getSize();
        int current = pageable.getCurrent();
        String doubleOneStattime = SysConfigUtils.get(CommonSystemConfig.class).getDoubleOneStattime(); //开始时间
        String doubleOneEndtime = SysConfigUtils.get(CommonSystemConfig.class).getDoubleOneEndtime(); //结束时间
        pageable.getQuery().setStartTime(doubleOneStattime);
        pageable.getQuery().setEndTime(doubleOneEndtime);
        String identification = pageable.getQuery().getIdentification();
        List<ActivityPaymentDto> list = userWalletChargeOrderDao.getActivityPayment(pageable, pageable.getQuery());
        if( !list.isEmpty()){
            for(ActivityPaymentDto dto : list){
                Double fee = dto.getFee();
                Integer walletType = dto.getWalletType();
                Integer packageNums = dto.getPackageNums();
                if(Objects.isNull(identification)){
                    if(WalletEnum.PACKAGE.getCode().equals(walletType)){
                        if(fee > 999){
                            dto.setPaymentTypeStr("单王卡");
                        } else if(fee >= 498){
                            dto.setPaymentTypeStr("季卡");
                        }  else {
                            dto.setPaymentTypeStr("月卡");
                        }
                    } else {
                        dto.setPaymentTypeStr("99元现金券");
                    }
                }else if(identification.equals("12")){
                    if(WalletEnum.PACKAGE.getCode().equals(walletType)){
                        if(packageNums.equals(93)){
                            dto.setPaymentTypeStr("骑士季卡");
                        }else if(packageNums.equals(188)){
                            dto.setPaymentTypeStr("骑士大神卡");
                        }
                    }
                }
            }
        }
        Page<ActivityPaymentDto> page = PageUtil.buildPageData(pageable, list, pageable.getTotal());
        if(size != 10){
            page.setCurrent(current);
            page.setSize(size);
        }
        return page;
    }

    /**
     * 线下退款申请
     * @param refundOfflineDto
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public JSONObject refundOrderOffline(RefundOfflineDto refundOfflineDto) {
        logger.info("线下退款申请,信息{}", refundOfflineDto.toString());

        User user = userService.getCurrentUser();
        //判断是否为空
        if (ParamUtil.isNullOrEmptyOrZero(user)) {
            logger.warn("用户不存在");
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
        //判断用户是否在黑名单
        if (user.getStatus().equals(UserStatus.BLACK.getCode())) {
            logger.warn("{}用户在黑名单", user.getId());
            LeaseException.throwSystemException(LeaseExceEnums.USER_IN_BLACK);
        }
        //判断用户实名认证是否匹配
        if(Objects.nonNull(user.getAuthenticationType())){
            if(user.getAuthenticationType().equals(1)){
                if(!refundOfflineDto.getCardName().equals(user.getName())){
                    logger.warn("填写的户名{}与实名认证{}不一致", refundOfflineDto.getCardName(), user.getName());
                    LeaseException.throwSystemException(LeaseExceEnums.REFUND_NAME_NOT_PATCH);
                }
            }
        }

        String lockId= redisService.generateLockId(RefundOfflineDto.class,user.getId() + "_" + refundOfflineDto.getChargeOrderNo());
        boolean islock = redisService.lock(lockId,true,1,1);
        if(!islock) {
            logger.error("重复提交申请线下退款，检测【Redis】 获取锁失败：{}", lockId);
            LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_NOT_REFUNDAPPLY_ERROR);
        }

        //判断支付订单是否存在
        UserWalletChargeOrder chargeOrder = selectOne(new EntityWrapper<UserWalletChargeOrder>()
                .eq("charge_order_no", refundOfflineDto.getChargeOrderNo())
                .eq("user_id", user.getId()));
        if (Objects.isNull(chargeOrder)) {
            logger.warn("{}支付订单不存在", refundOfflineDto.getChargeOrderNo());
            LeaseException.throwSystemException(LeaseExceEnums.CHARGE_ORDER_NOT_EXIST);
        }
        //判断订单状态
        if(!chargeOrder.getStatus().equals(OrderStatus.FINISH.getCode())){
            logger.warn("{}支付订单状态不正确", refundOfflineDto.getChargeOrderNo(), chargeOrder.getStatus());
            LeaseException.throwSystemException(LeaseExceEnums.REFUND_ORDER_STATUS);
        }
        MeituanRefundChargeOrderVo refundChargeOrderVo = new MeituanRefundChargeOrderVo();
        refundChargeOrderVo.setChargeOrderNo(refundOfflineDto.getChargeOrderNo());
        //判断订单是否已经退款
        boolean isExsit =  meituanRefundChargeOrderService.judgeRefundOrderIsExsit(refundChargeOrderVo);
        if(isExsit){
            logger.warn("{}支付订单已经申请过退款", refundOfflineDto.getChargeOrderNo());
            LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_REFUND_APPLYING_ERROR);
        }
        //判断用户是否有该城市使用中的订单
        if (orderBaseDao.getUsingOrderByCity(user.getId(), AreaUtil.cutSuffix(chargeOrder.getProvince()), AreaUtil.cutSuffix(chargeOrder.getCity())) != null) {
            logger.warn("{}用户在{}存在使用中订单", user.getId(), chargeOrder.getCity());
            LeaseException.throwSystemException(LeaseExceEnums.ORDER_IN_USING_REPEAT_FOR_APP);
        }

        //判断退款金额是否正确(取钱包押金金额)
        UserWallet userWallet = userWalletService.selectUserWallet(chargeOrder.getUserId(),WalletEnum.DEPOSIT.getCode(),chargeOrder.getProvince(),chargeOrder.getCity());

        if(ParamUtil.isNullOrEmptyOrZero(userWallet)){
            logger.warn("{}用户在{}无押金钱包", user.getId(), chargeOrder.getCity());
            LeaseException.throwSystemException(LeaseExceEnums.REFUND_MONEY_EXCEED);
        }
        if(ParamUtil.isNullOrEmptyOrZero(userWallet.getMoney())){
            logger.warn("{}用户在{}押金钱包金额{}", user.getId(), chargeOrder.getCity(), userWallet.getMoney());
            LeaseException.throwSystemException(LeaseExceEnums.REFUND_MONEY_EXCEED);
        }
        List<RefundDepositListDto> refundDepositListDtoList = findRefundDepositListDto(userWallet);
        BigDecimal refundFee = BigDecimal.valueOf(0);
        for(RefundDepositListDto listDto:refundDepositListDtoList){
            if(listDto.getChargeOrderNo().equals(refundOfflineDto.getChargeOrderNo())) {
                if (listDto.getRefundMoney().compareTo(refundOfflineDto.getRefundMoney())==0) {
                    //金额一致，终止循环
                    refundFee = listDto.getRefundMoney();
                    break;
                }else {
                    //金额不一致,跳出抛异常
                    logger.warn("{}用户在{}押金钱包金额{}与退款金额{}不一致,Dto={}", user.getId(), chargeOrder.getCity(), userWallet.getMoney(), refundOfflineDto.getRefundMoney(),JSONObject.toJSONString(listDto));
                    LeaseException.throwSystemException(LeaseExceEnums.REFUND_MONEY_EXCEED);
                    break;
                }
            }
        }
        if(refundOfflineDto.getRefundMoney().compareTo(refundFee) != 0){
            logger.warn("{}用户在{},押金总额{},可退金额{}与退款金额{}不一致,Dto={}", user.getId(), chargeOrder.getCity(), userWallet.getMoney(),refundFee, refundOfflineDto.getRefundMoney());
            LeaseException.throwSystemException(LeaseExceEnums.REFUND_MONEY_EXCEED);
        }
        if(refundOfflineDto.getRefundMoney().compareTo(BigDecimal.valueOf(chargeOrder.getFee())) > 0){
            logger.warn("{}用户在{}押金钱包金额{}超过订单金额{}", user.getId(), chargeOrder.getCity(), refundOfflineDto.getRefundMoney(), chargeOrder.getFee());
            LeaseException.throwSystemException(LeaseExceEnums.REFUND_MONEY_EXCEED);
        }

        MeituanRefundChargeOrder meituanRefundChargeOrder = new MeituanRefundChargeOrder();
        meituanRefundChargeOrder.setChannel("骑士换电");
        //线下退款描述
        meituanRefundChargeOrder.setIsOnline(RefundIsOnline.offline.getCode());
        meituanRefundChargeOrder.setIsOnlineDesc(RefundIsOnline.offline.getMsg());
        meituanRefundChargeOrder.setChargeOrderNo(chargeOrder.getChargeOrderNo());
        meituanRefundChargeOrder.setUserId(user.getId());

        SimpleDateFormat formattime = new SimpleDateFormat("mmss");// HH:mm:ss
        String refundOrderNo = meituanRefundChargeOrder.getChargeOrderNo()+formattime.format(new Date());
        //设置退款单号
        meituanRefundChargeOrder.setRefundChargeOrderNo(refundOrderNo);
        meituanRefundChargeOrder.setBankCode(refundOfflineDto.getBankCode());
        Date date = new Date();
        meituanRefundChargeOrder.setCtime(date);
        meituanRefundChargeOrder.setUtime(date);
        if (chargeOrder.getWalletType().equals(WalletEnum.DEPOSIT.getCode())) {//押金
            //1押⾦ 2租⾦
            meituanRefundChargeOrder.setRefundType(1);
            meituanRefundChargeOrder.setRefundTypeDesc(chargeOrder.getWalletName());
        } else if (chargeOrder.getWalletType().equals(WalletEnum.PACKAGE.getCode())) {//月卡
            //1押⾦ 2租⾦
            meituanRefundChargeOrder.setRefundType(2);
            meituanRefundChargeOrder.setRefundTypeDesc(chargeOrder.getWalletName());
        }
        meituanRefundChargeOrder.setRefundable(1);
        meituanRefundChargeOrder.setRefundValue(refundFee);
        if(refundOfflineDto.getRefundMoney().compareTo(BigDecimal.valueOf(chargeOrder.getFee())) < 0){
            meituanRefundChargeOrder.setIsAll(0);
        }else{
            meituanRefundChargeOrder.setIsAll(1);
        }
        meituanRefundChargeOrder.setRefundDesc("可退押金:"+refundFee);
        //退款状态描述
        meituanRefundChargeOrder.setRefundStatus(RefundMeituanStatus.INITIATED.getCode());
        meituanRefundChargeOrder.setRefundStatusDesc(RefundMeituanStatus.INITIATED.getMsg());
        meituanRefundChargeOrder.setProvince(chargeOrder.getProvince());
        meituanRefundChargeOrder.setCity(chargeOrder.getCity());
        meituanRefundChargeOrder.setCardBank(refundOfflineDto.getCardBank());//银行卡类别
        meituanRefundChargeOrder.setCardNum(refundOfflineDto.getCardNum());//银行卡卡号
        meituanRefundChargeOrder.setCardOpenbank(refundOfflineDto.getCardOpenbank());//开户行名称
        meituanRefundChargeOrder.setCardPrivnce(refundOfflineDto.getCardPrivnce());//省
        meituanRefundChargeOrder.setCardCity(refundOfflineDto.getCardCity());//市
        meituanRefundChargeOrder.setCardName(refundOfflineDto.getCardName());//户名
        meituanRefundChargeOrder.setUserMobile(user.getMobile());
        meituanRefundChargeOrder.setUserNickname(user.getNickname());
        //审批状态描述
        meituanRefundChargeOrder.setApplyStatus(RefundStatus.APPLY.getCode());
        meituanRefundChargeOrder.setApplyStatusDesc(RefundStatus.APPLY.getMsg());
        boolean result = meituanRefundChargeOrderService.insert(meituanRefundChargeOrder);

        JSONObject jsonObject = new JSONObject();
        if(result){
            logger.info("{}线下退款申请成功,更新钱包金额和订单状态", refundOfflineDto.getChargeOrderNo());
            userWallet.setMoney(userWallet.getMoney() - refundFee.doubleValue());
            userWalletService.updateById(userWallet);
            chargeOrder.setStatus(OrderStatus.REFUNDED.getCode());
            chargeOrder.setRefundTime(new Date());
            chargeOrder.setRemake("可退押金:"+refundFee);
            chargeOrder.setRefundFee(refundFee.doubleValue());
            updateById(chargeOrder);
            jsonObject.put("result", true);
            jsonObject.put("refundMoney", refundFee);
        }else{
            logger.info("{}线下退款申请失败", refundOfflineDto.getChargeOrderNo());
            jsonObject.put("result", false);
        }
        return jsonObject;
    }

    /**
     * 线下退款申请-更新信息
     * @param refundOfflineUpdateDto
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public JSONObject refundOrderOfflineupdate(RefundOfflineUpdateDto refundOfflineUpdateDto) {
        logger.info("银行更新线下退款信息{}", refundOfflineUpdateDto.toString());

        User user = userService.getCurrentUser();
        //判断是否为空
        if (ParamUtil.isNullOrEmptyOrZero(user)) {
            logger.warn("用户不存在");
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
        //判断用户是否在黑名单
        if (user.getStatus().equals(UserStatus.BLACK.getCode())) {
            logger.warn("{}用户在黑名单", user.getId());
            LeaseException.throwSystemException(LeaseExceEnums.USER_IN_BLACK);
        }
        //判断用户实名认证是否匹配
        if(Objects.nonNull(user.getAuthenticationType())){
            if(user.getAuthenticationType().equals(1)){
                if(!refundOfflineUpdateDto.getCardName().equals(user.getName())){
                    logger.warn("填写的户名{}与实名认证{}不一致", refundOfflineUpdateDto.getCardName(), user.getName());
                    LeaseException.throwSystemException(LeaseExceEnums.REFUND_NAME_NOT_PATCH);
                }
            }
        }

        String lockId= redisService.generateLockId(RefundOfflineDto.class,user.getId() + "_" + refundOfflineUpdateDto.getChargeOrderNo());
        boolean islock = redisService.lock(lockId,true,1,1);
        if(!islock) {
            logger.error("重复提交修改信息，检测【Redis】 获取锁失败：{}", lockId);
            LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_NOT_REFUNDAPPLY_ERROR);
        }

        MeituanRefundChargeOrderVo refundChargeOrderVo = new MeituanRefundChargeOrderVo();
        refundChargeOrderVo.setChargeOrderNo(refundOfflineUpdateDto.getChargeOrderNo());
        //判断订单是否已经退款
        MeituanRefundChargeOrder meituanRefundChargeOrder = meituanRefundChargeOrderService.getRefundOrder(refundChargeOrderVo);
        if(Objects.isNull(meituanRefundChargeOrder)){
            logger.warn("{}支付订单已经申请过退款", refundOfflineUpdateDto.getChargeOrderNo());
            LeaseException.throwSystemException(LeaseExceEnums.MEITUAN_REFUND_APPLYING_ERROR);
        }
        SimpleDateFormat formattime = new SimpleDateFormat("mmss");// HH:mm:ss

        String refundOrderNo = meituanRefundChargeOrder.getChargeOrderNo()+formattime.format(new Date());
        //设置退款单号
        meituanRefundChargeOrder.setRefundChargeOrderNo(refundOrderNo);
        Date date = new Date();
        meituanRefundChargeOrder.setUtime(date);
        //退款状态描述
        meituanRefundChargeOrder.setCardBank(refundOfflineUpdateDto.getCardBank());//银行卡类别
        meituanRefundChargeOrder.setCardNum(refundOfflineUpdateDto.getCardNum());//银行卡卡号
        meituanRefundChargeOrder.setCardOpenbank(refundOfflineUpdateDto.getCardOpenbank());//开户行名称
        meituanRefundChargeOrder.setCardPrivnce(refundOfflineUpdateDto.getCardPrivnce());//省
        meituanRefundChargeOrder.setCardCity(refundOfflineUpdateDto.getCardCity());//市
        meituanRefundChargeOrder.setCardName(refundOfflineUpdateDto.getCardName());//户名
        meituanRefundChargeOrder.setBankCode(refundOfflineUpdateDto.getBankCode());
        //审批状态描述
        meituanRefundChargeOrder.setApplyStatus(RefundStatus.APPLY.getCode());
        meituanRefundChargeOrder.setApplyStatusDesc(RefundStatus.APPLY.getMsg());
        boolean result = meituanRefundChargeOrderService.updateById(meituanRefundChargeOrder);
        JSONObject jsonObject = new JSONObject();
        if(result){
            logger.info("{}线下退款更新信息成功", meituanRefundChargeOrder.getChargeOrderNo());
            jsonObject.put("result", true);
        }else{
            jsonObject.put("result", false);
        }
        return jsonObject;
    }
    /**
     * 查询押金线下退款申请所需信息
     * @param chargeOrderNo
     * @return
     */
    @Override
    public JSONObject queryOrderOffline(String chargeOrderNo) {
        logger.info("查询线下退款申请信息{}", chargeOrderNo);
        User user = userService.getCurrentUser();
        //判断是否为空
        if (ParamUtil.isNullOrEmptyOrZero(user)) {
            logger.warn("用户不存在");
            LeaseException.throwSystemException(LeaseExceEnums.USER_DONT_EXISTS);
        }
        //判断支付订单是否存在
        UserWalletChargeOrder chargeOrder = selectOne(new EntityWrapper<UserWalletChargeOrder>()
                .eq("charge_order_no", chargeOrderNo)
                .eq("user_id", user.getId()));
        if (Objects.isNull(chargeOrder)) {
            logger.warn("{}支付订单不存在", chargeOrderNo);
            LeaseException.throwSystemException(LeaseExceEnums.CHARGE_ORDER_NOT_EXIST);
        }
        //判断退款金额是否正确(取钱包押金金额)
        UserWallet userWallet = userWalletService.selectUserWallet(user.getId(),WalletEnum.DEPOSIT.getCode(),chargeOrder.getProvince(),chargeOrder.getCity());
        if(ParamUtil.isNullOrEmptyOrZero(userWallet)){
            logger.warn("{}用户在{}无押金钱包", user.getId(), chargeOrder.getCity());
            LeaseException.throwSystemException(LeaseExceEnums.REFUND_MONEY_EXCEED);
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("chargeOrderNo", chargeOrderNo);
        jsonObject.put("refundMoney", userWallet.getMoney());
        jsonObject.put("walletType", chargeOrder.getWalletType());
        jsonObject.put("walletName", chargeOrder.getWalletName());

        MeituanRefundChargeOrder meituanRefundChargeOrder = meituanRefundChargeOrderService.selectOne(new EntityWrapper<MeituanRefundChargeOrder>()
                .eq("user_id", user.getId()).orderBy("ctime", false));
        if(Objects.isNull(meituanRefundChargeOrder)){
            jsonObject.put("cardInfo", null);
        }else{
            RefundOfflineDto refundOfflineDto = new RefundOfflineDto();
            refundOfflineDto.setCardBank(meituanRefundChargeOrder.getCardBank());
            refundOfflineDto.setCardCity(meituanRefundChargeOrder.getCardCity());
            refundOfflineDto.setCardName(meituanRefundChargeOrder.getCardName());
            refundOfflineDto.setCardNum(meituanRefundChargeOrder.getCardNum());
            refundOfflineDto.setCardOpenbank(meituanRefundChargeOrder.getCardOpenbank());
            refundOfflineDto.setCardPrivnce(meituanRefundChargeOrder.getCardPrivnce());
            jsonObject.put("cardInfo", refundOfflineDto);
        }
        return jsonObject;
    }

    /**
     * 获取用户可退款的押金订单列表
     *
     * @return
     */
    @Override
    public JSONObject getdesipotorderRefundList(String province,String city) {
        JSONObject jsonObject =new JSONObject();
        User user = userService.getCurrentUser();
        //获取钱包金额
        /*EntityWrapper<UserWallet> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("user_id", user.getId()).eq("wallet_type", WalletEnum.DEPOSIT.getCode());
        AreaUtil.wrapLike(entityWrapper, province, city);*/
        UserWallet userWallet = userWalletService.selectUserWallet(user.getId(),WalletEnum.DEPOSIT.getCode(),province,city);
        logger.info("查询线下退款申请信息userWallet={}",JSONObject.toJSONString(userWallet));
        if(!CommonUtil.isNullOrEmpty(userWallet)){
            List<RefundDepositListDto> refundDepositListDtoList = findRefundDepositListDto(userWallet);
            jsonObject.put("cardInfo", refundDepositListDtoList);
        }else {
            jsonObject.put("cardInfo", null);
        }
        return jsonObject;
    }
    /**
     * 查看已提交过的退款申请订单列表
     *
     * @return
     */
    @Override
    public JSONObject getApplyorderRefundList() {
        JSONObject jsonObject =new JSONObject();
        User user = userService.getCurrentUser();
        //获取钱包金额
        /*EntityWrapper<UserWallet> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("user_id", user.getId()).eq("wallet_type", WalletEnum.DEPOSIT.getCode());
        AreaUtil.wrapLike(entityWrapper, province, city);*/

        List<RefundDepositListDto> refundDepositListDtoList = meituanRefundChargeOrderService.getApplyOrderList(user.getId());
        jsonObject.put("cardInfo", refundDepositListDtoList);

        return jsonObject;
    }

    /**
     * 查询可退款押金列表
     * @param userWallet
     * @return
     */
    private List<RefundDepositListDto> findRefundDepositListDto(UserWallet userWallet){
        List<RefundDepositListDto> refundDepositListDtoList = userWalletChargeOrderDao.findRefundDepositList(userWallet.getUserId(),userWallet.getProvince(),userWallet.getCity());
        if(!CommonUtil.isNullOrEmpty(refundDepositListDtoList)) {
            ListIterator<RefundDepositListDto> listDtoListIterator = refundDepositListDtoList.listIterator();
            while (listDtoListIterator.hasNext()){
                RefundDepositListDto listDto = listDtoListIterator.next();
                if (userWallet.getMoney().doubleValue() <= 0) {
                    if (listDto.getChargeOrderStatus().equals(OrderStatus.FINISH.getCode())) {
                        listDtoListIterator.remove();
                    }
                } else {
                    int year = TimeUtils.getDiffYear(listDto.getPaytime(), new Date());
                    listDto.setCardYaer(year);
                    if (listDto.getChargeOrderStatus().equals(OrderStatus.FINISH.getCode())) {
                        //如果订单状态为已完成，则进行计算可退款金额
                        BigDecimal refundMoney = new BigDecimal(0d);
                        if (userWallet.getMoney().doubleValue() >= listDto.getChargeOrderFee().doubleValue()) {
                            refundMoney = listDto.getChargeOrderFee();
                        } else {
                            refundMoney = BigDecimal.valueOf(userWallet.getMoney());

                        }
                        listDto.setRefundMoney(refundMoney);
                    }
                }
            }
        }
        return refundDepositListDtoList;
    }
}
