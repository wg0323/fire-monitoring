package com.fm.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fm.framework.context.TenantContext;
import com.fm.system.dto.LoginLogQueryDTO;
import com.fm.system.entity.LoginLog;
import com.fm.system.entity.SysUser;
import com.fm.system.mapper.LoginLogMapper;
import com.fm.system.mapper.SysUserMapper;
import com.fm.system.service.DataScopeService;
import com.fm.system.service.LoginLogService;
import com.fm.system.converter.AuthConverter;
import com.fm.system.vo.LoginLogVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 登录日志：log_login 不参与租户插件，需显式按平台/租户/监管授权范围过滤。
 */
@Service
@RequiredArgsConstructor
public class LoginLogServiceImpl extends ServiceImpl<LoginLogMapper, LoginLog> implements LoginLogService {

    private final SysUserMapper userMapper;
    private final DataScopeService dataScopeService;

    @Override
    public Page<LoginLogVO> page(LoginLogQueryDTO query) {
        LambdaQueryWrapper<LoginLog> wrapper = new LambdaQueryWrapper<>();
        boolean multi = dataScopeService.isPlatform();
        List<Long> scopeTenantIds = multi ? dataScopeService.authorizedTenantIds() : Collections.emptyList();
        if (multi && scopeTenantIds.isEmpty()) {
            return new Page<>(query.getPageNum(), query.getPageSize());
        }
        if (StringUtils.hasText(query.getKeyword())) {
            LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<SysUser>()
                    .in(multi, SysUser::getTenantId, scopeTenantIds)
                    .and(w -> w.like(SysUser::getUserName, query.getKeyword())
                            .or().like(SysUser::getRealName, query.getKeyword()));
            List<SysUser> users = multi
                    ? dataScopeService.withIgnoreTenant(() -> userMapper.selectList(userWrapper))
                    : userMapper.selectList(userWrapper);
            if (users.isEmpty()) {
                return new Page<>(query.getPageNum(), query.getPageSize());
            }
            wrapper.in(LoginLog::getUserId, users.stream().map(SysUser::getId).collect(Collectors.toList()));
        }
        wrapper.eq(StringUtils.hasText(query.getUserType()), LoginLog::getUserType, query.getUserType())
                .eq(query.getLoginResult() != null, LoginLog::getLoginResult, query.getLoginResult());

        if (!"PLATFORM".equals(TenantContext.getUserType())) {
            if (multi) {
                wrapper.in(LoginLog::getTenantId, scopeTenantIds);
            } else {
                wrapper.eq(LoginLog::getTenantId, TenantContext.getTenantId());
            }
        }
        wrapper.orderByDesc(LoginLog::getLoginTime);
        Page<LoginLog> page = baseMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        Page<LoginLogVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(toVOList(page.getRecords()));
        return result;
    }

    private List<LoginLogVO> toVOList(List<LoginLog> logs) {
        if (logs.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> userIds = logs.stream().map(LoginLog::getUserId)
                .filter(id -> id != null).distinct().collect(Collectors.toList());
        Map<Long, SysUser> users;
        if (userIds.isEmpty()) {
            users = Collections.emptyMap();
        } else if (dataScopeService.isPlatform()) {
            users = dataScopeService.withIgnoreTenant(() -> userMapper.selectBatchIds(userIds)).stream()
                    .collect(Collectors.toMap(SysUser::getId, user -> user, (a, b) -> a));
        } else {
            users = userMapper.selectBatchIds(userIds).stream()
                    .collect(Collectors.toMap(SysUser::getId, user -> user, (a, b) -> a));
        }
        return logs.stream().map(log -> AuthConverter.toLoginLogVO(log, users.get(log.getUserId())))
                .collect(Collectors.toList());
    }
}
