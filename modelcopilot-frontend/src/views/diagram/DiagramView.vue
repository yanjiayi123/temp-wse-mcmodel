<template>
  <div class="diagram-view">
    <!-- 图片展示区域 -->
    <div class="image-container">
      <!-- 顶部栏框 -->
      <div class="top-bar">
        <div class="top-bar-left">
          <button class="visualize-button">Visualize</button>
          <!-- 下载按钮 -->
          <button @click="downloadImage" class="download-button">
            <svg class="download-icon" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M12 2v12m0 0-3-3m3 3 3-3M3 15v4a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-4"
                    stroke-width="2"
                    stroke-linecap="round"
                    stroke-linejoin="round"/>
            </svg>
          </button>
        </div>
        <div class="top-bar-right">
          <div class="zoom-controls">
            <button @click="zoomOut">-</button>
            <button @click="zoomIn">+</button>
            <div class="dropdown">
              <button class="dropdown-toggle" @click="toggleDropdown">
                {{ zoomLevel }}% <span class="arrow">▼</span>
              </button>
              <ul v-if="isDropdownOpen" class="dropdown-menu">
                <li>
                  <input
                    type="number"
                    v-model="customZoomInput"
                    @keydown.enter="setCustomZoomLevel"
                    min="10"
                    max="500"
                    step="10"
                    class="no-arrow"
                  />
                  <span>%</span>
                </li>
                <li v-for="option in zoomOptions" :key="option" @click="setZoomLevel(option)">
                  {{ option }}%
                </li>
              </ul>
            </div>
          </div>
          <button class="menu-button">
            <svg class="menu-icon" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <circle cx="12" cy="5" r="2"/>
              <circle cx="12" cy="12" r="2"/>
              <circle cx="12" cy="19" r="2"/>
            </svg>
          </button>
        </div>
      </div>
      <!-- 图片展示 -->
      <div
        class="image-display"
        ref="imageDisplay"
        @mousedown="startDrag"
        @mousemove="onDrag"
        @mouseup="stopDrag"
        @mouseleave="stopDrag"
      >
        <img
          :src="imageUrl"
          :style="{
            width: `${scaledWidth}px`,
            height: `${scaledHeight}px`,
            left: `${imageOffset.x}px`,
            top: `${imageOffset.y}px`,
          }"
          alt="本地图片"
          ref="image"
          @load="onImageLoad"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';

// 图片路径
const imageUrl = ref(new URL('@/assets/logo.svg', import.meta.url).href);

// 图片原始尺寸
const originalWidth = ref(0);
const originalHeight = ref(0);

// 缩放级别
const zoomLevel = ref(100);

// 输入框绑定的值
const customZoomInput = ref('');

// 计算缩放后的尺寸
const scaledWidth = computed(() => originalWidth.value * (zoomLevel.value / 100));
const scaledHeight = computed(() => originalHeight.value * (zoomLevel.value / 100));

// 下拉菜单状态
const isDropdownOpen = ref(false);

// 预设的缩放比例
const zoomOptions = [50, 75, 100, 150, 200, 400];

// 图片偏移量
const imageOffset = ref({ x: 0, y: 0 });

// 拖动状态
const isDragging = ref(false);
const dragStart = ref({ x: 0, y: 0 });

// 图片和容器的引用
const imageDisplay = ref<HTMLElement | null>(null);
const image = ref<HTMLImageElement | null>(null);

const downloadImage = () => {
  const img = image.value;
  if (img) {
    const url = img.src;
    const a = document.createElement('a');
    a.href = url;
    a.download = 'downloaded-image.svg'; // 设置下载的文件名
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
  }
};

// 图片加载完成时获取尺寸
const onImageLoad = (event: Event) => {
  const img = event.target as HTMLImageElement;
  originalWidth.value = img.naturalWidth;
  originalHeight.value = img.naturalHeight;
  centerImage();
};

// 优化后的缩放逻辑
const zoomTo = (newZoom: number, clientX?: number, clientY?: number) => {
  if (!imageDisplay.value) return;

  // 保存缩放前可视区域中心
  const container = imageDisplay.value;
  const prevCenterX = container.scrollLeft + container.clientWidth/2;
  const prevCenterY = container.scrollTop + container.clientHeight/2;

  // 应用新缩放比例
  zoomLevel.value = Math.min(Math.max(newZoom, 10), 500);

  // 计算缩放后的新中心位置
  const scaleFactor = zoomLevel.value / 100;
  const newCenterX = (prevCenterX / (scaleFactor / (originalWidth.value / container.clientWidth)));
  const newCenterY = (prevCenterY / (scaleFactor / (originalHeight.value / container.clientHeight)));

  // 请求动画帧保证同步
  requestAnimationFrame(() => {
    container.scrollLeft = newCenterX - container.clientWidth/2;
    container.scrollTop = newCenterY - container.clientHeight/2;
  });
  centerImage();
};

// 修改后的缩放方法
const zoomIn = () => zoomTo(zoomLevel.value + 10);
const zoomOut = () => zoomTo(zoomLevel.value - 10);
const setZoomLevel = (level: number) => zoomTo(level);

