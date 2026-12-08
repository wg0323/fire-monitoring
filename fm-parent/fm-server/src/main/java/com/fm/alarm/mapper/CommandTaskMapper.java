package com.fm.alarm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fm.alarm.entity.CommandTask;
import org.apache.ibatis.annotations.Mapper;

/**
 * 下行指令任务 Mapper。
 */
@Mapper
public interface CommandTaskMapper extends BaseMapper<CommandTask> {
}
