package com.vmp.bms.utils.admin;

import lombok.Data;

@Data
public class ImpConfigurationUpdateStatus {
    private int id;
    private int type;//1 暂停 2 取消暂停 3 删除
}