// 从输入框设置缩放比例
const setCustomZoomLevel = () => {
  const newZoom = parseInt(customZoomInput.value, 10);
  if (!isNaN(newZoom)) {
    zoomTo(newZoom);
    customZoomInput.value = ''; // Clear input after setting zoom level
  }
};

// 切换下拉菜单
const toggleDropdown = () => {
  isDropdownOpen.value = !isDropdownOpen.value;
};

// 开始拖动
const startDrag = (e: MouseEvent) => {
  if (isImageOverflowing.value) {
    isDragging.value = true;
    dragStart.value = { x: e.clientX - imageOffset.value.x, y: e.clientY - imageOffset.value.y };
  }
};

// 拖动中
const onDrag = (e: MouseEvent) => {
  if (!isDragging.value || !imageDisplay.value) return;

  const deltaX = e.clientX - dragStart.value.x;
  const deltaY = e.clientY - dragStart.value.y;

  // 直接修改滚动位置
  imageDisplay.value.scrollLeft -= deltaX;
  imageDisplay.value.scrollTop -= deltaY;

  // 更新拖动起点
  dragStart.value = { x: e.clientX, y: e.clientY };
};

// 停止拖动
const stopDrag = () => {
  isDragging.value = false;
};

// 计算图片是否超出容器
const isImageOverflowing = computed(() => {
  if (imageDisplay.value && image.value) {
    const containerWidth = imageDisplay.value.clientWidth;
    const containerHeight = imageDisplay.value.clientHeight;
    const imageWidth = scaledWidth.value;
    const imageHeight = scaledHeight.value;
    return imageWidth > containerWidth || imageHeight > containerHeight;
  }
  return false;
});

// 图片居中函数
const centerImage = () => {
  if (!imageDisplay.value || !image.value) return;

  const containerWidth = imageDisplay.value.clientWidth;
  const containerHeight = imageDisplay.value.clientHeight;

  // 计算居中偏移量
  const offsetX = Math.max((containerWidth - scaledWidth.value) / 2, 0);
  const offsetY = Math.max((containerHeight - scaledHeight.value) / 2, 0);

  imageOffset.value = { x: offsetX, y: offsetY };

  // 计算滚动位置
  const targetScrollLeft = (scaledWidth.value - containerWidth) / 2;
  const targetScrollTop = (scaledHeight.value - containerHeight) / 2;

  // 使用平滑滚动
  imageDisplay.value.scrollTo({
    left: targetScrollLeft,
    top: targetScrollTop,
    behavior: 'auto'
  });
};

// 监听容器大小变化
onMounted(() => {
  // 确保在图片加载完成后获取尺寸
  if (image.value) {
    image.value.onload = onImageLoad;
  }
});
</script>

<style scoped>

@import "@/components/style/base.css";

.diagram-view {
  position: relative;
  /* 根据内容扩展宽度 */
  min-width: max-content;
  width: 100%;
  height: 100%;
}

.image-container {
  position: relative;
  /* 根据内容扩展宽度 */
  min-width: max-content;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.top-bar {
  /* 根据内容扩展宽度 */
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
  background-color: var(--button-background-green-1); /* 绿色背景 */
  color: var(--button-text-white); /* 白色文字 */
  font-weight: bold; /* 粗体 */
  font-size: 14px;
  border: none; /* 无边框 */
  height: 28px; /* 固定高度 */
  margin-right: auto;
  cursor: pointer; /* 鼠标悬停时显示指针 */

}

.visualize-button:hover {
  background-color: var(--button-background-green-2); /* 鼠标悬停时的背景颜色 */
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
  margin: 0; /* 调整边距 */
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
}

.download-button:hover {
  background-color: var(--button-background-grey-2); /* 鼠标悬停时的背景颜色 */
}

.download-icon {
  width: 18px;
  height: 18px;
  color: var(--button-icon-white); /* 确保图标是浅色的 */
}


.zoom-controls {
  display: flex;
  align-items: center;
  gap: 6px; /* 按钮间距 */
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
  font-size: 16px; /* 默认字体大小 */
  line-height: 1;
  border-radius: 4px;
}

.zoom-controls button:hover {
  background-color: var(--button-background-grey-2); /* 鼠标悬停时的背景颜色 */
  color: var(--button-icon-white); /* 鼠标悬停时的图标颜色 */
  font-size: 16px; /* 鼠标悬停时的字体大小 */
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
  appearance: none; /* Safari、Chrome 和其他现代浏览器 */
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
  width: calc(100% - 20px); /* Adjust width as needed */
  padding: 5px;
  border: 1px solid var(--dropdown-menu-li-input-border-white);
  border-radius: 4px;
  text-align: left; /* 文本靠左对齐 */
  color: var(--dropdown-menu-li-input-cursor-black); /* 光标颜色变为黑色 */
  outline: none; /* 移除聚焦时的默认外框线 */
}

.image-display {
  flex: 1;
  position: relative;
  cursor: grab; /* 拖动时显示抓取光标 */
  background-color: var(--diagram-background-white-1); /* 纸张背景色 */
  padding: 20px; /* 增加内边距 */
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1); /* 纸张阴影 */
}

.image-display img {
  position: absolute;
  transition: transform 0.2s ease;
  transform-origin: 0 0;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.2); /* 图片阴影 */
}
</style>