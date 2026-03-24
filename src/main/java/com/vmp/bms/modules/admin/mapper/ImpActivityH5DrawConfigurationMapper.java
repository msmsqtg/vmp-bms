package com.vmp.bms.modules.admin.mapper;

import com.vmp.bms.modules.admin.pojo.ImpActivityH5DrawConfiguration;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ImpActivityH5DrawConfigurationMapper {
    ImpActivityH5DrawConfiguration findOneById(long id);
    void add(ImpActivityH5DrawConfiguration configurationD);
    void update(ImpActivityH5DrawConfiguration configuration);
    ImpActivityH5DrawConfiguration findOneByImpId(long id);
}
