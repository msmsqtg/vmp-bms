package com.vmp.bms.modules.invitation.service;

import com.alibaba.fastjson.JSONObject;
import com.vmp.bms.modules.invitation.pojo.VmpInvActivity;

import com.imp.micro.service.admin.InvitationUserRegisterLoginInfo;
import com.vmp.bms.utils.vo.InvitationUserInfoForOrderVo;

public interface InvitationService {
    VmpInvActivity checkActivityById(Long id) throws Exception;

    /**
     * 根据ID查询活动信息，包括关联的UI配置
     * @param id 活动ID
     * @return 包含活动基本信息和UI配置的JSONObject
     */
    JSONObject getActivityById(Long id);

    /**
     * 分页查询活动列表
     * @param pageIndex 页码
     * @param pageSize 每页大小
     * @return 包含活动列表和总数的JSONObject
     */
    JSONObject getActivityList(Integer pageIndex, Integer pageSize, Long createBy);

    /**
     * 新增或编辑活动
     * @param activity 活动信息
     * @return 操作结果
     */
    JSONObject saveActivity(VmpInvActivity activity);
    
    /**
     * 新增或编辑活动（接收JSON对象）
     * @param activityJson 活动信息JSON对象
     * @return 操作结果
     */
    JSONObject saveActivity(JSONObject activityJson, Long createBy);
    
    /**
     * 邀请用户注册登录验证
     * @param activityId 活动ID
     * @param info 用户信息
     * @return 返回数据，包含活动ID和用户唯一标识
     * @throws Exception 验证失败时抛出异常
     */
    JSONObject invitationUserRegisterLogin(Long activityId, InvitationUserRegisterLoginInfo info) throws Exception;
    JSONObject checkInvitationUserInfoForOrder(Long activityId, InvitationUserInfoForOrderVo info) throws Exception;
}
