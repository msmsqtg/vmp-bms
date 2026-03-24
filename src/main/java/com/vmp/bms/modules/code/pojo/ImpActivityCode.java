package com.vmp.bms.modules.code.pojo;


public class ImpActivityCode {

  private long id;
  private long impId;
  private String no;
  private String code;
  private long status;
  private long impUserId;
  private String impUserPhone;
  private long createBy;
  private java.sql.Timestamp createTime;
  private java.sql.Timestamp useTime;
  private java.sql.Timestamp updateTime;
  private java.sql.Timestamp deleteTime;


  public long getId() {
    return id;
  }

  public void setId(long id) {
    this.id = id;
  }


  public long getImpId() {
    return impId;
  }

  public void setImpId(long impId) {
    this.impId = impId;
  }


  public String getNo() {
    return no;
  }

  public void setNo(String no) {
    this.no = no;
  }


  public String getCode() {
    return code;
  }

  public void setCode(String code) {
    this.code = code;
  }


  public long getStatus() {
    return status;
  }

  public void setStatus(long status) {
    this.status = status;
  }


  public long getImpUserId() {
    return impUserId;
  }

  public void setImpUserId(long impUserId) {
    this.impUserId = impUserId;
  }


  public String getImpUserPhone() {
    return impUserPhone;
  }

  public void setImpUserPhone(String impUserPhone) {
    this.impUserPhone = impUserPhone;
  }


  public long getCreateBy() {
    return createBy;
  }

  public void setCreateBy(long createBy) {
    this.createBy = createBy;
  }


  public java.sql.Timestamp getCreateTime() {
    return createTime;
  }

  public void setCreateTime(java.sql.Timestamp createTime) {
    this.createTime = createTime;
  }


  public java.sql.Timestamp getUseTime() {
    return useTime;
  }

  public void setUseTime(java.sql.Timestamp useTime) {
    this.useTime = useTime;
  }


  public java.sql.Timestamp getUpdateTime() {
    return updateTime;
  }

  public void setUpdateTime(java.sql.Timestamp updateTime) {
    this.updateTime = updateTime;
  }


  public java.sql.Timestamp getDeleteTime() {
    return deleteTime;
  }

  public void setDeleteTime(java.sql.Timestamp deleteTime) {
    this.deleteTime = deleteTime;
  }

}
