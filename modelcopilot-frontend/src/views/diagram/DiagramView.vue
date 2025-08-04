<template>
  <div class="diagram-view">
    <div class="image-container">
      <!-- 顶部栏框 -->
      <div class="top-bar">
        <div class="top-bar-left">
          <button class="visualize-button" @click="menuStore.visualModel">Visualize</button>
          <!-- 下载按钮 -->
          <button title="Download" @click="downloadImage" class="download-button">
            <svg class="download-icon" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M12 2v12m0 0-3-3m3 3 3-3M3 15v4a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-4"
                    stroke-width="2"
                    stroke-linecap="round"
                    stroke-linejoin="round"/>
            </svg>
          </button>
          <!-- 视图类型 -->
          <select v-model="menuStore.viewType" class="view-type">
            <option 
              v-for="viewType in menuStore.sortedViewTypeList" 
              :key="viewType" 
              :value="viewType"
            >
              {{ viewType.charAt(0).toUpperCase() + viewType.slice(1) }}
            </option>
          </select>

        </div>
        <div class="top-bar-right">
          <div class="zoom-controls">
            <button title="Zoom Out" @click="zoomOut">-</button>
            <button title="Zoom In" @click="zoomIn">+</button>
            <div class="dropdown">
              <button class="dropdown-toggle" @click="diagramStore.toggleDropdown">
                {{ diagramStore.zoomLevel }}% <span class="arrow">▼</span>
              </button>
              <ul v-if="diagramStore.isDropdownOpen" class="dropdown-menu">
                <li>
                  <input
                    type="number"
                    v-model="diagramStore.customZoomInput"
                    @keydown.enter="setCustomZoomLevel"
                    min="10"
                    max="600"
                    step="10"
                    class="no-arrow"
                  />
                  <span>%</span>
                </li>
                <li v-for="option in diagramStore.zoomOptions"
                    :key="option"
                    @click="handlePresetZoom(option)"
                >
                  {{ option }}%
                </li>
              </ul>
            </div>
          </div>
          <!-- 清除图片按钮 -->
          <button 
            v-if="diagramStore.imageList.length > 0"
            class="clear-button" 
            title="Clear All Images" 
            @click="clearAllImages"
          >
            <svg class="clear-icon" viewBox="0 0 24 24" fill="none">
              <path d="M3 6h18M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0v14m4-14v14" 
                    stroke="currentColor" 
                    stroke-width="2" 
                    stroke-linecap="round" 
                    stroke-linejoin="round"/>
            </svg>
          </button>
          <!-- 历史记录按钮 -->
          <button class="history-button" title="History Image" @click="menuStore.takeDiagrams">
            <svg class="history-icon" viewBox="0 0 24 24" fill="none">
              <circle cx="12" cy="12" r="9" stroke="currentColor" stroke-width="2"/>
              <path d="M12 6v6l4 2" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            </svg>
          </button>
