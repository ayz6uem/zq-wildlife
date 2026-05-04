package com.wildlife.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class StationExportData {

    @ExcelProperty("项目名称")
    private String projectName;

    @ExcelProperty("站点编号")
    private String stationCode;

    @ExcelProperty("经度")
    private Double longitude;

    @ExcelProperty("纬度")
    private Double latitude;

    @ExcelProperty("海拔(m)")
    private Double elevation;

    @ExcelProperty("栖息地类型")
    private String habitatType;

    @ExcelProperty("林冠覆盖率(%)")
    private Integer canopyCover;

    @ExcelProperty("距水源距离(m)")
    private Double distanceToWater;

    @ExcelProperty("距道路距离(m)")
    private Double distanceToRoad;

    @ExcelProperty("安装日期")
    private String installationDate;

    @ExcelProperty("相机型号")
    private String cameraModel;

    @ExcelProperty("相机高度(cm)")
    private Integer cameraHeight;

    @ExcelProperty("诱饵类型")
    private String baitType;

    @ExcelProperty("站点状态")
    private String status;

    @ExcelProperty("最后检查日期")
    private String lastCheckDate;

    @ExcelProperty("最后拍摄日期")
    private String lastImageDate;

    @ExcelProperty("是否需要维护")
    private String needsMaintenance;
}
