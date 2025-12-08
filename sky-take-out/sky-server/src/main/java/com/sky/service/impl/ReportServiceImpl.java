package com.sky.service.impl;


import com.sky.dto.DataOverViewQueryDTO;
import com.sky.entity.Orders;
import com.sky.mapper.ReportMapper;
import com.sky.service.ReportService;
import com.sky.vo.TurnoverReportVO;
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
}
