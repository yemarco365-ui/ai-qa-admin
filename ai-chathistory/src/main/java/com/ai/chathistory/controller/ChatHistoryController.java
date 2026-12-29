package com.ai.chathistory.controller;

import com.ai.chathistory.domain.ChatHistory;
import com.ai.chathistory.domain.ChatHistoryQuery;
import com.ai.chathistory.service.IChatHistoryService;
import com.ai.common.annotation.Log;
import com.ai.common.core.controller.BaseController;
import com.ai.common.core.domain.AjaxResult;
import com.ai.common.core.page.TableDataInfo;
import com.ai.common.enums.BusinessType;
import com.ai.common.utils.poi.ExcelUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

/**
 * 对话历史Controller
 * 
 * @author ai
 * @date 2024-01-XX
 */
@RestController
@RequestMapping("/chatHistory")
public class ChatHistoryController extends BaseController
{
    @Autowired
    private IChatHistoryService chatHistoryService;

    /**
     * 查询对话历史列表
     */
    @PreAuthorize("@ss.hasPermi('chatHistory:list')")
    @GetMapping("/list")
    public TableDataInfo list(ChatHistoryQuery chatHistory)
    {
        startPage();
        List<ChatHistory> list = chatHistoryService.selectChatHistoryList(chatHistory);
        return getDataTable(list);
    }

    /**
     * 导出对话历史列表
     */
    @PreAuthorize("@ss.hasPermi('chatHistory:export')")
    @Log(title = "问答系统管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ChatHistoryQuery chatHistory)
    {
        List<ChatHistory> list = chatHistoryService.selectChatHistoryList(chatHistory);
        ExcelUtil<ChatHistory> util = new ExcelUtil<ChatHistory>(ChatHistory.class);
        util.exportExcel(response, list, "对话历史数据");
    }

    /**
     * 获取对话历史详细信息
     */
    @PreAuthorize("@ss.hasPermi('chatHistory:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(chatHistoryService.selectChatHistoryById(id));
    }

    /**
     * 新增对话历史
     */
    @PreAuthorize("@ss.hasPermi('chatHistory:add')")
    @Log(title = "问答系统管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ChatHistory chatHistory)
    {
        return toAjax(chatHistoryService.insertChatHistory(chatHistory));
    }

    /**
     * 修改对话历史
     */
    @PreAuthorize("@ss.hasPermi('chatHistory:edit')")
    @Log(title = "问答系统管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ChatHistory chatHistory)
    {
        return toAjax(chatHistoryService.updateChatHistory(chatHistory));
    }

    /**
     * 删除对话历史
     */
    @PreAuthorize("@ss.hasPermi('chatHistory:remove')")
    @Log(title = "问答系统管理", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(chatHistoryService.deleteChatHistoryByIds(ids));
    }

    /**
     * 根据时间范围查询对话历史
     */
    @PreAuthorize("@ss.hasPermi('chatHistory:query')")
    @GetMapping("/timeRange")
    public AjaxResult getByTimeRange(@RequestParam String startTime, @RequestParam String endTime)
    {
        List<ChatHistory> list = chatHistoryService.selectChatHistoryByTimeRange(startTime, endTime);
        return success(list);
    }

    /**
     * 根据会话ID查询对话历史
     */
    @PreAuthorize("@ss.hasPermi('chatHistory:query')")
    @GetMapping("/session/{appId}")
    public AjaxResult getBySessionId(@PathVariable("appId") Long appId)
    {
        List<ChatHistory> list = chatHistoryService.selectChatHistoryBySessionId(appId);
        return success(list);
    }

    /**
     * 获取所有会话ID列表
     */
    @PreAuthorize("@ss.hasPermi('chatHistory:query')")
    @GetMapping("/sessions")
    public AjaxResult getAllSessionIds()
    {
        List<Long> sessionIds = chatHistoryService.selectAllSessionIds();
        return success(sessionIds);
    }

    /**
     * 获取对话历史统计信息 - 首页放行
     */
    @GetMapping("/stats")
    public AjaxResult getStats()
    {
        // 总消息数
        ChatHistoryQuery totalQuery = new ChatHistoryQuery();
        int totalCount = chatHistoryService.selectChatHistoryCount(totalQuery);

        // 用户消息数
        ChatHistoryQuery userQuery = new ChatHistoryQuery();
        userQuery.setMessageType("user");
        int userCount = chatHistoryService.selectChatHistoryCount(userQuery);

        // AI消息数
        ChatHistoryQuery aiQuery = new ChatHistoryQuery();
        aiQuery.setMessageType("ai");
        int aiCount = chatHistoryService.selectChatHistoryCount(aiQuery);

        // 会话数量
        List<Long> sessionIds = chatHistoryService.selectAllSessionIds();
        int sessionCount = sessionIds != null ? sessionIds.size() : 0;

        Map<String, Object> data = new HashMap<>();
        data.put("totalMessages", totalCount);
        data.put("userMessages", userCount);
        data.put("aiMessages", aiCount);
        data.put("sessionCount", sessionCount);

        return success(data);
    }
}
