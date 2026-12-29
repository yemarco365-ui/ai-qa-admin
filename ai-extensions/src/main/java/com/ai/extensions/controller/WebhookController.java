package com.ai.extensions.controller;

import com.ai.common.core.domain.AjaxResult;
import com.ai.extensions.domain.Webhook;
import com.ai.extensions.service.InMemoryStore;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

@RestController
@RequestMapping("/extensions/webhooks")
public class WebhookController {
    @Resource
    private InMemoryStore store;

    @GetMapping("/list")
    public AjaxResult list(@RequestParam(defaultValue = "1") int pageNum,
                           @RequestParam(defaultValue = "10") int pageSize,
                           @RequestParam(required = false) String event) {
        List<Webhook> all = new ArrayList<>(store.webhooksById.values());
        if (event != null && !event.isEmpty()) {
            all.removeIf(w -> !event.equals(w.getEvent()));
        }
        int total = all.size();
        int from = Math.max(0, (pageNum - 1) * pageSize);
        int to = Math.min(total, from + pageSize);
        List<Webhook> page = from < to ? all.subList(from, to) : Collections.emptyList();
        Map<String, Object> data = new HashMap<>();
        data.put("rows", page);
        data.put("total", total);
        return AjaxResult.success(data);
    }

    @PostMapping("/create")
    public AjaxResult create(@RequestBody Webhook body) {
        long id = store.webhookId.getAndIncrement();
        body.setId(id);
        store.webhooksById.put(id, body);
        return AjaxResult.success();
    }

    @PutMapping("/update")
    public AjaxResult update(@RequestBody Webhook body) {
        if (body.getId() != null) {
            store.webhooksById.put(body.getId(), body);
        }
        return AjaxResult.success();
    }

    @DeleteMapping("/remove/{id}")
    public AjaxResult remove(@PathVariable Long id) {
        store.webhooksById.remove(id);
        return AjaxResult.success();
    }

    @PutMapping("/toggle")
    public AjaxResult toggle(@RequestBody Map<String, Object> body) {
        Long id = Long.valueOf(String.valueOf(body.get("id")));
        Boolean enabled = (Boolean) body.get("enabled");
        Webhook w = store.webhooksById.get(id);
        if (w != null) w.setEnabled(enabled);
        return AjaxResult.success();
    }

    @PostMapping("/test")
    public AjaxResult test(@RequestBody Map<String, Object> body) {
        // 仅返回成功，实际可异步投递
        return AjaxResult.success("test sent");
    }
}


