<script setup lang="ts">
// 此处用于编写仅与当前界面强相关的简单函数(例如标签切换)，
// 复杂函数与需要与外部进行数据交换的函数均在此处调用***Solve文件中的函数，
// 界面绑定的具体数据建议在此处定义一个镜像数据，使用watch通过***Solve中的数据本体触发同步改变
// (使用镜像数据是因为在script中的变量/函数无法直接使用export-import方便的导出，
// 而使用宏导出会增加模块间交互的复杂度，可以探索是否存在更好的实现方案)
</script>

<template>
  <div> editor </div>
  <!-- 此处使用标签切换codeEditor与diagramEditor(后者不用实现具体内容) -->
</template>

<style scoped>

</style>