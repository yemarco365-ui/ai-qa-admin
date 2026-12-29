package com.ai.extensions.controller;

import com.ai.common.core.domain.AjaxResult;
import com.ai.extensions.domain.WidgetConfig;
import com.ai.extensions.service.InMemoryStore;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/extensions/widget")
public class WidgetController {
    @Resource
    private InMemoryStore store;

    @GetMapping
    public AjaxResult get() {
        return AjaxResult.success(store.widgetConfig);
    }

    @PostMapping
    public AjaxResult save(@RequestBody WidgetConfig cfg) {
        store.widgetConfig = cfg;
        return AjaxResult.success();
    }
}


