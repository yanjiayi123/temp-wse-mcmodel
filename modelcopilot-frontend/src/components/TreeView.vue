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
          'highlighted': isHighlighted(currentNode),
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

// 添加 store 实例
const fileSystemStore = useFileSystemStore()
const editorStore = useEditorStore()

// 定义树节点接口
interface TreeNode {
  name: string;          // 节点名称
  children?: TreeNode[]; // 子节点数组
  parent?: TreeNode;     // 父节点引用
  type: 'directory' | 'structure'; // 节点类型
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
  // console.log('节点被点击:', node)
  highlightedNodeName.value = node.name
  selectedNode.value = node
  
  // 获取要打开的文件节点
  if (node.type === 'structure') {
    // 结构元素直接使用其 filePath 打开对应文件
    if (node.filePath) {
      const fileSystemStore = useFileSystemStore()
      const fileData = fileSystemStore.getFile(node.filePath)
      
      if (fileData) {
        // console.log('找到文件内容:', fileData)
        editorStore.setContent(fileData.content)
        editorStore.setFilePath(node.filePath)
        editorStore.setStructurePath(currentPath.value)
      } else {
        // console.log('未找到文件内容:', node.filePath)
      }
    }
  } else if (node.type === 'directory') {
    // 目录文件打开其下第一个带有 filePath 的节点
    const firstFileNode = findFirstFileNode(node)
    if (firstFileNode && firstFileNode.filePath) {
      const fileSystemStore = useFileSystemStore()
      const fileData = fileSystemStore.getFile(firstFileNode.filePath)
      
      if (fileData) {
        // console.log('找到文件内容:', fileData)
        editorStore.setContent(fileData.content)
        editorStore.setFilePath(firstFileNode.filePath)
        editorStore.setStructurePath(currentPath.value)
      } else {
        // console.log('未找到文件内容:', firstFileNode.filePath)
      }
    }
  }
}

// 查找目录下第一个文件节点
const findFirstFileNode = (node: TreeNode): TreeNode | null => {
  if (node.type === 'structure') {
    if (node.filePath) return node
  }
  
  if (node.children) {
    for (const child of node.children) {
      const fileNode = findFirstFileNode(child)
      if (fileNode) return fileNode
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

// 新增从目录获取所有文件的函数
const getAllFilesFromDirectory = async (
  dirHandle: FileSystemDirectoryHandle,
  path: string = ''
): Promise<File[]> => {
  const files: File[] = []
  for await (const entry of dirHandle.values()) {
    const newPath = path ? `${path}/${entry.name}` : entry.name
    if (entry.kind === 'file') {
      const file = await entry.getFile()
      const newFile = new File([file], newPath, { type: file.type })
      Object.defineProperty(newFile, 'webkitRelativePath', {
        value: newPath
      })
      files.push(newFile)
    } else if (entry.kind === 'directory') {
      const subFiles = await getAllFilesFromDirectory(entry, newPath)
      files.push(...subFiles)
    }
  }
  return files
}

// 新增处理文件和句柄的函数
const handleFilesWithHandle = async (
  files: File[],
  handle: FileSystemDirectoryHandle | FileSystemFileHandle
) => {
  const fileSystemStore = useFileSystemStore()
  const editorStore = useEditorStore()

  // 清理状态
  clearTreeState()
  fileSystemStore.clearFiles()
  editorStore.setContent('')
  editorStore.setFilePath('')
  editorStore.setStructurePath('')
  editorStore.setErrorMessage('') // 清除错误消息

  // 添加文件大小限制常量（100MB）
  const MAX_FILE_SIZE = 100 * 1024 * 1024; // 100MB in bytes
  let totalSize = 0
  for (const file of files) {
    totalSize += file.size
    if (totalSize > MAX_FILE_SIZE) {
      throw new Error(`上传文件总大小不能超过100MB，当前大小：${(totalSize / (1024 * 1024)).toFixed(2)}MB`)
    }
  }

  // 读取并保存文件
  const formData = new FormData()
  for (const file of files) {
    const content = await file.text()
    const filePath = file.webkitRelativePath || file.name
    fileSystemStore.saveFile(filePath, content)
    
    if (handle.kind === 'directory') {
      // 为文件夹中的每个文件创建句柄
      const fileHandle = await getFileHandle(handle as FileSystemDirectoryHandle, filePath, true)
      fileSystemStore.saveFileHandle(filePath, fileHandle)
    } else {
      // 单文件直接保存句柄
      fileSystemStore.saveFileHandle(filePath, handle as FileSystemFileHandle)
    }
    
    formData.append('files', file)
  }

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
}

// 修改获取文件句柄的函数
const getFileHandle = async (
  dirHandle: FileSystemDirectoryHandle, 
  filePath: string,
  isRoot: boolean = false
): Promise<FileSystemFileHandle> => {
  // 分割路径
  const parts = filePath.split('/')
  // console.log('处理后的路径部分:', parts)
  
  let currentHandle: FileSystemDirectoryHandle = dirHandle
  
  // 逐级获取目录句柄
  for (let i = 0; i < parts.length - 1; i++) {
    const part = parts[i]
    if (!part) continue
    
    try {
      // 获取或创建子目录句柄
      currentHandle = await currentHandle.getDirectoryHandle(part, { create: true })
    } catch (error) {
      throw error
    }
  }

  // 获取文件名（路径的最后一部分）
  const fileName = parts[parts.length - 1]
  
  try {
    // 在最终目录中获取或创建文件句柄
    const fileHandle = await currentHandle.getFileHandle(fileName, { create: true })
    return fileHandle
  } catch (error) {
    throw error
  }
}

// 修改模板部分的高亮判断
const isHighlighted = (node: TreeNode) => {
  if (!selectedNode.value) return false;
  return getNodePath(node) === getNodePath(selectedNode.value);
}

// 报错信息
const errorMessage = ref('')

// 清理树缓存
const clearTreeState = () => {
  if (props.isRoot) {
    highlightedNodeName.value = ''
    selectedNode.value = null
    currentNode.value = props.initialNode
    isExpanded.value = true
    errorMessage.value = ''
  }
}

// 构建文件树的辅助函数
function buildFileTree(files: Array<{path: string, content: string}>) {
  const root = {
    name: '上传文件',
    type: 'directory' as const,
    children: [] as Array<{
      name: string;
      type: 'directory' | 'structure';
      children: any[];
      filePath?: string;
    }>
  };

  files.forEach(file => {
    const paths = file.path.split('/');
    let current = root;

    paths.forEach((name, index) => {
      if (!name) return;
      
      let child = current.children.find(c => c.name === name);
      if (!child) {
        child = {
          name,
          type: index === paths.length - 1 ? 'structure' : 'directory',
          children: [],
          filePath: index === paths.length - 1 ? file.path : undefined
        };
        current.children.push(child);
      }
      current = child;
    });
  });

  return root;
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