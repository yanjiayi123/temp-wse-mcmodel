<script setup lang="ts">
import { menuSolve } from './MenuSolve'
import { ElDropdown, ElDropdownMenu, ElDropdownItem } from 'element-plus'

const menuStore = menuSolve()

</script>

<template>
  <div class="menu-bar">
    <!-- 左侧logo和设置栏 -->
    <div class="logo-container">
      <img 
        :src=menuStore.logoUrl
        class="logo" 
        @click="menuStore.showSettings = !menuStore.showSettings"
      />
      <div v-if="menuStore.showSettings" class="settings-panel">
        <h3>Settings</h3>
        <div class="setting-item">
          <label>Theme Color:</label>
          <select @change="menuStore.setThemeColor($event.target.value)">
            <option value="dark">Dark</option>
            <option value="light">Light</option>
          </select>
        </div>
        <div class="setting-item">
          <label>Language:</label>
          <select @change="menuStore.setLanguage($event.target.value)">
            <option value="sysmlv2">SysML V2</option>
            <option value="kerml">KerML</option>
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
            <el-dropdown-item @click="menuStore.uploadFile()">Upload File</el-dropdown-item>
            <el-dropdown-item @click="menuStore.uploadFolder()">Upload Folder</el-dropdown-item>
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

    <!-- 测试用的Test按钮 -->
    <div class="test-container">
      <div class="test-button" @click="menuStore.menuTest()">Test</div>
    </div>
  </div>

  <!-- 历史项目弹窗 -->
  <el-dialog
      v-model="menuStore.historyDialogVisible"
      title="History Project(overwrite saving)"
      width="60%">
    <el-table
        :data="menuStore.historyList"
        highlight-current-row
        @current-change="val => menuStore.selectedHistoryId = val?.id"
        style="width: 100%">
      <el-table-column prop="projectName" label="projectName" width="180"/>
      <el-table-column prop="id" label="ID" width="240"/>
      <el-table-column prop="timestamp" label="timestamp" sortable>
        <template #default="{row}">
          {{ new Date(row.timestamp).toLocaleString() }}
        </template>
      </el-table-column>
    </el-table>
    <template #footer>
      <el-button @click="menuStore.historyDialogVisible = false">Cancel</el-button>
      <el-button
          type="primary"
          :disabled="!menuStore.selectedHistoryId"
          @click="menuStore.implyHistory()">
        Imply
      </el-button>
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
      width="60%">
    <el-table
        :data="menuStore.imageList"
        highlight-current-row
        @current-change="val => menuStore.selectedImage = { timestamp: val?.timestamp, path: val?.path }"
        style="width: 100%">
      <el-table-column prop="path" label="path" width="240"/>
      <el-table-column prop="timestamp" label="timestamp" sortable>
        <template #default="{row}">
          {{ new Date(row.timestamp).toLocaleString() }}
        </template>
      </el-table-column>
    </el-table>
    <template #footer>
      <el-button @click="menuStore.imageDialogVisible = false">Cancel</el-button>
      <el-button
          type="primary"
          :disabled="!menuStore.selectedImage.path"
          @click="menuStore.confirmSelectImage()">
        Imply
      </el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
@import "@/components/style/base.css";
.menu-bar {
  --menu-primary: #388E3C;
  --menu-secondary: #2E7D32;
  --menu-bg: #333333;
  
  display: flex;
  align-items: center;
  background-color: var(--vt-c-black-mute);
}

.logo-container {
  position: relative;
  display: flex;
  align-items: center;
}

.logo {
  height: 32px;
  width: 113px;
  cursor: pointer;
  transition: transform 0.2s;
  margin-right: 20px;
  margin-left: 20px;
}

.logo:hover {
  transform: scale(1.1);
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
  align-items: center;
  justify-content: space-between;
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
  background-color: var(--button-background-green-1);
}

.test-container {
  margin-left: auto;
}

.test-button {
  background-color: var(--button-background-green-2);
  color: var(--button-text-white);
  padding: 8px 20px;
  border-radius: 20px;
  cursor: pointer;
  transition: background 0.3s;
}

.test-button:hover {
  background-color: var(--button-background-green-1);
}

/* 原有弹窗样式保持不变... */
</style>