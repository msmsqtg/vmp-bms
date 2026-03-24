package com.vmp.bms.modules.invitation.pojo;

import javax.persistence.*;

@Entity
@Table(name = "vmp_inv_activity")
public class VmpInvActivity {
    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "store_id")
    private Long storeId;

    @Column(name = "title")
    private String title;

    @Column(name = "start_time")
    private java.sql.Timestamp startTime;

    @Column(name = "end_time")
    private java.sql.Timestamp endTime;

    @Column(name = "home_bg_pic")
    private String homeBgPic;

    @Column(name = "activity_type")
    private Byte activityType;

    @Column(name = "activity_id")
    private Long activityId;

    @Column(name = "share_bg_url")
    private String shareBgUrl;

    @Column(name = "share_bg_setting")
    private String shareBgSetting;

    @Column(name = "carrier_type")
    private Byte carrierType;

    @Column(name = "carrier_setting")
    private String carrierSetting;

    @Column(name = "login_switch")
    private Byte loginSwitch;

    @Column(name = "login_whitelist_switch")
    private Byte loginWhitelistSwitch;

    @Column(name = "login_setting")
    private String loginSetting;

    @Column(name = "login_form")
    private String loginForm;

    @Column(name = "data_switch")
    private Byte dataSwitch;

    @Column(name = "data_setting")
    private String dataSetting;

    @Column(name = "data_form")
    private String dataForm;

    @Column(name = "c_data_switch")
    private Byte cDataSwitch;

    @Column(name = "c_data_setting")
    private String cDataSetting;

    @Column(name = "c_data_form")
    private String cDataForm;

    @Column(name = "customer_switch")
    private Byte customerSwitch;

    @Column(name = "customer_setting")
    private String customerSetting;

    @Column(name = "is_del")
    private Byte isDel;

    @Column(name = "created_at")
    private java.sql.Timestamp createdAt;

    @Column(name = "updated_at")
    private java.sql.Timestamp updatedAt;

    @Column(name = "create_by")
    private Long createBy;

    @Column(name = "update_by")
    private Long updateBy;

    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "name")
    private String name;

    @Column(name = "activity_no")
    private String activityNo;

    @Column(name = "activity_switch")
    private Byte activitySwitch;

    @Column(name = "invitation_register_num_switch")
    private Byte invitationRegisterNumSwitch;

    @Column(name = "invitation_register_num")
    private Integer invitationRegisterNum;

    @Column(name = "sign_in_status")
    private Byte signInStatus;

    @Column(name = "sign_in_settting")
    private String signInSettting;

    @Column(name = "invite_url_qrcode")
    private String inviteUrlQrcode;

    @Column(name = "is_visit_sign_in")
    private Byte isVisitSignIn;

    @Column(name = "qrcode_validity")
    private Integer qrcodeValidity;

    @Column(name = "is_visit_sign_in_relation_activity")
    private Byte isVisitSignInRelationActivity;

    @Column(name = "visit_sign_in_relation_activity_type")
    private Byte visitSignInRelationActivityType;

    @Column(name = "visit_sign_in_relation_activity_id")
    private Long visitSignInRelationActivityId;

    @Column(name = "is_open_vote")
    private Byte isOpenVote;

    @Column(name = "whitelist_qty_switch")
    private Byte whitelistQtySwitch;

    @Column(name = "invitation_code_switch")
    private Byte invitationCodeSwitch;

    @Column(name = "whitelist_qty_switch_msg")
    private String whitelistQtySwitchMsg;

    @Column(name = "invitation_code_switch_msg")
    private String invitationCodeSwitchMsg;

    @Column(name = "third_url_switch")
    private Byte thirdUrlSwitch;

    @Column(name = "third_url")
    private String thirdUrl;

    @Column(name = "redirect_page")
    private Byte redirectPage;

    @Column(name = "invitation_rule_switch")
    private Byte invitationRuleSwitch;

    @Column(name = "invitation_rule_setting")
    private String invitationRuleSetting;

    @Column(name = "share_mode")
    private Byte shareMode;

    @Column(name = "share_qrcode_validity")
    private Integer shareQrcodeValidity;

    @Column(name = "third_vote_verify")
    private Byte thirdVoteVerify;

    @Column(name = "third_vote_icon")
    private String thirdVoteIcon;

    @Column(name = "third_vote_activity_no")
    private String thirdVoteActivityNo;

    @Column(name = "third_exam_verify")
    private Byte thirdExamVerify;

    @Column(name = "third_exam_id")
    private Integer thirdExamId;

    @Column(name = "exchange_activity_no")
    private String exchangeActivityNo;

    @Column(name = "invitation_code_num")
    private Byte invitationCodeNum;

    @Column(name = "team_up_switch")
    private Byte teamUpSwitch;

    @Column(name = "team_up_icon")
    private String teamUpIcon;

    @Column(name = "team_up_id")
    private Long teamUpId;

    @Column(name = "team_purchase_switch")
    private Byte teamPurchaseSwitch;

    @Column(name = "team_purchase_icon")
    private String teamPurchaseIcon;

    @Column(name = "top_dept_id")
    private Long topDeptId;

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStoreId() {
        return this.storeId;
    }

    public void setStoreId(Long storeId) {
        this.storeId = storeId;
    }

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public java.sql.Timestamp getStartTime() {
        return this.startTime;
    }

    public void setStartTime(java.sql.Timestamp startTime) {
        this.startTime = startTime;
    }

    public java.sql.Timestamp getEndTime() {
        return this.endTime;
    }

    public void setEndTime(java.sql.Timestamp endTime) {
        this.endTime = endTime;
    }

    public String getHomeBgPic() {
        return this.homeBgPic;
    }

    public void setHomeBgPic(String homeBgPic) {
        this.homeBgPic = homeBgPic;
    }

    public Byte getActivityType() {
        return this.activityType;
    }

    public void setActivityType(Byte activityType) {
        this.activityType = activityType;
    }

    public Long getActivityId() {
        return this.activityId;
    }

    public void setActivityId(Long activityId) {
        this.activityId = activityId;
    }

    public String getShareBgUrl() {
        return this.shareBgUrl;
    }

    public void setShareBgUrl(String shareBgUrl) {
        this.shareBgUrl = shareBgUrl;
    }

    public String getShareBgSetting() {
        return this.shareBgSetting;
    }

    public void setShareBgSetting(String shareBgSetting) {
        this.shareBgSetting = shareBgSetting;
    }

    public Byte getCarrierType() {
        return this.carrierType;
    }

    public void setCarrierType(Byte carrierType) {
        this.carrierType = carrierType;
    }

    public String getCarrierSetting() {
        return this.carrierSetting;
    }

    public void setCarrierSetting(String carrierSetting) {
        this.carrierSetting = carrierSetting;
    }

    public Byte getLoginSwitch() {
        return this.loginSwitch;
    }

    public void setLoginSwitch(Byte loginSwitch) {
        this.loginSwitch = loginSwitch;
    }

    public Byte getLoginWhitelistSwitch() {
        return this.loginWhitelistSwitch;
    }

    public void setLoginWhitelistSwitch(Byte loginWhitelistSwitch) {
        this.loginWhitelistSwitch = loginWhitelistSwitch;
    }

    public String getLoginSetting() {
        return this.loginSetting;
    }

    public void setLoginSetting(String loginSetting) {
        this.loginSetting = loginSetting;
    }

    public String getLoginForm() {
        return this.loginForm;
    }

    public void setLoginForm(String loginForm) {
        this.loginForm = loginForm;
    }

    public Byte getDataSwitch() {
        return this.dataSwitch;
    }

    public void setDataSwitch(Byte dataSwitch) {
        this.dataSwitch = dataSwitch;
    }

    public String getDataSetting() {
        return this.dataSetting;
    }

    public void setDataSetting(String dataSetting) {
        this.dataSetting = dataSetting;
    }

    public String getDataForm() {
        return this.dataForm;
    }

    public void setDataForm(String dataForm) {
        this.dataForm = dataForm;
    }

    public Byte getCDataSwitch() {
        return this.cDataSwitch;
    }

    public void setCDataSwitch(Byte cDataSwitch) {
        this.cDataSwitch = cDataSwitch;
    }

    public String getCDataSetting() {
        return this.cDataSetting;
    }

    public void setCDataSetting(String cDataSetting) {
        this.cDataSetting = cDataSetting;
    }

    public String getCDataForm() {
        return this.cDataForm;
    }

    public void setCDataForm(String cDataForm) {
        this.cDataForm = cDataForm;
    }

    public Byte getCustomerSwitch() {
        return this.customerSwitch;
    }

    public void setCustomerSwitch(Byte customerSwitch) {
        this.customerSwitch = customerSwitch;
    }

    public String getCustomerSetting() {
        return this.customerSetting;
    }

    public void setCustomerSetting(String customerSetting) {
        this.customerSetting = customerSetting;
    }

    public Byte getIsDel() {
        return this.isDel;
    }

    public void setIsDel(Byte isDel) {
        this.isDel = isDel;
    }

    public java.sql.Timestamp getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(java.sql.Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public java.sql.Timestamp getUpdatedAt() {
        return this.updatedAt;
    }

    public void setUpdatedAt(java.sql.Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Long getCreateBy() {
        return this.createBy;
    }

    public void setCreateBy(Long createBy) {
        this.createBy = createBy;
    }

    public Long getUpdateBy() {
        return this.updateBy;
    }

    public void setUpdateBy(Long updateBy) {
        this.updateBy = updateBy;
    }

    public Long getTenantId() {
        return this.tenantId;
    }

    public void setTenantId(Long tenantId) {
        this.tenantId = tenantId;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getActivityNo() {
        return this.activityNo;
    }

    public void setActivityNo(String activityNo) {
        this.activityNo = activityNo;
    }

    public Byte getActivitySwitch() {
        return this.activitySwitch;
    }

    public void setActivitySwitch(Byte activitySwitch) {
        this.activitySwitch = activitySwitch;
    }

    public Byte getInvitationRegisterNumSwitch() {
        return this.invitationRegisterNumSwitch;
    }

    public void setInvitationRegisterNumSwitch(Byte invitationRegisterNumSwitch) {
        this.invitationRegisterNumSwitch = invitationRegisterNumSwitch;
    }

    public Integer getInvitationRegisterNum() {
        return this.invitationRegisterNum;
    }

    public void setInvitationRegisterNum(Integer invitationRegisterNum) {
        this.invitationRegisterNum = invitationRegisterNum;
    }

    public Byte getSignInStatus() {
        return this.signInStatus;
    }

    public void setSignInStatus(Byte signInStatus) {
        this.signInStatus = signInStatus;
    }

    public String getSignInSettting() {
        return this.signInSettting;
    }

    public void setSignInSettting(String signInSettting) {
        this.signInSettting = signInSettting;
    }

    public String getInviteUrlQrcode() {
        return this.inviteUrlQrcode;
    }

    public void setInviteUrlQrcode(String inviteUrlQrcode) {
        this.inviteUrlQrcode = inviteUrlQrcode;
    }

    public Byte getIsVisitSignIn() {
        return this.isVisitSignIn;
    }

    public void setIsVisitSignIn(Byte isVisitSignIn) {
        this.isVisitSignIn = isVisitSignIn;
    }

    public Integer getQrcodeValidity() {
        return this.qrcodeValidity;
    }

    public void setQrcodeValidity(Integer qrcodeValidity) {
        this.qrcodeValidity = qrcodeValidity;
    }

    public Byte getIsVisitSignInRelationActivity() {
        return this.isVisitSignInRelationActivity;
    }

    public void setIsVisitSignInRelationActivity(Byte isVisitSignInRelationActivity) {
        this.isVisitSignInRelationActivity = isVisitSignInRelationActivity;
    }

    public Byte getVisitSignInRelationActivityType() {
        return this.visitSignInRelationActivityType;
    }

    public void setVisitSignInRelationActivityType(Byte visitSignInRelationActivityType) {
        this.visitSignInRelationActivityType = visitSignInRelationActivityType;
    }

    public Long getVisitSignInRelationActivityId() {
        return this.visitSignInRelationActivityId;
    }

    public void setVisitSignInRelationActivityId(Long visitSignInRelationActivityId) {
        this.visitSignInRelationActivityId = visitSignInRelationActivityId;
    }

    public Byte getIsOpenVote() {
        return this.isOpenVote;
    }

    public void setIsOpenVote(Byte isOpenVote) {
        this.isOpenVote = isOpenVote;
    }

    public Byte getWhitelistQtySwitch() {
        return this.whitelistQtySwitch;
    }

    public void setWhitelistQtySwitch(Byte whitelistQtySwitch) {
        this.whitelistQtySwitch = whitelistQtySwitch;
    }

    public Byte getInvitationCodeSwitch() {
        return this.invitationCodeSwitch;
    }

    public void setInvitationCodeSwitch(Byte invitationCodeSwitch) {
        this.invitationCodeSwitch = invitationCodeSwitch;
    }

    public String getWhitelistQtySwitchMsg() {
        return this.whitelistQtySwitchMsg;
    }

    public void setWhitelistQtySwitchMsg(String whitelistQtySwitchMsg) {
        this.whitelistQtySwitchMsg = whitelistQtySwitchMsg;
    }

    public String getInvitationCodeSwitchMsg() {
        return this.invitationCodeSwitchMsg;
    }

    public void setInvitationCodeSwitchMsg(String invitationCodeSwitchMsg) {
        this.invitationCodeSwitchMsg = invitationCodeSwitchMsg;
    }

    public Byte getThirdUrlSwitch() {
        return this.thirdUrlSwitch;
    }

    public void setThirdUrlSwitch(Byte thirdUrlSwitch) {
        this.thirdUrlSwitch = thirdUrlSwitch;
    }

    public String getThirdUrl() {
        return this.thirdUrl;
    }

    public void setThirdUrl(String thirdUrl) {
        this.thirdUrl = thirdUrl;
    }

    public Byte getRedirectPage() {
        return this.redirectPage;
    }

    public void setRedirectPage(Byte redirectPage) {
        this.redirectPage = redirectPage;
    }

    public Byte getInvitationRuleSwitch() {
        return this.invitationRuleSwitch;
    }

    public void setInvitationRuleSwitch(Byte invitationRuleSwitch) {
        this.invitationRuleSwitch = invitationRuleSwitch;
    }

    public String getInvitationRuleSetting() {
        return this.invitationRuleSetting;
    }

    public void setInvitationRuleSetting(String invitationRuleSetting) {
        this.invitationRuleSetting = invitationRuleSetting;
    }

    public Byte getShareMode() {
        return this.shareMode;
    }

    public void setShareMode(Byte shareMode) {
        this.shareMode = shareMode;
    }

    public Integer getShareQrcodeValidity() {
        return this.shareQrcodeValidity;
    }

    public void setShareQrcodeValidity(Integer shareQrcodeValidity) {
        this.shareQrcodeValidity = shareQrcodeValidity;
    }

    public Byte getThirdVoteVerify() {
        return this.thirdVoteVerify;
    }

    public void setThirdVoteVerify(Byte thirdVoteVerify) {
        this.thirdVoteVerify = thirdVoteVerify;
    }

    public String getThirdVoteIcon() {
        return this.thirdVoteIcon;
    }

    public void setThirdVoteIcon(String thirdVoteIcon) {
        this.thirdVoteIcon = thirdVoteIcon;
    }

    public String getThirdVoteActivityNo() {
        return this.thirdVoteActivityNo;
    }

    public void setThirdVoteActivityNo(String thirdVoteActivityNo) {
        this.thirdVoteActivityNo = thirdVoteActivityNo;
    }

    public Byte getThirdExamVerify() {
        return this.thirdExamVerify;
    }

    public void setThirdExamVerify(Byte thirdExamVerify) {
        this.thirdExamVerify = thirdExamVerify;
    }

    public Integer getThirdExamId() {
        return this.thirdExamId;
    }

    public void setThirdExamId(Integer thirdExamId) {
        this.thirdExamId = thirdExamId;
    }

    public String getExchangeActivityNo() {
        return this.exchangeActivityNo;
    }

    public void setExchangeActivityNo(String exchangeActivityNo) {
        this.exchangeActivityNo = exchangeActivityNo;
    }

    public Byte getInvitationCodeNum() {
        return this.invitationCodeNum;
    }

    public void setInvitationCodeNum(Byte invitationCodeNum) {
        this.invitationCodeNum = invitationCodeNum;
    }

    public Byte getTeamUpSwitch() {
        return this.teamUpSwitch;
    }

    public void setTeamUpSwitch(Byte teamUpSwitch) {
        this.teamUpSwitch = teamUpSwitch;
    }

    public String getTeamUpIcon() {
        return this.teamUpIcon;
    }

    public void setTeamUpIcon(String teamUpIcon) {
        this.teamUpIcon = teamUpIcon;
    }

    public Long getTeamUpId() {
        return this.teamUpId;
    }

    public void setTeamUpId(Long teamUpId) {
        this.teamUpId = teamUpId;
    }

    public Byte getTeamPurchaseSwitch() {
        return this.teamPurchaseSwitch;
    }

    public void setTeamPurchaseSwitch(Byte teamPurchaseSwitch) {
        this.teamPurchaseSwitch = teamPurchaseSwitch;
    }

    public String getTeamPurchaseIcon() {
        return this.teamPurchaseIcon;
    }

    public void setTeamPurchaseIcon(String teamPurchaseIcon) {
        this.teamPurchaseIcon = teamPurchaseIcon;
    }

    public Long getTopDeptId() {
        return this.topDeptId;
    }

    public void setTopDeptId(Long topDeptId) {
        this.topDeptId = topDeptId;
    }
}
