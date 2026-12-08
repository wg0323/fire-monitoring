package com.fm.alarm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fm.alarm.dto.CommandCreateDTO;
import com.fm.alarm.entity.CommandTask;
import com.fm.alarm.mq.DeviceMessage;

/**
 * 下行指令服务：落任务表后经 MQ 下发，回执异步更新状态。
 */
public interface CommandService {

    Long create(CommandCreateDTO request);

    Page<CommandTask> page(Integer pageNum, Integer pageSize, String sn, String status);

    void handleAck(DeviceMessage message);
}
