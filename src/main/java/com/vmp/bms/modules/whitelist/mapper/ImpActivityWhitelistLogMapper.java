package com.vmp.bms.modules.whitelist.mapper;

import com.vmp.bms.modules.whitelist.pojo.ImpActivityWhitelistLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ImpActivityWhitelistLogMapper {
    void addSingle(ImpActivityWhitelistLog log);
    List<ImpActivityWhitelistLog> findListByImpIdAndImportNo(@Param("impId") Integer impId,
                                                             @Param("importNo") String importNo);
}
