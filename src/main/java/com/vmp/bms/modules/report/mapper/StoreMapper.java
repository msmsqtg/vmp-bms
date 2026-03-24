package com.vmp.bms.modules.report.mapper;

import com.vmp.bms.modules.xbox.vo.AgentIntegralReportVO;
import com.vmp.bms.modules.xbox.vo.VisitRecordVO;
import com.vmp.bms.modules.xbox.vo.VisitReportSearchDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;
@Mapper
public interface StoreMapper {
    /**
     * @param name 店铺名称模糊搜索
     * @return 包含 imp_id (来自 setting.value) 和 name 的 Map
     */
    List<Map<String, Object>> getStoreInfoByWhitelistSwitch(@Param("name") String name);
    /**
     * 获取店铺配置的机构ID
     * @param storeId 店铺ID
     * @return 配置的 value 值 (org_id)
     */
    String getReportOrgIdByStoreId(@Param("storeId") Integer storeId);
    /**
     * 跨库查询代理人积分报表
     * @param storeId 对应 imp_id (可选)
     * @param salesmanName 业务员姓名 (模糊查询，可选)
     */
    List<AgentIntegralReportVO> selectAgentIntegralReport(
            @Param("storeId") Long storeId,
            @Param("salesmanName") String salesmanName,
            @Param("orgNames") List<String> orgNames // 新增参数
    );
    /**
     * 跨库或本库查询拜访记录报表
     * @param req 包含 storeId, salesmanName, customerMobile, startTime, endTime 等
     * @param orgNames 经私有方法转换后的机构名称 List
     */
    List<VisitRecordVO> selectVisitRecordReport(@Param("req") VisitReportSearchDTO req,
                                                @Param("orgNames") List<String> orgNames);
}
