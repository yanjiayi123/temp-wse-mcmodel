<script setup lang="ts">
import { ref } from 'vue'

const files = ref(['file1.txt', 'file2.txt', 'file3.txt'])
const astData = ref({
  name: 'root',
  children: [
    { name: 'child1' },
    { name: 'child2', children: [{ name: 'grandchild' }] }
  ]
})
const code = ref('// 在这里编写代码')
const output = ref('图片显示 / 错误信息将在这里显示')
</script>

<template>
  <div class="designer-container">
    <div class="file-explorer">
      <h3>文件浏览器</h3>
      <ul>
        <li v-for="file in files" :key="file">{{ file }}</li>
      </ul>
    </div>
    <div class="code-editor">
      <h3>代码编辑器</h3>
      <textarea v-model="code" rows="10" cols="50"></textarea>
    </div>
    <div class="ast-viewer">
      <h3>AST树形结构</h3>
      <pre>{{ JSON.stringify(astData, null, 2) }}</pre>
    </div>
    <div class="output-area">
      <h3>输出 / 错误信息</h3>
      <div>{{ output }}</div>
    </div>
  </div>
</template>

<style scoped>
.designer-container {
  display: grid;
  grid-template-columns: 1fr 2fr 1fr;
  grid-template-rows: 3fr 1fr;
  gap: 10px;
  height: 100vh;
  width: 100vw;
  padding: 10px;
  box-sizing: border-box;
}
.file-explorer {
  grid-column: 1;
  grid-row: 1 / span 2;
  border: 1px solid #ccc;
  padding: 10px;
  overflow-y: auto;
}
.code-editor {
  grid-column: 2;
  grid-row: 1;
  border: 1px solid #ccc;
  padding: 10px;
}
.ast-viewer {
  grid-column: 3;
  grid-row: 1 / span 2;
  border: 1px solid #ccc;
  padding: 10px;
  overflow-y: auto;
}
.output-area {
  grid-column: 2;
  grid-row: 2;
  border: 1px solid #ccc;
  padding: 10px;
  overflow-y: auto;
}
</style>
