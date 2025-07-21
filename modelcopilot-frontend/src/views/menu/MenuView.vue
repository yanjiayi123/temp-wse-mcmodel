<script setup lang="ts">
import { menuSolve } from './MenuSolve'
import { ElDropdown, ElDropdownMenu, ElDropdownItem, ElFormItem, ElOption, ElMessage, ElIcon, ElMessageBox } from 'element-plus'
import { onMounted, onBeforeUnmount, ref, watch } from 'vue'
import {historySolve} from "@/components/history/HistorySolve";
import {fileSolve} from "@/components/file/FileSolve";

// 定义表格行的类型
interface TableRow {
  id: string;
  [key: string]: any;
}

const menuStore = menuSolve()
const settingsPanelRef = ref<HTMLElement>()
const logoContainerRef = ref<HTMLElement>()

// 监听设置变化
watch(() => menuStore.themeColor, (newValue) => {
  menuStore.setThemeColor(newValue)
})

watch(() => menuStore.viewType, (newValue) => {
  menuStore.setViewType(newValue)
})

watch(() => menuStore.programLang.sysmlv2, (newValue) => {
  menuStore.setLanguage('sysml', newValue)
})

watch(() => menuStore.programLang.kerml, (newValue) => {
  menuStore.setLanguage('kerml', newValue)
})

const openGitHub = () => {
  window.open('https://github.com/WSE-Lab/WSE-ModelCopilot', '_blank')
}

// 点击外部关闭设置栏
const handleClickOutside = (event: MouseEvent) => {
  if (
    settingsPanelRef.value &&
    !settingsPanelRef.value.contains(event.target as Node) &&
    !logoContainerRef.value?.contains(event.target as Node)
  ) {
    menuStore.showSettings = false
  }
}

onMounted(() => {
  document.addEventListener('click', handleClickOutside)
})

onBeforeUnmount(() => {
  document.removeEventListener('click', handleClickOutside)
})

// 新建项目的状态
//const showNewProjectDialog = ref(false);
const newProjectName = ref('');
const selectedTemplate = ref('1');

// 新建项目方法
const createNewProject = async () => {
  await menuStore.newProject(newProjectName.value, selectedTemplate.value);
  menuStore.showNewProjectDialog = false;
  newProjectName.value = '';
  selectedTemplate.value = '1';
  ElMessage.success('Project created successfully');
};

// 新增删除处理函数
const handleDeleteProject = async (projectId: string) => {
  await ElMessageBox.confirm(
      'Are you sure to delete this project? This action cannot be undone.',
      'Warning',
      { type: 'warning', confirmButtonText: 'Delete', cancelButtonText: 'Cancel' }
  )
  if (await fileSolve().deleteProject(projectId)) {
    historySolve().historyList = historySolve().historyList.filter(p => p.id !== projectId)
  } else {
    historySolve().historyDialogVisible = false
  }
}

const handleDeleteImage = async (imageId: string) => {
  await ElMessageBox.confirm(
      'Are you sure to delete this diagram? This action cannot be undone.',
      'Warning',
      { type: 'warning', confirmButtonText: 'Delete', cancelButtonText: 'Cancel' }
  )
  await fileSolve().deleteImage(imageId)
  menuStore.imageList = menuStore.imageList.filter(img => img.id !== imageId)
}

// 处理表格选择变化
const handleHistoryChange = (val: TableRow | null) => {
  if (val) {
    historySolve().selectedHistoryId = val.id;
  }
}

const handleImageChange = (val: TableRow | null) => {
  if (val) {
    menuStore.selectedImage = val.id;
  }
}
</script>

