package com.vmp.bms.modules.code.mapper;

import com.vmp.bms.modules.code.pojo.ImpActivityDownloadLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ImpActivityDownloadLogMapper {
    void add(ImpActivityDownloadLog log);
    List<ImpActivityDownloadLog> logList(
            @Param("params") String params,
            @Param("startTime") String startTime,
            @Param("endTime") String endTime,
            @Param("status") Integer status,
            @Param("fileType") Integer fileType,
            @Param("reportType") Integer reportType,
            @Param("impId") Integer impId,
            @Param("userId") Long userId
    );
}
