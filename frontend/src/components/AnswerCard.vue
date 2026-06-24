<script setup>
import { computed } from 'vue';
import { cleanMarkdownMarkers } from '../utils/textFormat.js';

const props = defineProps({
  response: {
    type: Object,
    default: null
  },
  loading: {
    type: Boolean,
    default: false
  }
});

const cleanAnswer = computed(() => cleanMarkdownMarkers(props.response?.answer));
</script>

<template>
  <section class="panel answer-card">
    <div class="panel-header simple">
      <h2>最终回答</h2>
      <span v-if="response" class="status" :class="response.refused ? 'danger' : 'ok'">
        {{ response.refused ? '已拒答' : '已回答' }}
      </span>
    </div>

    <div v-if="loading" class="skeleton-area">
      <div class="skeleton line"></div>
      <div class="skeleton line short"></div>
      <div class="skeleton block"></div>
    </div>

    <div v-else-if="response" class="answer-content">
      <div class="question-line">
        <span>问题</span>
        <p>{{ response.question }}</p>
      </div>

      <div class="answer-text">
        {{ cleanAnswer }}
      </div>

      <div class="meta-row">
        <span>Trace ID</span>
        <code>{{ response.traceId || '无' }}</code>
      </div>
    </div>

    <div v-else class="empty-state">
      提问后，这里会显示 Agent 的最终回答、拒答状态和 Trace ID。
    </div>
  </section>
</template>
