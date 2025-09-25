<script setup lang="ts">
import { menuSolve } from '@/views/menu/MenuSolve'
import { ElDropdown, ElDropdownMenu, ElDropdownItem, ElFormItem, ElOption, ElMessage, ElIcon, ElMessageBox } from 'element-plus'
import { onMounted, onBeforeUnmount, ref, watch, nextTick } from 'vue'
import { historySolve } from "@/components/history/HistorySolve";
import {fileSolve, toViewType} from "@/components/file/FileSolve";
import { userSolve } from '@/views/login/UserInfo'
import { sendFeedback as apiSendFeedback } from '@/views/menu/api'

// 定义表格行的类型
interface TableRow {
  id: string;
  [key: string]: any;
}

const menuStore = menuSolve()
const settingsPanelRef = ref<HTMLElement>()
const logoContainerRef = ref<HTMLElement>()

const feedbackDialogVisible = ref(false)
const feedbackText = ref('')
const feedbackEmail = ref('')
const feedbackImage = ref<File | null>(null)
const feedbackImageUrl = ref('')
const feedbackFileInput = ref<HTMLInputElement | null>(null)
const feedbackEmailInput = ref<HTMLInputElement | null>(null)
const newProjectNameInput = ref<HTMLInputElement | null>(null)
const renameItemInput = ref<HTMLInputElement | null>(null)
const renameProjectInput = ref<HTMLInputElement | null>(null)
const newItemInput = ref<HTMLInputElement | null>(null)

// 邮箱和内容长度限制
const MAX_EMAIL_LENGTH = 30
const MAX_CONTENT_LENGTH = 300

const userStore = userSolve()
const userId = userStore.userInfo?.id || ''

function handleFeedbackImageChange(e: Event) {
  const files = (e.target as HTMLInputElement).files
  if (files && files[0]) {
    if (files[0].size > 10 * 1024 * 1024) {
      ElMessage.warning('The size of picture cannot be bigger than 10MB!')
      feedbackImage.value = null
      feedbackImageUrl.value = ''
      return
    }
    feedbackImage.value = files[0]
    feedbackImageUrl.value = URL.createObjectURL(files[0])
  }
}

// 清除图片功能
function clearFeedbackImage() {
  feedbackImage.value = null
  feedbackImageUrl.value = ''
  if (feedbackFileInput.value) {
    feedbackFileInput.value.value = ''
  }
}

async function submitFeedback() {
  // 验证邮箱长度
  if (feedbackEmail.value.length > MAX_EMAIL_LENGTH) {
    ElMessage.warning(`Email length cannot exceed ${MAX_EMAIL_LENGTH} characters!`)
    return
  }
  
  // 验证内容长度
  if (feedbackText.value.length > MAX_CONTENT_LENGTH) {
    ElMessage.warning(`Content length cannot exceed ${MAX_CONTENT_LENGTH} characters!`)
    return
  }
  
  // 必须有图片或文字
  if (!feedbackText.value && !feedbackImage.value) {
    ElMessage.warning('Please provide feedback text or upload an image!')
    return
  }
  // 必须有邮箱
  if (!feedbackEmail.value) {
    ElMessage.warning('Please provide your email!')
    return
  }
  const formData = new FormData();
  formData.append('email', feedbackEmail.value)
  formData.append('text', feedbackText.value)
  if (feedbackImage.value) {
    formData.append('image', feedbackImage.value)
  }
  let hasError = false
  try {
    const message = (await apiSendFeedback(formData)).message
    if (message) menuSolve().addOutput('error', message)
  } catch (error) {
    menuSolve().addOutput('error', menuSolve().formatError(error))
    hasError = true
  }
  if (!hasError) menuSolve().addOutput('success', `Sending feedback successfully.`)
  feedbackDialogVisible.value = false
  feedbackText.value = ''
  feedbackEmail.value = ''
  feedbackImage.value = null
  feedbackImageUrl.value = ''
  if (feedbackFileInput.value) {
    feedbackFileInput.value.value = ''
  }
}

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

// 添加弹窗打开事件处理函数
const handleFeedbackDialogOpened = () => {
  nextTick(() => {
    if (feedbackEmailInput.value) {
      feedbackEmailInput.value.focus()
    }
  })
}

const handleNewProjectDialogOpened = () => {
  nextTick(() => {
    if (newProjectNameInput.value) {
      newProjectNameInput.value.focus()
    }
  })
}

const handleCreateItemDialogOpened = () => {
  nextTick(() => {
    if (newItemInput.value) {
      newItemInput.value.focus()
    }
  })
}

const handleRenameItemDialogOpened = () => {
  nextTick(() => {
    if (renameItemInput.value) {
      renameItemInput.value.focus()
    }
  })
}

