package com.vmp.bms.modules.report.mapper;

import com.vmp.bms.modules.report.pojo.ImpActivityReport;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ImpActivityReportMapper {
    List<ImpActivityReport> findReportInfoByImpType(int impType);
    ImpActivityReport findOneById(long id);
}
