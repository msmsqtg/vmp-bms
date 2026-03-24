package com.vmp.bms.modules.whitelist.mapper;

import com.vmp.bms.modules.whitelist.dto.WhitelistDataPropertyDTO;
import com.vmp.bms.modules.whitelist.pojo.ImpActivityWhitelist;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

@Mapper
public interface ImpActivityWhitelistMapper {
    List<ImpActivityWhitelist> findListByImpIdAndTypeOne(long impId, String name, String idCardNo);
    Set<String> findListByImpIdAndCode(long impId, List<String> code);
    Set<String> findListByImpIdAndSalesmanMobile(long impId, List<String> mobile);
    void batchInsertWhitelist(long impId,long creator,String no, List<WhitelistDataPropertyDTO> list,Integer type);
    List<ImpActivityWhitelist> findListByImpId(@Param("code") String code,
                                               @Param("impId") Integer impId,
                                               @Param("startTime") String startTime,
                                               @Param("endTime") String endTime,
                                               @Param("export") Boolean export,
                                               @Param("status") Integer status,
                                               @Param("salesmanMobile") String salesmanMobile,
                                               @Param("salesmanName") String salesmanName,
                                               @Param("createUserId") Long createUserId);
    void batchDelete(List<Integer> ids,Long createBy,Integer impId);
    Boolean isContainUsedWhitelist(List<Integer> ids,Long createBy,Integer impId);
    ImpActivityWhitelist findOneByImpIdAndCode(long impId,String code);
    ImpActivityWhitelist findOneByImpIdAndCodeStatus(long impId,String code,long status);
    void updateWhitelistStatus(ImpActivityWhitelist impActivityWhitelist);
    ImpActivityWhitelist findOneById(long id);
    /**
     * 根据活动ID、类型及业务员手机号查询白名单全部数据 [cite: 1, 95]
     */
    List<ImpActivityWhitelist> selectByImpIdTypeAndMobile(@Param("impId") Long impId,
                                                          @Param("type") Integer type,
                                                          @Param("salesmanMobile") String salesmanMobile);
    
    /**
     * 根据多个条件查询白名单数据，只返回一条
     */
    ImpActivityWhitelist findListByMultipleConditions(@Param("impId") Long impId,
                                                     @Param("name") String name,
                                                     @Param("idCardNo") String idCardNo,
                                                     @Param("phoneNo") String phoneNo,
                                                     @Param("numericWord") String numericWord,
                                                     @Param("salesmanName") String salesmanName,
                                                     @Param("salesmanMobile") String salesmanMobile);
}
