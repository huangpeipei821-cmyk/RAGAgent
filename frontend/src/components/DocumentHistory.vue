<script setup>
defineProps({
  documents: {
    type: Array,
    default: () => []
  }
});
</script>

<template>
  <section class="panel history-panel">
    <div class="panel-header simple">
      <h2>本次导入记录</h2>
      <span class="count">{{ documents.length }} 个</span>
    </div>

    <div v-if="documents.length" class="history-list">
      <article v-for="doc in documents" :key="doc.documentId" class="history-item">
        <strong>{{ doc.fileName }}</strong>
        <code>{{ doc.documentId }}</code>
        <small>{{ doc.uploadedAt }}</small>
      </article>
    </div>

    <div v-else class="empty-state compact">
      还没有上传记录。注意：当前后端暂未提供文档列表接口，刷新页面后本地记录会丢失。
    </div>
  </section>
</template>
