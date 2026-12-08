package com.fm.monitor.service;

import com.fm.monitor.vo.ScreenAlarmVO;
import com.fm.monitor.vo.ScreenComprehensiveVO;
import com.fm.monitor.vo.ScreenDangerVO;
import com.fm.monitor.vo.ScreenDeviceVO;

/**
 * 数据大屏聚合查询。
 */
public interface DashboardService {

    ScreenComprehensiveVO comprehensive();

    ScreenAlarmVO alarm(String range);

    ScreenDangerVO danger(String range);

    ScreenDeviceVO device(String range);
}
