<template>
  <div class="graph-display-container" :class="{'collapsed':isCollapsed}">
    <!--    <div class="controls">-->
    <!--      <label for="format-select">选择图片格式：</label>-->
    <!--      <select id="format-select" v-model="selectedFormat">-->
    <!--        <option value="svg">SVG</option>-->
    <!--        &lt;!&ndash; <option value="png">PNG</option> &ndash;&gt;-->
    <!--      </select>-->
    <!--      <button class="fetch-btn" @click="fetchImage">获取图像</button>-->
    <!--    </div>-->
<!--    <div class="collapse-handle" @mouseover="showCollapseIcon = true" @mouseleave="showCollapseIcon = false">-->
<!--      <div class="collapse-icon" v-if="showCollapseIcon" @click="toggleCollapse">-->
<!--        {{ isCollapsed ? '➡️' : '⬅️' }}-->
<!--      </div>-->
<!--    </div>-->
    <div class="image-display" >
      <div class="image-container" @mouseover="isHovered = true" @mouseleave="isHovered = false">
      <div class="image-controls" v-if="isHovered">
        <button class="control-button" @click="zoomImage">
          🔍<!-- 放大图标 -->
        </button>
        <button class="control-button" @click="downloadImage">
          ⬇️ <!-- 下载图标 -->
        </button>
      </div>
<!--      <div class="image-container" @mouseover="isHovered = true" @mouseleave="isHovered = false">-->
        <p v-if="loading">Loading Image...</p>
        <div v-else-if="error" class="error-message">
          {{ error }}
        </div>
        <div v-else-if="imageUrl">

          <!--        <div class="image-container" @mouseover="isHovered = true " @mouseleave="isHovered = false">-->
          <img
              :src="imageUrl || getDefaultImage()"
              :alt="`${selectedFormat.toUpperCase()} 图像`"
              @error="handleImageError"
          />
        </div>
      </div>
    </div>
    <div v-if="isZoomed" class="zoom-window" :style="zoomWindowStyle" >
      <div class="zoom-header">
        <button class="close-button" @click="closeZoom">×</button>
      </div>
      <img :src="imageUrl || getDefaultImage()" alt="放大图像" class="zoomed-image" />
    </div>
  </div>
</template>

<script setup lang="ts">
import {computed, ref, watch} from 'vue';
import {useFileSystemStore} from '../stores/fileSystem';
import {useEditorStore} from '../stores/editor';
import {fetchImg} from '../api';
import {storageManager} from '../utils/StorageManager';


// 图片格式的选择，默认是 SVG

const selectedFormat = ref('svg');
const loading = ref(false);
const error = ref('');
const imageUrl = computed(() => useEditorStore().currentImage);
const fileSystemStore = useFileSystemStore();
const editorStore = useEditorStore();
const isCollapsed = ref(false); // 是否收缩
const isHovered = ref(false); // 是否悬停在图片上
const isZoomed = ref(false); // 是否显示放大窗口
// const isDragging = ref(false); // 是否正在拖动窗口
// const dragOffset = ref({ x: 0, y: 0 }); // 拖动偏移量



// 获取默认图片
const getDefaultImage = () => {
  return selectedFormat.value === 'svg'
      ? new URL('../assets/test.svg', import.meta.url).href
      : new URL('../assets/test.png', import.meta.url).href;
};

// 处理图片加载错误
const handleImageError = () => {
  error.value = 'Image Load Failure';
  //imageUrl.value = getDefaultImage();
};

// 获取图像
const fetchImage = async () => {
  loading.value = true;
  error.value = '';
  editorStore.setErrorMessage('');

  try {
    // 添加调试日志
    console.log("当前项目名称:", fileSystemStore.currentProjectName);
    console.log("当前文件路径:", editorStore.currentFilePath);
    console.log("当前结构路径:", editorStore.currentStructurePath);

    if (!fileSystemStore.currentProjectName) {
      throw new Error('No Project Selected');
    }

    if (!editorStore.currentFilePath) {
      throw new Error('No File Selected');
    }

    if (!editorStore.currentStructurePath) {
      throw new Error('No Structure Element Selected');
    }

    const currentProject = await storageManager.getProject(fileSystemStore.currentProjectName);
    if (!currentProject) {
      throw new Error('Cannot Get Project Data');
    }

    // 获取图片数据
    const imagePath = editorStore.currentFilePath;
    const imageData = currentProject.images.get(imagePath);
    console.log("获取到的图片数据:", imageData ? '存在' : '不存在');

    if (imageData) {
      imageUrl.value = `data:image/svg+xml;base64,${imageData}`;
    } else {
      throw new Error('No Corresponding Image Data Found');
    }
  } catch (err) {
    console.error('Get Image Failure:', err);
    const message = err instanceof Error ? err.message : 'Get Image Failure';
    error.value = message;
    editorStore.setErrorMessage(message);
    //imageUrl.value = getDefaultImage();
  } finally {
    loading.value = false;
  }
};
//下载图片
const downloadImage = () => {
  const link = document.createElement('a');
  link.href = imageUrl.value;
  console.log(link.href);
  link.download = `image.${selectedFormat.value}`;
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
};

