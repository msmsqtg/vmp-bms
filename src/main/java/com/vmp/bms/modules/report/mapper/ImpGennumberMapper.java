package com.vmp.bms.modules.report.mapper;

import com.vmp.bms.utils.report.ReportProcedureDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ImpGennumberMapper {
    /**
     * 调用 string_manipulation 存储过程，处理输入字符串并获取输出字符串。
     *
     * @param inputString 输入字符串
     */
    ReportProcedureDTO processStringProcedure(@Param("input") String inputString);

}
