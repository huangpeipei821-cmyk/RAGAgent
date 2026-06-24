package org.example.ragagent.controller;

import org.example.ragagent.agent.AgentResponse;
import org.example.ragagent.agent.AgentService;
import org.example.ragagent.common.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    private final AgentService agentService;

    public AgentController(AgentService agentService) {
        this.agentService = agentService;
    }

    @PostMapping("/ask")
    public ApiResponse<AgentResponse> ask(@Valid @RequestBody AskRequest request) {
        AgentResponse response = agentService.ask(request.question());
        return ApiResponse.success(response);
    }

    public record AskRequest(
            @NotBlank(message = "问题不能为空")
            String question
    ) {
    }
}