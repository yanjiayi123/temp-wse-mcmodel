<script setup lang="ts">
import {  } from '../components/CodeEditor.vue'
import { useFileSystemStore } from '../stores/fileSystem'
import mark from '../assets/mark.png'
const fileSystemStore = useFileSystemStore()

const test = async () => {
  console.log("begin test")
  console.log("end test")
}

// 定义要发出的事件
defineEmits(['openFolder', 'openFile', 'parseFile', 'parseFileImage', 'parseProject', 'creatProject', 'formatCode'])
</script>

<template>
  <div class="menu-bar">
    <div class="mark-item">
      <img :src="mark" alt="ModelCopilot" class="logo-image">

    </div>
    <div class="menu-item">
      <span>File</span>
      <div class="dropdown-content">
        <div class="submenu">
          <span>Open</span>
          <div class="submenu-content">
            <div @click="$emit('openFile')">Model</div>
            <div @click="$emit('openFolder')">Project</div>
          </div>
        </div>
        <div @click="$emit('creatProject')">Create Project</div>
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
    <div class="menu-item">
      <div @click="test()">Test</div>
    </div>
    <!-- <div class="menu-item" @click="$emit('formatCode')">Format</div> -->
  </div>
</template>

<style scoped>
.menu-bar {
  display: flex;
  background-color: #f5f5f5;
  border-bottom: 1px solid #ddd;
  padding: 0 4px;
  white-space: nowrap;
}

.mark-item {
  position: relative;
  cursor: pointer;
  min-width: 100px;
  width: auto;
  text-align: center;
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-image {
  height: 30px; /* 调整图片大小 */
  width: auto;
  object-fit: contain;
}

.menu-item {
  position: relative;
  padding: 8px 16px;
  cursor: pointer;
  min-width: 100px;
  width: auto;
  //text-align: center;
}

.menu-item:hover .dropdown-content {
  display: block;
}

.dropdown-content {
  display: none;
  position: absolute;
  top: 100%;
  left: 0;
  background-color: black;
  border: 0px solid #ddd;
  min-width: 100%;
  width: auto;
  white-space: nowrap;
  z-index: 1000;
  color: white;
  font-size: 13px;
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
  background-color: black;
  border: 1px solid #ddd;
  min-width: 100%;
  width: auto;
  white-space: nowrap;
  color: white;
}

.dropdown-content div,
.submenu-content div,
.submenu {
  padding: 8px 16px;
  text-align: left;
}

.submenu-content div {
  padding: 8px 16px;
  text-align: left;
  margin: -8px -16px;
}

.dropdown-content > div:hover {
  background-color: #333;
  color: white;
}

.submenu-content > div:hover {
  //width: 100%;
  background-color: #333;
  //margin: -8px -16px;
  //padding: 8px 16px;
}

.submenu:hover {
  background-color: #333;
  color: white;
}
</style>
