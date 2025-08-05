package com.sky.service.impl;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.service.ReportService;
import com.sky.vo.TurnoverReportVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
public class ReportServiceImpl implements ReportService {
    private final OrderMapper orderMapper;

    public ReportServiceImpl(OrderMapper orderMapper) {
        this.orderMapper = orderMapper;
    }

    @Override
    public TurnoverReportVO getTurnoverStatistics(LocalDate startDate, LocalDate endDate) {
        List<LocalDate> dateList = new ArrayList<>();
        //日期计算
        dateList.add(startDate);
        while(!startDate.equals(endDate)) {
            startDate = startDate.plusDays(1);
            dateList.add(startDate);
        }

        //每天存放营业额
        List<Double> turnoverList = new ArrayList<>();
        for (LocalDate date : dateList) {
            //查询date对应营业额,已完成
            LocalDateTime begin = LocalDateTime.of(date, LocalTime.MIN);//一天的开始
            LocalDateTime end = LocalDateTime.of(date, LocalTime.MAX);//一天的最后

            Map map = new HashMap();
            map.put("begin", begin);
            map.put("end", end);
            map.put("status", Orders.COMPLETED);
            Double turnover = orderMapper.sumByMap(map);
            turnover= turnover==null ? 0.0 : turnover;
            turnoverList.add(turnover);
        }

        String datejoin = StringUtils.join(dateList, ",");
        String turnoverjoin = StringUtils.join(turnoverList, ",");

        TurnoverReportVO turnoverReportVO=
                TurnoverReportVO
                        .builder()
                        .dateList(datejoin)
                        .turnoverList(turnoverjoin)
                        .build();

        return turnoverReportVO;
    }
}
