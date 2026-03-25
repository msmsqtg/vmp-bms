package com.vmp.bms.modules.invitation.controller;

import com.alibaba.fastjson.JSONObject;
import com.vmp.bms.modules.invitation.service.InvitationService;
import com.vmp.bms.security.user.SecurityUser;
import com.vmp.bms.utils.ResultInfoDTO;
import com.vmp.bms.utils.ResultListDTO;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/invitation")
public class InvitationController {

    @Autowired
    private InvitationService invitationService;
    private static Logger logger = LoggerFactory.getLogger(InvitationController.class);

    /**
     * 活动主表内容
     * @param id 活动ID
     * @return ResultInfoDTO
     */
    @ApiOperation("活动主表内容")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/activity/{id}"})
    public ResultInfoDTO getActivityById(@PathVariable("id") long id) {
        ResultInfoDTO infoDTO = new ResultInfoDTO();
        infoDTO.setCode("00000");
        infoDTO.setMsg("操作成功");
        try {
            if (id > 0) {
                JSONObject obj = invitationService.getActivityById(id);
                infoDTO.setData(obj);
            } else {
                throw new Exception("活动id缺失");
            }
        } catch (Exception e) {
            infoDTO.setCode("B0001");
            infoDTO.setMsg(e.getMessage());
        }
        return infoDTO;
    }

    /**
     * 活动列表
     * @param pageSize 每页大小
     * @param pageIndex 页码
     * @return ResultListDTO
     */
    @ApiOperation("活动列表")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/activity/list"})
    public ResultListDTO getActivityList(
            @RequestParam("pageSize") int pageSize,
            @RequestParam("pageIndex") int pageIndex) {
        ResultListDTO resultListDTO = new ResultListDTO();
        resultListDTO.setCode("00000");
        resultListDTO.setMsg("操作成功");
        try {
            long createBy = SecurityUser.getUser().getId();
            logger.info("1. cuId初始值: " + createBy);
            JSONObject obj = invitationService.getActivityList(pageIndex, pageSize, createBy);
            resultListDTO.setPages(obj.getIntValue("pages"));
            resultListDTO.setTotal(obj.getIntValue("total"));
            resultListDTO.setPageSize(obj.getIntValue("pageSize"));
            resultListDTO.setPageNum(obj.getIntValue("pageNum"));
            resultListDTO.setData(obj.getJSONArray("data"));
        } catch (Exception e) {
            resultListDTO.setCode("B0001");
            resultListDTO.setMsg(e.getMessage());
        }
        return resultListDTO;
    }

    /**
     * 保存活动配置
     * @param activityJson 活动信息JSON对象
     * @return ResultInfoDTO
     */
    @ApiOperation("保存活动配置")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST, value = {"/activity/save"})
    public ResultInfoDTO saveActivity(@RequestBody JSONObject activityJson) {
        ResultInfoDTO infoDTO = new ResultInfoDTO();
        infoDTO.setCode("00000");
        infoDTO.setMsg("操作成功");
        try {
            long createBy = SecurityUser.getUser().getId();
            logger.info("1. cuId初始值: " + createBy);
            // 调用服务层方法
            JSONObject obj = invitationService.saveActivity(activityJson, createBy);
            if(obj != null&&!obj.getString("code").equals("00000")){
                throw new Exception(obj.getString("msg"));
            }
            infoDTO.setData(obj);

        } catch (Exception e) {
            infoDTO.setCode("B0001");
            infoDTO.setMsg(e.getMessage());
        }
        return infoDTO;
    }
}
