package com.ai.chathistory.mapper;

import com.ai.chathistory.domain.ChatHistory;
import com.ai.chathistory.domain.ChatHistoryQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 对话历史Mapper接口
 * 
 * @author ai
 * @date 2024-01-XX
 */
public interface ChatHistoryMapper 
{
    /**
     * 查询对话历史
     * 
     * @param id 对话历史主键
     * @return 对话历史
     */
    public ChatHistory selectChatHistoryById(Long id);

    /**
     * 查询对话历史列表
     * 
     * @param chatHistory 对话历史
     * @return 对话历史集合
     */
    public List<ChatHistory> selectChatHistoryList(ChatHistoryQuery chatHistory);

    /**
     * 新增对话历史
     * 
     * @param chatHistory 对话历史
     * @return 结果
     */
    public int insertChatHistory(ChatHistory chatHistory);

    /**
     * 修改对话历史
     * 
     * @param chatHistory 对话历史
     * @return 结果
     */
    public int updateChatHistory(ChatHistory chatHistory);

    /**
     * 删除对话历史
     * 
     * @param id 对话历史主键
     * @return 结果
     */
    public int deleteChatHistoryById(Long id);

    /**
     * 批量删除对话历史
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteChatHistoryByIds(Long[] ids);

    /**
     * 根据条件查询对话历史数量
     * 
     * @param chatHistory 查询条件
     * @return 数量
     */
    public int selectChatHistoryCount(ChatHistoryQuery chatHistory);

    /**
     * 根据时间范围查询对话历史
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 对话历史集合
     */
    public List<ChatHistory> selectChatHistoryByTimeRange(@Param("startTime") String startTime, @Param("endTime") String endTime);

    /**
     * 根据会话ID查询对话历史
     * 
     * @param appId 会话ID
     * @return 对话历史集合
     */
    public List<ChatHistory> selectChatHistoryBySessionId(Long appId);

    /**
     * 获取所有会话ID列表
     * 
     * @return 会话ID集合
     */
    public List<Long> selectAllSessionIds();
}
