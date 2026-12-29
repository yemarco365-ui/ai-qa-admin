package com.ai.chathistory.service.impl;

import com.ai.chathistory.domain.ChatHistory;
import com.ai.chathistory.domain.ChatHistoryQuery;
import com.ai.chathistory.mapper.ChatHistoryMapper;
import com.ai.chathistory.service.IChatHistoryService;
import com.ai.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 对话历史Service业务层处理
 * 
 * @author ai
 * @date 2024-01-XX
 */
@Service
public class ChatHistoryServiceImpl implements IChatHistoryService 
{
    @Autowired
    private ChatHistoryMapper chatHistoryMapper;

    /**
     * 查询对话历史
     * 
     * @param id 对话历史主键
     * @return 对话历史
     */
    @Override
    public ChatHistory selectChatHistoryById(Long id)
    {
        return chatHistoryMapper.selectChatHistoryById(id);
    }

    /**
     * 查询对话历史列表
     * 
     * @param chatHistory 对话历史
     * @return 对话历史
     */
    @Override
    public List<ChatHistory> selectChatHistoryList(ChatHistoryQuery chatHistory)
    {
        return chatHistoryMapper.selectChatHistoryList(chatHistory);
    }

    /**
     * 新增对话历史
     * 
     * @param chatHistory 对话历史
     * @return 结果
     */
    @Override
    public int insertChatHistory(ChatHistory chatHistory)
    {
        chatHistory.setCreateTime(DateUtils.getNowDate());
        chatHistory.setUpdateTime(DateUtils.getNowDate());
        chatHistory.setIsDelete(0);
        return chatHistoryMapper.insertChatHistory(chatHistory);
    }

    /**
     * 修改对话历史
     * 
     * @param chatHistory 对话历史
     * @return 结果
     */
    @Override
    public int updateChatHistory(ChatHistory chatHistory)
    {
        chatHistory.setUpdateTime(DateUtils.getNowDate());
        return chatHistoryMapper.updateChatHistory(chatHistory);
    }

    /**
     * 批量删除对话历史
     * 
     * @param ids 需要删除的对话历史主键
     * @return 结果
     */
    @Override
    public int deleteChatHistoryByIds(Long[] ids)
    {
        return chatHistoryMapper.deleteChatHistoryByIds(ids);
    }

    /**
     * 删除对话历史信息
     * 
     * @param id 对话历史主键
     * @return 结果
     */
    @Override
    public int deleteChatHistoryById(Long id)
    {
        return chatHistoryMapper.deleteChatHistoryById(id);
    }

    /**
     * 根据条件查询对话历史数量
     * 
     * @param chatHistory 查询条件
     * @return 数量
     */
    @Override
    public int selectChatHistoryCount(ChatHistoryQuery chatHistory)
    {
        return chatHistoryMapper.selectChatHistoryCount(chatHistory);
    }

    /**
     * 根据时间范围查询对话历史
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 对话历史集合
     */
    @Override
    public List<ChatHistory> selectChatHistoryByTimeRange(String startTime, String endTime)
    {
        return chatHistoryMapper.selectChatHistoryByTimeRange(startTime, endTime);
    }

    /**
     * 根据会话ID查询对话历史
     * 
     * @param appId 会话ID
     * @return 对话历史集合
     */
    @Override
    public List<ChatHistory> selectChatHistoryBySessionId(Long appId)
    {
        return chatHistoryMapper.selectChatHistoryBySessionId(appId);
    }

    /**
     * 获取所有会话ID列表
     * 
     * @return 会话ID集合
     */
    @Override
    public List<Long> selectAllSessionIds()
    {
        return chatHistoryMapper.selectAllSessionIds();
    }
}
