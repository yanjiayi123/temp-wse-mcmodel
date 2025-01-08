import { Ref } from 'vue'
import { useEditorStore } from '../stores/editor'
import { useFileSystemStore } from '../stores/fileSystem'
import { typeIconMap } from '../config'

// 定义树节点接口
export interface TreeNode {
  name: string          // 节点名称
  children?: TreeNode[] // 子节点数组
  parent?: TreeNode     // 父节点引用
  type: 'directory' | string // 节点类型
  content?: string      // 文件内容
  filePath?: string     // 文件路径
  [key: string]: any    // 其他可能的属性
}

// 重建父节点引用
export const rebuildParentReferences = (node: TreeNode, parent?: TreeNode) => {
  node.parent = parent;
  (node.children || []).forEach(child => rebuildParentReferences(child, node))
}

// 处理返回数据时重建父节点引用
export const processTreeData = (data: TreeNode) => {
  rebuildParentReferences(data)
  return data
}

// 获取节点完整路径
export const getNodePath = (node: TreeNode): string => {
  const paths: string[] = [node.name]
  let current = node
  while (current.parent) {
    paths.unshift(current.parent.name)
    current = current.parent
  }
  return paths.join('/')
}

// 查找目录下第一个文件节点
export const findFirstFileNode = (node: TreeNode): TreeNode | null => {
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

// 处理节点点击事件
export const handleNodeClick = (
  node: TreeNode,
  highlightedNodeName: Ref<string>,
  selectedNode: Ref<TreeNode | null>,
  currentPath: Ref<string>
) => {
  const editorStore = useEditorStore()
  const fileSystemStore = useFileSystemStore()

  highlightedNodeName.value = node.type + node.name
  selectedNode.value = node
  
  if (node.type != 'directory') {
    if (node.filePath) {
      const fileData = fileSystemStore.getFile(node.filePath)
      
      if (fileData) {
        editorStore.setContent(fileData.content)
        editorStore.setFilePath(node.filePath)
        editorStore.setStructurePath(currentPath.value)
      }
    }
  } else if (node.type === 'directory') {
    const firstFileNode = findFirstFileNode(node)
    if (firstFileNode && firstFileNode.filePath) {
      const fileData = fileSystemStore.getFile(firstFileNode.filePath)
      
      if (fileData) {
        editorStore.setContent(fileData.content)
        editorStore.setFilePath(firstFileNode.filePath)
        editorStore.setStructurePath(currentPath.value)
      }
    }
  }
}

// 高亮判断
export const isHighlighted = (node: TreeNode, selectedNode: Ref<TreeNode | null>) => {
  if (!selectedNode.value) return false
  
  // 比对节点路径
  const pathMatch = getNodePath(node) === getNodePath(selectedNode.value)
  
  // 比对文件路径（如果存在）
  const filePathMatch = node.filePath && selectedNode.value.filePath 
    ? node.filePath === selectedNode.value.filePath
    : false
    
  // 返回任一匹配结果
  return pathMatch && filePathMatch
}

// 清理树状态
export const clearTreeState = (
  props: { isRoot: boolean, initialNode: TreeNode },
  highlightedNodeName: Ref<string>,
  selectedNode: Ref<TreeNode | null>,
  currentNode: Ref<TreeNode>,
  isExpanded: Ref<boolean>,
  errorMessage: Ref<string>
) => {
  if (props.isRoot) {
    highlightedNodeName.value = ''
    selectedNode.value = null
    currentNode.value = props.initialNode
    isExpanded.value = true
    errorMessage.value = ''
  }
}

export const getDisplayName = (node: TreeNode): string => {
  if (node.type) {
    //return `[${node.type}] ${node.name}`
    //return `${node.name}`
    const icon = typeIconMap[node.type] || '⭐' // 如果没有匹配的图标，使用问号图标
    return `${icon} ${node.name}`
  } else {
    return `${node.name}`
  }
}