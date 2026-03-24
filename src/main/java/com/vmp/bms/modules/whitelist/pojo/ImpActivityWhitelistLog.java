package com.vmp.bms.modules.whitelist.pojo;


public class ImpActivityWhitelistLog {

  private long id;
  private long impId;
  private String importNo;
  private String content;
  private String rest;
  private long isDel;
  private java.sql.Timestamp createTime;
  private java.sql.Timestamp updateTime;
  private long createBy;
  private long updateBy;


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


  public String getImportNo() {
    return importNo;
  }

  public void setImportNo(String importNo) {
    this.importNo = importNo;
  }


  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }


  public String getRest() {
    return rest;
  }

  public void setRest(String rest) {
    this.rest = rest;
  }


  public long getIsDel() {
    return isDel;
  }

  public void setIsDel(long isDel) {
    this.isDel = isDel;
  }


  public java.sql.Timestamp getCreateTime() {
    return createTime;
  }

  public void setCreateTime(java.sql.Timestamp createTime) {
    this.createTime = createTime;
  }


  public java.sql.Timestamp getUpdateTime() {
    return updateTime;
  }

  public void setUpdateTime(java.sql.Timestamp updateTime) {
    this.updateTime = updateTime;
  }


  public long getCreateBy() {
    return createBy;
  }

  public void setCreateBy(long createBy) {
    this.createBy = createBy;
  }


  public long getUpdateBy() {
    return updateBy;
  }

  public void setUpdateBy(long updateBy) {
    this.updateBy = updateBy;
  }

}
