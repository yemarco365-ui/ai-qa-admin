package com.ai.extensions.controller;

import com.ai.common.core.domain.AjaxResult;
import com.ai.extensions.domain.Tool;
import com.ai.extensions.service.InMemoryStore;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

@RestController
@RequestMapping("/extensions/tools")
public class ToolController {
    @Resource
    private InMemoryStore store;

    @GetMapping("/list")
    public AjaxResult list(@RequestParam(required = false) String keyword,
                           @RequestParam(defaultValue = "1") int pageNum,
                           @RequestParam(defaultValue = "10") int pageSize) {
        List<Tool> all = new ArrayList<>(store.tools.values());
        if (keyword != null && !keyword.isEmpty()) {
            all.removeIf(t -> !(t.getName().contains(keyword) || t.getKey().contains(keyword)));
        }
        int total = all.size();
        int from = Math.max(0, (pageNum - 1) * pageSize);
        int to = Math.min(total, from + pageSize);
        List<Tool> page = from < to ? all.subList(from, to) : Collections.emptyList();
        Map<String, Object> data = new HashMap<>();
        data.put("rows", page);
        data.put("total", total);
        return AjaxResult.success(data);
    }

    @PostMapping("/create")
    public AjaxResult create(@RequestBody Tool model) {
        store.tools.put(model.getKey(), model);
        return AjaxResult.success();
    }

    @PutMapping("/update")
    public AjaxResult update(@RequestBody Tool model) {
        store.tools.put(model.getKey(), model);
        return AjaxResult.success();
    }

    @DeleteMapping("/remove/{key}")
    public AjaxResult remove(@PathVariable String key) {
        store.tools.remove(key);
        return AjaxResult.success();
    }

    @PutMapping("/toggle")
    public AjaxResult toggle(@RequestBody Map<String, Object> body) {
        String key = String.valueOf(body.get("key"));
        Boolean enabled = (Boolean) body.get("enabled");
        Tool t = store.tools.get(key);
        if (t != null) t.setEnabled(enabled);
        return AjaxResult.success();
    }
}


