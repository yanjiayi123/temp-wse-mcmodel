<script setup lang="ts">
import { ref } from 'vue'
import { fetchData1, fetchData2 } from '../api'

defineProps<{ msg: string }>()

const count = ref(0)
const result1 = ref('')
const result2 = ref('')

const handleFetchData1 = async () => {
  try {
    const data = await fetchData1()
    result1.value = JSON.stringify(data)
  } catch (error) {
    result1.value = '获取数据1失败'
  }
}

const handleFetchData2 = async () => {
  try {
    const data = await fetchData2()
    result2.value = JSON.stringify(data)
  } catch (error) {
    result2.value = '获取数据2失败'
  }
}
</script>

<template>
  <h1>{{ msg }}</h1>

  <div class="card">
    <button type="button" @click="count++">count is {{ count }}</button>
    <p>
      Edit
      <code>components/HelloWorld.vue</code> to test HMR
    </p>
  </div>

  <div class="card">
    <button @click="handleFetchData1">获取数据1</button>
    <p>结果1: {{ result1 }}</p>
  </div>

  <div class="card">
    <button @click="handleFetchData2">获取数据2</button>
    <p>结果2: {{ result2 }}</p>
  </div>

  <p>
    Check out
    <a href="https://vuejs.org/guide/quick-start.html#local" target="_blank"
      >create-vue</a
    >, the official Vue + Vite starter
  </p>
  <p>
    Learn more about IDE Support for Vue in the
    <a
      href="https://vuejs.org/guide/scaling-up/tooling.html#ide-support"
      target="_blank"
      >Vue Docs Scaling up Guide</a
    >.
  </p>
  <p class="read-the-docs">Click on the Vite and Vue logos to learn more</p>
</template>

<style scoped>
.read-the-docs {
  color: #888;
}
</style>
