package com.vmp.bms.modules.code.pojo;


public class ImpActivityDownloadLog {

  private long id;
  private long impId;
  private String fileName;
  private String params;
  private String downloadUrl;
  private long status;
  private java.sql.Timestamp createdTime;
  private java.sql.Timestamp zipFileTime;
  private java.sql.Timestamp updatedTime;
  private long fileType;
  private long reportType;
  private long checkId;
  private String remark;
  private long userId;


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


  public String getFileName() {
    return fileName;
  }

  public void setFileName(String fileName) {
    this.fileName = fileName;
  }


  public String getParams() {
    return params;
  }

  public void setParams(String params) {
    this.params = params;
  }


  public String getDownloadUrl() {
    return downloadUrl;
  }

  public void setDownloadUrl(String downloadUrl) {
    this.downloadUrl = downloadUrl;
  }


  public long getStatus() {
    return status;
  }

  public void setStatus(long status) {
    this.status = status;
  }


  public java.sql.Timestamp getCreatedTime() {
    return createdTime;
  }

  public void setCreatedTime(java.sql.Timestamp createdTime) {
    this.createdTime = createdTime;
  }


  public java.sql.Timestamp getZipFileTime() {
    return zipFileTime;
  }

  public void setZipFileTime(java.sql.Timestamp zipFileTime) {
    this.zipFileTime = zipFileTime;
  }


  public java.sql.Timestamp getUpdatedTime() {
    return updatedTime;
  }

  public void setUpdatedTime(java.sql.Timestamp updatedTime) {
    this.updatedTime = updatedTime;
  }


  public long getFileType() {
    return fileType;
  }

  public void setFileType(long fileType) {
    this.fileType = fileType;
  }


  public long getReportType() {
    return reportType;
  }

  public void setReportType(long reportType) {
    this.reportType = reportType;
  }


  public long getCheckId() {
    return checkId;
  }

  public void setCheckId(long checkId) {
    this.checkId = checkId;
  }


  public String getRemark() {
    return remark;
  }

  public void setRemark(String remark) {
    this.remark = remark;
  }


  public long getUserId() {
    return userId;
  }

  public void setUserId(long userId) {
    this.userId = userId;
  }

}
