<template>
  <div class="graph-display-container">
    <div class="controls">
      <label for="format-select">选择图片格式：</label>
      <select id="format-select" v-model="selectedFormat">
        <option value="svg">SVG</option>
        <!-- <option value="png">PNG</option> -->
      </select>
      <button class="fetch-btn" @click="fetchImage">获取图像</button>
    </div>

    <div class="image-display">
      <p v-if="loading">正在加载图像...</p>
      <div v-else-if="error" class="error-message">
        {{ error }}
      </div>
      <div v-else>
        <p v-if="selectedFormat === 'svg'">正在展示 SVG 图片</p>
        <p v-else>正在展示 PNG 图片</p>

        <div class="image-container">
          <img 
            :src="imageUrl || getDefaultImage()" 
            :alt="`${selectedFormat.toUpperCase()} 图像`"
            @error="handleImageError"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useFileSystemStore } from '../stores/fileSystem';
import { useEditorStore } from '../stores/editor';
import { fetchImg } from '../api';
import { storageManager } from '../utils/StorageManager';

// 图片格式的选择，默认是 SVG
const selectedFormat = ref('svg');
const loading = ref(false);
const error = ref('');
const imageUrl = ref('');
const fileSystemStore = useFileSystemStore();
const editorStore = useEditorStore();

// 获取默认图片
const getDefaultImage = () => {
  return selectedFormat.value === 'svg' 
    ? new URL('../assets/test.svg', import.meta.url).href
    : new URL('../assets/test.png', import.meta.url).href;
};

// 处理图片加载错误
const handleImageError = () => {
  error.value = '图像加载失败';
  imageUrl.value = getDefaultImage();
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
      throw new Error('未选择项目');
    }
    
    if (!editorStore.currentFilePath) {
      throw new Error('未选择文件');
    }
    
    if (!editorStore.currentStructurePath) {
      throw new Error('未选择结构元素');
    }
    
    const currentProject = await storageManager.getProject(fileSystemStore.currentProjectName);
    if (!currentProject) {
      throw new Error('无法获取项目数据');
    }
    
    // 获取图片数据
    const imagePath = editorStore.currentFilePath;
    const imageData = currentProject.images.get(imagePath);
    console.log("获取到的图片数据:", imageData ? '存在' : '不存在');
    
    if (imageData) {
      imageUrl.value = `data:image/svg+xml;base64,${imageData}`;
    } else {
      throw new Error('未找到对应的图片数据');
    }
  } catch (err) {
    console.error('获取图像失败:', err);
    const message = err instanceof Error ? err.message : '获取图像失败';
    error.value = message;
    editorStore.setErrorMessage(message);
    imageUrl.value = getDefaultImage();
  } finally {
    loading.value = false;
  }
};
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

.image-display {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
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
</style>