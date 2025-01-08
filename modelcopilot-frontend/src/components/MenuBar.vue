<script setup lang="ts">
import { useFileSystemStore } from '../stores/fileSystem'

const fileSystemStore = useFileSystemStore()

// 定义要发出的事件
defineEmits(['openFolder', 'openFile', 'parseFile', 'parseFileImage', 'parseProject', 'creatProject'])
</script>

<template>
  <div class="menu-bar">
    <div class="menu-item">
      <span>ModelCopilot</span>
    </div>
    <div class="menu-item">
      <span>File</span>
      <div class="dropdown-content">
        <div class="submenu">
          <span>Open</span>
          <div class="submenu-content">
            <div @click="$emit('openFile')">Single File</div>
            <div @click="$emit('openFolder')">Multi Files</div>
          </div>
        </div>
        <div @click="$emit('creatProject')">Creat Project</div>
      </div>
    </div>
    <div class="menu-item">
      <span>Run</span>
      <div class="dropdown-content">
        <div @click="$emit('parseProject')">Compile Project</div>
        <div @click="$emit('parseFile')">Compile Model</div>
        <div @click="$emit('parseFileImage')">Visualize Model</div>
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
