<template>
  <div>
    <div class="tree-header">
      <!-- 根节点时显示当前路径 -->
      <div v-if="isRoot" class="current-path">
        当前路径: {{ currentPath }}
      </div>
      <div v-if="isRoot" class="upload-container">
        <input
          type="file"
          ref="fileInput"
          @change="handleFileUpload"
          style="display: none"
          multiple
          webkitdirectory
          directory
        />
        <input
          type="file"
          ref="singleFileInput"
          @change="handleFileUpload"
          style="display: none"
        />
        <button class="upload-btn" @click="triggerFileUpload">上传文件/文件夹</button>
      </div>
    </div>
    <div class="tree-node">
      <!-- 节点内容区域，支持高亮显示和点击事件 -->
      <div 
        class="node-content" 
        :class="{ 'highlighted': currentNode.name === highlightedNodeName }"
        @click.stop="handleNodeClick(currentNode)"
      >
        <!-- 如果有子节点，显示展开/折叠图标 -->
        <span 
          v-if="currentNode.children?.length" 
          class="expand-icon"
          @click.stop="toggleExpand"
        >
          {{ isExpanded ? '▼' : '▶' }}
        </span>
        <span>{{ currentNode.name }}</span>
      </div>
      <!-- 子节点区域，递归渲染子TreeView组件 -->
      <div v-if="isExpanded && currentNode.children?.length" class="node-children">
        <TreeView 
          v-for="child in currentNode.children" 
          :key="child.name"
          :initial-node="child"
          :is-root="false"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, computed, provide, inject } from 'vue'
import { fetchModels } from '../api'

// 定义树节点接口
interface TreeNode {
  name: string;          // 节点名称
  children?: TreeNode[]; // 子节点数组
  parent?: TreeNode;     // 父节点引用
  [key: string]: any;    // 其他可能的属性
}

// 组件属性接口
interface Props {
  initialNode?: TreeNode; // 初始节点数据
  isRoot?: boolean;       // 是否为根节点
}

// 设置默认属性值
const props = withDefaults(defineProps<Props>(), {
  initialNode: () => ({
    name: 'root',
    children: [
      { name: 'child1', children: [
        { name: 'grandchild1' },
        { name: 'grandchild2' }
      ]},
      { name: 'child2' }
    ]
  }),
  isRoot: true
})

// 高亮节点名称，根节点创建ref，子节点通过inject获取
const highlightedNodeName = props.isRoot 
  ? ref<string>('')
  : inject('highlightedNodeName') as any

// 选中的节点，根节点创建ref，子节点通过inject获取
const selectedNode = props.isRoot
  ? ref<TreeNode | null>(null)
  : inject('selectedNode') as any

// 根节点时提供依赖注入
if (props.isRoot) {
  provide('highlightedNodeName', highlightedNodeName)
  provide('selectedNode', selectedNode)
}

// 控制节点展开/折叠状态
const isExpanded = ref(true)
// 当前节点数据
const currentNode = ref<TreeNode>(props.initialNode)

//处理树形数据，添加父节点引用
const processTreeData = (data: any, parent: TreeNode | undefined = undefined): TreeNode => {
  if (!data) return { name: 'root' }
  
  const processedData: TreeNode = {
    name: data.name || 'unnamed',
    children: [],
    parent: parent
  }
  
  if (Array.isArray(data.children)) {
    processedData.children = data.children.map((child: any) => processTreeData(child, processedData))
  }
  
  return processedData
}

// 切换展开/折叠状态
const toggleExpand = () => {
  isExpanded.value = !isExpanded.value
}

// 处理节点点击事件
const handleNodeClick = (node: TreeNode) => {
  highlightedNodeName.value = node.name
  selectedNode.value = node
}

// 计算当前选中节点的完整路径
const currentPath = computed(() => {
  const path: string[] = []
  let node: TreeNode | undefined = selectedNode.value
  while (node) {
    path.unshift(node.name)
    node = node.parent
  }
  return path.join(' > ')
})

// 组件挂载时，如果是根节点则获取初始数据
onMounted(async () => {
  if (props.isRoot && (!props.initialNode || props.initialNode.name === 'root')) {
    try {
      const modelData = await fetchModels()

      if (modelData) {
        currentNode.value = processTreeData(modelData)
      }
    } catch (error) {
      console.error('获取数据失败:', error)
    }
  }
})

// 添加文件上传相关的逻辑
const fileInput = ref<HTMLInputElement | null>(null)
const singleFileInput = ref<HTMLInputElement | null>(null)

const triggerFileUpload = () => {
  // 创建一个临时按钮组
  const wrapper = document.createElement('div')
  wrapper.style.position = 'fixed'
  wrapper.style.top = '50%'
  wrapper.style.left = '50%'
  wrapper.style.transform = 'translate(-50%, -50%)'
  wrapper.style.backgroundColor = 'white'
  wrapper.style.padding = '20px'
  wrapper.style.borderRadius = '8px'
  wrapper.style.boxShadow = '0 2px 10px rgba(0,0,0,0.1)'
  wrapper.style.zIndex = '1000'

  const folderBtn = document.createElement('button')
  folderBtn.textContent = '选择文件夹'
  folderBtn.onclick = () => {
    if (document.body.contains(wrapper)) {
      document.body.removeChild(wrapper)
    }
    fileInput.value?.click()
  }
  folderBtn.style.marginRight = '10px'
  folderBtn.className = 'upload-btn'

  const fileBtn = document.createElement('button')
  fileBtn.textContent = '选择文件'
  fileBtn.onclick = () => {
    if (document.body.contains(wrapper)) {
      document.body.removeChild(wrapper)
    }
    singleFileInput.value?.click()
  }
  fileBtn.className = 'upload-btn'

  wrapper.appendChild(folderBtn)
  wrapper.appendChild(fileBtn)
  document.body.appendChild(wrapper)

  // 点击外部关闭
  const handleClickOutside = (e: MouseEvent) => {
    if (!wrapper.contains(e.target as Node) && document.body.contains(wrapper)) {
      document.body.removeChild(wrapper)
      document.removeEventListener('click', handleClickOutside)
    }
  }

  // 使用 requestAnimationFrame 确保 DOM 更新后再添加事件监听
  requestAnimationFrame(() => {
    document.addEventListener('click', handleClickOutside)
  })
}

const handleFileUpload = async (event: Event) => {
  const input = event.target as HTMLInputElement
  if (!input.files?.length) return

  try {
    const formData = new FormData()
    Array.from(input.files).forEach(file => {
      // 保持完整的文件路径结构
      const relativePath = file.webkitRelativePath || file.name
      formData.append('files', file, relativePath)
    })

    const modelData = await fetchModels(formData)
    if (modelData) {
      currentNode.value = processTreeData(modelData)
    }
  } catch (error) {
    console.error('文件上传失败:', error)
  } finally {
    if (input) input.value = ''
  }
}
</script>

<style scoped>
.tree-node {
  padding-left: 1.5em;
}

.node-content {
  cursor: pointer;
  padding: 4px 0;
  display: flex;
  align-items: center;
}

.expand-icon {
  margin-right: 4px;
  font-size: 0.8em;
  cursor: pointer;
}

.node-children {
  margin-left: 1em;
}

.highlighted {
  background-color: #e0f7fa;
}

.current-path {
  font-weight: bold;
  margin-bottom: 10px;
}

.tree-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.upload-container {
  margin-left: auto;
}

.upload-btn {
  background-color: #4CAF50;
  color: white;
  padding: 6px 12px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.upload-btn:hover {
  background-color: #45a049;
}
</style>