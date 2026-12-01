package com.as.ky.omniscient.controller;

import com.as.ky.omniscient.common.utils.dataUtils.IDGen;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
/**
 * @ClassName IdController
 * @Description TODO ID使用示例
 * @Author ***shenjinwen***
 * @Date 2025/12/20
 * @Version 1.0
 */
@RestController
@RequestMapping("/api/id")
public class IdController {

    @Autowired
    private IDGen idGen;

    /**
     * 生成单个ID
     */
    @GetMapping("/generate")
    public Map<String, Object> generateId() {
        long id = idGen.nextId();
        return createSuccessResponse(id, idGen.parseId(id));
    }

    /**
     * 批量生成ID
     */
    @GetMapping("/batch-generate")
    public Map<String, Object> batchGenerate(@RequestParam(defaultValue = "10") int count) {
        if (count < 1 || count > 1000) {
            throw new IllegalArgumentException("Count must be between 1 and 1000");
        }

        long[] ids = idGen.nextIds(count);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("count", ids.length);
        result.put("ids", ids);
        return result;
    }

    /**
     * 解析ID
     */
    @GetMapping("/parse/{id}")
    public Map<String, Object> parseId(@PathVariable long id) {
        return createSuccessResponse(id, idGen.parseId(id));
    }

    /**
     * 获取配置信息
     */
    @GetMapping("/config")
    public Map<String, Object> getConfig() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("config", idGen.getConfigInfo());
        return result;
    }

    private Map<String, Object> createSuccessResponse(long id, IDGen.IdInfo info) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("id", id);
        result.put("info", info.toString());
        return result;
    }
}
