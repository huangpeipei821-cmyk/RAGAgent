<script setup>
defineProps({
  sources: {
    type: Array,
    default: () => []
  }
});

function formatScore(score) {
  if (score === null || score === undefined || Number.isNaN(Number(score))) {
    return 'N/A';
  }
  return Number(score).toFixed(4);
}
</script>

<template>
  <section class="panel sources-panel">
    <div class="panel-header simple">
      <h2>引用来源</h2>
      <span class="count">{{ sources.length }} 条</span>
    </div>

    <div v-if="sources.length" class="source-list">
      <article v-for="(source, index) in sources" :key="`${source.chunkId}-${index}`" class="source-card">
        <div class="source-top">
          <strong>{{ index + 1 }}. {{ source.fileName || '未知文件' }}</strong>
          <span>score {{ formatScore(source.score) }}</span>
        </div>
        <div class="source-meta">
          <code>documentId={{ source.documentId }}</code>
          <code>chunkId={{ source.chunkId }}</code>
          <code>chunkIndex={{ source.chunkIndex ?? 'N/A' }}</code>
        </div>
        <p>{{ source.snippet || '无片段内容' }}</p>
      </article>
    </div>

    <div v-else class="empty-state compact">
      暂无引用来源。直接回答、工具问题或拒答时可能没有来源。
    </div>
  </section>
</template>
