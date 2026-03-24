package com.vmp.bms.modules.whitelist.pojo;


public class ImpActivityWhitelistLogDetail {

  private long id;
  private long logId;
  private String importNo;
  private long tableLine;
  private String content;
  private long status;
  private String statusReason;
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


  public long getLogId() {
    return logId;
  }

  public void setLogId(long logId) {
    this.logId = logId;
  }


  public String getImportNo() {
    return importNo;
  }

  public void setImportNo(String importNo) {
    this.importNo = importNo;
  }


  public long getTableLine() {
    return tableLine;
  }

  public void setTableLine(long tableLine) {
    this.tableLine = tableLine;
  }


  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }


  public long getStatus() {
    return status;
  }

  public void setStatus(long status) {
    this.status = status;
  }


  public String getStatusReason() {
    return statusReason;
  }

  public void setStatusReason(String statusReason) {
    this.statusReason = statusReason;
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
