package com.vmp.bms.modules.admin.mapper;

import com.vmp.bms.modules.admin.pojo.ImpActivityH5Configuration;
import org.apache.ibatis.annotations.Mapper;
@Mapper
public interface ImpActivityH5ConfigurationMapper {
    ImpActivityH5Configuration findOneById(long id);
    void add(ImpActivityH5Configuration configuration);
    void update(ImpActivityH5Configuration configuration);
    ImpActivityH5Configuration findOneByImpId(long id);
}