<template>
  <div class="menu-bar">
    <!-- 左侧logo和设置栏 -->
    <div class="logo-container" ref="logoContainerRef">
      <img
        :src=menuStore.logoUrl
        class="logo"
        @click="menuStore.showSettings = !menuStore.showSettings"
      />
      <el-icon 
        class="settings-hint" 
        @click="menuStore.showSettings = !menuStore.showSettings"
      >
        <Setting />
      </el-icon>
      <div
        v-if="menuStore.showSettings"
        class="settings-panel"
        ref="settingsPanelRef"
      >
        <h3>Settings</h3>
        <div class="setting-item">
          <label>Theme Color:</label>
          <select v-model="menuStore.themeColor">
            <option value="dark">Dark</option>
          </select>
          <label>View Type:</label>
          <select v-model="menuStore.viewType">
            <option value="general">General</option>
            <option value="state">State</option>
            <option value="action">Action</option>
          </select>
        </div>
        <h3>Program Languages</h3>
        <div class="setting-item">
          <label>SysMLV2:</label>
          <select v-model="menuStore.programLang.sysmlv2">
            <option value="Version 2.0 Beta 2.2">Version 2.0 Beta 2.2</option>
          </select>
        </div>
        <div class="setting-item">
          <label>KerML:</label>
          <select v-model="menuStore.programLang.kerml">
            <option value="Version 1.0 Beta 2.2">Version 1.0 Beta 2.2</option>
          </select>
        </div>
      </div>
    </div>

    <!-- 传统菜单项 -->
    <div class="menu-items">
      <el-dropdown>
        <span class="menu-item">
          File ▼
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item @click="menuStore.showNewProjectDialog = true">New Project</el-dropdown-item>
            <el-dropdown-item @click="menuStore.uploadFolder()">Upload Folder</el-dropdown-item>
            <el-dropdown-item @click="historySolve().showHistoryProject()">History Project</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>

      <el-dropdown>
        <span class="menu-item">
          Run ▼
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item @click="menuStore.compileProject()">Compile Project</el-dropdown-item>
            <el-dropdown-item @click="menuStore.compileModel()">Compile Model</el-dropdown-item>
            <el-dropdown-item @click="menuStore.visualModel()">Visualize Model</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>

    <!-- github跳转按钮 -->
    <div class="github-container">
      <div class="github-button" @click="openGitHub">
        <svg
            viewBox="0 0 1024 1024"
            xmlns="http://www.w3.org/2000/svg"
            style="width: 24px; height: 24px; fill: #fff;"
        >
          <path d="M511.6 76.3C264.3 76.2 64 276.4 64 523.5 64 718.9 189.3 885 363.8 946c23.5 5.9 19.9-10.8 19.9-22.2v-77.5c-135.7 15.9-141.2-73.9-150.3-88.9C215 726 171.5 718 184.5 703c30.9-15.9 62.4 4 98.9 57.9 26.4 39.1 77.9 32.5 104 26 5.7-23.5 17.9-44.5 34.7-60.8-140.6-25.2-199.2-111-199.2-213 0-49.5 16.3-95 48.3-131.7-20.4-60.5 1.9-112.3 4.9-120 58.1-5.2 118.5 41.6 123.2 45.3 33-8.9 70.7-13.6 112.9-13.6 42.4 0 80.2 4.9 113.5 13.9 11.3-8.1 67.3-48.8 121.3-43.9 2.9 7.7 24.7 58.3 5.5 118 32.4 36.8 48.9 82.7 48.9 132.3 0 102.2-59 188-200.2 213 45.2 25.2 81.5 61 81.5 124.4 0 91.8-52.4 126.2-101.4 133.6 9.6 8.6 18.1 25.1 18.1 50.5v93.9c0 14.3 9.3 26.5 22.1 26.5C847.7 886 960 744.1 960 523.5 960 276.4 759.7 76.3 511.6 76.3z"/>
        </svg>
      </div>
    </div>
  </div>

  <!-- 项目列表弹窗 -->
  <el-dialog
      v-model="historySolve().historyDialogVisible"
      title="Projects List"
      width="50%"
      :body-style="{ maxHeight: '80vh', overflow: 'auto' }">
    <el-table
        :data="historySolve().historyList"
        highlight-current-row
        max-height="500"
        @current-change="handleHistoryChange"
        style="width: 100%">
      <el-table-column prop="projectName" label="projectName" width="240"/>
      <el-table-column prop="id" label="ID" width="240"/>
      <el-table-column prop="timestamp" label="timestamp" min-width="150" sortable>
        <template #default="{row}">
          {{ new Date(row.timestamp).toLocaleString() }}
        </template>
      </el-table-column>
    </el-table>
    <template #footer>
      <div class="dialog-footer">
        <div class="left-buttons">
          <el-button
              type="danger"
              :disabled="!historySolve().selectedHistoryId"
              @click="handleDeleteProject(historySolve().selectedHistoryId)">
            Delete
          </el-button>
        </div>
        <div class="right-buttons">
          <el-button @click="historySolve().historyDialogVisible = false">Cancel</el-button>
          <el-button
              type="primary"
              :disabled="!historySolve().selectedHistoryId"
              @click="historySolve().implyHistoryProject()">
            Open
          </el-button>
        </div>
      </div>
    </template>
  </el-dialog>
  <!-- 新建文件/文件夹弹窗 -->
  <el-dialog
    v-model="menuStore.createDialog.visible"
    :title="menuStore.createDialog.type === 'file' ? 'New File' : 'New Folder'"
    width="400px"
  >
    <el-input
      v-model="menuStore.createDialog.name"
      :placeholder="`Please input ${menuStore.createDialog.type === 'file' ? 'file' : 'folder'} name`"
      clearable
    />
    <!-- 文件后缀选择 -->
    <el-select
      v-if="menuStore.createDialog.type === 'file'"
      v-model="menuStore.createDialog.fileExtension"
      class="mt-2"
      placeholder="Select file extension(now is custom)"
      @change="menuStore.saveFileExtension"
    >
      <el-option label=".kerml" value="kerml" />
      <el-option label=".sysml" value="sysml" />
      <el-option label=".txt" value="txt" />
    </el-select>
    <template #footer>
      <el-button @click="menuStore.createDialog.visible = false">Cancel</el-button>
      <el-button
        type="primary"
        @click="menuStore.confirmCreate"
        :disabled="!menuStore.createDialog.name"
      >
        Confirm
      </el-button>
    </template>
  </el-dialog>
  <!-- 历史图片弹窗 -->
  <el-dialog
      v-model="menuStore.imageDialogVisible"
      title="History Diagram"
      width="70%"
      :body-style="{ maxHeight: '80vh', overflow: 'auto' }">
    <el-table
        :data="menuStore.imageList"
        highlight-current-row
        max-height="500"
        @current-change="handleImageChange"
        style="width: 100%">
      <el-table-column prop="id" label="id" width="240"/>
      <el-table-column prop="filePath" label="filePath" width="240"/>
      <el-table-column prop="struPath" label="struPath" width="240"/>
      <el-table-column prop="timestamp" label="timestamp" min-width="150" sortable>
        <template #default="{row}">
          {{ new Date(row.timestamp).toLocaleString() }}
        </template>
      </el-table-column>
    </el-table>
    <template #footer>
      <div class="dialog-footer">
        <div class="left-buttons">
          <el-button
              type="danger"
              :disabled="!menuStore.selectedImage"
              @click="handleDeleteImage(menuStore.selectedImage)">
            Delete
          </el-button>
        </div>
        <div class="right-buttons">
          <el-button @click="menuStore.imageDialogVisible = false">Cancel</el-button>
          <el-button
              type="primary"
              :disabled="!menuStore.selectedImage"
              @click="menuStore.confirmSelectImage()">
            Open
          </el-button>
        </div>
      </div>
    </template>
  </el-dialog>
  <!-- 新建项目弹窗 -->
  <el-dialog
    v-model="menuStore.showNewProjectDialog"
    title="New Project"
    width="500px"
  >
    <el-form label-width="120px">
      <el-form-item label="Project Name">
        <el-input v-model="newProjectName" placeholder="Please input project name"/>
      </el-form-item>
      <el-form-item label="Template">
        <el-select v-model="selectedTemplate" placeholder="Select template">
          <el-option label="Empty Project" value="1"/>
          <el-option label="Camera Project" value="2"/>
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="menuStore.showNewProjectDialog = false">Cancel</el-button>
      <el-button 
        type="primary"
        @click="createNewProject()"
        :disabled="!newProjectName"
      >
        Create
      </el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
