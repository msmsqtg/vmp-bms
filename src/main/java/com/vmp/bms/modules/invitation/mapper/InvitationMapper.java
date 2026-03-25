package com.vmp.bms.modules.invitation.mapper;

import com.vmp.bms.modules.invitation.pojo.VmpInvActivity;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface InvitationMapper {

    /**
     * 根据ID查询活动信息
     * @param id 活动ID
     * @return 活动信息
     */
    VmpInvActivity getActivityById(Long id);

    /**
     * 根据活动ID查询活动信息
     * @param invitationId 活动ID
     * @return 活动信息
     */
    VmpInvActivity getActivityUiById(Long invitationId);

    /**
     * 查询活动列表
     * @return 活动列表
     */
    List<VmpInvActivity> getActivityList(Long createBy);

    /**
     * 新增活动
     * @param activity 活动信息
     */
    void insertActivity(VmpInvActivity activity);

    /**
     * 更新活动
     * @param activity 活动信息
     */
    void updateActivity(VmpInvActivity activity);
}
