package com.ai.merchant.service.impl;

import java.util.List;
import com.ai.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import com.ai.common.utils.StringUtils;
import org.springframework.transaction.annotation.Transactional;
import com.ai.merchant.domain.User;
import com.ai.merchant.mapper.UserMapper;
import com.ai.merchant.service.IUserService;

/**
 * 人员管理Service业务层处理
 * 
 * @author yhy
 * @date 2025-08-18
 */
@Service
public class UserServiceImpl implements IUserService 
{
    @Autowired
    private UserMapper userMapper;

    /**
     * 查询人员管理
     * 
     * @param id 人员管理主键
     * @return 人员管理
     */
    @Override
    public User selectUserById(Long id)
    {
        return userMapper.selectUserById(id);
    }

    /**
     * 查询人员管理列表
     * 
     * @param user 人员管理
     * @return 人员管理
     */
    @Override
    public List<User> selectUserList(User user)
    {
        return userMapper.selectUserList(user);
    }

    /**
     * 新增人员管理
     * 
     * @param user 人员管理
     * @return 结果
     */
    @Transactional
    @Override
    public int insertUser(User user) {
        user.setCreateTime(DateUtils.getNowDate());
        // 直接插入用户信息，不处理复杂的关联关系
        return userMapper.insertUser(user);
    }

    @Transactional
    @Override
    public int updateUser(User user) {
        user.setUpdateTime(DateUtils.getNowDate());
        // 直接更新用户信息，不处理复杂的关联关系
        return userMapper.updateUser(user);
    }

    /**
     * 批量删除人员管理
     * 
     * @param ids 需要删除的人员管理主键
     * @return 结果
     */
    @Transactional
    @Override
    public int deleteUserByIds(Long[] ids)
    {
        // 直接批量删除用户，不处理复杂的关联关系
        return userMapper.deleteUserByIds(ids);
    }

    /**
     * 删除人员管理信息
     * 
     * @param id 人员管理主键
     * @return 结果
     */
    @Transactional
    @Override
    public int deleteUserById(Long id)
    {
        // 直接根据ID删除用户，不处理复杂的关联关系
        return userMapper.deleteUserById(id);
    }
}
