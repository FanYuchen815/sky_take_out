package com.sky.service;


import com.sky.dto.DataOverViewQueryDTO;
import com.sky.vo.TurnoverReportVO;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface ReportService {

    /**
     * 营业额统计
     * @param
     * @return
     */
    TurnoverReportVO turnoverReport(LocalDate begin, LocalDate end);
}
