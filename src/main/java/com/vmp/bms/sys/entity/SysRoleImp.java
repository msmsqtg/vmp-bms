package com.vmp.bms.sys.entity;


public class SysRoleImp {

  private long id;
  private long roleId;
  private long impId;
  private long impType;
  private long status;
  private long creator;
  private java.sql.Timestamp createDate;
  private long updater;
  private java.sql.Timestamp updateDate;
  private long maskStatus;


  public long getId() {
    return id;
  }

  public void setId(long id) {
    this.id = id;
  }


  public long getRoleId() {
    return roleId;
  }

  public void setRoleId(long roleId) {
    this.roleId = roleId;
  }


  public long getImpId() {
    return impId;
  }

  public void setImpId(long impId) {
    this.impId = impId;
  }


  public long getImpType() {
    return impType;
  }

  public void setImpType(long impType) {
    this.impType = impType;
  }


  public long getStatus() {
    return status;
  }

  public void setStatus(long status) {
    this.status = status;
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


  public long getUpdater() {
    return updater;
  }

  public void setUpdater(long updater) {
    this.updater = updater;
  }


  public java.sql.Timestamp getUpdateDate() {
    return updateDate;
  }

  public void setUpdateDate(java.sql.Timestamp updateDate) {
    this.updateDate = updateDate;
  }


  public long getMaskStatus() {
    return maskStatus;
  }

  public void setMaskStatus(long maskStatus) {
    this.maskStatus = maskStatus;
  }

}