<!--          <button class="menu-button">-->
<!--            <svg class="menu-icon" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">-->
<!--              <circle cx="12" cy="5" r="2"/>-->
<!--              <circle cx="12" cy="12" r="2"/>-->
<!--              <circle cx="12" cy="19" r="2"/>-->
<!--            </svg>-->
<!--          </button>-->
        </div>
      </div>
      <!-- 图片展示 -->
      <div v-if="diagramStore.imageList.length > 0" class="view-type-tip">
        View: 
        <span :class="'view-type-tag ' + (currentViewTypeClass)">
          {{ currentViewTypeLabel }}
        </span>
      </div>
      <div
        class="image-display"
        ref="imageDisplay"
        @mousedown="startDrag"
        @mousemove="onDrag"
        @mouseup="diagramStore.stopDrag"
        @mouseleave="diagramStore.stopDrag"
      >
        <img
          v-if="diagramStore.svgData != ''"
          :src="diagramStore.safeSVGData"
          :style="{
            width: `${diagramStore.scaledWidth}px`,
            height: `${diagramStore.scaledHeight}px`,
            left: `${diagramStore.imageOffset.x}px`,
            top: `${diagramStore.imageOffset.y}px`,
          }"
          alt="SVG Image"
          ref="image"
          @load="onImageLoad"
          draggable="false"
        />
        <div v-else class="empty-tip">Wait for visualization.</div>
      </div>
      <!-- 新增导航按钮 -->
      <div class="navigation-controls"
           v-if="diagramStore.imageList.length > 1"
           @mouseenter="isNavVisible = true"
           @mouseleave="isNavVisible = false">
        <button
            class="nav-button prev"
            @click="diagramStore.previousImage"
            :disabled="diagramStore.currentIndex === 0"
        >
          ◀
        </button>
        <div class="counter" @click="showImageList = !showImageList">
          {{ diagramStore.currentIndex + 1 }} / {{ diagramStore.imageList.length }}
        </div>
        <button
            class="nav-button next"
            @click="diagramStore.nextImage"
            :disabled="diagramStore.currentIndex === diagramStore.imageList.length - 1"
        >
          ▶
        </button>
      </div>
      
      <!-- 图片列表弹窗 -->
      <div v-if="showImageList && diagramStore.imageList.length > 1" class="image-list-overlay" @click="showImageList = false">
        <div class="image-list-modal" @click.stop>
          <div class="image-list-header">
            <h3>Image List</h3>
            <button class="close-btn" @click="showImageList = false">×</button>
          </div>
          <div class="image-list-content">
            <div 
              v-for="(image, index) in diagramStore.imageList" 
              :key="image.id"
              class="image-list-item"
              :class="{ active: index === diagramStore.currentIndex }"
              @click="selectImage(index)"
            >
              <div class="image-thumbnail">
                <img 
                  :src="processSVG(image.svgData)" 
                  alt="Thumbnail"
                  draggable="false"
                />
              </div>
              <div class="image-info">
                <div class="image-title">Image {{ index + 1 }}</div>
                <div class="image-path">{{ image.filePath.split('/').at(image.filePath.split('/').length-1) || 'None' }}</div>
                <div class="image-path">{{ image.viewType || 'None' }}</div>
                <!--div class="image-time">{{ new Date(image.timestamp).toLocaleString() }}</div-->
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from 'vue';
import { ElMessageBox, ElMessage } from 'element-plus';
import {diagramSolve} from '@/views/diagram/DiagramSolve'
import { menuSolve } from '@/views/menu/MenuSolve'

const diagramStore = diagramSolve();
const menuStore = menuSolve();
const isNavVisible = ref(false);
const showImageList = ref(false);

// Refs
const imageDisplay = ref<HTMLElement | null>(null)
const image = ref<HTMLImageElement | null>(null)

// 监听 safeSVGData 的变化
watch(
    () => diagramStore.safeSVGData,
    () => {
      if (image.value) {
        image.value.src = diagramStore.safeSVGData;
      }
    }
);

// 确保imageDisplay有效，防止引用空值
const handlePresetZoom = (option: number) => {
  console.log('Preset zoom clicked:', option)
  if (imageDisplay.value) {
    diagramStore.setZoomLevel(option, imageDisplay.value)
    diagramStore.toggleDropdown() // 关闭下拉菜单
  }
}

// 计算属性
const isImageOverflowing = computed(() => {
  if (imageDisplay.value && image.value) {
    const containerWidth = imageDisplay.value.clientWidth
    const containerHeight = imageDisplay.value.clientHeight
    return diagramStore.scaledWidth > containerWidth || diagramStore.scaledHeight > containerHeight
  }
  return false
})

const currentViewTypeLabel = computed(() => {
  const img = diagramStore.imageList[diagramStore.currentIndex] || {};
  if (!img.viewType) return 'Unknown';
  switch (img.viewType) {
    case 'general': return 'General';
    case 'state': return 'State';
    case 'action': return 'Action';
    case 'structure': return 'Structure';
    default: return img.viewType.charAt(0).toUpperCase() + img.viewType.slice(1);
  }
});
const currentViewTypeClass = computed(() => {
  const img = diagramStore.imageList[diagramStore.currentIndex] || {};
  switch (img.viewType) {
    case 'general': return 'tag-general';
    case 'state': return 'tag-state';
    case 'action': return 'tag-action';
    case 'structure': return 'tag-structure';
    default: return 'tag-other';
  }
});

