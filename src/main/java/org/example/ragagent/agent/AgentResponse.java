package org.example.ragagent.agent;

import java.util.List;

public class AgentResponse {

    private String traceId;
    private String question;
    private String answer;
    private boolean refused;
    private List<SourceReference> sources;
    private List<AgentTraceStep> traceSteps;

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public boolean isRefused() {
        return refused;
    }

    public void setRefused(boolean refused) {
        this.refused = refused;
    }

    public List<SourceReference> getSources() {
        return sources;
    }

    public void setSources(List<SourceReference> sources) {
        this.sources = sources;
    }

    public List<AgentTraceStep> getTraceSteps() {
        return traceSteps;
    }

    public void setTraceSteps(List<AgentTraceStep> traceSteps) {
        this.traceSteps = traceSteps;
    }
}
