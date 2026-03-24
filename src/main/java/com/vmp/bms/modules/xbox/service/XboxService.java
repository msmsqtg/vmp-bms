package com.vmp.bms.modules.xbox.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.vmp.bms.modules.xbox.vo.VisitReportSearchDTO;
import com.vmp.bms.modules.xbox.dto.*;

import java.io.InputStream;
import java.util.List;

public interface XboxService {
    JSONObject agentList(XboxReportSearchDTO agentReq);
    JSONObject orderList(XboxReportSearchDTO orderReq);
    JSONObject orgList(XboxReportSearchDTO orgReq);
    JSONObject xboxList();
    JSONObject xboxInfo(long id);
    List<AgentListExportVo> agentXboxList(JSONArray arr);
    List<OrderListExportVo> orderXboxList(JSONArray arr);
    List<OrgListExportVo> orgXboxList(JSONArray arr);
    JSONObject uploadFile(InputStream inputStream);
    JSONObject addDownloadLogRecord(DownloadLogReqDTO req);
    JSONObject downloadLogList(LogSearchDTO req);
    JSONObject xboxProductList(long xboxId);
    /**
     * 获取代理人积分报表数据（包含分页与导出逻辑）
     */
    JSONObject getAgentIntegralReportLogic(AgentIntegralReportSearchDTO req);
    /**
     * 机构报表核心逻辑：包含分页查询与动态导出
     */
    JSONObject getOrgListLogic(XboxReportSearchDTO req);
    /**
     * 盲盒订单明细核心逻辑：包含分页查询与动态导出
     */
    JSONObject getOrderListLogic(XboxReportSearchDTO req);
    /**
     * 代理人明细核心逻辑：包含分页查询与导出
     */
    JSONObject getAgentListLogic(XboxReportSearchDTO req);

    JSONObject getVisitRecordReportLogic(VisitReportSearchDTO req);
}
