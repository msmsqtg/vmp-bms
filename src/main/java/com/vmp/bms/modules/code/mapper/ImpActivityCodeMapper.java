package com.vmp.bms.modules.code.mapper;

import com.vmp.bms.modules.code.pojo.ImpActivityCode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

@Mapper
public interface ImpActivityCodeMapper {
    void batchInsertCode(List<ImpActivityCode> list);
    void batchDelete(List<Integer> ids,Integer createBy,Integer impId);
    Boolean isContainUsedCode(List<Integer> ids,Integer createBy,Integer impId);
    List<ImpActivityCode> codeList(
            @Param("code") String code,
            @Param("startTime") String startTime,
            @Param("endTime") String endTime,
            @Param("status") Integer status,
            @Param("impId") Integer impId,
            @Param("createUserId") Integer createUserId);
    ImpActivityCode fineOneByImpIdAndCode(Integer impId,String code);
    void updateCodeStatus(long id,long status,long impUserId,String impUserPhone);
    Set<String> findListByImpIdAndCode(long impId, List<String> code);//判断券码是否存在
}
