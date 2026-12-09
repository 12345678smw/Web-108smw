package com.rentcar.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rentcar.common.BusinessException;
import com.rentcar.common.PageResult;
import com.rentcar.entity.OperationLog;
import com.rentcar.entity.SysUser;
import com.rentcar.mapper.OperationLogMapper;
import com.rentcar.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 后台用户与日志查询业务
 */
@Service
@RequiredArgsConstructor
public class AdminQueryService {

    private final SysUserMapper userMapper;
    private final OperationLogMapper operationLogMapper;

    public PageResult<SysUser> pageUsers(long pageNo, long pageSize, String keyword, Integer status) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getRole, "user")
                .eq(status != null, SysUser::getStatus, status)
                .and(StringUtils.hasText(keyword), w -> w.like(SysUser::getUsername, keyword)
                        .or().like(SysUser::getNickname, keyword)
                        .or().like(SysUser::getPhone, keyword))
                .orderByDesc(SysUser::getCreateTime);
        IPage<SysUser> page = userMapper.selectPage(new Page<>(pageNo < 1 ? 1 : pageNo,
                pageSize < 1 ? 10 : Math.min(pageSize, 50)), wrapper);
        return new PageResult<>(page.getTotal(), page.getCurrent(), page.getSize(), page.getPages(), page.getRecords());
    }

    public void updateUserStatus(Long id, Integer status) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if ("admin".equals(user.getRole())) {
            throw new BusinessException("管理员账号不能被禁用");
        }
        SysUser update = new SysUser();
        update.setId(id);
        update.setStatus(status);
        userMapper.updateById(update);
    }

    public PageResult<OperationLog> pageLogs(long pageNo, long pageSize, String module) {
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<OperationLog>()
                .like(StringUtils.hasText(module), OperationLog::getModule, module)
                .orderByDesc(OperationLog::getCreateTime);
        IPage<OperationLog> page = userLogPage(pageNo, pageSize, wrapper);
        return new PageResult<>(page.getTotal(), page.getCurrent(), page.getSize(), page.getPages(), page.getRecords());
    }

    private IPage<OperationLog> userLogPage(long pageNo, long pageSize, LambdaQueryWrapper<OperationLog> wrapper) {
        return operationLogMapper.selectPage(new Page<>(pageNo < 1 ? 1 : pageNo,
                pageSize < 1 ? 10 : Math.min(pageSize, 50)), wrapper);
    }
}
