package com.vmp.bms.modules.admin.mapper;

import com.vmp.bms.modules.admin.pojo.ImpActivityBackendConfigurationPrize;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Mapper
public interface ImpActivityBackendConfigurationPrizeMapper {
    ImpActivityBackendConfigurationPrize findOneById(long id);
    ImpActivityBackendConfigurationPrize findOneByImpIdAndType(long impId,int type);
    void add(ImpActivityBackendConfigurationPrize configurationDetail);
    void update(ImpActivityBackendConfigurationPrize configurationDetail);
    List<ImpActivityBackendConfigurationPrize> findByImpId(long impId);
    void updateQty(long productId,int num);
    List<ImpActivityBackendConfigurationPrize> findByImpIdAndType(long impId,long type);
    void del(long id);
    ImpActivityBackendConfigurationPrize findOneByImpIdAndCode(long impId,long prizeLevel);
    Set<Integer> findListByImpIdPrizeTypeAndLevel(long impId,long prizeType, Set<Integer> level);//判断奖项是否存在

    List<ImpActivityBackendConfigurationPrize> getImpTeamPrizeList(
            @Param("impId") Long impId,
            @Param("name") String name,
            @Param("prizeType") Integer prizeType,
            @Param("pageIndex") Integer pageIndex,
            @Param("pageSize") Integer pageSize,
            @Param("listType") Integer listType);
    List<Map<String, Object>> findIdAndNameByImpId(Long impId) throws Exception;
}
