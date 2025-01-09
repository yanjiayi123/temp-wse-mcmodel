<template>
  <div class="tree-container">
    <div>
      <!-- <div class="tree-header">
        <div v-if="isRoot" class="upload-container">
          <button class="history-btn" @click="showHistory">历史记录</button> -->
          <!-- <button class="upload-btn" @click="triggerFileUpload">上传文件/文件夹</button> -->
          <!-- <button class="view-mode-btn" @click="fileSystemStore.toggleViewMode()">
            {{ fileSystemStore.viewMode === 'file' ? 'To Model View' : 'To File View' }}
          <button class="view-mode-btn">
            Explorer
          </button>
        </div>
      </div> -->
      <div v-if= "isRoot" class="view-tabs">
        <div
            class="tab file-tab"
            :class="{ active: fileSystemStore.viewMode === 'file' }"
            @click="fileSystemStore.setViewMode('file')"
        >
          Folder
        </div>
        <div
            class="tab model-tab"
            :class="{ active: fileSystemStore.viewMode === 'structure' }"
            @click="fileSystemStore.setViewMode('model')"
        >
          Model
        </div>
      </div>
      <div v-if="isRoot" class="current-path">
        Current Path: {{ currentPath }}
      </div>
      <div class="tree-node" v-if="currentNode">
        <!-- 节点内容区域，支持高亮显示和点击事件 -->
        <div
          class="node-content"
          :class="{
            'node': true,
            'highlighted': isNodeHighlighted(currentNode),
            'directory': currentNode.type === 'directory',
            'structure': currentNode.type === 'structure'
          }"
          :title="currentNode.type"
          @click.stop="handleNodeClickWrapper(currentNode)"
          @contextmenu.prevent="showContextMenu($event, currentNode)"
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
      <div v-else class="empty-message">
        {{ fileSystemStore.viewMode === 'file' ? 'Please Upload File' : 'Please Parse Project' }}
      </div>
      <div v-if="showMenu" class="context-menu" :style="menuPosition">
        <div v-if="canCreateFiles" class="menu-item" @click="handleNewFile">New File</div>
        <div v-if="canCreateFiles" class="menu-item" @click="handleNewFolder">New Folder</div>
        <!-- <div v-if="canDelete" class="menu-item" @click="handleDelete">删除</div> -->
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, provide, inject, defineExpose, onMounted } from 'vue'
import {fetchFileModels, fetchImage, fetchProjectModels} from '../api'
import { useEditorStore } from '../stores/editor'
import { useFileSystemStore } from '../stores/fileSystem'
import { getAllFilesFromDirectory, buildFileTree, handleFiles } from '../utils/FileSolve'
import { TreeNode, processTreeData, clearTreeState, handleNodeClick, isHighlighted, getDisplayName } from '../utils/TreeSolve'
import { storageManager } from '../utils/StorageManager'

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
        name: 'node',
        type: 'structure'
      },
      {
        name: 'directory',
        type: 'directory',
        children: [
          { name: 'first_node', type: 'structure' },
          { name: 'second_node', type: 'structure' }
        ]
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
const treeData = ref({
  fileTree: null as TreeNode | null,
  structureTree: null as TreeNode | null
})

// 计算属性获取当前应该显示的树
const currentNode = computed(() => {
  return fileSystemStore.viewMode === 'file'
    ? treeData.value.fileTree
    : treeData.value.structureTree
})

// 切换展开/折叠状态
const toggleExpand = () => {
  console.log('切换展开状态:', {
    当前节点: currentNode.value?.name,
    展开状态: isExpanded.value,
    子节点数量: currentNode.value?.children?.length
  });
  isExpanded.value = !isExpanded.value;
}

const toggleViewMode = (view: 'file' | 'model') => {
  fileSystemStore.setViewMode(view)
}

// 点击元素
const handleNodeClickWrapper = (node: TreeNode) => {
  handleNodeClick(node, highlightedNodeName, selectedNode, currentPath);
}

// 添加获取节点完整路径的辅助函数
const getNodePath = (node: TreeNode): string => {
  const path: string[] = [];
  let current: TreeNode | undefined = node;

  while (current) {
    path.unshift(current.name);
    current = current.parent;
  }

  // 移除第一个元素（根节点）后返回路径
  return path.slice(1).join('/');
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

const openFolder = async () => {
  try {
    editorStore.setCurrentImage('');
    const dirHandle = await window.showDirectoryPicker()
    const files = await getAllFilesFromDirectory(dirHandle)
    if (files.length > 0) {
      await generateDirectoryTree(files, dirHandle)
    }
  } catch (error) {
    if (error instanceof Error && error.name !== 'AbortError') {
      console.error('Directory Solve Failure:', error)
      errorMessage.value = error.message
    }
  }
}

const openFile = async () => {
  try {
    editorStore.setCurrentImage('');
    const [fileHandle] = await window.showOpenFilePicker({
      types: [{
        description: 'Text Files',
        accept: {
          'text/*': ['.txt', '.sysml']
        }
      }]
    })
    const file = await fileHandle.getFile()
    // 创建一个新的File对象，确保有正确的路径
    const newFile = new File([file], file.name, { type: file.type })
    await generateDirectoryTree([newFile], fileHandle)
    
    /*// 自动触发解析
    if (fileSystemStore.viewMode === 'structure') {
      await parseFile()
    }*/
  } catch (error) {
    if (error instanceof Error && error.name !== 'AbortError') {
      console.error('File Solve Failure:', error)
      errorMessage.value = error.message
    }
  }
}

const creatProject = async () => {
  try {
    editorStore.setCurrentImage('');
    const dirHandle = await window.showDirectoryPicker()

    // 让用户输入项目名称
    const projectName = prompt('Please Input Project Name:')
    if (!projectName) return

    // 在选择的文件夹下创建项目文件夹
    const projectDirHandle = await dirHandle.getDirectoryHandle(projectName, { create: true })

    // 在项目文件夹中创建 model.sysml 文件
    const fileHandle = await projectDirHandle.getFileHandle('model.sysml', { create: true })
    const writable = await fileHandle.createWritable()
    await writable.write('')
    await writable.close()

    // 构建文件路径
    const filePath = `${projectName}/model.sysml`

    // 保存到 fileSystemStore
    await fileSystemStore.createFile(filePath, '', fileHandle)

    // 创建并设置 formData
    const formData = new FormData()
    formData.append('root', projectName)
    const file = new File([''], 'model.sysml', { type: 'text/plain' })
    formData.append('files[]', file, filePath)

    // 设置当前项目信息
    fileSystemStore.setFormData(formData)
    fileSystemStore.setCurrentHandle(projectDirHandle)

    // 重新生成目录树
    await generateDirectoryTree([file], projectDirHandle)

    // 刷新树视图
    refreshTree()
    console.log('treeData', treeData)
  } catch (error) {
    if (error instanceof Error && error.name !== 'AbortError') {
      console.error('Create Project Failure:', error)
      errorMessage.value = error.message
    }
  }
}

// 生成目录结构树的函数
const generateDirectoryTree = async (
  files: File[],
  handle: FileSystemDirectoryHandle | FileSystemFileHandle
) => {
  try {
    // 处理文件并保存到 store，同时保存返回的 formData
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
    
    // 清空文件树和结构树
    treeData.value = {
      fileTree: null,
      structureTree: null
    }
    
    // 生成新的文件树
    if (fileSystemStore.fileContents.size > 0) {
      treeData.value.fileTree = buildFileTree(Array.from(fileSystemStore.fileContents.entries())
        .map(([path, file]) => ({
          path,
          name: path.split('/').pop() || '',
          content: file.content
        })))
      treeData.value.fileTree.name = handle.name
    }
    
    console.log("树结构 ", treeData)
    // 保存 formData 到 store 中
    fileSystemStore.setFormData(formData)
    fileSystemStore.setCurrentHandle(handle)
  } catch (error) {
    if (error instanceof Error) {
      errorMessage.value = error.message
      editorStore.setErrorMessage(error.message)
    }
  }
}

// 解析项目的函数
const parseProject = async () => {
  const handle = fileSystemStore.getCurrentHandle()

  if (!handle) {
    errorMessage.value = 'Cannot Get File Handle'
    editorStore.setErrorMessage('Cannot Get File Handle')
    return
  }

  try {
    const formData = new FormData()
    formData.append('root', handle.name)

    if (handle instanceof FileSystemDirectoryHandle) {
      // 如果是目录句柄，获取所有文件
      const files = await getAllFilesFromDirectory(handle)
      if (files.length === 0) {
        errorMessage.value = 'Project Folder Is Empty'
        editorStore.setErrorMessage('Project Folder Is Empty')
        return
      }
      // 添加所有文件到 FormData
      for (const file of files) {
        formData.append('files[]', file, file.webkitRelativePath)
      }
    } else if (handle instanceof FileSystemFileHandle) {
      // 如果是文件句柄，只处理单个文件
      const file = await handle.getFile()
      const filePath = file.name
      const fileContent = fileSystemStore.getFile(filePath)
      
      if (!fileContent) {
        throw new Error('Cannot Get File Content')
      }
      
      const newFile = new File([fileContent.content], filePath, { type: 'text/plain' })
      formData.append('files[]', newFile, filePath)
    }

    // 保存 FormData 到 store
    fileSystemStore.setFormData(formData)

    // 解析项目
    await parseAndSaveProject(formData, handle)
  } catch (error) {
    if (error instanceof Error) {
      errorMessage.value = error.message
      editorStore.setErrorMessage(error.message)
    }
  }
}

const parseFile = async () => {
  const selectedPath = selectedNode.value?.filePath || fileSystemStore.fileContents.keys().next().value
  if (!selectedPath) {
    errorMessage.value = 'Please Select File To Parse'
    editorStore.setErrorMessage('Please Select File To Parse')
    return
  }

  const handle = fileSystemStore.getCurrentHandle()
  if (!handle) {
    errorMessage.value = 'Cannot Get File Handle'
    editorStore.setErrorMessage('Cannot Get File Handle')
    return
  }

  try {
    const formData = new FormData()
    formData.append('root', handle.name)
    
    // 获取文件内容
    const fileContent = fileSystemStore.getFile(selectedPath)
    if (!fileContent) {
      throw new Error('Cannot Get File Content')
    }
    
    // 创建文件对象
    const file = new File([fileContent.content], selectedPath.split('/').pop() || '', 
      { type: 'text/plain' })
    formData.append('files[]', file, selectedPath)
    
    // 保存FormData到store
    fileSystemStore.setFormData(formData)
    
    // 解析文件
    await parseAndSaveFile(formData, handle, selectedPath)
  } catch (error) {
    if (error instanceof Error) {
      errorMessage.value = error.message
      editorStore.setErrorMessage(error.message)
    }
  }
}

const parseFileImage = async () => {
  if (!selectedNode.value) {
    errorMessage.value = 'Please Select File To Parse'
    editorStore.setErrorMessage('Please Select File To Parse')
    return
  }

  const selectedPath = selectedNode.value.filePath
  console.log(selectedPath)
  const handle = fileSystemStore.getCurrentHandle()

  if (!handle) {
    errorMessage.value = 'Cannot Get File Handle'
    editorStore.setErrorMessage('Cannot Get File Handle')
    return
  }

  try {
    const formData = new FormData()
    formData.append('root', handle.name)

    if (handle instanceof FileSystemDirectoryHandle) {
      // 如果是目录句柄，获取所有文件
      const files = await getAllFilesFromDirectory(handle)
      if (files.length === 0) {
        errorMessage.value = 'Project Folder Is Empty'
        editorStore.setErrorMessage('Project Folder Is Empty')
        return
      }
      // 添加所有文件到 FormData
      for (const file of files) {
        formData.append('files[]', file, file.webkitRelativePath)
      }
    } else if (handle instanceof FileSystemFileHandle) {
      // 如果是文件句柄，只处理单个文件
      const fileContent = fileSystemStore.getFile(selectedPath)
      if (!fileContent) {
        throw new Error('Cannot Get File Content')
      }
      const file = new File([fileContent.content], selectedPath.split('/').pop() || '', 
        { type: 'text/plain' })
      formData.append('files[]', file, selectedPath)
    }

    // 保存 FormData 到 store
    fileSystemStore.setFormData(formData)

    // 解析项目
    await parseAndSaveImage(formData, handle, selectedPath)
  } catch (error) {
    if (error instanceof Error) {
      errorMessage.value = error.message
      editorStore.setErrorMessage(error.message)
    }
  }
}

// 导出方法
defineExpose({
  openFolder,
  openFile,
  creatProject,
  parseProject,
  parseFile,
  parseFileImage,
})
const parseAndSaveFile = async (
    formData: FormData,
    handle: FileSystemDirectoryHandle | FileSystemFileHandle,
    selectedPath: any
) => {
  try {
    // 直接使用传入的 formData 获取模型数据
    const modelData = await fetchFileModels(formData,selectedPath)
    if (modelData) {
      if (modelData.message) {
        errorMessage.value = modelData.message
        editorStore.setErrorMessage(modelData.message)
      } else {
        console.log(modelData)
        errorMessage.value = ''
        editorStore.setErrorMessage('')

        // 保存结构树
        treeData.value.structureTree = processTreeData(modelData.root)
        console.log('treeData', treeData.value.structureTree)
        // 保存项目数据到历史记录
        if (modelData.images) {
          const projectName = handle instanceof FileSystemDirectoryHandle
              ? handle.name
              : handle instanceof FileSystemFileHandle
                  ? handle.name.split('.')[0]
                  : 'unnamed_project';

          fileSystemStore.setCurrentProjectName(projectName);

          const projectData = {
            name: projectName,
            root: modelData.root,
            fileSystem: fileSystemStore.fileContents,
            images: new Map(modelData.images.map(item => [item.imageFilePath, item.imageData])),
            timestamp: Date.now()
          };
          await storageManager.saveProject(projectData);
        }
      }
    }
  } catch (error) {
    if (error instanceof Error) {
      errorMessage.value = error.message
      editorStore.setErrorMessage(error.message)
    }
  }
}
const parseAndSaveImage = async (
    formData: FormData,
    handle: FileSystemDirectoryHandle | FileSystemFileHandle,
    selectedPath: any
) => {
  try {
    const modelData = await fetchImage(formData,selectedPath)
    if (modelData) {
      if (modelData.message) {
        errorMessage.value = modelData.message
        editorStore.setErrorMessage(modelData.message)
      } else {
        console.log(modelData)
        errorMessage.value = ''
        editorStore.setErrorMessage('')
        
        // 如果存在图像数据，更新到 editorStore
        if (modelData.images && modelData.images.length > 0) {
          const firstImage = modelData.images[0];
          console.log('firstImage', firstImage)
          editorStore.setCurrentImage(`data:image/svg+xml;base64,${firstImage.imageData}`);
        }

        treeData.value.structureTree = processTreeData(modelData.root)
        
        if (modelData.images) {
          const projectName = handle instanceof FileSystemDirectoryHandle
              ? handle.name
              : handle instanceof FileSystemFileHandle
                  ? handle.name.split('.')[0]
                  : 'unnamed_project';

          fileSystemStore.setCurrentProjectName(projectName);

          const projectData = {
            name: projectName,
            root: modelData.root,
            fileSystem: fileSystemStore.fileContents,
            images: new Map(modelData.images.map(item => [item.imageFilePath, item.imageData])),
            timestamp: Date.now()
          };
          await storageManager.saveProject(projectData);
        }
      }
    }
  } catch (error) {
    if (error instanceof Error) {
      errorMessage.value = error.message
      editorStore.setErrorMessage(error.message)
    }
  }
}
// const parseFileAndImages = async (files: File[]) => {}
// 获取模型树并保存记录的函数
const parseAndSaveProject = async (
  formData: FormData,
  handle: FileSystemDirectoryHandle | FileSystemFileHandle
) => {
  try {
    // 直接使用传入的 formData 获取模型数据
    const modelData = await fetchProjectModels(formData)
    if (modelData) {
      console.log(modelData)
      if (modelData.message) {
        errorMessage.value = modelData.message
        editorStore.setErrorMessage(modelData.message)
      } else {
        errorMessage.value = ''
        editorStore.setErrorMessage('')
        // 保存结构树
        treeData.value.structureTree = processTreeData(modelData.root)

        // 保存项目数据到历史记录
        if (modelData.images) {
          const projectName = handle instanceof FileSystemDirectoryHandle
            ? handle.name
            : handle instanceof FileSystemFileHandle
              ? handle.name.split('.')[0]
              : 'unnamed_project';

          fileSystemStore.setCurrentProjectName(projectName);

          const projectData = {
            name: projectName,
            root: modelData.root,
            fileSystem: fileSystemStore.fileContents,
            images: new Map(modelData.images.map(item => [item.imageFilePath, item.imageData])),
            timestamp: Date.now()
          };
          await storageManager.saveProject(projectData);
        }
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

// 添加显示历史记录的方法(保留，以后要用)
/*const showHistory = async () => {
  try {
    const projects = await storageManager.getAllProjects();
    if (projects.length === 0) {
      errorMessage.value = '没有历史记录';
      return;
    }

    // 创建历史记录选择对话框
    const dialog = document.createElement('div');
    dialog.style.position = 'fixed';
    dialog.style.top = '50%';
    dialog.style.left = '50%';
    dialog.style.transform = 'translate(-50%, -50%)';
    dialog.style.backgroundColor = 'white';
    dialog.style.padding = '20px';
    dialog.style.borderRadius = '8px';
    dialog.style.boxShadow = '0 2px 10px rgba(0,0,0,0.1)';
    dialog.style.zIndex = '1000';
    dialog.style.display = 'flex';
    dialog.style.flexDirection = 'column';
    dialog.style.gap = '10px';

    projects.forEach(project => {
      const btn = document.createElement('button');
      btn.textContent = `${project.name} (${new Date(project.timestamp).toLocaleString()})`;
      btn.onclick = async () => {
        try {
          console.log('开始恢复项目:', project.name);

          // 恢复项目状态
          currentNode.value = processTreeData(project.root);
          console.log('已恢复项目状态:', currentNode.value);

          // 更新文件系统
          fileSystemStore.clearFiles();
          for (const [path, content] of project.fileSystem.entries()) {
            console.log('正在恢复文件:', path, content);
            fileSystemStore.saveFile(path, content.content);
          }

          // 设置当前项目名称
          fileSystemStore.setCurrentProjectName(project.name);
          console.log('已设置当前项目名称:', project.name);

          // 重置编辑器状态
          editorStore.$reset(); // 使用 pinia 的 $reset 方法完全重置状态

          // 清除报错
          errorMessage.value = '';

          // 清除高亮状态
          highlightedNodeName.value = '';
          selectedNode.value = null;

          document.body.removeChild(dialog);
          document.removeEventListener('click', handleClickOutside);

          console.log('项目恢复完成');
        } catch (error) {
          console.error('恢复历史记录失败:', error);
          errorMessage.value = '恢复历史记录失败';
        }
      };
      dialog.appendChild(btn);
    });
    document.body.appendChild(dialog);

    // 点击外部关闭历史记录
    const handleClickOutside = (e: MouseEvent) => {
      if (!dialog.contains(e.target as Node) && document.body.contains(dialog)) {
        document.body.removeChild(dialog);
        document.removeEventListener('click', handleClickOutside);
      }
    };

    requestAnimationFrame(() => {
      document.addEventListener('click', handleClickOutside);
    });
  } catch (error) {
    errorMessage.value = '加载历史记录失败';
  }
};*/

onMounted(() => {
  if (props.initialNode) {
    if (fileSystemStore.viewMode === 'file') {
      treeData.value.fileTree = props.initialNode;
    } else {
      treeData.value.structureTree = props.initialNode;
    }
  }
});

// 右键菜单状态
const showMenu = ref(false)
const menuPosition = ref({ top: '0px', left: '0px' })
const menuTargetNode = ref<TreeNode | null>(null)

// 计算是否可以创建文件
const canCreateFiles = computed(() => {
  if (!menuTargetNode.value) return false
  // 检查是否为目录且当前句柄是目录类型
  return menuTargetNode.value.type === 'directory' &&
         fileSystemStore.getCurrentHandle() instanceof FileSystemDirectoryHandle
})

// 计算是否可以删除
const canDelete = computed(() => {
  if (!menuTargetNode.value) return false
  // 检查是否为根节点
  const isRoot = !menuTargetNode.value.parent
  return !isRoot // 只要不是根节点就可以删除
})

// 显示右键菜单
const showContextMenu = (event: MouseEvent, node: TreeNode) => {
  if (fileSystemStore.viewMode !== 'file') return


  // 如果当前句柄是文件类型，不显示右键菜单
  if (fileSystemStore.getCurrentHandle() instanceof FileSystemFileHandle) return

  event.preventDefault()
  // 先关闭已存在的菜单
  showMenu.value = false

  // 延迟设置新菜单，确保之前的菜单已关闭
  setTimeout(() => {
    menuTargetNode.value = node
    showMenu.value = true
    menuPosition.value = {
      top: `${event.clientY}px`,
      left: `${event.clientX}px`
    }

    // 点击或右键其他地方关闭菜单
    const closeMenu = (e: MouseEvent) => {
      if (e.type === 'contextmenu') {
        e.preventDefault()
      }
      showMenu.value = false
      document.removeEventListener('click', closeMenu)
      document.removeEventListener('contextmenu', closeMenu)
    }

    document.addEventListener('click', closeMenu)
    document.addEventListener('contextmenu', closeMenu)
  }, 0)
}

// 获取目标目录
const getTargetDirectory = (node: TreeNode): TreeNode => {
  if (node.type === 'directory') return node
  return node.parent || node
}

// 处理新建文件
const handleNewFile = async () => {
  if (!menuTargetNode.value) return
  const targetDir = getTargetDirectory(menuTargetNode.value)
  const fileName = prompt('Please Input File Name:')
  if (!fileName) return

  try {
    // 获取根目录句柄
    const rootHandle = fileSystemStore.getCurrentHandle()
    if (!(rootHandle instanceof FileSystemDirectoryHandle)) {
      throw new Error('Cannot Access Directory')
    }

    // 获取目标路径的各个部分
    const pathParts = getNodePath(targetDir).split('/')

    // 递归获取或创建目标文件夹
    let currentHandle = rootHandle
    for (const part of pathParts) {
      if (part) {
        currentHandle = await currentHandle.getDirectoryHandle(part, { create: true })
      }
    }

    // 确保文件名有.sysml后缀
    const fullFileName = fileName.endsWith('.sysml') ? fileName : `${fileName}.sysml`

    // 在目标文件夹中创建文件
    const fileHandle = await currentHandle.getFileHandle(fullFileName, { create: true })
    const writable = await fileHandle.createWritable()
    await writable.write('')
    await writable.close()

    // 构建完整路径
    const fullPath = pathParts.length > 0
      ? `${pathParts.join('/')}/${fullFileName}`
      : fullFileName

    // 在内存中保存文件信息和句柄
    await fileSystemStore.createFile(fullPath, '', fileHandle)

    // 如果是根节点，直接在根目录创建文件
    if (pathParts.length === 1 && pathParts[0] === '') {
      const fullFileName = fileName.endsWith('.sysml') ? fileName : `${fileName}.sysml`
      const fileHandle = await rootHandle.getFileHandle(fullFileName, { create: true })
      const writable = await fileHandle.createWritable()
      await writable.write('')
      await writable.close()

      await fileSystemStore.createFile(fullFileName, '', fileHandle)

      const formData = fileSystemStore.getFormData() || new FormData()
      const file = new File([''], fullFileName, { type: 'text/plain' })
      formData.append('files[]', file, fullFileName)
      fileSystemStore.setFormData(formData)
    } else {
      // 非根节点的原有逻辑
      let currentHandle = rootHandle
      for (const part of pathParts) {
        if (part) {
          currentHandle = await currentHandle.getDirectoryHandle(part, { create: true })
        }
      }

      const fullFileName = fileName.endsWith('.sysml') ? fileName : `${fileName}.sysml`
      const fileHandle = await currentHandle.getFileHandle(fullFileName, { create: true })
      const writable = await fileHandle.createWritable()
      await writable.write('')
      await writable.close()

      const fullPath = pathParts.length > 0
        ? `${pathParts.join('/')}/${fullFileName}`
        : fullFileName

      await fileSystemStore.createFile(fullPath, '', fileHandle)

      const formData = fileSystemStore.getFormData() || new FormData()
      const file = new File([''], fullFileName, { type: 'text/plain' })
      formData.append('files[]', file, fullPath)
      fileSystemStore.setFormData(formData)
    }

    refreshTree()
  } catch (error) {
    console.error('Create File Failure:', error)
    errorMessage.value = 'Create File Failure'
  }
}

// 处理新建文件夹
const handleNewFolder = async () => {
  if (!menuTargetNode.value) return
  const targetDir = getTargetDirectory(menuTargetNode.value)
  const folderName = prompt('Please Input Folder Name:')
  if (!folderName) return

  try {
    const rootHandle = fileSystemStore.getCurrentHandle()
    if (!(rootHandle instanceof FileSystemDirectoryHandle)) {
      throw new Error('Invalid Root Directory Handle')
    }

    const pathParts = getNodePath(targetDir).split('/')

    // 如果是根节点，直接在根目录创建文件夹
    if (pathParts.length === 1 && pathParts[0] === '') {
      await fileSystemStore.createFolder(folderName)
    } else {
      const fullPath = getNodePath(targetDir)
        ? `${getNodePath(targetDir)}/${folderName}`
        : folderName
      await fileSystemStore.createFolder(fullPath)
    }

    refreshTree()
  } catch (error) {
    console.error('Create Folder Failure:', error)
    errorMessage.value = 'Create Folder Failure'
  }
}

// 处理删除
const handleDelete = async () => {
  if (!menuTargetNode.value) return
  if (!confirm('Are You Sure To Delete?')) return

  const path = getNodePath(menuTargetNode.value)
  await fileSystemStore.deleteNode(path)
  let rootNode = treeData.value.fileTree
  console.log("rootNode", rootNode)
  // 构建路径（从叶子节点到根节点）
  while (rootNode?.parent) {
    rootNode = rootNode.parent
  }
  console.log("rootNode", rootNode)
  treeData.value.fileTree = null
  clearTreeState(
        { isRoot: props.isRoot, initialNode: props.initialNode },
        highlightedNodeName,
        selectedNode,
        currentNode,
        isExpanded,
        errorMessage
  )
  treeData.value.fileTree = props.initialNode

  console.log("treeData", treeData)
  console.log("rootNode", rootNode)

  //treeData.value.fileTree = rootNode

}

// 刷新树
const refreshTree = () => {
  if (fileSystemStore.fileContents.size > 0) {
    const newTree = buildFileTree(Array.from(fileSystemStore.fileContents.entries())
      .map(([path, file]) => ({
        path,
        name: path.split('/').pop() || '',
        content: file.content
      })))

    // 保持原来的根节点名称
    newTree.name = fileSystemStore.getCurrentHandle()?.name || 'root'

    // 如果menuTargetNode存在，获取从根节点到当前节点的路径
    if (menuTargetNode.value) {
      const nodePath: string[] = []
      let currentNode = menuTargetNode.value

      // 构建路径（从叶子节点到根节点）
      while (currentNode) {
        nodePath.unshift(currentNode.name)
        currentNode = currentNode.parent
      }

      // 在新树中找到对应路径的节点
      let targetNodeInNewTree = newTree
      for (let i = 1; i < nodePath.length; i++) {  // 从1开始跳过根节点
        const childName = nodePath[i]
        const foundNode = targetNodeInNewTree.children?.find(child => child.name === childName)
        if (!foundNode) break
        targetNodeInNewTree = foundNode
      }

      // 更新对应节点的内容
      if (targetNodeInNewTree) {
        treeData.value.fileTree = targetNodeInNewTree
      }
    }
    console.log("treeData", treeData)
  }
}
</script>

<style scoped>
.tree-container {
  width: 100%;
  height: 100%;
  overflow-x: auto;
  min-width: 0;
}

.tree-node {
  line-height: 1.2;
  white-space: nowrap;
  min-width: fit-content;
  padding: 0 2px;
}

.node-content {
  cursor: pointer;
  padding: 2px 5px;
  display: flex;
  align-items: center;
  white-space: nowrap;
  min-width: fit-content;
}

.expand-icon {
  margin-right: 4px;
  font-size: 0.8em;
  cursor: pointer;
}

.node-children {
  margin-left: 1.5em;
  margin-top: -2px;
  min-width: fit-content;
}

.highlighted {
  background-color: #e0f7fa;
}

.current-path {
  font-weight: bold;
  margin: 10px 0;
  padding: 5px 8px;
  border-bottom: 1px solid #eee;
}

.tree-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 5px;
}

.upload-container {
  display: flex;
  align-items: center;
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

.history-btn {
  background-color: #2196F3;
  color: white;
  padding: 6px 12px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  margin-right: 10px;
  font-size: 14px;
}

.history-btn:hover {
  background-color: #1976D2;
}

.view-mode-btn {
  background-color: #2196F3;
  color: white;
  padding: 6px 12px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  margin-right: 10px;
  font-size: 14px;
}

.view-mode-btn:hover {
  background-color: #1976D2;
}

.context-menu {
  position: fixed;
  background: white;
  border: 1px solid #ccc;
  border-radius: 4px;
  padding: 5px 0;
  box-shadow: 2px 2px 5px rgba(0,0,0,0.2);
  z-index: 1000;
}

.menu-item {
  padding: 8px 20px;
  cursor: pointer;
}

.menu-item:hover {
  background-color: #f5f5f5;
}

.view-tabs {
  flex-shrink: 0; /* 防止标签栏被压缩 */
  display: flex;
  gap: 2px;
  padding: 4px 8px 0;
  background-color: #e8e8e8;
}

.tab {
  padding: 4px 12px;
  border-radius: 4px 4px 0 0;
  font-size: 12px;
  cursor: pointer;
  background-color: #f0f0f0;
  border: 1px solid #ddd;
  border-bottom: none;
  width: 70px;
  transition: background-color 0.3s;
}

.file-tab {
  color: #333;
}

.file-tab.active {
  background-color: #2196F3;
  color: white;
  border-color: #1976D2;
}

.model-tab {
  color: #333;
}

.model-tab.active {
  background-color: #2196F3;
  color: white;
  border-color: #1976D2;
}
</style>

