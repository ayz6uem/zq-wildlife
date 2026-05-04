package com.wildlife.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class ImageExportData {

    @ExcelProperty("站点编号")
    private String stationCode;

    @ExcelProperty("拍摄日期")
    private String captureDate;

    @ExcelProperty("拍摄时间")
    private String captureTime;

    @ExcelProperty("文件名")
    private String fileName;

    @ExcelProperty("物种中文名")
    private String commonName;

    @ExcelProperty("物种学名")
    private String scientificName;

    @ExcelProperty("个体数量")
    private Integer individualCount;

    @ExcelProperty("年龄组")
    private String ageClass;

    @ExcelProperty("性别")
    private String sex;

    @ExcelProperty("行为")
    private String behavior;

    @ExcelProperty("识别方式")
    private String identificationMethod;

    @ExcelProperty("置信度")
    private String confidence;

    @ExcelProperty("是否审核")
    private String verified;

    @ExcelProperty("温度(℃)")
    private Double temperature;

    @ExcelProperty("月相")
    private String moonPhase;

    @ExcelProperty("触发方式")
    private String triggerType;

    @ExcelProperty("保护等级")
    private String conservationStatus;
}
