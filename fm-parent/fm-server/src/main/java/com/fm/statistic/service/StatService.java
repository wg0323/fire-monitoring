package com.fm.statistic.service;

import com.fm.statistic.dto.StatQueryDTO;
import com.fm.statistic.vo.MonitorHomeVO;
import com.fm.statistic.vo.OverviewVO;
import com.fm.statistic.vo.StatAlarmVO;
import com.fm.statistic.vo.StatCallVO;
import com.fm.statistic.vo.StatComprehensiveVO;
import com.fm.statistic.vo.StatDangerVO;
import com.fm.statistic.vo.StatFaultVO;

/**
 * 运营概览统计与统计分析。
 */
public interface StatService {

    OverviewVO overview();

    MonitorHomeVO monitorHome();

    StatComprehensiveVO comprehensive(StatQueryDTO query);

    StatAlarmVO alarm(StatQueryDTO query);

    StatFaultVO fault(StatQueryDTO query);

    StatDangerVO danger(StatQueryDTO query);

    StatAlarmVO fire(StatQueryDTO query);

    StatCallVO call(StatQueryDTO query);
}