const handleRenameProjectDialogOpened = () => {
  nextTick(() => {
    if (renameProjectInput.value) {
      renameProjectInput.value.focus()
    }
  })
}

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

// 处理图片选择变化
const handleImageChange = (val: TableRow | null) => {
  if (val) {
    menuStore.selectedImage = val.id;
  }
}

// 关闭当前项目
const closeCurrentProject = async () => {
  if (!fileSolve().currentProject) {
    ElMessage.warning('No project is currently open.')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      'Are you sure to close the current project? All unsaved changes will be lost.',
      'Close Project',
      { 
        type: 'warning', 
        confirmButtonText: 'Close', 
        cancelButtonText: 'Cancel',
        confirmButtonClass: 'el-button--danger'
      }
    )
    
    // 关闭项目
    await menuStore.closeCurrentProject()
    ElMessage.success('Project closed successfully.')
    
  } catch (error) {
    // 用户取消关闭，不做任何操作
    console.log('Close project cancelled by user')
  }
}
</script>

<template>
  <div class="menu-bar">
    <!-- 左侧logo和设置栏 -->
    <div class="logo-container" ref="logoContainerRef">
      <!-- logo和设置栏 -->
      <img
        :src=menuStore.logoUrl
        class="logo"
        @click="menuStore.showSettings = !menuStore.showSettings"
        draggable="false"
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
            <option 
              v-for="viewType in menuStore.sortedViewTypeList" 
              :key="viewType" 
              :value="toViewType(viewType)"
            >
              {{ viewType.charAt(0).toUpperCase() + viewType.slice(1) }}
            </option>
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
            <el-dropdown-item @click="historySolve().showHistoryProject()">Project List</el-dropdown-item>
            <el-dropdown-item @click="closeCurrentProject()" :disabled="!fileSolve().currentProject">Close Project</el-dropdown-item>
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

    <!-- github和反馈按钮横向排列 -->
    <div class="icon-row">
      <!-- 反馈按钮 -->
      <div class="feedback-button" @click="feedbackDialogVisible = true" title="Feedback">
        <svg t="1753194563664" class="icon" viewBox="0 0 1040 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="1595" width="20" height="20"><path d="M991.033168 399.828244c-14.744819 0-26.786063 11.707646-26.786063 26.199709l0 466.932572c0 29.103852-23.961738 52.642964-53.56701 52.642964L107.280352 945.603489c-29.613458 0-53.56701-23.539112-53.56701-52.642964l0-761.800299c0-29.101805 23.953551-52.648081 53.56701-52.648081l517.372358 0c14.744819 0 26.786063-11.835559 26.786063-26.322505 0-14.609743-12.041244-26.322505-26.786063-26.322505L101.874225 25.867134c-56.145741 0-101.609189 44.680619-101.609189 99.977016l0 772.310677c0 55.180763 45.463448 99.977016 101.729939 99.977016l814.090223 0c56.148811 0 101.729939-44.678572 101.729939-99.977016L1017.815137 426.028976C1017.694387 411.536914 1005.773893 399.828244 991.033168 399.828244L991.033168 399.828244 991.033168 399.828244 991.033168 399.828244zM493.313406 736.953402l509.387499-500.621858c30.224372-29.702486 27.52489-81.020268-6.260587-114.107851l-48.16293-47.334052c-33.665751-33.205263-85.884043-35.863812-116.106368-6.161327L322.780451 569.476039 493.313406 736.953402 493.313406 736.953402 493.313406 736.953402zM870.13261 106.163925c11.55415-11.349489 31.332612-10.264784 44.112684 2.292206l48.160883 47.330982c12.778024 12.682857 13.762445 32.004925 2.333138 43.355437l-56.517201 55.544037-93.869924-93.578282L870.13261 106.163925 870.13261 106.163925 870.13261 106.163925zM868.044042 293.931403 489.382886 666.073074l-94.480838-92.853781L774.420735 200.228277 868.044042 293.931403 868.044042 293.931403 868.044042 293.931403 868.044042 293.931403zM322.534857 570.31822l-52.335972 188.611705c-2.341325 8.213056 0.12075 16.905018 6.142907 23.065322 6.142907 5.912663 14.985296 8.330736 23.462365 6.03546l191.794188-51.440579-39.199791-38.636972-124.703163 33.44881 34.032094-122.441657L322.534857 570.31822 322.534857 570.31822 322.534857 570.31822zM322.534857 570.31822" p-id="1596" fill="#ffffff"></path></svg>
      </div>
      <!-- github跳转按钮 -->
      <div class="github-button" @click="openGitHub" title="Github">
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

  <!-- 反馈弹窗 -->
  <el-dialog v-model="feedbackDialogVisible" title="User Feedback" width="400px" @opened="handleFeedbackDialogOpened">
    <el-form label-width="80px">
      <el-form-item label="email">
        <el-input 
          ref="feedbackEmailInput"
          v-model="feedbackEmail" 
          placeholder="Please input email" 
          required 
          :maxlength="MAX_EMAIL_LENGTH"
          show-word-limit
        />
      </el-form-item>
      <el-form-item label="content">
        <el-input 
          v-model="feedbackText" 
          type="textarea" 
          :rows="4" 
          placeholder="Please input feedback content" 
          required 
          :maxlength="MAX_CONTENT_LENGTH"
          show-word-limit
        />
      </el-form-item>
      <el-form-item label="diagram">
        <input type="file" ref="feedbackFileInput" @change="handleFeedbackImageChange" />
        <img v-if="feedbackImageUrl" :src="feedbackImageUrl" alt="Preview" style="max-width:100%;margin-top:8px;" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="feedbackDialogVisible = false">Cancel</el-button>
      <el-button type="primary" @click="submitFeedback">Submit</el-button>
    </template>
  </el-dialog>
  <!-- 项目列表弹窗 -->
  <el-dialog
      v-model="historySolve().historyDialogVisible"
      title="Projects List"
      width="fit-content"
      :style="{ maxWidth: '50vw' }"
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
    @opened="handleCreateItemDialogOpened"
  >
    <el-input
      ref="newItemInput"
      v-model="menuStore.createDialog.name"
      :placeholder="`Please input ${menuStore.createDialog.type === 'file' ? 'file' : 'folder'} name`"
      clearable
      @keyup.enter="menuStore.confirmCreate"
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
      width="fit-content"
      :style="{ maxWidth: '70vw' }"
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
      <el-table-column prop="viewType" label="viewType" width="100"/>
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
    @opened="handleNewProjectDialogOpened"
  >
    <el-form label-width="120px">
      <el-form-item label="Project Name">
        <el-input
        ref="newProjectNameInput"
        v-model="newProjectName" 
        placeholder="Please input project name" 
        @keyup.enter="createNewProject"
        />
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
  <!-- 重命名文件/文件夹弹窗 -->
  <el-dialog
      v-model="menuStore.renameDialog.visible"
      :title="menuStore.renameDialog.type === 'file' ? 'Rename File' : 'Rename Folder'"
      width="400px"
      @opened="handleRenameItemDialogOpened"
  >
    <el-input
        ref="renameItemInput"
        v-model="menuStore.renameDialog.name"
        :placeholder="`Please input new name`"
        clearable
        @keyup.enter="fileSolve().renameItem()"
    />
    <!-- 文件后缀选择 -->
    <el-select
        v-if="menuStore.renameDialog.type === 'file'"
        v-model="menuStore.renameDialog.fileExtension"
        class="mt-2"
        placeholder="Select file extension"
    >
      <el-option label=".kerml" value="kerml" />
      <el-option label=".sysml" value="sysml" />
      <el-option label=".txt" value="txt" />
    </el-select>
    <template #footer>
      <el-button @click="menuStore.renameDialog.visible = false">Cancel</el-button>
      <el-button
          type="primary"
          @click="fileSolve().renameItem()"
          :disabled="!menuStore.renameDialog.name"
      >
        Confirm
      </el-button>
    </template>
  </el-dialog>
  <!-- 重命名项目弹窗 -->
  <el-dialog
    v-model="menuStore.renameProjectDialog.visible"
    title="Rename Project"
    width="400px"
    @opened="handleRenameProjectDialogOpened"
  >
    <el-form label-width="100px">
      <el-form-item label="Current Name">
        <el-input
          v-model="menuStore.renameProjectDialog.projectName"
          disabled
          placeholder="Current project name"
        />
      </el-form-item>
      <el-form-item label="New Name">
        <el-input
            ref="renameProjectInput"
          v-model="menuStore.renameProjectDialog.newName"
          placeholder="Please input new project name"
          clearable
          @keyup.enter="menuStore.confirmRenameProject"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="menuStore.renameProjectDialog.visible = false">Cancel</el-button>
      <el-button
        type="primary"
        @click="menuStore.confirmRenameProject"
        :disabled="!menuStore.renameProjectDialog.newName || menuStore.renameProjectDialog.newName.trim() === ''"
      >
        Confirm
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

.icon-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-left: auto;
}
.feedback-button {
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background 0.2s;
  transform: translateY(10%);
}
.github-button {
  border-radius: 20px;
  padding: 8px 20px;
  cursor: pointer;
  transition: background 0.2s;
  display: flex;
  align-items: center;
  background: transparent;
}
</style>