package com.wildlife.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class SpeciesExportData {

    @ExcelProperty("中文名")
    private String commonName;

    @ExcelProperty("学名")
    private String scientificName;

    @ExcelProperty("科")
    private String family;

    @ExcelProperty("目")
    private String orderName;

    @ExcelProperty("IUCN保护等级")
    private String conservationStatus;

    @ExcelProperty("体型")
    private String bodySize;

    @ExcelProperty("活动模式")
    private String activityPattern;

    @ExcelProperty("检测次数")
    private Integer detectionCount;

    @ExcelProperty("出现站点数")
    private Integer stationCount;

    @ExcelProperty("描述")
    private String description;
}
