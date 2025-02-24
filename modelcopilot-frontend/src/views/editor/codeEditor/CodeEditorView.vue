<template>
  <div class="editor-container">
    <div ref="editorEl" class="editor"></div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, defineExpose } from 'vue';
import * as monaco from 'monaco-editor';
import { registerSysMLLanguage } from './languages/sysml-v2/syntax';
import { registerFormattingProvider } from './languages/sysml-v2/formatter';
import {registerTheme} from '@/views/editor/codeEditor/languages/sysml-v2/theme'
import { registerCompletionProvider, registerIntelliSenseProvider } from '@/views/editor/codeEditor/languages/sysml-v2/autoComplete'
import { registerLanguageConfiguration } from '@/views/editor/codeEditor/languages/sysml-v2/config'


const editorEl = ref<HTMLElement>();
const editor = ref<monaco.editor.IStandaloneCodeEditor>();

const formatDocument = async () => {
  try {
    await editor.value?.getAction('editor.action.formatDocument')?.run();
  } catch (error) {
    console.error('格式化失败:', error);
  }
};

defineExpose({
  formatDocument
});

onMounted(() => {

  // 注册主题样式
  registerTheme();
  // 注册语言特性
  registerSysMLLanguage();
  registerFormattingProvider()
  registerCompletionProvider();
  registerIntelliSenseProvider();
  registerLanguageConfiguration();

  // 初始化编辑器
  editor.value = monaco.editor.create(editorEl.value!, {
    value: 'package MySystem {\n  // Start modeling...\n}',
    language: 'sysml',
    theme: 'light',
    minimap: { enabled: false },
    automaticLayout: true,
    formatOnPaste: true,
    formatOnType: true
  });

});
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
</style>