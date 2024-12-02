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
    <!-- 添加错误消息显示 -->
    <div v-if="errorMessage" class="error-message">
      {{ errorMessage }}
    </div>
    <div v-else class="tree-node">
      <!-- 节点内容区域，支持高亮显示和点击事件 -->
      <div 
        class="node-content" 
        :class="{ 
          'node': true, 
          'highlighted': isHighlighted(currentNode),
          'file': currentNode.type === 'file',
          'directory': currentNode.type === 'directory',
          'structure': currentNode.type === 'structure'
        }"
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
import { useEditorStore } from '../stores/editor'
import { useFileSystemStore } from '../stores/fileSystem'

// 定义树节点接口
interface TreeNode {
  name: string;          // 节点名称
  children?: TreeNode[]; // 子节点数组
  parent?: TreeNode;     // 父节点引用
  type: 'file' | 'directory' | 'structure'; // 节点类型
  content?: string;      // 文件内容
  filePath?: string;     // 文件路径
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
    type: 'directory',
    children: [
      { 
        name: 'child1',
        type: 'directory',
        children: [
          { name: 'grandchild1', type: 'file' },
          { name: 'grandchild2', type: 'file' }
        ]
      },
      { 
        name: 'child2',
        type: 'file'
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

// 重建父节点引用
const rebuildParentReferences = (node: TreeNode, parent?: TreeNode) => {
  node.parent = parent;
  (node.children || []).forEach(child => rebuildParentReferences(child, node));
}

// 在处理返回数据时重建父节点引用
const processTreeData = (data: TreeNode) => {
  rebuildParentReferences(data);
  return data;
}

// 切换展开/折叠状态
const toggleExpand = () => {
  isExpanded.value = !isExpanded.value
}

// 添加获取节点完整路径的函数
const getNodePath = (node: TreeNode): string => {
  const paths: string[] = [node.name]
  let current = node
  while (current.parent) {
    paths.unshift(current.parent.name)
    current = current.parent
  }
  return paths.join('/')
}

// 处理节点点击事件
const handleNodeClick = (node: TreeNode) => {
  console.log('节点被点击:', node)
  highlightedNodeName.value = node.name
  selectedNode.value = node
  
  // 获取要打开的文件节点
  let fileNode = node
  if (node.type === 'structure') {
    // 结构元素上溯文件
    console.log('正在向上查找文件节点...')
    while (fileNode.parent && fileNode.type !== 'file') {
      fileNode = fileNode.parent
    }
  } else if (node.type === 'directory') {
    // 目录文件打开其下第一个文件
    console.log('正在查找目录下的第一个文件节点...')
    const firstFile = findFirstFile(node)
    if (firstFile) {
      fileNode = firstFile
    } else {
      console.log('目录下没有文件节点')
      return
    }
  }
  
  if (fileNode.type === 'file') {
    const filePath = getNodePath(fileNode)
    console.log('找到的文件路径:', filePath)
    
    const fileSystemStore = useFileSystemStore()
    const fileData = fileSystemStore.getFile(filePath)
    
    if (fileData) {
      console.log('找到文件内容:', fileData)
      editorStore.setContent(fileData.content)
      editorStore.setPath(filePath)
    } else {
      console.log('未找到文件内容:', filePath)
    }
  }
}

// 查找目录下的第一个文件
const findFirstFile = (node: TreeNode): TreeNode | null => {
  if (node.type === 'file') return node
  
  if (node.children) {
    for (const child of node.children) {
      const file = findFirstFile(child)
      if (file) return file
    }
  }
  
  return null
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
        if (modelData.message) {
          errorMessage.value = modelData.message
        } else {
        currentNode.value = processTreeData(modelData)
        }
      }
    } catch (error) {
      console.error('获取数据失败:', error)
      errorMessage.value = error instanceof Error ? error.message : '获取数据失败'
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

// 添加文件大小限制常量（100MB）
const MAX_FILE_SIZE = 100 * 1024 * 1024; // 100MB in bytes

const handleFileUpload = async (event: Event) => {
  const input = event.target as HTMLInputElement
  if (!input.files?.length) return

  // 重置错误消息
  errorMessage.value = ''

  try {
    // 检查文件大小限制
    let totalSize = 0
    for (const file of Array.from(input.files)) {
      totalSize += file.size
      if (totalSize > MAX_FILE_SIZE) {
        throw new Error(`上传文件总大小不能超过100MB，当前大小：${(totalSize / (1024 * 1024)).toFixed(2)}MB`)
      }
    }

    const formData = new FormData()
    const fileSystemStore = useFileSystemStore()
    const editorStore = useEditorStore()
    
    // 清理所有状态
    fileSystemStore.clearFiles()
    editorStore.setContent('')
    editorStore.setPath('')

    // 先请求目录访问权限，确保在用户手势上下文中
    let dirHandle: FileSystemDirectoryHandle | null = null
    if ('showDirectoryPicker' in window) {
      try {
        dirHandle = await window.showDirectoryPicker()
      } catch (error: unknown) {
        if (error instanceof Error && error.name === 'AbortError') {
          console.log('用户取消了目录选择')
          return // 用户取消时直接返回
        }
        throw error
      }
    }
    
    // 读取并保存新文件
    const filePromises = Array.from(input.files).map(file => {
      return new Promise<void>((resolve, reject) => {
        const reader = new FileReader()
        reader.onload = async () => {
          const content = reader.result as string
          const filePath = file.webkitRelativePath || file.name
          fileSystemStore.saveFile(filePath, content)
          
          // 如果有目录句柄，保存文件句柄
          if (dirHandle) {
            try {
              const fileHandle = await getFileHandle(dirHandle, filePath, true)
              fileSystemStore.saveFileHandle(filePath, fileHandle)
            } catch (error) {
              console.error('创建文件句柄失败:', error)
            }
          }
          resolve()
        }
        reader.onerror = reject
        reader.readAsText(file)
        
        const relativePath = file.webkitRelativePath || file.name
        formData.append('files', new File([], relativePath, { type: file.type }))
      })
    })

    // 等待所有文件读取完成
    await Promise.all(filePromises)

    const modelData = await fetchModels(formData)
    if (modelData) {
      if (modelData.message) {
        errorMessage.value = modelData.message
      } else {
        // 成功时清除错误消息
        errorMessage.value = ''
        currentNode.value = processTreeData(modelData)
      }
    }
  } catch (error: unknown) {
    if (error instanceof Error) {
      console.error('文件上传失败:', error.message)
      errorMessage.value = error.message  // 确保错误信息显示给用户
    } else {
      console.error('文件上传失败:', error)
      errorMessage.value = '文件上传失败'
    }
  } finally {
    if (input) input.value = ''
  }
}

// 修改获取文件句柄的函数
const getFileHandle = async (
  dirHandle: FileSystemDirectoryHandle, 
  filePath: string,
  isRoot: boolean = false
): Promise<FileSystemFileHandle> => {
  // 如果是根目录操作，移除第一个目录名（通常是上传的文件夹名）
  const parts = filePath.split('/')
  if (isRoot && parts.length > 1) {
    parts.shift() // 移除第一个目录名
  }
  
  let currentHandle = dirHandle
  
  // 创建目录结构
  for (let i = 0; i < parts.length - 1; i++) {
    if (!parts[i]) continue
    currentHandle = await currentHandle.getDirectoryHandle(parts[i], { create: true })
  }
  
  // 获取或创建文件
  const fileName = parts[parts.length - 1]
  return currentHandle.getFileHandle(fileName, { create: true })
}

const editorStore = useEditorStore()

// 修改模板部分的高亮判断
const isHighlighted = (node: TreeNode) => {
  if (!selectedNode.value) return false;
  return getNodePath(node) === getNodePath(selectedNode.value);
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
}
</style>