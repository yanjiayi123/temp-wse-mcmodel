<template>
  <div class="graph-display-container">
    <div class="controls">
      <label for="format-select">选择图片格式：</label>
      <select id="format-select" v-model="selectedFormat">
        <option value="svg">SVG</option>
        <option value="png">PNG</option>
      </select>
    </div>

    <div class="image-display">
      <p v-if="selectedFormat === 'svg'">正在展示 SVG 图片</p>
      <p v-else>正在展示 PNG 图片</p>

      <!-- 根据选择的格式展示对应的图像 -->
      <div v-if="selectedFormat === 'svg'" class="image-container">
        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 300 350" width="100%" height="100%">
          <!-- Initial node -->
          <circle cx="50" cy="50" r="15" fill="black" />
          <text x="20" y="45" fill="black">Initial</text>

          <!-- Action nodes -->
          <rect x="100" y="40" width="120" height="30" fill="lightblue" stroke="black" />
          <text x="110" y="60" fill="black">Initialize System</text>

          <rect x="100" y="100" width="120" height="30" fill="lightblue" stroke="black" />
          <text x="110" y="120" fill="black">Check Status</text>

          <rect x="100" y="160" width="120" height="30" fill="lightblue" stroke="black" />
          <text x="110" y="180" fill="black">Complete Setup</text>

          <!-- Decision node -->
          <polygon points="160,220 180,240 160,260 140,240" fill="yellow" stroke="black" />
          <text x="120" y="245" fill="black">Decision</text>

          <!-- End node -->
          <circle cx="50" cy="300" r="15" fill="black" />
          <text x="20" y="305" fill="black">End</text>

          <!-- Control Flows -->
          <line x1="65" y1="50" x2="100" y2="55" stroke="black" />
          <line x1="160" y1="70" x2="160" y2="100" stroke="black" />
          <line x1="160" y1="130" x2="160" y2="160" stroke="black" />
          <line x1="160" y1="190" x2="160" y2="220" stroke="black" />
          <line x1="160" y1="260" x2="65" y2="290" stroke="black" />
        </svg>
      </div>

      <div v-else class="image-container">
        <!-- 示例的 PNG 图像（需要替换为实际 PNG 图像的 URL） -->
        <img src="../assets/test.png" alt="示例 PNG 图像" style="max-width: 100%; height: auto;" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';

// 图片格式的选择，默认是 SVG
const selectedFormat = ref('svg');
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
}

.image-display {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}

p {
  font-size: 18px;
  color: var(--text-color);
}

.image-container {
  display: flex;
  justify-content: center; /* 水平居中 */
  align-items: center;     /* 垂直居中 */
  width: 100%;             /* 让容器占满可用宽度 */
  height: 350px;           /* 设置适当的高度 */
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

svg, img {
  max-width: 100%;         /* 确保图片不会超出容器 */
  max-height: 100%;        /* 确保图片高度适应容器 */
  object-fit: contain;     /* 保持图片比例 */
}
</style>