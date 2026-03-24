package com.vmp.bms.sys.entity;


public class SysRoleImpReport {

  private long id;
  private long roleImpId;
  private long reportId;
  private long creator;
  private java.sql.Timestamp createDate;


  public long getId() {
    return id;
  }

  public void setId(long id) {
    this.id = id;
  }


  public long getRoleImpId() {
    return roleImpId;
  }

  public void setRoleImpId(long roleImpId) {
    this.roleImpId = roleImpId;
  }


  public long getReportId() {
    return reportId;
  }

  public void setReportId(long reportId) {
    this.reportId = reportId;
  }


  public long getCreator() {
    return creator;
  }

  public void setCreator(long creator) {
    this.creator = creator;
  }


  public java.sql.Timestamp getCreateDate() {
    return createDate;
  }

  public void setCreateDate(java.sql.Timestamp createDate) {
    this.createDate = createDate;
  }

}
