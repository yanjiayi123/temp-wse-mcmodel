<script setup lang="ts">
import { ref, onMounted, onUnmounted, toRaw } from 'vue'
import { ElTree } from 'element-plus'
import { treeSolve } from '@/views/tree/TreeSolve'
import { fileSolve } from "@/components/file/FileSolve";
import { Folder, Document, Menu, List } from '@element-plus/icons-vue'

const tree = treeSolve()
const file = fileSolve()
const splitterY = ref(50) // 上树高度所占比例
let isDragging = false // 开始拖动边界

// 上下树分割线拖动逻辑
const startDrag = () => {
  isDragging = true
  document.addEventListener('mousemove', handleDrag)
  document.addEventListener('mouseup', stopDrag)
}
const handleDrag = (e: MouseEvent) => {
  if (!isDragging) return
  const container = document.querySelector('.tree-view')!.getBoundingClientRect()
  const newY = ((e.clientY - container.top) / container.height) * 100
  splitterY.value = Math.min(Math.max(newY, 25), 75)
}
const stopDrag = () => {
  isDragging = false
  document.removeEventListener('mousemove', handleDrag)
  document.removeEventListener('mouseup', stopDrag)
}

// 右键菜单
const contextMenuVisible = ref(false)
const menuPosition = ref({ x: 0, y: 0 })
const currentMenuType = ref<'directory' | 'structure'>('directory')
const currentMenuNode = ref<any>(null)

const showContextMenu = (e: MouseEvent, type: 'directory' | 'structure', node: any) => {
  e.preventDefault()
  currentMenuType.value = type
  currentMenuNode.value = node
  menuPosition.value = { x: e.clientX, y: e.clientY }
  contextMenuVisible.value = true
}

const closeContextMenu = () => {
  contextMenuVisible.value = false
  currentMenuNode.value = null
}

// 初始化样例数据
onMounted(() => {
  tree.initSampleData()
  document.addEventListener('click', closeContextMenu)
})

onUnmounted(() => {
  document.removeEventListener('click', closeContextMenu)
})

const getElementPath = (node: any): string[] => {
  // 直接从节点数据中获取预先生成的路径
  const fullPath = node.struPath?.split('/').filter(Boolean) || []
  return fullPath.length > 0 ? fullPath : [node.name]
}

const handleMenuAction = (action: string) => {
  console.log(currentMenuNode.value)
  
  const path = currentMenuNode.value.path || ''
  const elementPath = getElementPath(currentMenuNode.value)
  
  switch(action) {
    case 'createFile':
      tree.handleDirectoryAction('createFile', path)
      break
    case 'createFolder':
      tree.handleDirectoryAction('createFolder', path)
      break
    case 'delete':
      tree.handleDirectoryAction('delete', path)
      break
    case 'visualize':
      tree.visualizeStructure(elementPath, path)
      break
  }
  closeContextMenu()
}
</script>

