package com.vmp.bms.modules.admin.mapper;

import com.vmp.bms.modules.admin.pojo.ImpActivityBackendConfigurationDetail;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ImpActivityBackendConfigurationDetailMapper {
    ImpActivityBackendConfigurationDetail findOneById(long id);
    void add(ImpActivityBackendConfigurationDetail configurationDetail);
    void update(ImpActivityBackendConfigurationDetail configurationDetail);
    ImpActivityBackendConfigurationDetail findOneByImpId(long id);
}
