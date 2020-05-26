package com.gizwits.lease.company.dao;

import com.gizwits.boot.dto.Pageable;
import com.gizwits.lease.company.dto.*;
import com.gizwits.lease.company.entity.CompanyWalletChargeOrder;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.gizwits.lease.wallet.dto.DepositListDto;
import com.gizwits.lease.wallet.dto.DepositQueryDto;
import org.omg.CORBA.INTERNAL;

import java.util.List;

/**
 * <p>
  * 企业钱包充值提现表 Mapper 接口
 * </p>
 *
 * @author fuzball
 * @since 2018-09-03
 */
public interface CompanyWalletChargeOrderDao extends BaseMapper<CompanyWalletChargeOrder> {
    //List<CompanyUserDepositListDto> companyUserListDeposit(CompanyUserDepositQueryDto depositQueryDto);
    //Integer countNum(CompanyUserDepositQueryDto depositQueryDto);

    List<CompanyWalletChargeOrderListDto> companyWalletChargeOrderListPage(CompanyWalletChargeOrderQueryDto orderQueryDto);

    int getCompanyWalletChargeOrderListCount(CompanyWalletChargeOrderQueryDto companyWalletChargeOrderQueryDto);

    /**
     * 所有企业押金用户数
     * @return
     */
    Integer getCompanyWalletChargeOrderListAllCount();

    /**
     *
     * @return
     */
    Integer getThereIsNoRent();

    /**
     *
     * @return
     */
    Integer getNewDepositUsersToday();

    /**
     *
     * @return
     */
    Integer getUserRefundToday();

    /**
     * 财务记录分页
     * @param pageable
     * @param financialRecordsQueryDto
     * @return
     */
    List<FinancialRecordsDto> recordPage(Pageable<FinancialRecordsQueryDto> pageable,FinancialRecordsQueryDto financialRecordsQueryDto );
}