<template>
  <div class="tree-view">
    <!-- 顶部栏框 -->
    <div class="top-bar">
      <!-- 左侧按钮 -->
      <div class="top-bar-side">
        <button class="main-button" @click="tree.compileProject()">Compile Project</button>
        <!-- 新建文件按钮 -->
        <button class="small-button" title="New File" @click="tree.newFile()">
          <svg class="small-button-icon" viewBox="0 0 24 24" fill="none">
            <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8l-6-6z" 
                  stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M14 2v6h6M12 15v-3m-1.5 1.5H14" 
                  stroke-width="2" stroke-linecap="round"/>
          </svg>
        </button>
        <!-- 新建文件夹按钮 -->
        <button class="small-button" title="New Folder" @click="tree.newFolder()">
          <svg class="small-button-icon" viewBox="0 0 24 24" fill="none">
            <path d="M22 19a2 2 0 01-2 2H4a2 2 0 01-2-2V5a2 2 0 012-2h5l2 3h9a2 2 0 012 2zM12 11v6m-3-3h6"
                  stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
          </svg>
        </button>
        <!-- 上传文件按钮 -->
        <button class="small-button" title="Upload File" @click="tree.uploadFile()">
          <svg class="small-button-icon" viewBox="0 0 24 24" fill="none">
            <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8l-6-6z" 
                  stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M17 17l-5-5-5 5" stroke="currentColor" stroke-width="2"/>
          </svg>
        </button>
        <!-- 上传文件夹按钮 -->
        <button class="small-button" title="Upload Folder" @click="tree.uploadFolder()">
          <svg class="small-button-icon" viewBox="0 0 24 24" fill="none">
            <path d="M22 19a2 2 0 01-2 2H4a2 2 0 01-2-2V5a2 2 0 012-2h5l2 3h9a2 2 0 012 2zM12 11v6m-3-3h6"
                  stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            <path d="M17 17l-5-5-5 5" stroke="currentColor" stroke-width="2"/>
          </svg>
        </button>
        <!-- 历史记录按钮 -->
        <button class="small-button" title="History Project" @click="tree.showHistory()">
          <svg class="small-button-icon" viewBox="0 0 24 24" fill="none">
            <circle cx="12" cy="12" r="9" stroke="currentColor" stroke-width="2"/>
            <path d="M12 6v6l4 2" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
          </svg>
        </button>
        <!-- 保存项目按钮 -->
        <button class="small-button" title="Save Project" @click="tree.saveProject()">
          <svg class="small-button-icon" viewBox="0 0 24 24"  fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M19 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11l5 5v11a2 2 0 0 1-2 2z" 
                  stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M17 21v-8H7v8M7 3v5h8" 
                  stroke-width="2" stroke-linecap="round"/>
          </svg>
        </button>
      </div>
      <!-- 右侧按钮 -->
      <div class="top-bar-side">
        <!-- 额外扩展按钮 -->
        <button class="small-button">
          <svg class="small-button-icon" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <circle cx="12" cy="5" r="2"/>
            <circle cx="12" cy="12" r="2"/>
            <circle cx="12" cy="19" r="2"/>
          </svg>
        </button>
      </div>
    </div>

    <div class="split-container">
      <!-- 上部分：目录树 -->
      <div class="tree-container" :style="{ height: `${splitterY}%` }">
        <el-tree
            :props="{ label: 'name' }"
            :data="tree.directoryTree"
            node-key="path"
            :highlight-current="true"
            :current-node-key="tree.currentDirectoryNode?.path"
            @node-click="(node) => { 
              tree.currentDirectoryNode = node
              tree.handleDirectoryClick(node)
            }"
            @node-contextmenu="(e, node) => showContextMenu(e, 'directory', node)"
        >
          <template #default="{ node }">
            <span class="custom-tree-node">
              <el-icon v-if="node.data.type === 'directory'">
                <Folder />
              </el-icon>
              <el-icon v-else>
                <Document />
              </el-icon>
              {{ node.data.name }}
            </span>
          </template>
        </el-tree>
      </div>

      <!-- 分割线 -->
      <div class="splitter" @mousedown="startDrag" :style="{ top: `${splitterY}%` }"></div>
      <div class="top-bar">
        <div class="tabs">
          <el-button size="small" :type="tree.activeLowerTree === 'structure' ? 'primary' : 'default'"
                     @click="tree.activeLowerTree = 'structure'">Structure</el-button>
          <el-button size="small" :type="tree.activeLowerTree === 'outline' ? 'primary' : 'default'"
                     @click="tree.activeLowerTree = 'outline'">Outline</el-button>
        </div>

      </div>
      <!-- 下部分：结构/大纲树 -->
      <div class="tree-container" :style="{ height: `${100 - splitterY}%` }">
        <el-tree
            v-if="tree.activeLowerTree === 'structure'"
            :props="{ label: 'name' }"
            :data="tree.structureTree"
            node-key="path"
            :highlight-current="true"
            :current-node-key="tree.currentStructureNode?.path"
            @node-click="(node) => {
            tree.currentStructureNode = node
            tree.handleStructureClick(node)
          }"
            @node-contextmenu="(e, node) => showContextMenu(e, 'structure', node)"
        >
          <template #default="{ node }">
            <span class="custom-tree-node">
              <el-icon><Menu /></el-icon>
              {{ node.data.name }}
            </span>
          </template>
        </el-tree>

        <el-tree
            v-else
            :props="{ label: 'name' }"
            :data="tree.outlineTree"
            node-key="path"
            :highlight-current="true"
            :current-node-key="tree.currentOutlineNode?.path"
            @node-click="(node) => {
            tree.currentOutlineNode = node
            tree.handleOutlineClick(node)
          }"
        >
          <template #default="{ node }">
            <span class="custom-tree-node">
              <el-icon><List /></el-icon>
              {{ node.data.name }}
            </span>
          </template>
        </el-tree>
      </div>
    </div>

    <!-- 右键菜单 -->
    <div
        v-if="contextMenuVisible"
        class="context-menu"
        :style="{ left: `${menuPosition.x}px`, top: `${menuPosition.y}px` }"
    >
      <div v-if="currentMenuType === 'directory' && file.currentProject?.type !== 'file'" class="menu-item" @click="handleMenuAction('createFile')">新建文件</div>
      <div v-if="currentMenuType === 'directory' && file.currentProject?.type !== 'file'" class="menu-item" @click="handleMenuAction('createFolder')">新建文件夹</div>
      <div v-if="currentMenuType === 'directory' && file.currentProject?.type !== 'file'" class="menu-item" @click="handleMenuAction('delete')">删除</div>
      <div v-if="currentMenuType === 'structure'" class="menu-item" @click="handleMenuAction('visualize')">可视化</div>
    </div>
  </div>
