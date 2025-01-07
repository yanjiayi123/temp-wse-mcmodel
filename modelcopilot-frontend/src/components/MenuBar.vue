<script setup lang="ts">
import { useFileSystemStore } from '../stores/fileSystem'
import { useEditorStore } from '../stores/editor'

const fileSystemStore = useFileSystemStore()
const editorStore = useEditorStore()

const handleSingleFileOpen = async () => {
  await fileSystemStore.openFile()
}

const handleMultiFilesOpen = async () => {
  await fileSystemStore.openFolder()
}

const handleParseProject = async () => {
  // 触发获取树图接口
  await fileSystemStore.getProjectStructure()
}

const handleParseFile = async () => {
  // 触发获取树图接口
  await fileSystemStore.getProjectStructure()
}

const handleParseFileImage = async () => {
  // 触发获取树图接口
  await fileSystemStore.getProjectStructure()
}
</script>

<template>
  <div class="menu-bar">
    <div class="menu-item">
      <span>File</span>
      <div class="dropdown-content">
        <div class="submenu">
          <span>Open</span>
          <div class="submenu-content">
            <div @click="handleSingleFileOpen">Single File</div>
            <div @click="handleMultiFilesOpen">Multi Files</div>
          </div>
        </div>
      </div>
    </div>
    <div class="menu-item">
      <span>Parse</span>
      <div class="dropdown-content">
        <div @click="handleParseProject">Parse Project</div>
        <div @click="handleParseFile">Parse File</div>
        <div @click="handleParseFileImage">Parse File+Image</div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.menu-bar {
  display: flex;
  background-color: #f5f5f5;
  border-bottom: 1px solid #ddd;
  padding: 0 10px;
  white-space: nowrap;
}

.menu-item {
  position: relative;
  padding: 8px 16px;
  cursor: pointer;
  min-width: 100px;
  width: auto;
  text-align: center;
}

.menu-item:hover .dropdown-content {
  display: block;
}

.dropdown-content {
  display: none;
  position: absolute;
  top: 100%;
  left: 0;
  background-color: white;
  border: 1px solid #ddd;
  min-width: 100%;
  width: auto;
  white-space: nowrap;
  z-index: 1000;
}

.submenu {
  position: relative;
}

.submenu:hover .submenu-content {
  display: block;
}

.submenu-content {
  display: none;
  position: absolute;
  left: 100%;
  top: 0;
  background-color: white;
  border: 1px solid #ddd;
  min-width: 100%;
  width: auto;
  white-space: nowrap;
}

.dropdown-content div,
.submenu-content div,
.submenu {
  text-align: left;
}

.dropdown-content > div:hover {
  background-color: #f0f0f0;
}

.submenu-content > div:hover {
  background-color: #f0f0f0;
}

.submenu:hover {
  background-color: white;
}
</style>
