<script setup>
import { ref } from 'vue';
import { askAgent } from './api/ragAgentApi.js';
import DocumentUploadPanel from './components/DocumentUploadPanel.vue';
import PathImportPanel from './components/PathImportPanel.vue';
import DocumentHistory from './components/DocumentHistory.vue';
import TestQuestionPanel from './components/TestQuestionPanel.vue';
import QuestionPanel from './components/QuestionPanel.vue';
import AnswerCard from './components/AnswerCard.vue';
import SourceList from './components/SourceList.vue';
import TraceTimeline from './components/TraceTimeline.vue';

const documents = ref([]);
const question = ref('');
const askLoading = ref(false);
const response = ref(null);
const sources = ref([]);
const traceSteps = ref([]);
const toast = ref(null);

function showToast(message, type = 'error') {
  toast.value = { message, type };
  window.setTimeout(() => {
    toast.value = null;
  }, 3600);
}

function addDocument(record) {
  documents.value = [record, ...documents.value];
  showToast(`文档 ${record.fileName} 已导入知识库`, 'success');
}

function selectQuestion(value) {
  question.value = value;
}

async function submitQuestion(value = question.value) {
  const currentQuestion = value.trim();
  if (!currentQuestion) {
    showToast('请输入问题');
    return;
  }

  question.value = currentQuestion;
  askLoading.value = true;

  try {
    const result = await askAgent(currentQuestion);
    response.value = result.data;
    sources.value = result.data?.sources || [];
    traceSteps.value = result.data?.traceSteps || [];
  } catch (error) {
    showToast(error.message);
  } finally {
    askLoading.value = false;
  }
}

function updateTrace(steps) {
  traceSteps.value = steps;
  showToast('Trace 已刷新', 'success');
}
</script>

<template>
  <div class="app-shell">
    <header class="hero">
      <div>
        <p class="eyebrow">Spring AI · Milvus · RAG Agent</p>
        <h1>RAG Agent Knowledge Console</h1>
        <p class="hero-desc">
          上传 Markdown / PDF 文档，基于 Milvus 向量检索和工具调用完成可追踪的知识库问答。
        </p>
      </div>
      <div class="capabilities">
        <span>文档上传</span>
        <span>Milvus 检索</span>
        <span>来源引用</span>
        <span>拒答机制</span>
        <span>工具调用</span>
        <span>Trace 记录</span>
      </div>
    </header>

    <main class="dashboard-grid">
      <aside class="left-column">
        <DocumentUploadPanel @uploaded="addDocument" @error="showToast" />
        <PathImportPanel @imported="addDocument" @error="showToast" />
        <DocumentHistory :documents="documents" />
        <TestQuestionPanel @select="selectQuestion" @ask="submitQuestion" />
      </aside>

      <section class="right-column">
        <QuestionPanel v-model:question="question" :loading="askLoading" @ask="submitQuestion" />
        <AnswerCard :response="response" :loading="askLoading" />
        <SourceList :sources="sources" />
        <TraceTimeline
          :trace-id="response?.traceId || ''"
          :steps="traceSteps"
          @trace-loaded="updateTrace"
          @error="showToast"
        />
      </section>
    </main>

    <div v-if="toast" class="toast" :class="toast.type">
      {{ toast.message }}
    </div>
  </div>
</template>
