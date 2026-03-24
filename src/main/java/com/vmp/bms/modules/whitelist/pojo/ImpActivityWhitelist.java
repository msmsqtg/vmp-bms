package com.vmp.bms.modules.whitelist.pojo;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "imp_activity_whitelist")
public class ImpActivityWhitelist {
    @Id
    @Column(name = "id")
    private Integer id;

    @Column(name = "type")
    private Byte type;

    @Column(name = "no")
    private String no;

    @Column(name = "imp_id")
    private Long impId;

    @Column(name = "name")
    private String name;

    @Column(name = "id_card_no")
    private String idCardNo;

    @Column(name = "phone_no")
    private String phoneNo;

    @Column(name = "numeric_word")
    private String numericWord;

    @Column(name = "string_word")
    private String stringWord;

    @Column(name = "organization_name")
    private String organizationName;

    @Column(name = "qty")
    private Integer qty;

    @Column(name = "usable_qty")
    private Integer usableQty;

    @Column(name = "sold_qty")
    private Integer soldQty;

    @Column(name = "prize_level")
    private Byte prizeLevel;

    @Column(name = "remark")
    private String remark;

    @Column(name = "status")
    private Integer status;

    @Column(name = "create_by")
    private Long createBy;

    @Column(name = "use_time")
    private java.sql.Timestamp useTime;

    @Column(name = "salesman_mobile")
    private String salesmanMobile;

    @Column(name = "salesman_name")
    private String salesmanName;

    @Column(name = "salesman_code")
    private String salesmanCode;

    @Column(name = "org_level_1")
    private String orgLevel1;

    @Column(name = "org_level_2")
    private String orgLevel2;

    @Column(name = "org_level_3")
    private String orgLevel3;

    @Column(name = "user_type")
    private Integer userType;

    @Column(name = "create_time")
    private java.sql.Timestamp createTime;

    @Column(name = "update_time")
    private java.sql.Timestamp updateTime;

    @Column(name = "delete_time")
    private java.sql.Timestamp deleteTime;

    public Integer getId() {
        return this.id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Byte getType() {
        return this.type;
    }

    public void setType(Byte type) {
        this.type = type;
    }

    public String getNo() {
        return this.no;
    }

    public void setNo(String no) {
        this.no = no;
    }

    public Long getImpId() {
        return this.impId;
    }

    public void setImpId(Long impId) {
        this.impId = impId;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIdCardNo() {
        return this.idCardNo;
    }

    public void setIdCardNo(String idCardNo) {
        this.idCardNo = idCardNo;
    }

    public String getPhoneNo() {
        return this.phoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }

    public String getNumericWord() {
        return this.numericWord;
    }

    public void setNumericWord(String numericWord) {
        this.numericWord = numericWord;
    }

    public String getStringWord() {
        return this.stringWord;
    }

    public void setStringWord(String stringWord) {
        this.stringWord = stringWord;
    }

    public String getOrganizationName() {
        return this.organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public Integer getQty() {
        return this.qty;
    }

    public void setQty(Integer qty) {
        this.qty = qty;
    }

    public Integer getUsableQty() {
        return this.usableQty;
    }

    public void setUsableQty(Integer usableQty) {
        this.usableQty = usableQty;
    }

    public Integer getSoldQty() {
        return this.soldQty;
    }

    public void setSoldQty(Integer soldQty) {
        this.soldQty = soldQty;
    }

    public Byte getPrizeLevel() {
        return this.prizeLevel;
    }

    public void setPrizeLevel(Byte prizeLevel) {
        this.prizeLevel = prizeLevel;
    }

    public String getRemark() {
        return this.remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Integer getStatus() {
        return this.status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Long getCreateBy() {
        return this.createBy;
    }

    public void setCreateBy(Long createBy) {
        this.createBy = createBy;
    }

    public java.sql.Timestamp getUseTime() {
        return this.useTime;
    }

    public void setUseTime(java.sql.Timestamp useTime) {
        this.useTime = useTime;
    }

    public String getSalesmanMobile() {
        return this.salesmanMobile;
    }

    public void setSalesmanMobile(String salesmanMobile) {
        this.salesmanMobile = salesmanMobile;
    }

    public String getSalesmanName() {
        return this.salesmanName;
    }

    public void setSalesmanName(String salesmanName) {
        this.salesmanName = salesmanName;
    }

    public String getSalesmanCode() {
        return this.salesmanCode;
    }

    public void setSalesmanCode(String salesmanCode) {
        this.salesmanCode = salesmanCode;
    }

    public String getOrgLevel1() {
        return this.orgLevel1;
    }

    public void setOrgLevel1(String orgLevel1) {
        this.orgLevel1 = orgLevel1;
    }

    public String getOrgLevel2() {
        return this.orgLevel2;
    }

    public void setOrgLevel2(String orgLevel2) {
        this.orgLevel2 = orgLevel2;
    }

    public String getOrgLevel3() {
        return this.orgLevel3;
    }

    public void setOrgLevel3(String orgLevel3) {
        this.orgLevel3 = orgLevel3;
    }

    public Integer getUserType() {
        return this.userType;
    }

    public void setUserType(Integer userType) {
        this.userType = userType;
    }

    public java.sql.Timestamp getCreateTime() {
        return this.createTime;
    }

    public void setCreateTime(java.sql.Timestamp createTime) {
        this.createTime = createTime;
    }

    public java.sql.Timestamp getUpdateTime() {
        return this.updateTime;
    }

    public void setUpdateTime(java.sql.Timestamp updateTime) {
        this.updateTime = updateTime;
    }

    public java.sql.Timestamp getDeleteTime() {
        return this.deleteTime;
    }

    public void setDeleteTime(java.sql.Timestamp deleteTime) {
        this.deleteTime = deleteTime;
    }
}
