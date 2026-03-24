package com.vmp.bms.modules.admin.mapper;

import com.vmp.bms.modules.admin.pojo.ImpActivityBlacklist;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
@Mapper
public interface ImpActivityBlacklistMapper {
    List<ImpActivityBlacklist> findListByImpIdAndPhone(long impId, String phone);
}
