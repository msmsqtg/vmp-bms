package com.vmp.bms.modules.xbox.vo;

import com.vmp.bms.modules.xbox.dto.XboxReportSearchDTO;
import lombok.Data;

@Data
public class VisitReportSearchDTO extends XboxReportSearchDTO {
    private String customerMobile;
    private String salesmanName;
}
