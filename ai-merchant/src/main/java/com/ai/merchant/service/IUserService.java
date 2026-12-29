package com.ai.merchant.service;

import java.util.List;
import com.ai.merchant.domain.User;

/**
 * 人员管理Service接口
 * 
 * @author yhy
 * @date 2025-08-18
 */
public interface IUserService 
{
    /**
     * 查询人员管理
     * 
     * @param id 人员管理主键
     * @return 人员管理
     */
    public User selectUserById(Long id);

    /**
     * 查询人员管理列表
     * 
     * @param user 人员管理
     * @return 人员管理集合
     */
    public List<User> selectUserList(User user);

    /**
     * 新增人员管理
     * 
     * @param user 人员管理
     * @return 结果
     */
    public int insertUser(User user);

    /**
     * 修改人员管理
     * 
     * @param user 人员管理
     * @return 结果
     */
    public int updateUser(User user);

    /**
     * 批量删除人员管理
     * 
     * @param ids 需要删除的人员管理主键集合
     * @return 结果
     */
    public int deleteUserByIds(Long[] ids);

    /**
     * 删除人员管理信息
     * 
     * @param id 人员管理主键
     * @return 结果
     */
    public int deleteUserById(Long id);
}
