<script setup>
import { ref } from 'vue';
import { uploadDocument } from '../api/ragAgentApi.js';

const emit = defineEmits(['uploaded', 'error']);

const selectedFile = ref(null);
const loading = ref(false);
const dragActive = ref(false);
const lastResult = ref(null);

const allowedExtensions = ['.md', '.markdown', '.pdf'];
const maxSize = 50 * 1024 * 1024;

function validateFile(file) {
  if (!file) {
    throw new Error('请选择要上传的文件');
  }

  const fileName = file.name.toLowerCase();
  const validType = allowedExtensions.some((extension) => fileName.endsWith(extension));

  if (!validType) {
    throw new Error('仅支持 .md、.markdown、.pdf 文件');
  }

  if (file.size > maxSize) {
    throw new Error('文件不能超过 50MB');
  }
}

function onFileChange(event) {
  selectedFile.value = event.target.files?.[0] || null;
  lastResult.value = null;
}

function onDrop(event) {
  event.preventDefault();
  dragActive.value = false;
  selectedFile.value = event.dataTransfer.files?.[0] || null;
  lastResult.value = null;
}

async function submitUpload() {
  try {
    validateFile(selectedFile.value);
    loading.value = true;
    const response = await uploadDocument(selectedFile.value);
    const record = {
      fileName: selectedFile.value.name,
      documentId: response.data,
      uploadedAt: new Date().toLocaleString(),
      status: 'success'
    };

    lastResult.value = record;
    emit('uploaded', record);
  } catch (error) {
    emit('error', error.message);
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <section class="panel upload-panel">
    <div class="panel-header">
      <div>
        <h2>上传知识库文档</h2>
        <p>支持 Markdown / PDF，上传后自动切分、Embedding 并写入 Milvus。</p>
      </div>
      <span class="badge">Milvus</span>
    </div>

    <label
      class="drop-zone"
      :class="{ active: dragActive }"
      @dragover.prevent="dragActive = true"
      @dragleave.prevent="dragActive = false"
      @drop="onDrop"
    >
      <input type="file" accept=".md,.markdown,.pdf" @change="onFileChange" />
      <span class="drop-title">选择或拖拽文档到这里</span>
      <span class="drop-desc">.md / .markdown / .pdf，最大 50MB</span>
    </label>

    <div v-if="selectedFile" class="file-preview">
      <span>{{ selectedFile.name }}</span>
      <small>{{ (selectedFile.size / 1024 / 1024).toFixed(2) }} MB</small>
    </div>

    <button class="primary-btn full" :disabled="loading || !selectedFile" @click="submitUpload">
      {{ loading ? '正在上传并入库...' : '上传到知识库' }}
    </button>

    <div v-if="lastResult" class="success-box">
      <strong>上传成功</strong>
      <p>文件：{{ lastResult.fileName }}</p>
      <p>Document ID：{{ lastResult.documentId }}</p>
    </div>
  </section>
</template>
