package com.ai.web.controller.audit;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.ai.common.annotation.Log;
import com.ai.common.core.controller.BaseController;
import com.ai.common.core.page.TableDataInfo;
import com.ai.common.enums.BusinessType;
import com.ai.common.utils.poi.ExcelUtil;
import com.ai.system.domain.SysOperLog;
import com.ai.system.service.ISysOperLogService;
import com.ai.common.core.domain.AjaxResult;

/**
 * 审计日志桥接控制器（放置于 web 模块，确保路由存在）
 */
@RestController
@RequestMapping("/auditlog")
public class AuditLogBridgeController extends BaseController
{
    @Autowired
    private ISysOperLogService operLogService;

    @PreAuthorize("@ss.hasPermi('auditlog:list') or @ss.hasPermi('monitor:operlog:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysOperLog operLog)
    {
        startPage();
        List<SysOperLog> list = operLogService.selectOperLogList(operLog);
        return getDataTable(list);
    }

    @Log(title = "审计日志", businessType = BusinessType.EXPORT)
    @PreAuthorize("@ss.hasPermi('auditlog:export') or @ss.hasPermi('monitor:operlog:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysOperLog operLog)
    {
        List<SysOperLog> list = operLogService.selectOperLogList(operLog);
        ExcelUtil<SysOperLog> util = new ExcelUtil<SysOperLog>(SysOperLog.class);
        util.exportExcel(response, list, "审计日志");
    }

    /**
     * 删除审计日志
     */
    @PreAuthorize("@ss.hasPermi('auditlog:delete')")
    @DeleteMapping("/{operId}")
    public AjaxResult deleteAuditLog(@PathVariable Long operId)
    {
        // 使用批量删除方法，将单个ID包装成数组
        return toAjax(operLogService.deleteOperLogByIds(new Long[]{operId}));
    }
    
    /**
     * 修改审计日志
     */
    @PreAuthorize("@ss.hasPermi('auditlog:edit')")
    @PutMapping
    public AjaxResult updateAuditLog(@RequestBody SysOperLog operLog)
    {
        return toAjax(operLogService.updateOperLog(operLog));
    }
}


