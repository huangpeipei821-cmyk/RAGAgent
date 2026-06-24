package org.example.ragagent.trace;

import org.example.ragagent.agent.AgentTraceStep;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TraceService {

    private final Map<String, List<AgentTraceStep>> memoryStore = new ConcurrentHashMap<>();

    public void save(String traceId, List<AgentTraceStep> steps) {
        memoryStore.put(traceId, steps);
    }

    public List<AgentTraceStep> get(String traceId) {
        return memoryStore.getOrDefault(traceId, List.of());
    }
}