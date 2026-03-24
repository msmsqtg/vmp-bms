package com.vmp.bms.utils;
import cn.hutool.core.util.NumberUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.read.metadata.holder.ReadRowHolder;
import com.vmp.bms.modules.whitelist.dto.WhitelistDataPropertyDTO;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class WhitelistDataListener extends AnalysisEventListener<WhitelistDataPropertyDTO> {
    private List<WhitelistDataPropertyDTO> dataList = new ArrayList<>();
    private Set<String> seenCodes = new HashSet<>();
    private Set<String> seenMobiles = new HashSet<>();
    private Integer type; // 新增 type 属性
    private long rowNumber = 0;

    // 默认构造函数（兼容原有逻辑）
    public WhitelistDataListener() {
        this.type = 1;
    }

    // 新增带参数构造函数
    public WhitelistDataListener(Integer type) {
        this.type = (type == null) ? 1 : type;
    }

    /**
     * 每解析一行数据都会调用该方法
     * @param data 当前行的数据对象
     * @param analysisContext 解析上下文
     */
    @Override
    public void invoke(WhitelistDataPropertyDTO data, AnalysisContext analysisContext) {
        System.out.println("读取到行数据:"+data.toString());
        ReadRowHolder rowHolder = analysisContext.readRowHolder();
        rowNumber = rowHolder.getRowIndex() + 1;
        data.setId((int) rowNumber);

        if (type == 1) {
            // --- 原有 Type 1 校验逻辑 ---
            if (StringTools.isNullOrBlank(data.getCode()) || !StringTools.isLetterDigitOnly(data.getCode())) {
                data.setStatus(2);
                data.setMsg("券码为空或者格式异常");
            }
            if (StringTools.isNullOrBlank(data.getPrizeLevel()) || !NumberUtil.isInteger(data.getPrizeLevel())) {
                data.setStatus(2);
                data.setMsg("奖项等级为空或者异常");
            }
            // 同批次去重
            if (data.getStatus() == 1) {
                if (!seenCodes.add(data.getCode())) {
                    data.setStatus(2);
                    data.setMsg("同批次数据重复");
                }
            }
        } else if (type == 2) {
            // 这里主要校验业务员六要素是否为空
            if (StringTools.isNullOrBlank(data.getSalesmanMobile()) ||
                    StringTools.isNullOrBlank(data.getSalesmanName()) ||
                    StringTools.isNullOrBlank(data.getSalesmanCode()) ||
                    StringTools.isNullOrBlank(data.getOrgLevel1()) ||
                    StringTools.isNullOrBlank(data.getOrgLevel2()) ||
                    StringTools.isNullOrBlank(data.getOrgLevel3())) {

                data.setStatus(2);
                data.setMsg("业务员信息（手机/姓名/工号/机构）不能为空");
            }// 2. 手机号格式校验 (使用正则)
            else if (!data.getSalesmanMobile().matches("^1[3-9]\\d{9}$")) {
                data.setStatus(2);
                data.setMsg("手机号格式不正确");
            }
            // 3. 同批次去重校验
            else {
                if (!seenMobiles.add(data.getSalesmanMobile())) {
                    data.setStatus(2);
                    data.setMsg("同批次手机号重复");
                }
            }
        }
        dataList.add(data);
    }
    /**
     * 所有数据解析完成后会调用该方法
     * @param analysisContext 解析上下文
     */
    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        System.out.println("所有数据解析完成！总共解析到 " + dataList.size() + " 条数据");
        // 在这里可以对解析完成的数据列表进行统一处理
    }
    /**
     * 在解析过程中发生异常时调用该方法
     * @param exception 异常对象
     * @param context 解析上下文
     * @throws Exception 可以选择抛出异常中断解析
     */
    @Override
    public void onException(Exception exception, AnalysisContext context) throws Exception {
        System.err.println("解析过程中发生异常: " + exception.getMessage());
        // 可以记录错误信息，或者选择抛出异常中断解析
        throw exception;
    }

    public List<WhitelistDataPropertyDTO> getDataList() {
        return dataList;
    }
}
