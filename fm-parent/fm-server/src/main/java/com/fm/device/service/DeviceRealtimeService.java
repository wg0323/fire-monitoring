package com.fm.device.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fm.alarm.mq.DeviceMessage;
import com.fm.device.entity.DeviceRealtime;

/**
 * 设备实时快照服务：消费 REALTIME 消息写入 b_device_realtime。
 */
public interface DeviceRealtimeService extends IService<DeviceRealtime> {

    void save(DeviceMessage message);
}
