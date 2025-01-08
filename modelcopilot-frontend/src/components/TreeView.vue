<template>
  <div>
    <div class="tree-header">
      <div v-if="isRoot" class="upload-container">
        <!-- <button class="history-btn" @click="showHistory">历史记录</button> -->
        <!-- <button class="upload-btn" @click="triggerFileUpload">上传文件/文件夹</button> -->
        <button class="view-mode-btn" @click="fileSystemStore.toggleViewMode()">
          {{ fileSystemStore.viewMode === 'file' ? '切换到结构视图' : '切换到文件视图' }}
        </button>
      </div>
    </div>
    <div v-if="isRoot" class="current-path">
      当前路径: {{ currentPath }}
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
    <div v-else class="empty-message">
      {{ fileSystemStore.viewMode === 'file' ? '请上传文件' : '请解析项目' }}
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, provide, inject, defineExpose, onMounted } from 'vue'
import { fetchModels } from '../api'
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
  return path.join('/');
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
    // 直接请求文件夹句柄
    const dirHandle = await window.showDirectoryPicker()
    const files = await getAllFilesFromDirectory(dirHandle)
    if (files.length > 0) {
      await generateDirectoryTree(files, dirHandle)
    }
  } catch (error) {
    if (error instanceof Error && error.name !== 'AbortError') {
      console.error('文件夹处理失败:', error)
      errorMessage.value = error.message
    }
  }
}

const openFile = async () => {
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
    await generateDirectoryTree([file], fileHandle)
  } catch (error) {
    if (error instanceof Error && error.name !== 'AbortError') {
      console.error('文件处理失败:', error)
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
    // 生成文件树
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
  // TODO: 解析项目
  const formData = fileSystemStore.getFormData()
  const handle = fileSystemStore.getCurrentHandle()
  console.log(formData)
  console.log(handle)
  if (!formData || !handle) {
    errorMessage.value = '没有可用的项目数据'
    return
  }

  await parseAndSaveProject(formData, handle)
}

const parseFile = async () => {
  // TODO: 解析单个文件
  const formData = fileSystemStore.getFormData()
  const handle = fileSystemStore.getCurrentHandle()

  if (!formData || !handle) {
    errorMessage.value = '没有可用的项目数据'
    return
  }

}

const parseFileImage = async () => {
  // TODO: 解析单个文件并保存图片
}

// 导出方法
defineExpose({
  openFolder,
  openFile,
  parseProject,
  parseFile,
  parseFileImage
})

// 获取模型树并保存记录的函数
const parseAndSaveProject = async (
  formData: FormData,
  handle: FileSystemDirectoryHandle | FileSystemFileHandle
) => {
  try {
    // 直接使用传入的 formData 获取模型数据
    console.log(formData)
    const modelData = await fetchModels(formData)
    if (modelData) {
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
</script>

<style scoped>
.tree-node {
  line-height: 1.2;
}

.node-content {
  cursor: pointer;
  padding: 2px 0;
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
  margin-top: -2px;
}

.highlighted {
  background-color: #e0f7fa;
}

.current-path {
  font-weight: bold;
  margin: 10px 0;
  padding: 5px 0;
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
</style>
