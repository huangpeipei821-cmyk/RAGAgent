<script setup>
import { ref } from 'vue';
import { importDocumentByPath } from '../api/ragAgentApi.js';

const emit = defineEmits(['imported', 'error']);

const path = ref('');
const loading = ref(false);
const lastDocumentId = ref('');

async function submitImport() {
  if (!path.value.trim()) {
    emit('error', '请输入服务器本地文件路径');
    return;
  }

  try {
    loading.value = true;
    const response = await importDocumentByPath(path.value.trim());
    lastDocumentId.value = response.data;
    emit('imported', {
      fileName: path.value.trim().split(/[\\/]/).pop(),
      documentId: response.data,
      uploadedAt: new Date().toLocaleString(),
      status: 'success',
      source: 'path'
    });
  } catch (error) {
    emit('error', error.message);
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <section class="panel compact-panel">
    <details>
      <summary>服务器路径导入</summary>
      <p class="muted">开发环境使用：导入后端服务器本地存在的 PDF / Markdown 文件。</p>
      <div class="inline-form">
        <input v-model="path" type="text" placeholder="例如 D:\\docs\\manual.pdf" />
        <button class="secondary-btn" :disabled="loading" @click="submitImport">
          {{ loading ? '导入中...' : '导入' }}
        </button>
      </div>
      <p v-if="lastDocumentId" class="mini-success">Document ID：{{ lastDocumentId }}</p>
    </details>
  </section>
</template>
