package com.ai.merchant.domain;

import java.util.List;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ai.common.annotation.Excel;
import com.ai.common.core.domain.BaseEntity;

/**
 * 人员管理对象 user
 * 
 * @author yhy
 * @date 2025-08-18
 */
public class User extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private Long id;

    /** 账号 */
    @Excel(name = "账号")
    private String userAccount;

    /** 密码 */
    private String userPassword;

    /** 用户昵称 */
    @Excel(name = "用户昵称")
    private String userName;

    /** 用户头像 */
    @Excel(name = "用户头像")
    private String userAvatar;

    /** 用户简介 */
    private String userProfile;

    /** 用户角色：user/admin */
    @Excel(name = "用户角色：user/admin")
    private String userRole;

    /** 编辑时间 */
    private Date editTime;

    /** 是否删除 */
    private Integer isDelete;

    /** 人员管理信息 */
    private List<User> userList;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setUserAccount(String userAccount) 
    {
        this.userAccount = userAccount;
    }

    public String getUserAccount() 
    {
        return userAccount;
    }

    public void setUserPassword(String userPassword) 
    {
        this.userPassword = userPassword;
    }

    public String getUserPassword() 
    {
        return userPassword;
    }

    public void setUserName(String userName) 
    {
        this.userName = userName;
    }

    public String getUserName() 
    {
        return userName;
    }

    public void setUserAvatar(String userAvatar) 
    {
        this.userAvatar = userAvatar;
    }

    public String getUserAvatar() 
    {
        return userAvatar;
    }

    public void setUserProfile(String userProfile) 
    {
        this.userProfile = userProfile;
    }

    public String getUserProfile() 
    {
        return userProfile;
    }

    public void setUserRole(String userRole) 
    {
        this.userRole = userRole;
    }

    public String getUserRole() 
    {
        return userRole;
    }

    public void setEditTime(Date editTime) 
    {
        this.editTime = editTime;
    }

    public Date getEditTime() 
    {
        return editTime;
    }

    public void setIsDelete(Integer isDelete) 
    {
        this.isDelete = isDelete;
    }

    public Integer getIsDelete() 
    {
        return isDelete;
    }

    public List<User> getUserList()
    {
        return userList;
    }

    public void setUserList(List<User> userList)
    {
        this.userList = userList;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("userAccount", getUserAccount())
            .append("userPassword", getUserPassword())
            .append("userName", getUserName())
            .append("userAvatar", getUserAvatar())
            .append("userProfile", getUserProfile())
            .append("userRole", getUserRole())
            .append("editTime", getEditTime())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .append("isDelete", getIsDelete())
            .append("userList", getUserList())
            .toString();
    }
}