// 方法
const downloadImage = () => {
  const img = image.value
  if (img) {
    const url = img.src
    const a = document.createElement('a')
    a.href = url
    a.download = 'downloaded-image.svg'
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
  }
}

const onImageLoad = (event: Event) => {
  const img = event.target as HTMLImageElement
  diagramStore.setOriginalSize(img.naturalWidth, img.naturalHeight)
  diagramStore.resetView()
}

const setCustomZoomLevel = () => {
  console.log('Custom zoom input:', diagramStore.customZoomInput)
  const newZoom = parseInt(diagramStore.customZoomInput, 10)
  if (!isNaN(newZoom)) {
    diagramStore.zoomTo(newZoom, imageDisplay.value)
    diagramStore.customZoomInput = ''
  }
}

// 缩放方法
const zoomIn = () => diagramStore.zoomTo(diagramStore.zoomLevel + 10, imageDisplay.value)
const zoomOut = () => diagramStore.zoomTo(diagramStore.zoomLevel - 10, imageDisplay.value)

// 拖动处理
const startDrag = (e: MouseEvent) => {
  if (isImageOverflowing.value) {
    diagramStore.startDrag(e, diagramStore.imageOffset)
  }
}

const onDrag = (e: MouseEvent) => {
  if (!diagramStore.isDragging || !imageDisplay.value) return
  diagramStore.updateDragPosition(e, imageDisplay.value)
}

// 选择图片方法
const selectImage = (index: number) => {
  diagramStore.selectImageByIndex(index)
  showImageList.value = false
}

// SVG处理函数
const processSVG = (svgString: string) => {
  const cleanedSVG = svgString
    .replace(/[\u00A0-\u2666]/g, c => '&#' + c.charCodeAt(0) + ';');
  return `data:image/svg+xml;charset=utf-8,${encodeURIComponent(cleanedSVG)}`;
}

// 清除所有图片
const clearAllImages = async () => {
  try {
    // 确认对话框
    const confirmed = await ElMessageBox.confirm(
      'Are you sure to clear all images?',
      'Clear Images',
      {
        confirmButtonText: 'Clear',
        cancelButtonText: 'Cancel',
        type: 'warning'
      }
    )
    
    if (confirmed) {
      // 清除DiagramSolve中的图片列表
      diagramStore.clearAllImages()
      // 显示成功消息
      ElMessage.success('All images cleared successfully')
    }
  } catch (error) {
    // 用户取消操作
    console.log('Clear operation cancelled')
  }
}

// 监听容器大小变化
onMounted(() => {
  // 确保在图片加载完成后获取尺寸
  if (image.value) {
    image.value.onload = onImageLoad;
  }
});

onMounted(() => {
  if (imageDisplay.value) {
    diagramStore.initContainer(imageDisplay.value)
  }
})

onUnmounted(() => {
  diagramStore.disposeContainer()
})

// 切换类型自动可视化更新
watch(() => menuStore.viewType, async (newValue, oldValue) => {
  if (newValue !== oldValue) {
    if (await menuSolve().getCurrentFile()) await menuStore.visualModel()
    else {
      ElMessage.warning('Switching the view type after opening the target file can automatically visualized!')
      menuSolve().addOutput('warning', 'Switching the view type after opening the target file can automatically visualized.')
    }
  }
})

</script>

<style scoped>

@import "@/components/style/base.css";

.navigation-controls {
  position: absolute;
  bottom: 10%;
  height: 6vh; /* 基于视口高度 */
  min-height: 40px; /* 最小高度保障 */
  padding: 0 16px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 8px;
  align-items: center;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(2px);
  border-radius: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  z-index: 1000;
  opacity: 0.2;  /* 默认透明度 */
  transition: opacity 0.3s ease, transform 0.2s ease;
  cursor: default;


}