</template>

<style scoped>
@import "@/components/style/base.css";
.tree-view {
  position: relative;
  /* 根据内容扩展宽度 */
  min-width: max-content;
  width: 100%;
  height: 100%;
}

.top-bar {
  /* 保持相对定位但扩展宽度 */
  min-width: max-content;
  background-color: var(--topbar-background-grey-1);
  color: var(--topbar-text-white);
  height: 32px;
  padding: 0 12px;
  gap: 6px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  z-index: 1000;
  position: relative;
}

/* 统一top bar的图标颜色，以下svg与circle定义了下载与menu图标的填充色 */
.top-bar svg {
  fill: var(--button-background-grey-1);
  stroke: var(--button-icon-white);
}

.top-bar circle {
  fill: var(--button-icon-white);
}

.top-bar-side {
  display: flex;
  flex-shrink: 0;
  gap: 6px;
}

/* Visualize按钮样式 */
.main-button {
  background-color: var(--button-background-green-1); /* 绿色背景 */
  color: var(--button-text-white); /* 白色文字 */
  font-weight: bold; /* 粗体 */
  font-size: 14px;
  border: none; /* 无边框 */
  height: 28px; /* 固定高度 */
  margin-right: auto;
  cursor: pointer; /* 鼠标悬停时显示指针 */

}

.main-button:hover {
  background-color: var(--button-background-green-2); /* 鼠标悬停时的背景颜色 */
}

.small-button {
  background: none;
  border: none;
  cursor: pointer;
  width: 31px;
  height: 31px;
  padding: 6px;
  margin: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
}

.small-button:hover {
  background-color: var(--button-background-grey-2);
}

.small-button-icon {
  width: 18px;
  height: 18px;
  color: var(--button-icon-white);
}

.split-container {
  position: relative;
  height: calc(100% - 32px);
}

.tree-container {
  position: relative;
  overflow: auto;
  padding: 8px;
}

.splitter {
  position: absolute;
  height: 4px;
  width: 100%;
  background-color: var(--button-background-grey-2);
  cursor: row-resize;
  z-index: 1000;
}

.tabs {
  display: flex;
  gap: 8px;
}
.tree-switcher {
  padding: 8px;
  border-bottom: 1px solid var(--button-background-grey-2);
}

.context-menu {
  position: fixed;
  background: white;
  border: 1px solid #ddd;
  box-shadow: 2px 2px 5px rgba(0,0,0,0.2);
  z-index: 2000;
}

.menu-item {
  padding: 8px 16px;
  cursor: pointer;
}

.menu-item:hover {
  background-color: #f5f5f5;
}

.custom-tree-node {
  display: flex;
  align-items: center;
  gap: 6px;
}
</style>