@import "@/components/style/base.css";
.menu-bar {
  display: flex;
  align-items: center;
  background-color: var(--vt-c-black-mute);
  overflow: hidden;
}

.logo-container {
  position: relative;
  display: flex;
  align-items: center;
  padding: 4px 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.logo {
  height: 32px;
  width: 113px;
  cursor: pointer;
  transition: transform 0.2s;
  margin-right: 4px;
  overflow: hidden;
}

.logo-container:hover .logo,
.logo-container:hover .settings-hint{
  transform: scale(1.05);
}

.settings-hint {
  color: #fff;
  font-size: 18px;
  cursor: pointer;
  transition: transform 0.2s;
}

.settings-panel {
  position: fixed;
  left: 0;
  top: 40px;
  width: 250px;
  background: white;
  box-shadow: 2px 2px 10px rgba(0,0,0,0.2);
  padding: 15px;
  border-radius: 4px;
  z-index: 2000;
}

.setting-item {
  margin: 10px;
  display: flex;
  flex-direction: column;
}

.menu-items {
  display: flex;
  gap: 25px;
}

.menu-item {
  color: white;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 4px;
  transition: all 0.3s;
}

.menu-item:hover {
  background-color: var(--button-background-blue-1);
}

.github-container {
  margin-left: auto;
}

.github-button {
  padding: 8px 20px;
  border-radius: 20px;
  cursor: pointer;
  transition: background 0.3s;
  display: flex;
  align-items: center;
}

.dialog-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.left-buttons {
  display: flex;
  gap: 8px;
}

.right-buttons {
  display: flex;
  gap: 8px;
}

/* 文件后缀选择器样式 */
.mt-2 {
  margin-top: 12px;
  width: 100%;
}

.el-select {
  display: block;
}
</style>