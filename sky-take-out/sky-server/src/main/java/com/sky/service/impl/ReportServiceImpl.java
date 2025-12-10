package com.sky.service.impl;


import com.sky.dto.DataOverViewQueryDTO;
import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.Orders;
import com.sky.mapper.ReportMapper;
import com.sky.result.Result;
import com.sky.service.ReportService;
import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTop10ReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Service
public class ReportServiceImpl implements ReportService {
    @Autowired
    private ReportMapper reportMapper;

    /**
     * 营业额统计
     * @param
     * @return
     */
    @Override
    public TurnoverReportVO turnoverReport(LocalDate begin,LocalDate end) {
//        LocalDateTime startLdt = dataOverViewQueryDTO.getBegin();
//        LocalDateTime endLdt = dataOverViewQueryDTO.getEnd();
        List<String> date_list = new ArrayList<>();
        ArrayList<String> turnover_list = new ArrayList<>();
        LocalDate currentDate = begin;
        while (!currentDate.isAfter(end)) {
            //查询当天营业额,营业额为状态为已完成的订单金额合计
            LocalDateTime startOfDay = currentDate.atStartOfDay();
            LocalDateTime endOfDay = currentDate.plusDays(1).atStartOfDay();
            Integer status = Orders.COMPLETED;
            Integer cur_amount = reportMapper.getAmountOfDay(startOfDay, endOfDay, status);
            if (cur_amount == null) {
                cur_amount = 0;
            }
            turnover_list.add(cur_amount.toString());
            date_list.add(currentDate.toString());
            currentDate = currentDate.plusDays(1); // 每次加1天
        }
        String dateList = String.join(",", date_list);
        String turnoverList = String.join(",", turnover_list);
        return new TurnoverReportVO(dateList, turnoverList);
    }

    /**
     * 用户统计
     * @param
     * @return
     */
    @Override
    public UserReportVO userStatistics(LocalDate begin, LocalDate end) {
        List<String> date_list = new ArrayList<>();
        ArrayList<String> total_user_list = new ArrayList<>();
        ArrayList<String> new_user_list = new ArrayList<>();
        LocalDate currentDate = begin;
        while (!currentDate.isAfter(end)) {
            LocalDateTime startOfDay = currentDate.atStartOfDay();
            LocalDateTime endOfDay = currentDate.plusDays(1).atStartOfDay();
            Integer total_user = reportMapper.getTotalUser(endOfDay);
            total_user_list.add(total_user.toString());
            Integer new_user = reportMapper.getNewUser(startOfDay, endOfDay);
            new_user_list.add(new_user.toString());
            date_list.add(currentDate.toString());
            currentDate = currentDate.plusDays(1);
        }
        String dateList = String.join(",", date_list);
        String totalUserList = String.join(",", total_user_list);
        String newUserList = String.join(",", new_user_list);
        return new UserReportVO(dateList, totalUserList, newUserList);

    }

    /**
     * 订单统计
     * @param
     * @return
     */
    @Override
    public OrderReportVO orderStatistics(LocalDate begin, LocalDate end) {
        int totalOrderCount = 0;
        int validOrderCount = 0;
        List<String> date_list = new ArrayList<>();
        ArrayList<String> order_count_list = new ArrayList<>();
        ArrayList<String> valid_order_count_list = new ArrayList<>();
        LocalDate currentDate = begin;
        int status = Orders.COMPLETED;
        while (!currentDate.isAfter(end)) {
            LocalDateTime startOfDay = currentDate.atStartOfDay();
            LocalDateTime endOfDay = currentDate.plusDays(1).atStartOfDay();
            Integer total_order_count = reportMapper.getTotalOrderCount(startOfDay, endOfDay);
            Integer valid_order_count =reportMapper.getValidOrderCount(startOfDay, endOfDay,status);
            order_count_list.add(total_order_count.toString());
            valid_order_count_list.add(valid_order_count.toString());
            totalOrderCount += total_order_count;
            validOrderCount += valid_order_count;
            date_list.add(currentDate.toString());
            currentDate = currentDate.plusDays(1);
        }
        String dateList = String.join(",", date_list);
        double orderCompletionRate = (double) validOrderCount / totalOrderCount;
        String orderCountList = String.join(",", order_count_list);
        String validOrderCountList = String.join(",", valid_order_count_list);

        return OrderReportVO.builder()
                .dateList(dateList)
                .orderCountList(orderCountList)
                .validOrderCountList(validOrderCountList)
                .totalOrderCount(totalOrderCount)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .build();

    }

    /**
     * 销量排名
     * @param
     * @return
     */
    @Override
    public SalesTop10ReportVO salesTop10(LocalDate begin, LocalDate end) {
        List<GoodsSalesDTO> salesTop10 = reportMapper.salesTop10(begin, end);
        ArrayList<String> name_list = new ArrayList<>();
        ArrayList<String> number_list = new ArrayList<>();

        for (GoodsSalesDTO salesDTO : salesTop10) {
            name_list.add(salesDTO.getName());
            number_list.add(String.valueOf(salesDTO.getNumber()));
        }
        String nameList = String.join(",", name_list);
        String numberList = String.join(",", number_list);
        return new SalesTop10ReportVO(nameList, numberList);
    }
}
