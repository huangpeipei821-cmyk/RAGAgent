<script setup>
const props = defineProps({
  question: {
    type: String,
    default: ''
  },
  loading: {
    type: Boolean,
    default: false
  }
});

const emit = defineEmits(['update:question', 'ask']);

function updateQuestion(event) {
  emit('update:question', event.target.value);
}

function submit() {
  if (!props.loading && props.question.trim()) {
    emit('ask', props.question.trim());
  }
}
</script>

<template>
  <section class="panel ask-panel">
    <div class="panel-header">
      <div>
        <h2>向 Agent 提问</h2>
        <p>Agent 会自动判断是否检索知识库、调用工具或拒绝回答。</p>
      </div>
      <span class="badge accent">Agent</span>
    </div>

    <textarea
      :value="question"
      placeholder="例如：根据文档，这个系统支持哪些文档格式？"
      rows="5"
      @input="updateQuestion"
      @keydown.ctrl.enter.prevent="submit"
    />

    <div class="ask-actions">
      <span class="hint">Ctrl + Enter 快速发送</span>
      <button class="primary-btn" :disabled="loading || !question.trim()" @click="submit">
        {{ loading ? 'Agent 思考中...' : '发送问题' }}
      </button>
    </div>
  </section>
</template>
