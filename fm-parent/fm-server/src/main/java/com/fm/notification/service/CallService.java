package com.fm.notification.service;

import com.fm.notification.dto.CallRequestDTO;
import com.fm.notification.vo.CallResultVO;

/**
 * 外呼服务：按租户配置发起七陌外呼，回调更新通话记录。
 */
public interface CallService {

    CallResultVO dialOut(CallRequestDTO request);

    void handleCallback(String actionId, String calledNo, String state,
                        String begin, String end, String monitorFilename);
}
