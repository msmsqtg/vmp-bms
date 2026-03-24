package com.vmp.bms.modules.admin.mapper;

import com.vmp.bms.modules.admin.pojo.ImpActivityH5SignConfiguration;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ImpActivityH5SignConfigurationMapper {
    ImpActivityH5SignConfiguration findOneById(long id);
    void add(ImpActivityH5SignConfiguration configurationD);
    void update(ImpActivityH5SignConfiguration configuration);
    ImpActivityH5SignConfiguration findOneByImpId(long id);
}
