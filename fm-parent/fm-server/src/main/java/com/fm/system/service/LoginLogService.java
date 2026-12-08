package com.fm.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.fm.system.dto.LoginLogQueryDTO;
import com.fm.system.entity.LoginLog;
import com.fm.system.vo.LoginLogVO;

/**
 * 登录日志查询。
 */
public interface LoginLogService extends IService<LoginLog> {

    Page<LoginLogVO> page(LoginLogQueryDTO query);
}
