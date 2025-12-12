package com.sky.controller.admin;


import com.sky.dto.DataOverViewQueryDTO;
import com.sky.result.Result;
import com.sky.service.ReportService;
import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTop10ReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;


/**
 * 统计管理
 */
@RestController
@RequestMapping("/admin/report")
@Slf4j
public class ReportController {

    @Autowired
    private ReportService reportService;

    /**
     * 营业额数据统计
     * @param
     * @return
     */
    @GetMapping("/turnoverStatistics")
    public Result<TurnoverReportVO> turnoverReport(@DateTimeFormat(pattern="yyyy-MM-dd") LocalDate begin, @DateTimeFormat(pattern="yyyy-MM-dd") LocalDate end){
        log.info("营业额数据统计：{} to {}",begin,end);
        TurnoverReportVO turnoverReportVO = reportService.turnoverReport(begin,end);
        return Result.success(turnoverReportVO);

    }

    /**
     * 用户数据统计
     * @param
     * @return
     */
    @GetMapping("/userStatistics")
    public Result<UserReportVO> userStatistics(@DateTimeFormat(pattern="yyyy-MM-dd") LocalDate begin, @DateTimeFormat(pattern="yyyy-MM-dd") LocalDate end){
        log.info("用户数据统计：{} to {}",begin,end);
        UserReportVO userReportVO = reportService.userStatistics(begin,end);
        return Result.success(userReportVO);

    }

    /**
     * 订单数据统计
     * @param
     * @return
     */
    @GetMapping("/ordersStatistics")
    public Result<OrderReportVO> orderStatistics(@DateTimeFormat(pattern="yyyy-MM-dd") LocalDate begin, @DateTimeFormat(pattern="yyyy-MM-dd") LocalDate end){
        log.info("订单数据统计：{} to {}",begin,end);
        OrderReportVO orderReportVO = reportService.orderStatistics(begin,end);
        return Result.success(orderReportVO);
    }

    /**
     * 销量排名
     * @param
     * @return
     */
    @GetMapping("/top10")
    public Result<SalesTop10ReportVO> sales10(@DateTimeFormat(pattern="yyyy-MM-dd") LocalDate begin, @DateTimeFormat(pattern="yyyy-MM-dd") LocalDate end){
        log.info("销量排名统计：{} to {}",begin,end);
        SalesTop10ReportVO salesTop10ReportVO = reportService.salesTop10(begin,end);
        return Result.success(salesTop10ReportVO);
    }

    /**
     * 导出Excel报表
     * @return
     */
    @GetMapping("/export")
    public Result export() throws IOException {
        reportService.export();
        log.info("导出excel报表成功");
        return Result.success();
    }


}


