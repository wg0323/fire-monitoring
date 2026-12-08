package com.fm.miniapp.converter;

import com.fm.alarm.vo.FireAlarmVO;
import com.fm.miniapp.vo.MpHomeSummaryVO;

import java.util.List;

/**
 * 小程序对象转换。
 */
public final class MiniappConverter {

    private MiniappConverter() {
    }

    public static MpHomeSummaryVO toSummaryVO(Long alarmCount, Long dangerCount, Long deviceCount,
                                              Long offlineCount, Long workOrderCount, Long inspectionCount,
                                              List<FireAlarmVO> latestAlarms,
                                              List<MpHomeSummaryVO.DangerBrief> latestDangers) {
        MpHomeSummaryVO vo = new MpHomeSummaryVO();
        vo.setAlarmCount(alarmCount);
        vo.setDangerCount(dangerCount);
        vo.setDeviceCount(deviceCount);
        vo.setOfflineCount(offlineCount);
        vo.setWorkOrderCount(workOrderCount);
        vo.setInspectionCount(inspectionCount);
        vo.setLatestAlarms(latestAlarms);
        vo.setLatestDangers(latestDangers);
        return vo;
    }
}
