<script setup lang="ts">
// 此处用于编写仅与当前界面强相关的简单函数(例如标签切换)，
// 复杂函数与需要与外部进行数据交换的函数均在此处调用***Solve文件中的函数，
// 界面绑定的具体数据建议在此处定义一个镜像数据，使用watch通过***Solve中的数据本体触发同步改变
// (使用镜像数据是因为在script中的变量/函数无法直接使用export-import方便的导出，
// 而使用宏导出会增加模块间交互的复杂度，可以探索是否存在更好的实现方案)
import { menuSolve } from './MenuSolve'
const test = () => {
  /* 专门用于开发测试的函数 */
  menuSolve().menuTest(/* 可添加参数传递 */)
}
</script>

<template>
  <div class="menu-item">
    <div @click="test()">Test</div>
  </div>
</template>

<style scoped>
.menu-item {
  display: flex; /* 使用 flexbox 布局 */
  align-items: center; /* 垂直居中对齐 */
  justify-content: center; /* 水平居中对齐 */
  background-color: #4CAF50; /* 背景颜色 */
  border-radius: 35px; /* 圆角 */
  color: white; /* 字体颜色 */
  cursor: pointer; /* 鼠标指针样式 */
  width: 100px;
  height: 100%;
}

.menu-item:hover {
  background-color: #45a049; /* 悬停时的背景颜色 */
}
</style>