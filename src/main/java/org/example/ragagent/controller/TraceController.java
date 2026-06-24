package org.example.ragagent.controller;


import org.example.ragagent.agent.AgentTraceStep;
import org.example.ragagent.common.ApiResponse;
import org.example.ragagent.trace.TraceService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/traces")
public class TraceController {

    private final TraceService traceService;

    public TraceController(TraceService traceService) {
        this.traceService = traceService;
    }

    @GetMapping("/{traceId}")
    public ApiResponse<List<AgentTraceStep>> getTrace(@PathVariable String traceId) {
        return ApiResponse.success(traceService.get(traceId));
    }
}