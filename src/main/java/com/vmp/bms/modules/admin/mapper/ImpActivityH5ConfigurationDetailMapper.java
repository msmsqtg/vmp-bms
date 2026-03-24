package com.vmp.bms.modules.admin.mapper;

import com.vmp.bms.modules.admin.pojo.ImpActivityH5ConfigurationDetail;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ImpActivityH5ConfigurationDetailMapper {
    ImpActivityH5ConfigurationDetail findOneById(long id);
    void add(ImpActivityH5ConfigurationDetail configurationD);
    void update(ImpActivityH5ConfigurationDetail configuration);
    ImpActivityH5ConfigurationDetail findOneByImpId(long id);
}
