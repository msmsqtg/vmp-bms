package com.vmp.bms.modules.admin.mapper;

import com.vmp.bms.modules.admin.pojo.ImpActivityBackendConfiguration;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
@Mapper
public interface ImpActivityBackendConfigurationMapper {
    ImpActivityBackendConfiguration findOneById(long id);
    void add(ImpActivityBackendConfiguration configuration);
    void update(ImpActivityBackendConfiguration configuration);
    List<ImpActivityBackendConfiguration> getImpTeamUpListInfo(
                                                        @Param("title") String title,
                                                        @Param("startTime") String startTime,
                                                        @Param("endTime") String endTime,
                                                        @Param("status") Integer status,
                                                        @Param("type") Integer type,
                                                        @Param("pageIndex") Integer pageIndex,
                                                        @Param("pageSize") Integer pageSize,
                                                        @Param("createUserId") Long createUserId);
    List<ImpActivityBackendConfiguration> getImpListInfo(
            @Param("title") String title,
            @Param("startTime") String startTime,
            @Param("endTime") String endTime,
            @Param("status") Integer status,
            @Param("type") Integer type);
}