.navigation-controls:hover {
  opacity: 1 ; /* 强制完全不透明 */
}



.nav-button {
  border: none;
  background: none;
  cursor: pointer;
  font-size: 1rem;
  padding: 0.5rem;
  color: #333;
  transition: all 0.2s;
}

.nav-button:hover:not(:disabled) {
  transform: scale(1.2);
}

.nav-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.counter {
  font-size: 0.9rem;
  min-width: 60px;
  text-align: center;
}

.diagram-view {
  position: relative;
  display: inline-flex;
  min-width: 100%;
  height: 100%;
}

.image-container {
  position: relative;
  display: inline-flex;
  min-width: 100%;
  flex-direction: column;
}

.top-bar {
  position: sticky;
  left: 0;
  width: max-content;
  min-width: 100%;
  background-color: var(--topbar-background-grey-1);
  color: var(--topbar-text-white);
  height: 32px;
  padding: 0 12px;
  gap: 6px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  z-index: 1000;
}

/* 统一top bar的图标颜色，以下svg与circle定义了下载与menu图标的填充色 */
.top-bar svg {
  fill: var(--button-background-grey-1);
  stroke: var(--button-icon-white);
}

.top-bar circle {
  fill: var(--button-icon-white);
}

.top-bar-left {
  display: flex;
  flex-shrink: 0;
  gap: 6px;
}

.top-bar-right {
  display: flex;
  flex-shrink: 0;
  gap: 6px;
}

/* Visualize按钮样式 */
.visualize-button {
  background-color: var(--button-background-blue-1);
  color: var(--button-text-white);
  font-weight: bold;
  font-size: 14px;
  border: none;
  height: 28px;
  margin-right: auto;
  cursor: pointer;
  border-radius: 5px;
}

.visualize-button:hover {
  background-color: var(--button-background-blue-2);
}

