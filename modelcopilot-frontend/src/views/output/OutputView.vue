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
        Messages
      </button>
      <button
          v-if="outputStore.activeTab === 'output'"
          class="tab-button clear-button"
          @click="outputStore.outputLogs = []"
          title="Clear messages"
      >
        Clear
      </button>
    </div>

    <!-- 内容显示区域 -->
    <div class="scroll-container" ref="scrollContainer">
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
          <span 
            class="location"
            @click.stop="handleLocationProblem(problem.line, problem.column)"
          >
            [{{ problem.line }}:{{ problem.column }}]
          </span>
        </li>
        <li v-if="outputStore.problems.length === 0" class="problem-item no-problems">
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
        >
          <span class="message">
            <span class="message-timestamp">{{ log.timestamp }}</span>
            <span class="message-type">[{{ log.type }}]</span>
            <span class="message-content">{{ log.message }}</span>
          </span>
          <span v-if="log.filePath && log.line"
                class="location"
                @click.stop="handleLocationOutput(log.filePath, log.line)">
            [{{ log.filePath }}:{{ log.line }}]
          </span>
        </pre>
        <pre v-if="outputStore.outputLogs.length === 0" class="log-entry no-logs">No logs available.</pre>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watchEffect, nextTick } from 'vue';
import { outputSolve } from '@/views/output/OutputSolve';
import { codeEditorSolve } from '@/views/editor/codeEditor/CodeEditorSolve';
// 面板状态
const outputStore = outputSolve();
const codeEditorStore = codeEditorSolve();

const scrollContainer = ref<HTMLElement | null>(null);

// 问题严重度图标
const getSeveritySymbol = (severity: string) => {
  return {
    error: '✖',
    warning: '⚠',
    info: 'ℹ'
  }[severity] || '●';
};

// 自动滚动到底部的函数
const scrollToBottom = () => {
  nextTick(() => {
    if (scrollContainer.value && outputStore.activeTab === 'output') {
      scrollContainer.value.scrollTop = scrollContainer.value.scrollHeight;
    }
  });
};

// 监听输出日志变化
watchEffect(() => {
  if (outputStore.outputLogs.length) {
    scrollToBottom();
  }
});

const handleLocationProblem = async (line: number, column: number) => {
  await codeEditorStore.navigateToLineCol(line, column);
};

const handleLocationOutput = (filePath: string, line: number) => {
  if (!filePath || !line) return;
  codeEditorStore.navigateToFileLine(filePath, line);
};
</script>

<style scoped>

:root {
  --error-color: #ff6666;
  --warning-color: #ffcc00;
  --info-color: #66b3ff;
}

/* 底部面板样式 */
.bottom-panel {
  display: flex;
  flex-direction: column;
  height: 100%;
  border-top: 1px solid #333;
  background: #252526;
}

.tab-bar {
  position: sticky;
  top: 0;
  z-index: 100;
  display: flex;
  background: #2d2d2d;
  border-bottom: 1px solid #333;
}

.scroll-container {
  flex: 1;
  overflow: auto;
  background: #333; /* 内容区域背景 */
}

.tab-button {
  padding: 8px 16px;
  border: none;
  background: none;
  color: #858585;
  cursor: pointer;
  font-family: "Segoe UI", system-ui, -apple-system, Roboto, sans-serif;
  font-size: 14px;
  -webkit-transition: all 0.2s;
  transition: all 0.2s;
}

.tab-button:hover {
  background: #37373d;
}

.tab-button.active {
  color: #d4d4d4;
}

.tab-button.clear-button {
  margin-left: auto;
  color: #ff6666;
}

.tab-button.clear-button:hover {
  color: #ff4444;
}

/* 问题列表样式 */
.problem-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

/* 输出控制台样式 */
.output-console {
  padding: 0;
  width: 100%; /* 确保宽度占满容器 */
  box-sizing: border-box; /* 包含padding在宽度内 */
  overflow-x: hidden; /* 隐藏横向滚动条 */
}

.severity-icon {
  width: 18px;
  flex-shrink: 0;
  text-align: center;
  margin-right: 8px;
}

.message {
  display: flex;
  align-items: baseline;
  gap: 6px;
  flex-wrap: wrap;
}

.message-timestamp {
  flex-shrink: 0;
  color: #858585;
}

.message-type {
  width: 60px;
}

/* 消息类型颜色 */
.log-entry.success .message-type {
  color: green;
}

.log-entry.error .message-type {
  color: red;
}

.log-entry.warning .message-type {
  color: yellow;
}

.log-entry.info .message-type {
  color: deepskyblue;
}

.problem-item, .log-entry {
  display: flex;
  align-items: baseline;
  gap: 6px;
  padding: 0 8px;
  margin: 2px 0;
  font-family: Arial, sans-serif;
  font-size: 14px;
  color: white;
  background: rgba(255,255,255,0.05); /* 统一背景 */
  border-radius: 3px;
  border-bottom: 1px solid rgba(255,255,255,0.1);
  transition: background 0.2s ease;
  word-break: break-word; /* 允许在任意字符间断行 */
  overflow-wrap: anywhere; /* 更智能的换行策略 */
  white-space: normal
}

/* 统一悬停效果 */
.problem-item:hover, .log-entry:hover {
  background: rgba(255,255,255,0.08);
}

.location {
  margin-left: auto;
  color: #858585;
  font-size: 14px;
  white-space: nowrap;
  flex-shrink: 0;
}

.location:hover {
  color: #66b3ff;
}

.no-problems,
.no-logs {
  background: transparent;
  color: #888;
  justify-content: left;
}

.scroll-container::-webkit-scrollbar {
  width: 8px;
}
.scroll-container::-webkit-scrollbar-track {
  background: #2d2d2d;
}
.scroll-container::-webkit-scrollbar-thumb {
  background: #555;
  border-radius: 4px;
}
</style>