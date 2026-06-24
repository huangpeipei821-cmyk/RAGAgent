<script setup>
import { ref } from 'vue';
import { getTrace } from '../api/ragAgentApi.js';

const props = defineProps({
  traceId: {
    type: String,
    default: ''
  },
  steps: {
    type: Array,
    default: () => []
  }
});

const emit = defineEmits(['trace-loaded', 'error']);
const loading = ref(false);

const typeLabels = {
  USER_INPUT: '用户输入',
  DECISION: 'Agent 决策',
  RETRIEVAL: '向量检索',
  TOOL_CALL: '工具调用',
  FINAL_PROMPT: '提示词构造',
  FINAL_ANSWER: '最终回答',
  REFUSAL: '拒答',
  ERROR: '错误'
};

async function refreshTrace() {
  if (!props.traceId) {
    emit('error', '当前没有 traceId');
    return;
  }

  try {
    loading.value = true;
    const response = await getTrace(props.traceId);
    emit('trace-loaded', response.data || []);
  } catch (error) {
    emit('error', error.message);
  } finally {
    loading.value = false;
  }
}

function stringify(value) {
  if (!value || Object.keys(value).length === 0) {
    return '{}';
  }
  return JSON.stringify(value, null, 2);
}
</script>

<template>
  <section class="panel trace-panel">
    <div class="panel-header simple">
      <h2>Agent 执行过程</h2>
      <button class="ghost-btn" :disabled="loading || !traceId" @click="refreshTrace">
        {{ loading ? '刷新中...' : '刷新 Trace' }}
      </button>
    </div>

    <div v-if="steps.length" class="timeline">
      <article v-for="step in steps" :key="`${step.step}-${step.type}`" class="timeline-item" :class="step.type">
        <div class="timeline-dot"></div>
        <div class="timeline-content">
          <div class="timeline-title">
            <span>Step {{ step.step }} · {{ typeLabels[step.type] || step.type }}</span>
            <small>{{ step.createdAt || '' }}</small>
          </div>
          <p>{{ step.summary }}</p>
          <div v-if="step.toolName" class="tool-name">工具：{{ step.toolName }}</div>
          <details class="json-detail">
            <summary>输入 / 输出 JSON</summary>
            <div class="json-grid">
              <pre>{{ stringify(step.input) }}</pre>
              <pre>{{ stringify(step.output) }}</pre>
            </div>
          </details>
        </div>
      </article>
    </div>

    <div v-else class="empty-state compact">
      暂无 Trace。发送问题后会显示决策、检索、工具调用和最终结果。
    </div>
  </section>
</template>
