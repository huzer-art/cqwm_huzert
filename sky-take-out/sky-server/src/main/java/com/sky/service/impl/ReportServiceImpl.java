package com.sky.service.impl;

import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.service.WorkspaceService;
import com.sky.vo.*;
import io.swagger.models.auth.In;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
public class ReportServiceImpl implements ReportService {
    @Autowired
    private  OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private WorkspaceService workspaceService;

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

    @Override
    public UserReportVO getUserStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> dateList = new ArrayList<>();
        //日期计算
        dateList.add(begin);
        while(!begin.equals(end)) {
            begin = begin.plusDays(1);
            dateList.add(begin);
        }
        //总用户数量和新用户数量
        List<Integer> totalUserList = new ArrayList<>();
        List<Integer> newUserList = new ArrayList<>();

        for (LocalDate date : dateList) {
            //查询date对应营业额,已完成
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);//一天的开始
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);//一天的最后

            //封装条件
            Map map = new HashMap();
            map.put("end", endTime);
            Integer newUserAmount= userMapper.getByCreateTime(map);
            map.put("begin", beginTime);
            Integer totalUserAmount= userMapper.getByCreateTime(map);

            totalUserList.add(totalUserAmount);
            newUserList.add(newUserAmount);
        }

        String datejoin = StringUtils.join(dateList, ",");
        String newUserjoin = StringUtils.join(newUserList, ",");
        String totalUserjoin = StringUtils.join(totalUserList, ",");

        UserReportVO userReportVO = UserReportVO.builder()
                .dateList(datejoin)
                .newUserList(newUserjoin)
                .totalUserList(totalUserjoin)
                .build();

        return userReportVO;
    }

    @Override
    public OrderReportVO getOrderStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> dateList = new ArrayList<>();
        //日期计算
        dateList.add(begin);
        while(!begin.equals(end)) {
            begin = begin.plusDays(1);
            dateList.add(begin);
        }

        //订单总数 有效订单数
        List<Integer> totalOrderList = new ArrayList<>();
        List<Integer> validOrderList = new ArrayList<>();

        for (LocalDate date : dateList) {
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);

            Map map = new HashMap();
            map.put("begin", beginTime);
            map.put("end", endTime);
            Integer orderCount = orderMapper.countBymap(map);
            map.put("status", Orders.COMPLETED);
            Integer validOrderCount = orderMapper.countBymap(map);
            totalOrderList.add(orderCount);
            validOrderList.add(validOrderCount);
        }
        //总数计算
        Integer totalOrder = totalOrderList.stream().reduce(Integer::sum).get();
        Integer validOrder = validOrderList.stream().reduce(Integer::sum).get();
        //订单完成率
        double orderCompletionRate = 0.0;
        if (totalOrder != 0) {
            orderCompletionRate= validOrder / totalOrder.doubleValue();
        }

        String validOrderCountList = StringUtils.join(validOrderList, ",");
        String totalOrderCountList = StringUtils.join(totalOrderList, ",");
        String datejoin = StringUtils.join(dateList, ",");


        OrderReportVO orderReportVO = OrderReportVO.builder()
                .orderCompletionRate(orderCompletionRate)
                .validOrderCount(validOrder)
                .totalOrderCount(totalOrder)
                .orderCountList(validOrderCountList)
                .validOrderCountList(totalOrderCountList)
                .dateList(datejoin)
                .build();

        return orderReportVO;
    }

    @Override
    public SalesTop10ReportVO getSalesTop10Report(LocalDate begin, LocalDate end) {
        LocalDateTime beginTime = LocalDateTime.of(begin, LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(end, LocalTime.MAX);

        List<GoodsSalesDTO> goodsSalesDTOList= orderMapper.getSalesTop(beginTime,endTime);
        List<String> dishNameList = goodsSalesDTOList.stream().map(GoodsSalesDTO::getName).collect(Collectors.toList());
        List<Integer> dishNumberList = goodsSalesDTOList.stream().map(GoodsSalesDTO::getNumber).collect(Collectors.toList());

        String nameJoin = StringUtils.join(dishNameList, ",");
        String numberJoin = StringUtils.join(dishNumberList, ",");

        SalesTop10ReportVO salesTop10ReportVO = SalesTop10ReportVO.builder()
                .nameList(nameJoin)
                .numberList(numberJoin)
                .build();

        return salesTop10ReportVO;
    }

    /**
     * 导出营业数据报表
     * @param response
     */
    @Override
    public void exportBusinexxData(HttpServletResponse response)  {
        //查询数据库，获取营业数据
        LocalDate dayBegin = LocalDate.now().minusDays(30);
        LocalDate dayEnd = LocalDate.now().minusDays(1);

        //格式转换
        LocalDateTime dateBegin = LocalDateTime.of(dayBegin, LocalTime.MIN);
        LocalDateTime dataEnd = LocalDateTime.of(dayEnd, LocalTime.MAX);

        //查询概览数据
        BusinessDataVO businessDataVO = workspaceService.getBusinessData(dateBegin, dataEnd);
        //通过POI将数据写入到Excle文件
        InputStream XSSinputStream = this.getClass().getClassLoader().getResourceAsStream("template/运营数据报表模板.xlsx");

        try {
            //基于POI创建新的Excle文件
            XSSFWorkbook excle = new XSSFWorkbook(XSSinputStream);
            /**
            *填充数据
            */
            //获取标签页
            XSSFSheet sheet = excle.getSheet("sheet1");
            //填充时间
            sheet.getRow(1).getCell(1).setCellValue("时间："+dayBegin+"至"+dayEnd);
            //填充概览数据4行
            XSSFRow row = sheet.getRow(3);
            row.getCell(2).setCellValue(businessDataVO.getTurnover());
            row.getCell(4).setCellValue(businessDataVO.getOrderCompletionRate());
            row.getCell(6).setCellValue(businessDataVO.getNewUsers());
            //填充概览数据5行
            row=sheet.getRow(4);
            row.getCell(2).setCellValue(businessDataVO.getValidOrderCount());
            row.getCell(4).setCellValue(businessDataVO.getUnitPrice());

            /**
             * 填充明细数据
             */
            for (int i = 0; i < 30; i++) {
                LocalDate date = dayBegin.plusDays(i);
                //查询某一天
                BusinessDataVO businessDataVO1 = workspaceService.getBusinessData(LocalDateTime.of(date, LocalTime.MIN), LocalDateTime.of(date, LocalTime.MAX));
                //获取某一行
                XSSFRow row1 = sheet.getRow(7 + i);
                row1.getCell(1).setCellValue(date.toString());
                row1.getCell(2).setCellValue(businessDataVO1.getTurnover());
                row1.getCell(3).setCellValue(businessDataVO1.getValidOrderCount());
                row1.getCell(4).setCellValue(businessDataVO1.getOrderCompletionRate());
                row1.getCell(5).setCellValue(businessDataVO1.getUnitPrice());
                row1.getCell(6).setCellValue(businessDataVO1.getNewUsers());
            }

            //通过输出流将Excle文件下载到客户端
            ServletOutputStream outputStream = response.getOutputStream();
            excle.write(outputStream);

            //关闭资源
            outputStream.close();
            excle.close();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        //输出流将Excle问价下载到客户端浏览器

    }
}
