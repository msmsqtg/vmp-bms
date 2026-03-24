package com.vmp.bms.utils;

import com.alibaba.excel.EasyExcel;
import com.vmp.bms.modules.whitelist.dto.WhitelistDataPropertyDTO;

import java.io.InputStream;
import java.util.List;

public class WhitelistDataImporter {
    /**
     * 从输入流中读取 Excel 文件并解析数据
     * @param inputStream Excel 文件的输入流
     * @param type 导入类型 (1: 券码模式, 2: 业务员模式)
     * @return 解析后的数据列表
     */
    public static List<WhitelistDataPropertyDTO> importExcel(InputStream inputStream, Integer type) {
        // 将 type 传入 Listener
        WhitelistDataListener listener = new WhitelistDataListener(type);
        EasyExcel.read(inputStream, WhitelistDataPropertyDTO.class, listener).sheet().doRead();
        return listener.getDataList();
    }

    /**
     * 重载方法：支持指定 Sheet 索引
     */
    public static List<WhitelistDataPropertyDTO> importExcel(InputStream inputStream, Integer sheetNo, Integer type) {
        WhitelistDataListener listener = new WhitelistDataListener(type);
        EasyExcel.read(inputStream, WhitelistDataPropertyDTO.class, listener).sheet(sheetNo).doRead();
        return listener.getDataList();
    }

    /**
     * 重载方法：支持指定 Sheet 名称
     */
    public static List<WhitelistDataPropertyDTO> importExcel(InputStream inputStream, String sheetName, Integer type) {
        WhitelistDataListener listener = new WhitelistDataListener(type);
        EasyExcel.read(inputStream, WhitelistDataPropertyDTO.class, listener).sheet(sheetName).doRead();
        return listener.getDataList();
    }

    /**
     * 保留旧方法（向下兼容）：如果不传 type，默认给 1
     */
    public static List<WhitelistDataPropertyDTO> importExcel(InputStream inputStream) {
        return importExcel(inputStream, 1);
    }

    /**
     * 从指定路径的文件读取
     */
    public static List<WhitelistDataPropertyDTO> importExcel(String filePath, Integer type) {
        WhitelistDataListener listener = new WhitelistDataListener(type);
        EasyExcel.read(filePath, WhitelistDataPropertyDTO.class, listener).sheet().doRead();
        return listener.getDataList();
    }
}
