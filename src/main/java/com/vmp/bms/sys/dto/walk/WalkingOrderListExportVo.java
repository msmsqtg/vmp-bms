package com.vmp.bms.sys.dto.walk;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.converters.url.UrlImageConverter;
import lombok.Data;
import java.net.URL;

@Data
@ContentRowHeight(50) // 设置每一行的默认高度为 100 磅
public class WalkingOrderListExportVo {
    @ExcelProperty("订单编号")
    private String orderNo;

    @ExcelProperty("用户手机号")
    private String phone;

    @ExcelProperty("用户姓名")
    private String name;

    @ExcelProperty("代理人工号")
    private String agentCode;

    @ExcelProperty("代理人机构")
    private String agentOrg;

    @ExcelProperty("兑换活力值")
    private Integer amount;

    @ExcelProperty("订单时间")
    private String createTime;

    @ExcelProperty(value = "奖品图片", converter = UrlImageConverter.class)
    private URL productImg;

    @ExcelProperty("奖品名称")
    private String productName;

    @ExcelProperty("核销状态")
    private String writeOffStatus;

    @ExcelProperty("核销时间")
    private String writeOffTime;

    @ExcelProperty("核销手机号")
    private String writeOffPhone;

    @ExcelProperty("商品类型")
    private String productType;

    @ExcelProperty("兑换状态")
    private String exchangeStatus;

    @ExcelProperty("兑换时间")
    private String exchangeTime;
}
