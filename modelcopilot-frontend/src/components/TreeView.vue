<template>
  <div>
    <div class="tree-header">
      <!-- 根节点时显示当前路径 -->
      <div v-if="isRoot" class="current-path">
        当前路径: {{ currentPath }}
      </div>
      <div v-if="isRoot" class="upload-container">
        <!-- 文件夹上传输入框 -->
        <button class="upload-btn" @click="triggerFileUpload">上传文件/文件夹</button>
      </div>
    </div>
    <!-- 添加错误消息显示 -->
    <div v-if="errorMessage" class="error-message">
      {{ errorMessage }}
    </div>
    <div class="tree-node">
      <!-- 节点内容区域，支持高亮显示和点击事件 -->
      <div 
        class="node-content" 
        :class="{ 
          'node': true, 
          'highlighted': isNodeHighlighted(currentNode),
          'directory': currentNode.type === 'directory',
          'structure': currentNode.type === 'structure'
        }"
        @click.stop="handleNodeClickWrapper(currentNode)"
      >
        <!-- 如果有子节点，显示展开/折叠图标 -->
        <span 
          v-if="currentNode.children?.length" 
          class="expand-icon"
          @click.stop="toggleExpand"
        >
          {{ isExpanded ? '▼' : '▶' }}
        </span>
        <span>{{ getDisplayName(currentNode) }}</span>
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
import { useEditorStore } from '../stores/editor'
import { useFileSystemStore } from '../stores/fileSystem'
import { getAllFilesFromDirectory, buildFileTree, handleFiles } from '../utils/FileSolve'
import { TreeNode, processTreeData, clearTreeState, handleNodeClick, isHighlighted, getDisplayName } from '../utils/TreeSolve'

// 添加 store 实例
const fileSystemStore = useFileSystemStore()
const editorStore = useEditorStore()

// 组件属性接口
interface Props {
  initialNode?: TreeNode; // 初始节点数据
  isRoot?: boolean;       // 是否为根节点
}

// 设置默认属性值
const props = withDefaults(defineProps<Props>(), {
  initialNode: () => ({
    name: 'root',
    type: 'directory',
    children: [
      { 
        name: 'child1',
        type: 'directory',
        children: [
          { name: 'grandchild1', type: 'structure' },
          { name: 'grandchild2', type: 'structure' }
        ]
      },
      { 
        name: 'child2',
        type: 'structure'
      }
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

// 切换展开/折叠状态
const toggleExpand = () => {
  isExpanded.value = !isExpanded.value
}

// 使用 handleNodeClick
const handleNodeClickWrapper = (node: TreeNode) => {
  handleNodeClick(node, highlightedNodeName, selectedNode, currentPath)
}

// 计算当前选中节点的完整路径
const currentPath = computed(() => {
  const path: string[] = []
  let node: TreeNode | undefined = selectedNode.value
  while (node) {
    path.unshift(node.name)
    node = node.parent
  }
  return path.join('>')
})

// 组件挂载时，如果是根节点则获取初始数据
onMounted(async () => {
  if (props.isRoot && (!props.initialNode || props.initialNode.name === 'root')) {
    try {
      const modelData = await fetchModels()
      if (modelData) {
        if (modelData.message) {
          errorMessage.value = modelData.message
          editorStore.setErrorMessage(modelData.message)
          // 如果有错误消息，生成目录结构树
          if (fileSystemStore.fileContents.size > 0) {
            currentNode.value = buildFileTree(Array.from(fileSystemStore.fileContents.entries())
              .map(([path, file]) => ({
                path,
                name: path.split('/').pop() || '',
                content: file.content
              })))
          }
        } else {
          errorMessage.value = ''
          editorStore.setErrorMessage('')
          currentNode.value = processTreeData(modelData)
        }
      }
    } catch (error) {
      console.error('获取数据失败:', error)
      const message = error instanceof Error ? error.message : '获取数据失败'
      errorMessage.value = message
      editorStore.setErrorMessage(message)
    }
  }
})

// 修改触发文件上传的函数
const triggerFileUpload = async () => {
  try {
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
    folderBtn.onclick = async () => {
      try {
        // 直接请求文件夹句柄
        const dirHandle = await window.showDirectoryPicker()
        const files = await getAllFilesFromDirectory(dirHandle)
        if (files.length > 0) {
          await handleFilesWithHandle(files, dirHandle)
        }
      } catch (error) {
        if (error instanceof Error && error.name !== 'AbortError') {
          console.error('文件夹处理失败:', error)
          errorMessage.value = error.message
        }
      }
      document.body.removeChild(wrapper)
    }
    folderBtn.style.marginRight = '10px'
    folderBtn.className = 'upload-btn'

    const fileBtn = document.createElement('button')
    fileBtn.textContent = '选择文件'
    fileBtn.onclick = async () => {
      try {
        // 直接请求文件句柄
        const [fileHandle] = await window.showOpenFilePicker({
          types: [{
            description: 'Text Files',
            accept: {
              'text/*': ['.txt', '.sysml']
            }
          }]
        })
        const file = await fileHandle.getFile()
        await handleFilesWithHandle([file], fileHandle)
      } catch (error) {
        if (error instanceof Error && error.name !== 'AbortError') {
          console.error('文件处理失败:', error)
          errorMessage.value = error.message
        }
      }
      document.body.removeChild(wrapper)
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
    requestAnimationFrame(() => {
      document.addEventListener('click', handleClickOutside)
    })
  } catch (error) {
    console.error('文件上传初始化失败:', error)
    errorMessage.value = error instanceof Error ? error.message : '文件上传初始化失败'
  }
}

// 修改处理文件和句柄的函数
const handleFilesWithHandle = async (
  files: File[],
  handle: FileSystemDirectoryHandle | FileSystemFileHandle
) => {
  try {
    const formData = await handleFiles(files, handle, fileSystemStore, editorStore, () => {
      clearTreeState(
        { isRoot: props.isRoot, initialNode: props.initialNode },
        highlightedNodeName,
        selectedNode,
        currentNode,
        isExpanded,
        errorMessage
      )
    })
    
    // 获取模型数据
    const modelData = await fetchModels(formData)
    if (modelData) {
      if (modelData.message) {
        errorMessage.value = modelData.message
        editorStore.setErrorMessage(modelData.message)
        // 如果有错误消息，生成目录结构树
        if (fileSystemStore.fileContents.size > 0) {
          currentNode.value = buildFileTree(Array.from(fileSystemStore.fileContents.entries())
            .map(([path, file]) => ({
              path,
              name: path.split('/').pop() || '',
              content: file.content
            })))
        }
      } else {
        errorMessage.value = ''
        editorStore.setErrorMessage('')
        currentNode.value = processTreeData(modelData)
      }
    }
  } catch (error) {
    if (error instanceof Error) {
      errorMessage.value = error.message
      editorStore.setErrorMessage(error.message)
    }
  }
}

// 使用 isHighlighted 函数
const isNodeHighlighted = (node: TreeNode) => {
  return isHighlighted(node, selectedNode)
}

// 报错信息
const errorMessage = ref('')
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

/* 错误消息样式 */
.error-message {
  font-size: 0.9em;
  line-height: 1.3;
  color: #ff4444;
  padding: 10px;
  margin: 10px 0;
  background-color: #ffebee;
  border-radius: 4px;
  white-space: pre-wrap;
  word-wrap: break-word;
}
</style>