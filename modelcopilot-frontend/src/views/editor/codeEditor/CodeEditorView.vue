<template>
  <div class="editor-container">
    <!-- 展示图片的容器 -->
    <div v-if="showPlaceholder" class="placeholder">
      <img src="@/assets/logo_white.png" alt="Placeholder Image" />
    </div>
    <!-- 编辑器容器 -->
    <div v-else ref="editorEl" class="editor"></div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, nextTick } from 'vue';
import { codeEditorSolve } from '@/views/editor/codeEditor/CodeEditorSolve'

const editorEl = ref<HTMLElement>();
const codeEditorStore = codeEditorSolve();
const showPlaceholder = ref(true); // 默认展示占位图片

// 根据 filePath 和 fileContent 更新展示内容
const updateView = () => {
  const filePath = codeEditorStore.getFilePath();
  const fileContent = codeEditorStore.getFileContent();

  if (!filePath) {
    showPlaceholder.value = true;
  } else {
    showPlaceholder.value = false;
    nextTick(() => {
      if (editorEl.value) {
        if (filePath.endsWith("sysml")) {
          codeEditorStore.initializeEditor(editorEl.value, 'sysml');
        } else if (filePath.endsWith("kerml")) {
          codeEditorStore.initializeEditor(editorEl.value, 'kerml');
        } else {
          codeEditorStore.initializeEditor(editorEl.value, '');
        }
      }
    });
  }
};

// 监听 filePath 和 fileContent 的变化
watch(
    () => [codeEditorStore.getFilePath(), codeEditorStore.getFileContent()],
    updateView,
    { immediate: true } // 一旦 filePath 和 fileContent 发生变化，立即执行一次
);

// 添加编辑器变化监听
watch(() => codeEditorStore.editorInstance, (newEditor) => {
  if (newEditor) {
    // 处理窗口关闭前保存
    window.addEventListener('beforeunload', handleBeforeUnload);
  } else {
    window.removeEventListener('beforeunload', handleBeforeUnload);
  }
});

const handleBeforeUnload = (e: BeforeUnloadEvent) => {
  if (codeEditorStore.editorInstance) {
    e.preventDefault();
    e.returnValue = '您有未保存的更改，确定要离开吗？';
  }
};

// 手动挂载会触发两次初始化
//onMounted(() => {
//  //在挂载时手动触发一次更新
//  //updateView();
//  });
</script>

<style scoped>
.editor-container {
  height: 100vh;
  border: 1px solid #333;
}

.editor {
  width: 100%;
  height: 100%;
}

.placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #fff;
}

.placeholder img {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
}
</style>