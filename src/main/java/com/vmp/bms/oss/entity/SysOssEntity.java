/**
 *
 *
 *
 *
 *
 */

package com.vmp.bms.oss.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.vmp.bms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 文件上传
 * 
 * @author Mark xiejn@qq.com
 */
@Data
@EqualsAndHashCode(callSuper=false)
@TableName("sys_oss")
public class SysOssEntity extends BaseEntity {
	private static final long serialVersionUID = 1L;

	/**
	 * URL地址
	 */
	private String url;

}