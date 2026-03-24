/**
 * Copyright (c) 2018 鼎翰文化股份有限公司 All rights reserved.
 *
 * 
 *
 * 
 */

package com.vmp.bms.common.validator.group;

import javax.validation.GroupSequence;

/**
 * 定义校验顺序，如果AddGroup组失败，则UpdateGroup组不会再校验
 *
 * @author Mark wenjunchi@csdh.com
 * @since 1.0.0
 */
@GroupSequence({AddGroup.class, UpdateGroup.class})
public interface Group {

}
