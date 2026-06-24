<script setup>
import { testQuestionGroups } from '../data/testQuestions.js';

const emit = defineEmits(['select', 'ask']);
</script>

<template>
  <section class="panel question-bank">
    <div class="panel-header simple">
      <h2>测试问题</h2>
      <span class="count">{{ testQuestionGroups.reduce((sum, group) => sum + group.questions.length, 0) }} 条</span>
    </div>

    <div class="question-groups">
      <details v-for="group in testQuestionGroups" :key="group.category" open>
        <summary>{{ group.category }}</summary>
        <div class="question-list">
          <button
            v-for="question in group.questions"
            :key="question"
            class="question-chip"
            @click="emit('select', question)"
            @dblclick="emit('ask', question)"
          >
            {{ question }}
          </button>
        </div>
      </details>
    </div>
  </section>
</template>
