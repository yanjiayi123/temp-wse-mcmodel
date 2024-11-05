<script setup lang="ts">
import { ref } from 'vue'
import TreeView from './components/TreeView.vue'
import CodeEditor from './components/CodeEditor.vue'
import GraphDisplay from './components/GraphDisplay.vue'
import HelloWorld from "./components/HelloWorld.vue";

const syntaxTree = ref([
  {
    name: 'root',
    children: [
      { name: 'child1', children: [
        { name: 'grandchild1' },
        { name: 'grandchild2' }
      ]},
      { name: 'child2' }
    ]
  }
])
</script>

<template>
  <div class="main-container">
    <div class="tree-view">
      <TreeView :node="syntaxTree[0]" />
    </div>
    <div class="code-editor">
      <CodeEditor />
    </div>
    <div class="graph-display">
      <GraphDisplay />
    </div>
    <div>
      <HelloWorld  msg="接口测试"/>
    </div>
  </div>
</template>

<style>
:root {
  --primary-color: #3498db;
  --secondary-color: #2ecc71;
  --background-color: #ecf0f1;
  --text-color: #34495e;
  --border-color: #bdc3c7;
}

body {
  font-family: 'Roboto', sans-serif;
  background-color: var(--background-color);
  color: var(--text-color);
}

.main-container {
  display: flex;
  min-height: 100vh;
  width: 100%;
}

.tree-view > div, .code-editor, .graph-display {
  padding: 20px;
}

.code-editor, .graph-display {
  box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);
}

.tree-view {
  flex: 1;
  background-color: #f8f9fa;
}

.code-editor {
  flex: 2;
  border-right: 1px solid var(--border-color);
  background-color: #ffffff;
}

.graph-display {
  flex: 1;
  background-color: #ffffff;
}
</style>
