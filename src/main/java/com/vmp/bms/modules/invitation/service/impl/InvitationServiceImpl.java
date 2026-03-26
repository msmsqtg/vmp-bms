package com.vmp.bms.modules.invitation.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.imp.micro.service.admin.InvitationUserRegisterLoginInfo;
import com.vmp.bms.modules.invitation.mapper.InvitationMapper;
import com.vmp.bms.modules.invitation.pojo.VmpInvActivity;
import com.vmp.bms.modules.invitation.service.InvitationService;
import com.vmp.bms.modules.whitelist.mapper.ImpActivityWhitelistMapper;
import com.vmp.bms.utils.StringTools;
import com.vmp.bms.utils.vo.InvitationUserInfoForOrderVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class InvitationServiceImpl implements InvitationService {

    @Autowired
    private InvitationMapper invitationMapper;
    
    @Autowired
    private ImpActivityWhitelistMapper whitelistMapper;

    @Override
    public VmpInvActivity checkActivityById(Long activityId) throws Exception {
        // 1. 查询活动信息
        VmpInvActivity activity = invitationMapper.getActivityById(activityId);
        if (activity == null) {
            throw new Exception("活动不存在");
        }

        // 2. 活动状态校验
        if (activity.getIsDel() != null && activity.getIsDel() == 1) {
            throw new Exception("活动已删除");
        }

        // 3. 活动时间校验
        java.sql.Timestamp now = new java.sql.Timestamp(System.currentTimeMillis());
        if (activity.getStartTime() != null && now.before(activity.getStartTime())) {
            throw new Exception("活动尚未开始");
        }
        if (activity.getEndTime() != null && now.after(activity.getEndTime())) {
            throw new Exception("活动已结束");
        }
        return activity;
    }

    @Override
    public JSONObject getActivityById(Long id) {
        JSONObject result = new JSONObject();
        
        // 查询活动信息
        VmpInvActivity activity = invitationMapper.getActivityById(id);
        result.put("activity", activity);
        
        return result;
    }

    @Override
    public JSONObject getActivityList(Integer pageIndex, Integer pageSize, Long createBy) {
        JSONObject result = new JSONObject();
        
        // 使用PageHelper进行分页
        PageHelper.startPage(pageIndex, pageSize);
        List<VmpInvActivity> activityList = invitationMapper.getActivityList(createBy);
        
        // 获取分页信息
        PageInfo<VmpInvActivity> pageInfo = new PageInfo<>(activityList);
        
        // 按照AdminController的格式设置返回数据
        result.put("data", activityList);
        result.put("total", pageInfo.getTotal());
        result.put("pageSize", pageSize);
        result.put("pageNum", pageIndex);
        result.put("pages", pageInfo.getPages());
        
        return result;
    }

    @Override
    public JSONObject saveActivity(VmpInvActivity activity) {
        JSONObject result = new JSONObject();
        
        try {
            // 设置更新时间
            activity.setUpdatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
            
            if (activity.getId() != null && activity.getId() > 0) {
                // 编辑操作
                invitationMapper.updateActivity(activity);
                result.put("code", "00000");
                result.put("msg", "编辑成功");
            } else {
                // 新增操作
                activity.setCreatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
                activity.setIsDel((byte) 0); // 默认为未删除
                invitationMapper.insertActivity(activity);
                result.put("code", "00000");
                result.put("msg", "新增成功");
                result.put("id", activity.getId());
            }
        } catch (Exception e) {
            result.put("code", "B0001");
            result.put("msg", e.getMessage());
        }
        
        return result;
    }
    
//    @Override
//    public JSONObject saveActivity(JSONObject activityJson, Long createBy) {
//        JSONObject result = new JSONObject();
//
//        try {
//            // 构建VmpInvActivity对象
//            VmpInvActivity activity = new VmpInvActivity();
//            activity.setCreateBy(createBy);
//
//            // 设置基本字段
//            if (activityJson.containsKey("id")) {
//                activity.setId(activityJson.getLong("id"));
//            }
//            if (activityJson.containsKey("store_id")) {
//                activity.setStoreId(activityJson.getLong("store_id"));
//            }
//            if (activityJson.containsKey("title")) {
//                activity.setTitle(activityJson.getString("title"));
//            }
//            if (activityJson.containsKey("name")) {
//                activity.setName(activityJson.getString("name"));
//            }
//            if (activityJson.containsKey("activity_no")) {
//                activity.setActivityNo(activityJson.getString("activity_no"));
//            }
//
//            // 处理时间字段
//            if (activityJson.containsKey("start_time")) {
//                String startTimeStr = activityJson.getString("start_time");
//                if (startTimeStr != null && !startTimeStr.isEmpty()) {
//                    java.util.Date startTime = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(startTimeStr);
//                    activity.setStartTime(new java.sql.Timestamp(startTime.getTime()));
//                }
//            }
//            if (activityJson.containsKey("end_time")) {
//                String endTimeStr = activityJson.getString("end_time");
//                if (endTimeStr != null && !endTimeStr.isEmpty()) {
//                    java.util.Date endTime = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(endTimeStr);
//                    activity.setEndTime(new java.sql.Timestamp(endTime.getTime()));
//                }
//            }
//
//            // 处理数组字段
//            if (activityJson.containsKey("home_bg_pic")) {
//                activity.setHomeBgPic(activityJson.getJSONArray("home_bg_pic").toString());
//            }
//
//            // 处理数字字段
//            if (activityJson.containsKey("activity_type")) {
//                activity.setActivityType(activityJson.getByte("activity_type"));
//            }
//            if (activityJson.containsKey("activity_id")) {
//                activity.setActivityId(activityJson.getLong("activity_id"));
//            }
//            if (activityJson.containsKey("carrier_type")) {
//                activity.setCarrierType(activityJson.getByte("carrier_type"));
//            }
//            if (activityJson.containsKey("activity_switch")) {
//                activity.setActivitySwitch(activityJson.getByte("activity_switch"));
//            }
//            if (activityJson.containsKey("login_switch")) {
//                activity.setLoginSwitch(activityJson.getByte("login_switch"));
//            }
//            if (activityJson.containsKey("login_whitelist_switch")) {
//                activity.setLoginWhitelistSwitch(activityJson.getByte("login_whitelist_switch"));
//            }
//            if (activityJson.containsKey("data_switch")) {
//                activity.setDataSwitch(activityJson.getByte("data_switch"));
//            }
//            if (activityJson.containsKey("c_data_switch")) {
//                activity.setCDataSwitch(activityJson.getByte("c_data_switch"));
//            }
//            if (activityJson.containsKey("customer_switch")) {
//                activity.setCustomerSwitch(activityJson.getByte("customer_switch"));
//            }
//            if (activityJson.containsKey("sign_in_status")) {
//                activity.setSignInStatus(activityJson.getByte("sign_in_status"));
//            }
//            if (activityJson.containsKey("share_mode")) {
//                activity.setShareMode(activityJson.getByte("share_mode"));
//            }
//            if (activityJson.containsKey("invitation_register_num_switch")) {
//                activity.setInvitationRegisterNumSwitch(activityJson.getByte("invitation_register_num_switch"));
//            }
//            if (activityJson.containsKey("invitation_register_num")) {
//                activity.setInvitationRegisterNum(activityJson.getInteger("invitation_register_num"));
//            }
//            if (activityJson.containsKey("whitelist_qty_switch")) {
//                activity.setWhitelistQtySwitch(activityJson.getByte("whitelist_qty_switch"));
//            }
//            if (activityJson.containsKey("invitation_code_switch")) {
//                activity.setInvitationCodeSwitch(activityJson.getByte("invitation_code_switch"));
//            }
//            if (activityJson.containsKey("third_url_switch")) {
//                activity.setThirdUrlSwitch(activityJson.getByte("third_url_switch"));
//            }
//            if (activityJson.containsKey("redirect_page")) {
//                activity.setRedirectPage(activityJson.getByte("redirect_page"));
//            }
//            if (activityJson.containsKey("third_exam_verify")) {
//                activity.setThirdExamVerify(activityJson.getByte("third_exam_verify"));
//            }
//            if (activityJson.containsKey("third_exam_id")) {
//                activity.setThirdExamId(activityJson.getInteger("third_exam_id"));
//            }
//            if (activityJson.containsKey("invitation_code_num")) {
//                activity.setInvitationCodeNum(activityJson.getByte("invitation_code_num"));
//            }
//            if (activityJson.containsKey("top_dept_id")) {
//                activity.setTopDeptId(activityJson.getLong("top_dept_id"));
//            }
//            if (activityJson.containsKey("tenant_id")) {
//                activity.setTenantId(activityJson.getLong("tenant_id"));
//            }
//            if (activityJson.containsKey("is_del")) {
//                activity.setIsDel(activityJson.getByte("is_del"));
//            }
//
//            // 新增字段映射：下划线格式转驼峰格式
//            if (activityJson.containsKey("invitation_rule_switch")) {
//                activity.setInvitationRuleSwitch(activityJson.getByte("invitation_rule_switch"));
//            }
//            if (activityJson.containsKey("invitation_rule_setting")) {
//                activity.setInvitationRuleSetting(activityJson.getString("invitation_rule_setting"));
//            }
//            if (activityJson.containsKey("share_mode")) {
//                activity.setShareMode(activityJson.getByte("share_mode"));
//            }
//            if (activityJson.containsKey("share_qrcode_validity")) {
//                activity.setShareQrcodeValidity(activityJson.getInteger("share_qrcode_validity"));
//            }
//            if (activityJson.containsKey("third_vote_verify")) {
//                activity.setThirdVoteVerify(activityJson.getByte("third_vote_verify"));
//            }
//            if (activityJson.containsKey("third_vote_icon")) {
//                activity.setThirdVoteIcon(activityJson.getString("third_vote_icon"));
//            }
//            if (activityJson.containsKey("third_vote_activity_no")) {
//                activity.setThirdVoteActivityNo(activityJson.getString("third_vote_activity_no"));
//            }
//            if (activityJson.containsKey("exchange_activity_no")) {
//                activity.setExchangeActivityNo(activityJson.getString("exchange_activity_no"));
//            }
//            if (activityJson.containsKey("team_up_switch")) {
//                activity.setTeamUpSwitch(activityJson.getByte("team_up_switch"));
//            }
//            if (activityJson.containsKey("team_up_icon")) {
//                activity.setTeamUpIcon(activityJson.getString("team_up_icon"));
//            }
//            if (activityJson.containsKey("team_up_id")) {
//                activity.setTeamUpId(activityJson.getLong("team_up_id"));
//            }
//            if (activityJson.containsKey("team_purchase_switch")) {
//                activity.setTeamPurchaseSwitch(activityJson.getByte("team_purchase_switch"));
//            }
//            if (activityJson.containsKey("team_purchase_icon")) {
//                activity.setTeamPurchaseIcon(activityJson.getString("team_purchase_icon"));
//            }
//
//            // 处理字符串字段
//            if (activityJson.containsKey("login_form")) {
//                activity.setLoginForm(activityJson.getString("login_form"));
//            }
//            if (activityJson.containsKey("data_form")) {
//                activity.setDataForm(activityJson.getString("data_form"));
//            }
//            if (activityJson.containsKey("c_data_form")) {
//                activity.setCDataForm(activityJson.getString("c_data_form"));
//            }
//            if (activityJson.containsKey("third_url")) {
//                activity.setThirdUrl(activityJson.getString("third_url"));
//            }
//            if (activityJson.containsKey("share_bg_url")) {
//                activity.setShareBgUrl(activityJson.getString("share_bg_url"));
//            }
//            if (activityJson.containsKey("whitelist_qty_switch_msg")) {
//                activity.setWhitelistQtySwitchMsg(activityJson.getString("whitelist_qty_switch_msg"));
//            }
//            if (activityJson.containsKey("invitation_code_switch_msg")) {
//                activity.setInvitationCodeSwitchMsg(activityJson.getString("invitation_code_switch_msg"));
//            }
//
//            // 处理对象字段
//            if (activityJson.containsKey("carrier_setting")) {
//                activity.setCarrierSetting(activityJson.getJSONObject("carrier_setting").toString());
//            }
//            if (activityJson.containsKey("share_bg_setting")) {
//                activity.setShareBgSetting(activityJson.getJSONObject("share_bg_setting").toString());
//            }
//            if (activityJson.containsKey("login_setting")) {
//                activity.setLoginSetting(activityJson.getJSONObject("login_setting").toString());
//            }
//            if (activityJson.containsKey("data_setting")) {
//                activity.setDataSetting(activityJson.getJSONObject("data_setting").toString());
//            }
//            if (activityJson.containsKey("c_data_setting")) {
//                activity.setCDataSetting(activityJson.getJSONObject("c_data_setting").toString());
//            }
//            if (activityJson.containsKey("customer_setting")) {
//                activity.setCustomerSetting(activityJson.getJSONObject("customer_setting").toString());
//            }
//            if (activityJson.containsKey("sign_in_settting")) {
//                activity.setSignInSettting(activityJson.getJSONObject("sign_in_settting").toString());
//            }
//            if (activityJson.containsKey("invitation_rule_setting")) {
//                activity.setInvitationRuleSetting(activityJson.getJSONObject("invitation_rule_setting").toString());
//            }
//
//            // 调用原有的saveActivity方法
//            result = saveActivity(activity);
//        } catch (Exception e) {
//            result.put("code", "B0001");
//            result.put("msg", e.getMessage());
//        }
//
//        return result;
//    }

    @Override
    public JSONObject saveActivity(JSONObject activityJson, Long createBy) {
        JSONObject result = new JSONObject();

        try {
            // 1. 使用 Fastjson 的 toJavaObject 自动映射
            // 它会自动处理下划线到驼峰的转换（如 store_id -> storeId）
            // 并且能自动解析 standard 格式的日期字符串为 Timestamp
            VmpInvActivity activity = activityJson.toJavaObject(VmpInvActivity.class);

            // 2. 补全手动传入的业务字段
            activity.setCreateBy(createBy);

            // 3. 核心修复：处理所有的 JSON 字符串字段（防止 MySQL JSON 类型报错）
            // 定义所有在数据库中是 JSON 类型，但在实体类中是 String 的字段
            String[] jsonFields = {
                    "home_bg_pic",
                    "carrier_setting",
                    "share_bg_setting",
                    "login_setting",
                    "data_setting",
                    "c_data_setting",
                    "customer_setting",
                    "sign_in_settting",
                    "invitation_rule_setting",
                    "login_form",
                    "data_form",
                    "c_data_form"
            };

            for (String fieldKey : jsonFields) {
                // 获取 JSON 中的原始值
                Object rawValue = activityJson.get(fieldKey);

                String finalValue = null;
                if (rawValue != null) {
                    if (rawValue instanceof JSONObject || rawValue instanceof JSONArray) {
                        // 如果是对象或数组，转为 JSON 字符串
                        String str = rawValue.toString();
                        // 关键：如果是空对象 "{}" 或空数组 "[]"，MySQL 接受；
                        // 但如果是空字符串 ""，MySQL 报错。
                        finalValue = str.trim().isEmpty() ? null : str;
                    } else if (rawValue instanceof String) {
                        // 如果前端传的就是字符串，进行去空处理
                        String str = (String) rawValue;
                        finalValue = str.trim().isEmpty() ? null : str;
                    }
                }

                // 将处理后的值重新塞回实体类（此处使用 switch 保证不依赖反射，性能最好）
                assignStringField(activity, fieldKey, finalValue);
            }

            // 4. 调用持久层保存逻辑
            result = saveActivity(activity);

        } catch (Exception e) {
            // 打印堆栈方便排查
            e.printStackTrace();
            result.put("code", "B0001");
            result.put("msg", "保存异常：" + e.getMessage());
        }

        return result;
    }

    /**
     * 辅助方法：将处理后的安全字符串赋值给实体类
     * 确保传给 MySQL JSON 类型的字段要么是有效的 JSON 字符串，要么是 null
     */
    private void assignStringField(VmpInvActivity activity, String fieldKey, String value) {
        switch (fieldKey) {
            case "home_bg_pic": activity.setHomeBgPic(value); break;
            case "carrier_setting": activity.setCarrierSetting(value); break;
            case "share_bg_setting": activity.setShareBgSetting(value); break;
            case "login_setting": activity.setLoginSetting(value); break;
            case "data_setting": activity.setDataSetting(value); break;
            case "c_data_setting": activity.setCDataSetting(value); break;
            case "customer_setting": activity.setCustomerSetting(value); break;
            case "sign_in_settting": activity.setSignInSettting(value); break;
            case "invitation_rule_setting": activity.setInvitationRuleSetting(value); break;
            case "login_form": activity.setLoginForm(value); break;
            case "data_form": activity.setDataForm(value); break;
            case "c_data_form": activity.setCDataForm(value); break;
        }
    }
    
    @Override
    public JSONObject invitationUserRegisterLogin(Long activityId, InvitationUserRegisterLoginInfo info) throws Exception {
        JSONObject result = new JSONObject();
        
        // 1. 查询活动信息
        VmpInvActivity activity = checkActivityById(activityId);
        
        // 4. 登录开关校验
        if (activity.getLoginSwitch() != null && activity.getLoginSwitch() == 2) {
            // 登录开关关闭，直接返回成功
            result.put("activityId", activityId);
            return result;
        }
        
        // 5. 登录开关开启，检查是否需要白名单校验
        if (activity.getLoginWhitelistSwitch() != null && activity.getLoginWhitelistSwitch() == 1) {
            // 白名单模式，需要校验白名单
            String loginForm = activity.getLoginForm();
            if (!StringTools.isNullOrBlank(loginForm)) {
                // 解析login_form配置
                JSONArray formArray = JSON.parseArray(loginForm);
                
                // 收集表单数据，按params_name存储
                Map<String, String> formData = new HashMap<>();
                if (info != null) {
                    formData.put("name", info.getName());
                    formData.put("phone_no", info.getPhoneNo());
                    formData.put("verification_code", info.getVerificationCode());
                    formData.put("id_card_no", info.getIdCardNo());
                    formData.put("numeric_word", info.getNumericNumber());
                    formData.put("string_word", info.getStringWord());
                    formData.put("organization_name", info.getOrganizationName());
                }
                
                // 必填字段校验
                for (int i = 0; i < formArray.size(); i++) {
                    JSONObject formItem = formArray.getJSONObject(i);
                    String paramsName = formItem.getString("params_name");
                    Integer requiredSwitch = formItem.getInteger("required_switch");
                    Integer chooseSwitch = formItem.getInteger("choose_switch");
                    
                    if (chooseSwitch != null && chooseSwitch == 1 && requiredSwitch != null && requiredSwitch == 1) {
                        // 必填字段
                        String value = formData.get(paramsName);
                        if (StringTools.isNullOrBlank(value)) {
                            String formName = formItem.getString("form_name");
                            throw new Exception(formName + "为必填项");
                        }
                    }
                }
                
                // 6. 白名单查询 - 使用name,phoneNo,idCardNo,numericNumber作为查询条件，多个字段都有值时必须同时满足(and关系)
                String name = info != null ? info.getName() : null;
                String idCardNo = info != null ? info.getIdCardNo() : null;
                String phoneNo = info != null ? info.getPhoneNo() : null;
                String numericNumber = info != null ? info.getNumericNumber() : null;
                
                // 使用多条件查询方法，自动处理AND关系，salesmanMobile作为查询条件
                com.vmp.bms.modules.whitelist.pojo.ImpActivityWhitelist whitelist = whitelistMapper.findListByMultipleConditions(activityId, null, idCardNo, null, numericNumber, name,phoneNo);
                
                if (whitelist == null) {
                    throw new Exception("不在白名单中");
                }
                
                // 获取白名单ID
                result.put("whitelistId", whitelist.getId());
                
                // 7. 将only_switch为1的字段作为用户标志赋值给code
                StringBuilder codeValue = new StringBuilder();
                for (int i = 0; i < formArray.size(); i++) {
                    JSONObject formItem = formArray.getJSONObject(i);
                    String paramsName = formItem.getString("params_name");
                    Integer onlySwitch = formItem.getInteger("only_switch");
                    
                    if (onlySwitch != null && onlySwitch == 1) {
                        // only_switch为1的字段作为用户唯一标识
                        String value = formData.get(paramsName);
                        if (!StringTools.isNullOrBlank(value)) {
                            codeValue.append(value);
                            break;
                        }
                    }
                }
                
                // 设置返回数据
                result.put("activityId", activityId);
                if (codeValue.length() > 0) {
                    result.put("code", codeValue.toString());
                }
            } else {
                throw new Exception("活动未配置登录表单");
            }
        } else {
            // 登录开关开启但白名单校验关闭，直接返回成功
            result.put("activityId", activityId);
        }
        
        return result;
    }

    @Override
    public JSONObject checkInvitationUserInfoForOrder(Long activityId, InvitationUserInfoForOrderVo info) throws Exception {
        JSONObject result = new JSONObject();

        // 1. 基础校验：查询活动、检查删除状态及时间范围
        VmpInvActivity activity = checkActivityById(activityId);

        // 2. 数据开关校验：如果 dataSwitch 为 2 (关闭)，直接透传 info 并返回
        if (activity.getDataSwitch() != null && activity.getDataSwitch() == 2) {
            result.put("info", info);
            return result;
        }

        // 3. 获取并解析表单配置 data_form
        String dataFormStr = activity.getDataForm();
        if (StringTools.isNullOrBlank(dataFormStr)) {
            throw new Exception("活动未配置数据采集表单");
        }
        JSONArray formArray = JSON.parseArray(dataFormStr);

        // 4. 构建字段映射表：Key 使用下划线命名，对应 VO 里的实际值
        Map<String, Object> dataValues = new HashMap<>();
        if (info != null) {
            dataValues.put("name", info.getName());
            dataValues.put("phone_no", info.getPhoneNo());
            dataValues.put("verification_code", info.getVerificationCode());
            dataValues.put("id_card_no", info.getIdCardNo());
            dataValues.put("numeric_word", info.getNumericWord());
            dataValues.put("string_word", info.getStringWord());
            dataValues.put("organization_name", info.getOrganizationName());
            dataValues.put("lottery_count", info.getLotteryCount());
            dataValues.put("gender", info.getGender());
            dataValues.put("image_text", info.getImageText());
            dataValues.put("region", info.getRegion());
        }

        // 5. 遍历配置进行必填校验
        for (int i = 0; i < formArray.size(); i++) {
            JSONObject config = formArray.getJSONObject(i);
            String paramsName = config.getString("params_name"); // 这里对应下划线格式的 Key
            Integer chooseSwitch = config.getInteger("choose_switch");    // 是否勾选
            Integer requiredSwitch = config.getInteger("required_switch"); // 是否必填

            // 校验逻辑：后端勾选了该字段(1) 且 设置为必填(1)
            if (chooseSwitch != null && chooseSwitch == 1 && requiredSwitch != null && requiredSwitch == 1) {
                Object value = dataValues.get(paramsName);
                // 检查值是否为空（包括 null、空字符串、全空格字符串）
                if (value == null || StringTools.isNullOrBlank(value.toString().trim())) {
                    // 优先取配置里的 name (中文名称) 报出友好的错误信息
                    String label = config.getString("name");
                    throw new Exception("请填写" + (StringTools.isNullOrBlank(label) ? paramsName : label));
                }
            }
        }

        // 6. 校验通过，返回后续流程所需数据
        result.put("invitationId", info != null ? info.getInvitationId() : null);
        result.put("invitationUserId", info != null ? info.getInvitationUserId() : null);
        result.put("info", info); // 直接存放对象，FastJSON 会在最终输出时自动处理序列化

        return result;
    }
}