.menu-button {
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

.menu-button:hover {
  background-color: var(--button-background-grey-2);
}

.menu-icon {
  width: 18px;
  height: 18px;
  color: var(--button-icon-white);
}

.download-button {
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

.download-button:hover {
  background-color: var(--button-background-grey-2);
}

.download-icon {
  width: 18px;
  height: 18px;
  color: var(--button-icon-white);
}

.view-type {
  border: none;
  background: none;
  color: var(--button-text-white);
  font-size: 14px;
}

.view-type option {
  color: var(--vt-c-black)
}

.history-button {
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

.history-icon {
  width: 18px;
  height: 18px;
  color: var(--button-icon-white);
}

.history-button:hover {
  background-color: var(--button-background-grey-2);
}

.clear-button {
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

.clear-button:hover {
  background-color: var(--button-background-grey-2);
}

.clear-icon {
  width: 18px;
  height: 18px;
  color: var(--button-icon-white);
}

.zoom-controls {
  display: flex;
  align-items: center;
  gap: 6px;
  height: 31px;
}

.zoom-controls button {
  border: none;
  background-color: var(--button-background-grey-1);
  color: var(--button-icon-white);
  cursor: pointer;
  width: 31px;
  height: 31px;
  padding: 0;
  margin: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  line-height: 1;
  border-radius: 4px;
}

.zoom-controls button:hover {
  background-color: var(--button-background-grey-2);
  color: var(--button-icon-white);
  font-size: 16px;
}

.dropdown {
  position: relative;
  display: inline-block;
}

.arrow {
  font-size: 10px;
  margin-left: 4px;
}

/* 隐藏输入框内的上下箭头 */
.no-arrow {
  -moz-appearance: textfield; /* Firefox */
  appearance: none; /* Safari、Chrome 和其他浏览器 */
}

.no-arrow::-webkit-outer-spin-button,
.no-arrow::-webkit-inner-spin-button {
  -webkit-appearance: none; /* 隐藏 Chrome 和 Safari 的箭头 */
  margin: 0;
}

.no-arrow::-moz-range-thumb {
  -moz-appearance: none; /* 隐藏 Firefox 的箭头 */
}

.dropdown-toggle {
  height: 31px;
  padding: 0 12px;
  min-width: 80px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border: none;
  color: white;

}

.dropdown-menu {
  position: absolute;
  top: 100%;
  right: 0;
  background-color: var(--dropdown-menu-li-background-white-1);
  border: 1px solid var(--dropdown-menu-border-white);
  border-radius: 4px;
  list-style: none;
  padding: 0;
  margin: 0;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  z-index: 1001;
  min-width: 150px;
  max-width: 100%; /* 确保下拉菜单宽度不超过容器宽度 */
}

.dropdown-menu li {
  padding: 8px 12px;
  font-size: 16px;
  cursor: pointer;
  color: var(--dropdown-menu-li-text-grey);
}

.dropdown-menu li:hover {
  background-color: var(--dropdown-menu-li-background-white-2);
}

.dropdown-menu li input {
  width: calc(100% - 20px);
  padding: 5px;
  border: 1px solid var(--dropdown-menu-li-input-border-white);
  border-radius: 4px;
  text-align: left;
  color: var(--dropdown-menu-li-input-cursor-black);
  outline: none;
}

.image-display {
  flex: 1;
  overflow: auto;
  /* 隐藏滚动条 */
  scrollbar-width: none; /* Firefox */
  -ms-overflow-style: none; /* IE/Edge */

  min-width: fit-content;
  position: relative;
  cursor: grab;
  background-color: var(--diagram-background-white-1);
  padding: 20px;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
}

.image-display::-webkit-scrollbar {
  display: none; /* Chrome/Safari/Opera */
}

.image-display img {
  position: absolute;
  transition: transform 0.2s ease;
  transform-origin: 0 0;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.2); /* 图片阴影 */
}

.empty-tip {
  padding: 20px;
  text-align: left;
  color: var(--el-text-color-secondary);
  font-size: 16px;
}

.view-type-tip {
  text-align: center;
  margin-bottom: 8px;
  font-size: 16px;
  font-weight: 500;
  color: #333;
}
.view-type-tag {
  display: inline-block;
  padding: 2px 12px;
  border-radius: 12px;
  margin-left: 6px;
  font-weight: bold;
  font-size: 15px;
}
.tag-general {
  background: #e6f0ff;
  color: #409eff;
}
.tag-state {
  background: #e6ffe6;
  color: #67c23a;
}
.tag-action {
  background: #fff7e6;
  color: #e6a23c;
}
.tag-structure {
  background: #ffeae6;
  color: #e6553c;
}
.tag-other {
  background: #f0f0f0;
  color: #909399;
}

/* 图片列表弹窗样式 */
.image-list-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  z-index: 2000;
  display: flex;
  justify-content: center;
  align-items: center;
}

.image-list-modal {
  background: white;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
  max-width: 80%;
  max-height: 80%;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.image-list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #e4e7ed;
  background: #f5f7fa;
}

.image-list-header h3 {
  margin: 0;
  color: #303133;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #909399;
  padding: 0;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.close-btn:hover {
  color: #f56c6c;
}

.image-list-content {
  padding: 20px;
  overflow-y: auto;
  max-height: 60vh;
}

.image-list-item {
  display: flex;
  align-items: center;
  padding: 12px;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  margin-bottom: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.image-list-item:hover {
  border-color: #409eff;
  background: #f0f9ff;
}

.image-list-item.active {
  border-color: #409eff;
  background: #e6f7ff;
}

.image-thumbnail {
  width: 80px;
  height: 60px;
  margin-right: 12px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
}

.image-thumbnail img {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
}

.image-info {
  flex: 1;
}

.image-title {
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.image-path {
  font-size: 12px;
  color: #606266;
  margin-bottom: 2px;
  word-break: break-all;
}

.image-time {
  font-size: 12px;
  color: #909399;
}

/* 让计数器可点击 */
.counter {
  cursor: pointer;
  user-select: none;
  transition: all 0.2s;
}

.counter:hover {
  color: #409eff;
  transform: scale(1.05);
}
</style>