package com.sky.service.impl;

import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.service.WorkSpaceService;
import com.sky.vo.*;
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
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private WorkSpaceService workSpaceService;

    /**
     * 统计指定时间区间内营业额
     *
     * @param begin
     * @param end
     * @return
     */
    @Override
    public TurnoverReportVO getTurnoverStatistics(LocalDate begin, LocalDate end) {
        //创建集合用来存储区间内所有日期
        List<LocalDate> dateList = new ArrayList<>();
        //把区间内所有日期添加到集合
        dateList.add(begin);
        while (!begin.equals(end)) {
            begin = begin.plusDays(1);
            dateList.add(begin);
        }

        //创建集合用来存储每天的营业额数据
        List<Double> turnoverList = new ArrayList<>();
        //遍历dateList，获取每一天的营业额
        for (LocalDate date : dateList) {
            //获取date日期每天的开始时间和结束时间
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);

            //创建集合存储三个属性
            Map map = new HashMap();
            map.put("begin", beginTime);
            map.put("end", endTime);
            map.put("status", Orders.COMPLETED);
            //把营业额数据添加到集合
            turnoverList.add(orderMapper.sumAmountByMap(map));
        }

        //把两个集合变成字符串，作为参数返回
        return new TurnoverReportVO(StringUtils.join(dateList, ","), StringUtils.join(turnoverList, ","));
    }

    /**
     * 统计指定时间区间内用户数量
     *
     * @param begin
     * @param end
     * @return
     */
    @Override
    public UserReportVO getUserStatistics(LocalDate begin, LocalDate end) {
        //创建集合用来存储区间内所有日期
        List<LocalDate> dateList = new ArrayList<>();
        //把区间内所有日期添加到集合
        dateList.add(begin);
        while (!begin.equals(end)) {
            begin = begin.plusDays(1);
            dateList.add(begin);
        }

        //创建集合用来存储每天的用户总量
        List<Integer> totalUserList = new ArrayList<>();
        //创建集合用来存储每天新增的用户数量
        List<Integer> newUserList = new ArrayList<>();

        //遍历dateList，获取每一天的用户总量和新增的用户数量
        for (LocalDate date : dateList) {
            //获取date日期每天的开始时间和结束时间
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);

            //创建集合存储一个属性
            Map totalMap = new HashMap();
            totalMap.put("end", endTime);
            //把每天的用户总量添加到集合
            totalUserList.add(userMapper.countUserByMap(totalMap));

            //创建集合存储两个属性
            Map newMap = new HashMap();
            newMap.put("begin", beginTime);
            newMap.put("end", endTime);
            //把每天的新增用户数量添加到集合
            newUserList.add(userMapper.countUserByMap(newMap));
        }

        //把三个集合变成字符串，作为参数返回
        return new UserReportVO(
                StringUtils.join(dateList, ","),
                StringUtils.join(totalUserList, ","),
                StringUtils.join(newUserList, ","));
    }

    /**
     * 统计指定时间区间内订单数据
     *
     * @param begin
     * @param end
     * @return
     */
    @Override
    public OrderReportVO getOrdersStatistics(LocalDate begin, LocalDate end) {
        //创建集合用来存储区间内所有日期
        List<LocalDate> dateList = new ArrayList<>();
        //把区间内所有日期添加到集合
        dateList.add(begin);
        while (!begin.equals(end)) {
            begin = begin.plusDays(1);
            dateList.add(begin);
        }

        //创建集合用来存储每天的订单总数
        List<Integer> orderCountList = new ArrayList<>();
        //创建集合用来存储每天的有效订单数
        List<Integer> validOrderCountList = new ArrayList<>();

        //定义订单总数和有效订单总数
        Integer totalOrderCount = 0;
        Integer validOrderCount = 0;

        //遍历dateList，获取每一天的订单总数和有效订单数
        for (LocalDate date : dateList) {
            //获取date日期每天的开始时间和结束时间
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);

            //创建集合添加两个属性
            Map totalMap = new HashMap();
            totalMap.put("begin", beginTime);
            totalMap.put("end", endTime);
            //获取每天的订单总数
            Integer totalOrder = orderMapper.countOrderByMap(totalMap);
            //把每天的总订单数添加到集合
            orderCountList.add(totalOrder);
            //计算该时间区间的总订单数
            totalOrderCount = totalOrderCount + totalOrder;

            //创建集合存储三个属性
            Map validMap = new HashMap();
            validMap.put("begin", beginTime);
            validMap.put("end", endTime);
            validMap.put("status", Orders.COMPLETED);
            //获取每天的有效订单数
            Integer validOrder = orderMapper.countOrderByMap(validMap);
            //把每天的有效订单数添加到集合
            validOrderCountList.add(validOrder);
            //计算该时间区间的有效订单总数
            validOrderCount = validOrderCount + validOrder;
        }

        //计算订单完成率
        Double orderCompletionRate = 0.0;
        if (totalOrderCount != 0) {
            orderCompletionRate = (double) validOrderCount / totalOrderCount;
        }

        //把五个属性封装成OrderReportVO并返回
        return new OrderReportVO(
                StringUtils.join(dateList, ","),
                StringUtils.join(orderCountList, ","),
                StringUtils.join(validOrderCountList, ","),
                totalOrderCount,
                validOrderCount,
                orderCompletionRate);
    }

    /**
     * 统计指定时间区间内销量排名top10
     *
     * @param begin
     * @param end
     * @return
     */
    @Override
    public SalesTop10ReportVO getTop10(LocalDate begin, LocalDate end) {
        //获取指定的时间区间
        LocalDateTime beginTime = LocalDateTime.of(begin, LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(end, LocalTime.MAX);

        //创建集合存储三个属性
        Map map = new HashMap();
        map.put("begin", beginTime);
        map.put("end", endTime);
        map.put("status", Orders.COMPLETED);
        //把销量前10的商品名称和数量存储在集合
        List<GoodsSalesDTO> goodsSalesDTOList = orderMapper.getSalesTop10(map);

        //通过stream流分别获取集合中每个对象里的名称和数量并转成字符串格式
        String nameList = goodsSalesDTOList.stream()
                .map(goods -> goods.getName())
                .collect(Collectors.joining(","));

        String numberList = goodsSalesDTOList.stream()
                .map(goods -> goods.getNumber().toString())
                .collect(Collectors.joining(","));

        //封装成SalesTop10ReportVO并返回
        return new SalesTop10ReportVO(nameList, numberList);
    }

    /**
     * 导出运营数据报表
     *
     * @param response
     */
    @Override
    public void exportBusinessData(HttpServletResponse response) {
        //获取最近一个月的时间区间
        LocalDate beginDate = LocalDate.now().minusDays(30);
        LocalDate endDate = LocalDate.now().minusDays(1);

        //获取最近一个月的具体时间区间
        LocalDateTime beginTime = LocalDateTime.of(beginDate, LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(endDate, LocalTime.MAX);
        //使用workSpaceService里的getBusinessData方法获取最近30天的运营报表
        BusinessDataVO businessDataVO = workSpaceService.getBusinessData(beginTime, endTime);

        //通过POI将数据写入Excel文件中
        InputStream inputStream = this.getClass().getClassLoader().getResourceAsStream("template/运营数据报表模板.xlsx");

        try {
            //基于模板文件创建一个新的Excel文件
            XSSFWorkbook excel = new XSSFWorkbook(inputStream);
            //获取标签页
            XSSFSheet sheet = excel.getSheet("Sheet1");
            //获取第二行第个单元格并填充数据-----报表的时间
            sheet.getRow(1).getCell(1).setCellValue("时间:" + beginDate + "至" + endDate);
            //获取第四行
            XSSFRow row = sheet.getRow(3);
            //填充数据-----营业额
            row.getCell(2).setCellValue(businessDataVO.getTurnover());
            //填充数据-----订单完成率
            row.getCell(4).setCellValue(businessDataVO.getOrderCompletionRate());
            //填充数据-----新用户数量
            row.getCell(6).setCellValue(businessDataVO.getNewUsers());
            //获取第五行
            row = sheet.getRow(4);
            //填充数据-----有效订单
            row.getCell(2).setCellValue(businessDataVO.getValidOrderCount());
            //填充数据-----平均客单价
            row.getCell(4).setCellValue(businessDataVO.getUnitPrice());

            //填充明细数据
            //遍历集合
            for (int i = 0; i < 30; i++) {
                //从第一天开始获取最近30天
                LocalDate date = beginDate.plusDays(i);
                //使用workSpaceService里的getBusinessData方法获取每天的运营报表
                BusinessDataVO businessData = workSpaceService.getBusinessData(LocalDateTime.of(date, LocalTime.MIN), LocalDateTime.of(date, LocalTime.MAX));
                //从第八行开始，每遍历一次集合，获取下一行
                row = sheet.getRow(i + 7);
                //填充数据-----日期
                row.getCell(1).setCellValue(date.toString());
                //填充数据-----营业额
                row.getCell(2).setCellValue(businessData.getTurnover());
                //填充数据-----有效订单
                row.getCell(3).setCellValue(businessData.getValidOrderCount());
                //填充数据-----订单完成率
                row.getCell(4).setCellValue(businessData.getOrderCompletionRate());
                //填充数据-----平均客单价
                row.getCell(5).setCellValue(businessData.getUnitPrice());
                //填充数据-----新用户数量
                row.getCell(6).setCellValue(businessData.getNewUsers());
            }

            //通过输出流将Excel下载到客户端浏览器
            ServletOutputStream outputStream = response.getOutputStream();
            excel.write(outputStream);

            //关闭资源
            outputStream.close();
            excel.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
