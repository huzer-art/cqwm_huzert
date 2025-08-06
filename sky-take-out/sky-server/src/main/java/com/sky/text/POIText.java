package com.sky.text;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jacoco.agent.rt.internal_43f5073.output.FileOutput;

import java.io.*;

public class POIText {

    /**
     * 通过POI创建excle表格并且写入内容
     */
    public static void write() throws IOException {
        //在内存中创建Excle文件
        XSSFWorkbook xssfWorkbook = new XSSFWorkbook();
        //在Excle创建一个页sheet
        XSSFSheet sheet = xssfWorkbook.createSheet();
        //行对象
        XSSFRow row = sheet.createRow(0);
        //单元格
        XSSFCell cell = row.createCell(0);
        cell.setCellValue("姓名");
        cell = row.createCell(1);
        cell.setCellValue("城市");

        //创建一个新行
        row=sheet.createRow(1);
        cell = row.createCell(0);
        cell.setCellValue("张山");
        cell = row.createCell(1);
        cell.setCellValue("北京");

        FileOutputStream fileOutputStream = new FileOutputStream(new File("D:\\text\\info.xlsx"));
        xssfWorkbook.write(fileOutputStream);

        //关闭资源
        fileOutputStream.close();
        xssfWorkbook.close();
    }


    /**
     * 通过POI创建excle表格并且写入内容
     */
    public static void read() throws IOException{
        FileInputStream fileInputStream = new FileInputStream(new File("D:\\text\\info.xlsx"));
        //读取磁盘上的Excle文件
        XSSFWorkbook xssfWorkbook = new XSSFWorkbook(fileInputStream);
        XSSFSheet sheetAt1 = xssfWorkbook.getSheetAt(0);
        //获取最后一行行号
        int rowNum = sheetAt1.getLastRowNum();
        for(int rowNum1 = 1; rowNum1 <= rowNum; rowNum1++){
            //获取某一行
            XSSFRow row = sheetAt1.getRow(rowNum1);
            //获取行单元格
            String stringCellValue1 = row.getCell(0).getStringCellValue();
            String stringCellValue2 = row.getCell(1).getStringCellValue();
            System.out.println(stringCellValue1 + "," + stringCellValue2);
        }
        //关闭资源
        fileInputStream.close();
        xssfWorkbook.close();
    }

    /*public static void main(String[] args) throws FileNotFoundException, IOException {
        //write();
        read();
    }*/
}
