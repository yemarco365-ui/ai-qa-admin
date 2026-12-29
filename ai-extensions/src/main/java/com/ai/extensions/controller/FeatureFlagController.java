package com.ai.extensions.controller;

import com.ai.common.core.domain.AjaxResult;
import com.ai.extensions.domain.FeatureFlag;
import com.ai.extensions.service.InMemoryStore;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

@RestController
@RequestMapping("/extensions/feature-flags")
public class FeatureFlagController {
    @Resource
    private InMemoryStore store;

    @GetMapping("/list")
    public AjaxResult list(@RequestParam(required = false) String keyword,
                           @RequestParam(defaultValue = "1") int pageNum,
                           @RequestParam(defaultValue = "10") int pageSize) {
        List<FeatureFlag> all = new ArrayList<>(store.flags.values());
        if (keyword != null && !keyword.isEmpty()) {
            all.removeIf(f -> !(f.getName().contains(keyword) ||
                    (f.getDescription() != null && f.getDescription().contains(keyword))));
        }
        int total = all.size();
        int from = Math.max(0, (pageNum - 1) * pageSize);
        int to = Math.min(total, from + pageSize);
        List<FeatureFlag> page = from < to ? all.subList(from, to) : Collections.emptyList();
        Map<String, Object> data = new HashMap<>();
        data.put("rows", page);
        data.put("total", total);
        return AjaxResult.success(data);
    }

    @PostMapping("/create")
    public AjaxResult create(@RequestBody FeatureFlag flag) {
        store.flags.put(flag.getName(), flag);
        return AjaxResult.success();
    }

    @PutMapping("/update")
    public AjaxResult update(@RequestBody FeatureFlag flag) {
        store.flags.put(flag.getName(), flag);
        return AjaxResult.success();
    }

    @DeleteMapping("/remove/{name}")
    public AjaxResult remove(@PathVariable String name) {
        store.flags.remove(name);
        return AjaxResult.success();
    }

    @PutMapping("/toggle")
    public AjaxResult toggle(@RequestBody Map<String, Object> body) {
        String name = String.valueOf(body.get("name"));
        Boolean enabled = (Boolean) body.get("enabled");
        FeatureFlag f = store.flags.get(name);
        if (f != null) {
            f.setEnabled(enabled);
        }
        return AjaxResult.success();
    }
}


