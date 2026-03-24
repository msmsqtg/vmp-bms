package com.vmp.bms.sys.entity;


public class SysRoleImpOrg {

  private long id;
  private long roleImpId;
  private long orgId;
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

  public long getOrgId() {
    return orgId;
  }

  public void setOrgId(long orgId) {
    this.orgId = orgId;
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
