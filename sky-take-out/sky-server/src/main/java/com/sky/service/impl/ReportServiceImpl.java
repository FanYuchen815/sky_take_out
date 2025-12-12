package com.sky.service.impl;


import com.sky.dto.DataOverViewQueryDTO;
import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.Orders;
import com.sky.mapper.ReportMapper;
import com.sky.mapper.WorkspaceMapper;
import com.sky.result.Result;
import com.sky.service.ReportService;
import com.sky.vo.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.WorkbookUtil;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


@Service
public class ReportServiceImpl implements ReportService {
    @Autowired
    private ReportMapper reportMapper;

    @Autowired
    private WorkspaceMapper workspaceMapper;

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

    /**
     * 导出Excel
     */
    @Override
    public void export() throws IOException {

        //概览数据
        LocalDate end_day = LocalDate.now();
        LocalDate begin_day = end_day.minusDays(30);

        LocalDateTime begin = begin_day.atStartOfDay();
        LocalDateTime end = end_day.plusDays(1).atStartOfDay();

        Integer status = Orders.COMPLETED;
        //查询新增用户数
        Integer newUsers = workspaceMapper.getNewUsers(begin,end);
        //查询总订单数
        Integer totalOrderCount = workspaceMapper.getTotalOrderCount(begin,end);
        //查询有效订单数
        Integer validOrderCount = workspaceMapper.getValidOrderCount(begin,end,status);
        //查询总营业额
        Double totalTurnover = workspaceMapper.getAmountOfDay(begin,end,status);
        if (totalTurnover == null) {
            totalTurnover = 0.0;
        }

        //计算订单完成率
        double orderCompletionRate = 0.0;
        if (totalOrderCount != 0) {
            orderCompletionRate = (double) (validOrderCount * 1.0/ totalOrderCount);
        }
        //System.out.println("订单完成率：" + orderCompletionRate);

        //计算平均客单价
        double avgOrderPrice = 0.0;
        if (validOrderCount != 0) {
            avgOrderPrice = (double) (totalTurnover / validOrderCount);
        }


        //直接读取模板excel
        XSSFWorkbook workbook = new XSSFWorkbook(this.getClass().getResourceAsStream("/template/运营数据报表模板.xlsx"));

        XSSFSheet sheet = workbook.getSheetAt(0);

        sheet.getRow(3).getCell(2).setCellValue(String.valueOf(totalTurnover));
        sheet.getRow(3).getCell(4).setCellValue(String.valueOf(orderCompletionRate));
        sheet.getRow(3).getCell(6).setCellValue(String.valueOf(newUsers));
        sheet.getRow(4).getCell(2).setCellValue(String.valueOf(validOrderCount));
        sheet.getRow(4).getCell(4).setCellValue(String.valueOf(avgOrderPrice));

        //写入明细数据
        for (int i = 0; i < 30; i++) {
            LocalDate date = begin_day.plusDays(i);
            begin = date.atStartOfDay();
            end = date.plusDays(1).atStartOfDay();

            //查询新增用户数
            Integer today_newUsers = workspaceMapper.getNewUsers(begin,end);
            //查询总订单数
            Integer today_totalOrderCount = workspaceMapper.getTotalOrderCount(begin,end);
            //查询有效订单数
            Integer today_validOrderCount = workspaceMapper.getValidOrderCount(begin,end,status);
            //查询总营业额
            Double today_totalTurnover = workspaceMapper.getAmountOfDay(begin,end,status);
            if (today_totalTurnover == null) {
                today_totalTurnover = 0.0;
            }

            //计算订单完成率
            double today_orderCompletionRate = 0.0;
            if (today_totalOrderCount != 0) {
                today_orderCompletionRate = (double) (today_validOrderCount *1.0 / today_totalOrderCount);
            }

            //计算平均客单价
            double today_avgOrderPrice = 0.0;
            if (today_validOrderCount != 0) {
                today_avgOrderPrice = (double) (today_totalTurnover / today_validOrderCount);
            }

            sheet.getRow(7 + i).getCell(1).setCellValue(date.toString());
            sheet.getRow(7 + i).getCell(2).setCellValue(String.valueOf(today_totalTurnover));
            sheet.getRow(7 + i).getCell(3).setCellValue(String.valueOf(today_validOrderCount));
            sheet.getRow(7 + i).getCell(4).setCellValue(String.valueOf(today_orderCompletionRate));
            sheet.getRow(7 + i).getCell(5).setCellValue(String.valueOf(today_avgOrderPrice));
            sheet.getRow(7 + i).getCell(6).setCellValue(String.valueOf(today_newUsers));

        }

        //写入excel,加上时间戳
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String reportName = "运营数据报表" + time + ".xlsx";
        FileOutputStream outputStream = new FileOutputStream("D:\\Projects_for_java\\sky_take_out\\sky-take-out\\sky-server\\src\\main\\resources\\template\\" + reportName);
        workbook.write(outputStream);
        workbook.close();
    }






}