const zoomImage = () => {
  isZoomed.value = true;
};
const closeZoom = () => {
  isZoomed.value = false;
};
// 计算悬浮窗口的样式
const zoomWindowStyle = computed(() => {
  const width = window.innerWidth * 0.6;
  const height = window.innerHeight * 0.6;
  return {
    width: `${width}px`,
    height: `${height}px`,
    left: `${(window.innerWidth - width) / 2}px`,
    top: `${(window.innerHeight - height) / 2}px`,
  };
});

// // 开始拖动窗口
// const startDrag = (e: MouseEvent) => {
//   isDragging.value = true;
//   dragOffset.value = {
//     x: e.clientX - parseFloat((e.target as HTMLElement).style.left || '0'),
//     y: e.clientY - parseFloat((e.target as HTMLElement).style.top || '0'),
//   };
//   document.addEventListener('mousemove', handleDrag);
//   document.addEventListener('mouseup', stopDrag);
// };
//
// // 处理拖动
// const handleDrag = (e: MouseEvent) => {
//   if (isDragging.value) {
//     const zoomWindow = document.querySelector('.zoom-window') as HTMLElement;
//     if (zoomWindow) {
//       zoomWindow.style.left = `${e.clientX - dragOffset.value.x}px`;
//       zoomWindow.style.top = `${e.clientY - dragOffset.value.y}px`;
//     }
//   }
// };

// 停止拖动
// const stopDrag = () => {
//   isDragging.value = false;
//   document.removeEventListener('mousemove', handleDrag);
//   document.removeEventListener('mouseup', stopDrag);
// };

// 监听 imageUrl 变化并触发事件
watch(imageUrl, (newValue) => {
  emit('image-status-change', !!newValue);
});

// 定义 emit
const emit = defineEmits(['image-status-change']);

// 监听 fileSystemStore 的变化
watch(() => fileSystemStore.fileContents, () => {
  editorStore.setCurrentImage('');
}, { deep: true });

// 监听 currentProjectName 的变化
watch(() => fileSystemStore.currentProjectName, () => {
  editorStore.setCurrentImage('');
});
</script>

<style scoped>
.graph-display-container {
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background-color: #f0f0f0;
  border-radius: 5px;
  box-shadow: inset 0 0 10px rgba(0, 0, 0, 0.1);
}
.graph-display-container.collapsed {
  width: 50px; /* 收缩后的宽度 */
}

.collapse-handle {
  position: absolute;
  left: -20px; /* 悬停在左边缘 */
  top: 0;
  height: 100%;
  width: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  z-index: 10;
}

.collapse-icon {
  background-color: #ddd;
  padding: 10px;
  border-radius: 50%;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.2);
  font-size: 40px;
  color: #333;
}
.image-display {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  position: relative;
}

.image-controls {
  position: absolute;
  top: 10px;
  right: 10px;
  display: flex;
  gap: 10px;
  z-index: 10;
}
.control-button {
  background-color: rgba(255, 255, 255, 0.8);
  border: none;
  border-radius: 50%;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.2);
}

.control-button:hover {
  background-color: rgba(255, 255, 255, 1);
}

.image-container {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 350px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  position: relative;
}
.controls {
  margin-bottom: 20px;
  display: flex;
  gap: 10px;
  align-items: center;
}

.fetch-btn {
  padding: 6px 12px;
  background-color: #4CAF50;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.fetch-btn:hover {
  background-color: #45a049;
}


img {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
}

p {
  font-size: 18px;
  color: var(--text-color);
}

.error-message {
  font-size: 0.9em;
  line-height: 1.3;
  color: #ff4444;
  padding: 10px;
  margin: 10px 0;
  background-color: #ffebee;
  border-radius: 4px;
}
/* 悬浮放大窗口样式 */
.zoom-window {
  position: fixed;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
  z-index: 1000;
  overflow: hidden;
}

.zoom-header {
  display: flex;
  justify-content: flex-end;
  padding: 10px;
  background-color: #f0f0f0;
  cursor: move;
}

.close-button {
  background: black;
  border: none;
  font-size: 20px;
  cursor: pointer;
}

.zoomed-image {
  width: 100%;
  height: 100%;
  object-fit: contain;
}
</style>
