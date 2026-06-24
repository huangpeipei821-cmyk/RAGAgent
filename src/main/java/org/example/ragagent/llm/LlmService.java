package org.example.ragagent.llm;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
/**
 * 大模型调用服务 (LLM)
 * 负责将组装好的提示词发给大模型，并把大模型的回答拿回来。
 */
@Service
public class LlmService {

    // Spring AI 提供的统一聊天客户端接口
    private final ChatClient chatClient;

    /**
     * 构造器注入
     * Spring Boot 会自动把配置好的底层模型（比如 API Key、模型名称）通过 Builder 传进来构建好客户端。
     */
    public LlmService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    /**
     * 发起对话调用
     *
     * @param prompt 最终拼好的提示词（包含用户问题、背景知识、格式要求等）
     * @return 大模型生成的纯文本回答
     */
    public String chat(String prompt) {
        return chatClient
                .prompt()           // 准备发起一次请求
                .user(prompt)       // 把提示词作为“用户角色(User)”的内容塞进去
                .call()             // 正式发送网络请求给大模型，并等待结果
                .content();         // 把大模型返回的复杂数据包剥开，只提取纯文本回答
    }
}