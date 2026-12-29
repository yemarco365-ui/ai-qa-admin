package com.ai.merchant.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ai.common.annotation.Log;
import com.ai.common.core.controller.BaseController;
import com.ai.common.core.domain.AjaxResult;
import com.ai.common.enums.BusinessType;
import com.ai.merchant.domain.User;
import com.ai.merchant.service.IUserService;
import com.ai.common.utils.poi.ExcelUtil;
import com.ai.common.core.page.TableDataInfo;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * 人员管理Controller
 * 
 * @author yhy
 * @date 2025-08-18
 */
@RestController
@RequestMapping("/merchant/user")
public class UserController extends BaseController
{
    @Autowired
    private IUserService userService;

    /**
     * 查询人员管理列表
     */
    @PreAuthorize("@ss.hasPermi('merchant:user:list')")
    @GetMapping("/list")
    public TableDataInfo list(User user)
    {
        startPage();
        List<User> list = userService.selectUserList(user);
        return getDataTable(list);
    }

    /**
     * 导出人员管理列表
     */
    @PreAuthorize("@ss.hasPermi('merchant:user:export')")
    @Log(title = "人员管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, User user)
    {
        List<User> list = userService.selectUserList(user);
        ExcelUtil<User> util = new ExcelUtil<User>(User.class);
        util.exportExcel(response, list, "人员管理数据");
    }

    /**
     * 获取人员管理详细信息
     */
    @PreAuthorize("@ss.hasPermi('merchant:user:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(userService.selectUserById(id));
    }

    /**
     * 新增人员管理
     */
    @PreAuthorize("@ss.hasPermi('merchant:user:add')")
    @Log(title = "人员管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody User user)
    {
        return toAjax(userService.insertUser(user));
    }

    /**
     * 修改人员管理
     */
    @PreAuthorize("@ss.hasPermi('merchant:user:edit')")
    @Log(title = "人员管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody User user)
    {
        return toAjax(userService.updateUser(user));
    }

    /**
     * 删除人员管理
     */
    @PreAuthorize("@ss.hasPermi('merchant:user:remove')")
    @Log(title = "人员管理", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(userService.deleteUserByIds(ids));
    }

    /**
     * 用户统计（总数/今日新增） - 首页放行
     */
    @GetMapping("/stats")
    public AjaxResult stats()
    {
        int totalUsers = userService.selectUserList(new User()).size();

        LocalDateTime today = LocalDate.now().atStartOfDay();
        LocalDateTime tomorrow = today.plusDays(1);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        User todayQuery = new User();
        todayQuery.setParams(new HashMap<>());
        todayQuery.getParams().put("beginTime", today.format(formatter));
        todayQuery.getParams().put("endTime", tomorrow.format(formatter));
        int todayNewUsers = userService.selectUserList(todayQuery).size();

        Map<String, Object> data = new HashMap<>();
        data.put("totalUsers", totalUsers);
        data.put("todayNewUsers", todayNewUsers);
        return success(data);
    }

    /**
     * 最近10天每日统计（labels/totals/news） - 首页放行
     */
    @GetMapping("/dailyStats")
    public AjaxResult dailyStats()
    {
        DateTimeFormatter dayFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter tsFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDate today = LocalDate.now();
        int days = 10;
        int center = days / 2;

        List<String> labels = new ArrayList<>();
        List<Integer> totals = new ArrayList<>();
        List<Integer> news = new ArrayList<>();

        for (int i = 0; i < days; i++) {
            LocalDate d = today.plusDays(i - center);
            labels.add(d.format(dayFmt));

            // total up to end of day d
            LocalDateTime endOfDay = d.plusDays(1).atStartOfDay();
            User totalQuery = new User();
            totalQuery.setParams(new HashMap<>());
            totalQuery.getParams().put("endTime", endOfDay.format(tsFmt));
            int total = userService.selectUserList(totalQuery).size();
            totals.add(total);

            // new during day d
            LocalDateTime startOfDay = d.atStartOfDay();
            User dayQuery = new User();
            dayQuery.setParams(new HashMap<>());
            dayQuery.getParams().put("beginTime", startOfDay.format(tsFmt));
            dayQuery.getParams().put("endTime", endOfDay.format(tsFmt));
            int added = userService.selectUserList(dayQuery).size();
            news.add(added);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("labels", labels);
        data.put("totals", totals);
        data.put("news", news);
        data.put("highlightIndex", center);
        return success(data);
    }
}
