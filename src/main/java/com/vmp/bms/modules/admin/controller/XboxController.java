package com.vmp.bms.modules.admin.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.util.ListUtils;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.vmp.bms.modules.admin.dto.OrderListExportVo;
import com.vmp.bms.modules.admin.dto.XboxReportSearchDTO;
import com.vmp.bms.modules.admin.service.BmsService;
import com.vmp.bms.modules.code.service.CodeService;
import com.vmp.bms.utils.ActivityProcessor;
import com.vmp.bms.utils.ResultListDTO;
import com.vmp.bms.utils.StringTools;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

@Api(tags = "盲盒报表接口,xbox")
@RestController
public class XboxController {
    private final BmsService bmsService;
    private final CodeService codeService;

    public XboxController(BmsService bmsService, CodeService codeService) {
        this.bmsService = bmsService;
        this.codeService = codeService;
    }

    @ApiOperation("盲盒:数据明细")
    @RequestMapping(method = RequestMethod.GET, value = {"/order/list"})
    public ResultListDTO xboxList(@RequestParam(name = "orgNames", required = false) String orgNames,
                                  @RequestParam(name = "activityId") Integer activityId,
                                  @RequestParam(name = "startTime", required = false) String startTime,
                                  @RequestParam(name = "endTime", required = false) String endTime,

                                  @RequestParam(name = "orderUserPhone", required = false) String orderUserPhone,
                                  @RequestParam(name = "productName", required = false) String productName,
                                  @RequestParam(name = "status", required = false) Integer status,
                                  @RequestParam(name = "productNo", required = false) Integer productNo,
                                  @RequestParam(name = "customerProductName", required = false) String customerProductName,


                                  @RequestParam(name = "export", required = false) Boolean export,
                                  @RequestParam("pageSize") int pageSize,
                                  @RequestParam("pageIndex") int pageIndex, HttpServletResponse response) {
        ResultListDTO resultDTO = new ResultListDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try{
            XboxReportSearchDTO req = new XboxReportSearchDTO();
            if(!StringTools.isNullOrBlank(orderUserPhone)){
                req.setOrderUserPhone(orderUserPhone);
            }
            if(!StringTools.isNullOrBlank(productName)){
                req.setProductName(productName);
            }
            if(!StringTools.isNullOrBlank(customerProductName)){
                req.setCustomerProductName(customerProductName);
            }
            if(status!=null){
                req.setStatus(status);//1 待领取 2 已领取
            }
            if(productNo!=null){
                req.setProductNo(productNo);
            }
            if(!StringTools.isNullOrBlank(orgNames)){
                req.setOrgNames(orgNames);
            }
            if(activityId!=null){
                req.setActivityId(activityId);
            }
            if(export!=null){
                req.setExport(export);
            }
            if(pageSize<=0){
                pageSize = 10;
            }
            if(pageIndex<=0){
                pageIndex = 1;
            }
            req.setPageSize(pageSize);
            req.setPageIndex(pageIndex);
            if(!StringTools.isNullOrBlank(startTime)){
                req.setStartTime(startTime);
            }
            if(!StringTools.isNullOrBlank(endTime)){
                req.setEndTime(endTime);
            }
            JSONObject o = bmsService.orderList(req);
            //数据获取
            if(o!=null&&!o.getString("code").equals("00000")){
                throw new Exception(o.getString("msg"));
            }
            ActivityProcessor processor = new ActivityProcessor();
            String writeOffType = processor.getActivityType(o.getIntValue("signSwitch"),o.getIntValue("visitSwitch"));
            if(export !=null && export){
                //准备导出
                String fileName = URLEncoder.encode("orderlb", "UTF-8");
                String no = StringTools.generate8DigitRandomString();
                response.setHeader("Content-disposition", "attachment;filename=" + fileName + no + ".xlsx");
                response.setContentType("application/vnd.ms-excel");
                //数据获取
                JSONArray jsonArray = o.getJSONArray("data");
                List<OrderListExportVo> excelDataList;
                if(jsonArray!=null&&jsonArray.size()>0){
                    //已处理导出数据
                    excelDataList = bmsService.orderXboxList(jsonArray);
                } else {
                    excelDataList = new ArrayList<>();
                }
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                List<List<String>> head = new ArrayList<>();

                head.add(ListUtils.newArrayList("上级机构"));
                head.add(ListUtils.newArrayList("支公司"));
                head.add(ListUtils.newArrayList("业务员姓名"));
                head.add(ListUtils.newArrayList("业务员工号"));
                head.add(ListUtils.newArrayList("领取人名称"));
                head.add(ListUtils.newArrayList("微信认证电话"));
                head.add(ListUtils.newArrayList("领取人电话"));
                head.add(ListUtils.newArrayList("自定义奖项名称"));
                head.add(ListUtils.newArrayList("生日"));
                head.add(ListUtils.newArrayList("城市"));
                head.add(ListUtils.newArrayList("奖品名称"));
                head.add(ListUtils.newArrayList("抽奖时间"));
                if(writeOffType.equals("sign")){
                    head.add(ListUtils.newArrayList("签到核销状态"));
                    head.add(ListUtils.newArrayList("签到核销时间"));
                    head.add(ListUtils.newArrayList("签到核销人"));
                } else if (writeOffType.equals("visit")) {
                    head.add(ListUtils.newArrayList("拜访核销状态"));
                    head.add(ListUtils.newArrayList("拜访核销时间"));
                }
                head.add(ListUtils.newArrayList("推荐人姓名"));
                head.add(ListUtils.newArrayList("推荐人手机号"));
                head.add(ListUtils.newArrayList("领取时间"));

                List<List<Object>> data = new ArrayList<>();
                for (OrderListExportVo activityData : excelDataList) {
                    List<Object> row = new ArrayList<>();
                    row.add(activityData.getParentOrg());
                    row.add(activityData.getOrgName());
                    row.add(activityData.getAgentName());
                    row.add(activityData.getAgentCode());
                    row.add(activityData.getOrderUserName());
                    row.add(activityData.getUserPhone());
                    row.add(activityData.getOrderUserPhone());
                    row.add(activityData.getCustomerProductName());
                    row.add(activityData.getBirthday());
                    row.add(activityData.getCity());
                    row.add(activityData.getProductName());
                    row.add(activityData.getCreateTime());
                    if(writeOffType.equals("sign")){

                        if(activityData.getSignStatus()!=null&&activityData.getSignStatus()==0){
                            row.add("待核销");
                        }else if (activityData.getSignStatus()!=null&&activityData.getSignStatus()==1){
                            row.add("已核销");
                        } else {
                            row.add("待核销");
                        }
                        row.add(activityData.getSignTime());
                        row.add(activityData.getSignAdminName());
                    } else if (writeOffType.equals("visit")){
                        if(activityData.getVisitStatus()!=null&&activityData.getVisitStatus()==0){
                            row.add("待拜访");
                        }else if (activityData.getVisitStatus()!=null&&activityData.getVisitStatus()==1){
                            row.add("已拜访");
                        } else {
                            row.add("待拜访");
                        }
                        row.add(activityData.getVisitTime());
                    }
                    row.add(activityData.getParentName());
                    row.add(activityData.getParentPhone());
                    row.add(activityData.getGetTime());
                    data.add(row);
                }

                EasyExcel.write(outputStream)
                        .head(head) // Set the dynamically generated headers
                        .sheet("盲盒明细")
                        .doWrite(data);


                InputStream inputStream = new ByteArrayInputStream(outputStream.toByteArray());
                JSONObject res = codeService.uploadFile(inputStream);
                JSONObject url = res.getJSONObject("data");
                JSONArray ob = new JSONArray();
                ob.add(url);
                resultDTO.setData(ob);
            } else {
                if(!o.getString("code").equals("00000")){
                    throw new RuntimeException(o.getString("msg"));
                }
                resultDTO.setSignSwitch(o.getIntValue("signSwitch"));
                resultDTO.setVisitSwitch(o.getIntValue("visitSwitch"));
                resultDTO.setPages(o.getIntValue("pages"));
                resultDTO.setTotal(o.getIntValue("total"));
                resultDTO.setPageSize(o.getIntValue("pageSize"));
                resultDTO.setPageNum(o.getIntValue("pageNum"));
                JSONArray oo = o.getJSONArray("data");
                resultDTO.setData(oo);
            }
        }catch (Exception e){
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }
}
