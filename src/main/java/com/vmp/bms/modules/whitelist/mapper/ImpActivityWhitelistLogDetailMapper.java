package com.vmp.bms.modules.whitelist.mapper;

import com.vmp.bms.modules.whitelist.pojo.ImpActivityWhitelistLogDetail;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ImpActivityWhitelistLogDetailMapper {
    void batchInsert(List<ImpActivityWhitelistLogDetail> list);
    List<ImpActivityWhitelistLogDetail> findListByLogId(long logId);
}
