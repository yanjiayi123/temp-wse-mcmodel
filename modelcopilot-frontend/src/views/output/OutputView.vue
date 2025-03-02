<template>
  <!-- 底部面板容器 -->
  <div class="bottom-panel">
    <!-- 标签切换栏 -->
    <div class="tab-bar">
      <button
          class="tab-button"
          :class="{ 'active': outputStore.activeTab === 'problems' }"
          @click="outputStore.activeTab = 'problems'"
      >
        Problems ({{ outputStore.problems.length }})
      </button>
      <button
          class="tab-button"
          :class="{ 'active': outputStore.activeTab === 'output' }"
          @click="outputStore.activeTab = 'output'"
      >
        Output
      </button>
    </div>

    <!-- 内容显示区域 -->
    <div class="panel-content">
      <!-- 问题列表 -->
      <ul v-if="outputStore.activeTab === 'problems'" class="problem-list">
        <li
            v-for="(problem, index) in outputStore.problems"
            :key="index"
            class="problem-item"
            :class="problem.severity"
        >
          <span class="severity-icon">{{ getSeveritySymbol(problem.severity) }}</span>
          <span class="message">{{ problem.message }}</span>
          <span class="location">[{{ problem.line }}:{{ problem.column }}]</span>
        </li>
        <li v-if="outputStore.problems.length === 0" class="problem-item">
          No problems found.
        </li>
      </ul>

      <!-- 输出控制台 -->
      <div v-if="outputStore.activeTab === 'output'" class="output-console">
        <pre
            v-for="(log, index) in outputStore.outputLogs"
            :key="index"
            class="log-entry"
            :class="log.type"
        >{{ log.timestamp }} [{{ log.type }}] {{ log.message }}
        </pre>
        <pre v-if="outputStore.outputLogs.length === 0" class="log-entry">No logs available.</pre>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { outputSolve } from '@/views/output/OutputSolve';
// 面板状态
const outputStore = outputSolve();

// 问题严重度图标
const getSeveritySymbol = (severity: string) => {
  return {
    error: '✖',
    warning: '⚠',
    info: 'ℹ'
  }[severity] || '●';
};
</script>

<style scoped>

/* 底部面板样式 */
.bottom-panel {
  height: 100%;
  border-top: 1px solid #333;
  background: #252526;
}

.tab-bar {
  display: flex;
  background: #2d2d2d;
  border-bottom: 1px solid #333;
}

.tab-button {
  padding: 8px 16px;
  border: none;
  background: none;
  color: #858585;
  cursor: pointer;
  font-family: "Segoe UI", system-ui, -apple-system, Roboto, sans-serif;
  font-size: 12px;
  -webkit-transition: all 0.2s;
  transition: all 0.2s;
}

.tab-button:hover {
  background: #37373d;
}

.tab-button.active {
  color: #d4d4d4;
}

/* 内容区域 */
.panel-content {
  height: calc(100% - 35px);
  overflow: auto;
  color: #d4d4d4;
  font-family: 'Consolas', monospace;
  font-size: 13px;

  scrollbar-width: thin;
  scrollbar-color: #333 #252526;

  &::-webkit-scrollbar {
    width: 8px;
  }

  &::-webkit-scrollbar-track {
    background: #252526;
  }

  &::-webkit-scrollbar-thumb {
    background-color: #333;
    border-radius: 4px;
  }
}

/* 问题列表样式 */
.problem-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.problem-item {
  padding: 6px 12px;
  display: flex;
  align-items: center;
  border-bottom: 1px solid #333;

  &:hover {
    background: #2a2d2e;
  }

  &.error .severity-icon { color: #f48771; }
  &.warning .severity-icon { color: #ffcc66; }
  &.info .severity-icon { color: #75beff; }
}

.severity-icon {
  margin-right: 8px;
  width: 16px;
  text-align: center;
}

.message {
  flex: 1;
}

.location {
  color: #858585;
  margin-left: 16px;
}

/* 输出控制台样式 */
.output-console {
  padding: 8px;
}

.log-entry {
  margin: 0;
  padding: 6px 12px; /* 与 problem-item 的 padding 一致 */
  text-align: left; /* 强制居左 */
  font-size: 13px; /* 与 problem-item 的字体大小一致 */

  &.error { color: #f48771; }
  &.warn { color: #ffcc66; }
  &.info { color: #75beff; }
  &.debug { color: #888; }
}
</style>