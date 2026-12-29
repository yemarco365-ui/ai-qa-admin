package com.ai.merchant.mapper;

import java.util.List;
import com.ai.merchant.domain.User;

/**
 * 人员管理Mapper接口
 * 
 * @author yhy
 * @date 2025-08-18
 */
public interface UserMapper 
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
     * 删除人员管理
     * 
     * @param id 人员管理主键
     * @return 结果
     */
    public int deleteUserById(Long id);

    /**
     * 批量删除人员管理
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteUserByIds(Long[] ids);

    /**
     * 批量删除人员管理
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteUserByUserAccounts(Long[] ids);
    
    /**
     * 批量新增人员管理
     * 
     * @param userList 人员管理列表
     * @return 结果
     */
    public int batchUser(List<User> userList);
    
    /**
     * 通过用户ID删除关联的人员管理信息
     * 
     * @param id 用户ID
     * @return 结果
     */
    public int deleteUserByUserAccount(Long id);
}
