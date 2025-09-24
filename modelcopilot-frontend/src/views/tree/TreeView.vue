<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick, computed } from 'vue'
import { ElDropdown, ElDropdownMenu, ElDropdownItem, ElMessageBox } from 'element-plus'
import { ElTree } from 'element-plus'
import { treeSolve } from '@/views/tree/TreeSolve'
import {fileSolve, toViewType} from "@/components/file/FileSolve";
import { Folder, Document, Menu } from '@element-plus/icons-vue'
import {menuSolve} from "@/views/menu/MenuSolve";
import type {ViewType} from "@/views/menu/api";

const tree = treeSolve()
const file = fileSolve()
const splitterY = ref(50) // 上树高度所占比例
let isDragging = false // 开始拖动边界
const buttonContainer = ref<HTMLElement>() // 小按钮栏容器
const visibleButtons = ref<any[]>([]) // 可见按钮
const hiddenButtons = ref<any[]>([]) // 隐藏按钮

// 拖拽相关状态
const isDraggingNodes = ref(false) // 是否正在拖拽节点
const dragSourceNode = ref<any>(null) // 拖拽源节点
const dragTargetNode = ref<any>(null) // 拖拽目标节点
const dragData = ref<any[]>([]) // 拖拽的数据
// 顶部栏按钮数组
const topBarButtons = [
  {
    title: 'Upload Folder',
    action: () => tree.uploadFolder(),
    icon: '<path d="M18 10h-1.26A8 8 0 1 0 9 20h9a5 5 0 0 0 0-10z" stroke="currentColor" stroke-width="2" fill="none"/>' +
          '<path d="M12 16v-6m0 0l2.5 2.5M12 10l-2.5 2.5" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>'
  },
  {
    title: 'New Model',
    action: () => tree.newFile(),
    icon: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8l-6-6z" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/><path d="M14 2v6h6M12 15v-3m-1.5 1.5H14" stroke-width="2" stroke-linecap="round"/>'
  },
  {
    title: 'New Project',
    action: () => menuSolve().showNewProjectDialog = true,
    icon: '<path d="M22 19a2 2 0 01-2 2H4a2 2 0 01-2-2V5a2 2 0 012-2h5l2 3h9a2 2 0 012 2zM12 11v6m-3-3h6" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>'
  },
  {
    title: 'Projects List',
    action: () => tree.showHistory(),
    icon: '<circle cx="3" cy="5" r="1.5" stroke="currentColor" stroke-width="2" fill="currentColor"/><path d="M9 5h12" stroke="currentColor" stroke-width="2" stroke-linecap="round"/><circle cx="3" cy="12" r="1.5" stroke="currentColor" stroke-width="2" fill="currentColor"/><path d="M9 12h12" stroke="currentColor" stroke-width="2" stroke-linecap="round"/><circle cx="3" cy="19" r="1.5" stroke="currentColor" stroke-width="2" fill="currentColor"/><path d="M9 19h12" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>'
  },
  {
    title: 'Download Project',
    action: () => tree.downloadProject(),
    icon: '<path d="M12 2v12m0 0-3-3m3 3 3-3M3 15v4a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-4" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>'
  },
]

// 上下树分割线拖动逻辑
const startDrag = () => {
  isDragging = true
  document.addEventListener('mousemove', handleDrag)
  document.addEventListener('mouseup', stopDrag)
}
const handleDrag = (e: MouseEvent) => {
  if (!isDragging) return
  const container = document.querySelector('.tree-view')!.getBoundingClientRect()
  const newY = ((e.clientY - container.top) / container.height) * 100
  splitterY.value = Math.min(Math.max(newY, 15), 85)
}
const stopDrag = () => {
  isDragging = false
  document.removeEventListener('mousemove', handleDrag)
  document.removeEventListener('mouseup', stopDrag)
}

// 右键菜单
const contextMenuVisible = ref(false)
const menuPosition = ref({ x: 0, y: 0 })
const currentMenuType = ref<'directory' | 'structure'>('directory')
const currentMenuNode = ref<any>(null)

const showContextMenu = (e: MouseEvent, type: 'directory' | 'structure', node: any) => {
  e.preventDefault()
  currentMenuType.value = type
  currentMenuNode.value = node
  // 当结构树无法可视化时进行提示
  if (type === 'structure' && (!tree.canVisualPartial || getElementPath(node).length === 1)) {
    treeSolve().struCannotVisual()
  }
  menuPosition.value = { x: e.clientX, y: e.clientY }
  contextMenuVisible.value = true
}

const closeContextMenu = () => {
  contextMenuVisible.value = false
  currentMenuNode.value = null
}

// 动态计算可见按钮
const updateButtonVisibility = () => {
  nextTick(() => {
    if (!buttonContainer.value) return
    const containerWidth = buttonContainer.value.offsetWidth
    const buttons = buttonContainer.value.querySelectorAll('button')
    let totalWidth = 0
    const visible = []
    const hidden = []
    // 主按钮宽度
    const mainButton = buttons[0]
    totalWidth += mainButton.offsetWidth
    // 遍历小按钮
    for (let i = 1; i <= topBarButtons.length; i++) {
      const btnWidth = 30 // 小按钮宽度
      if (totalWidth + btnWidth <= containerWidth - 30) { // 保留扩展按钮空间
        totalWidth += btnWidth
        visible.push(topBarButtons[i - 1])
      } else {
        hidden.push(topBarButtons[i - 1])
      }
    }
    visibleButtons.value = visible
    hiddenButtons.value = hidden
  })
}

// 监听工具(调用可见按钮数量计算)
const resizeObserver = new ResizeObserver(updateButtonVisibility)

// 初始化样例数据
onMounted(() => {
  //tree.initSampleData()
  document.addEventListener('click', closeContextMenu)
  resizeObserver.observe(buttonContainer.value!)
  updateButtonVisibility()
})

onUnmounted(() => {
  document.removeEventListener('click', closeContextMenu)
  resizeObserver.disconnect()
})

const getElementPath = (node: any): string[] => {
  // 直接从节点数据中获取预先生成的路径
  const fullPath = node.struPath?.split('/').filter(Boolean) || []
  return fullPath.length > 0 ? fullPath : [node.name]
}

const handleMenuAction = (actionType: string) => {
  const path = currentMenuNode.value?.path || ''
  const elementPath = getElementPath(currentMenuNode.value)
  switch (actionType) {
    case 'createFile':
      tree.handleDirectoryAction('createFile', path)
      break
    case 'createFolder':
      tree.handleDirectoryAction('createFolder', path)
      break
    case 'delete':
      // 检查当前节点是否在多选列表中
      if (tree.selectedNodes.has(currentMenuNode.value.path)) {
        // 多选删除
        confirmDeleteMultiple(Array.from(tree.selectedNodes))
      } else {
        // 单个删除
        confirmDelete(path, currentMenuNode.value)
      }
      break
    case 'copy':
      // 检查当前节点是否在多选列表中
      if (tree.selectedNodes.has(currentMenuNode.value.path)) {
        // 多选复制
        const nodesToCopy = Array.from(tree.selectedNodes)
          .map(path => findNodeByPath(tree.directoryTree, path))
          .filter(Boolean)
        tree.copyNodes(nodesToCopy)
      } else {
        // 单个复制
        tree.copyNodes([currentMenuNode.value])
      }
      console.log(tree.copiedNodes)
      break
    case 'paste':
      tree.handleDirectoryAction('paste', path)
      break
    case 'rename':
      let name = ''
      let ext = ''
      if (currentMenuNode.value.type == 'file') {
        const nameSplit = currentMenuNode.value.name.split('.')
        ext = nameSplit.at(-1)
        name = nameSplit.splice(0, nameSplit.length-1)
      } else {
        name = currentMenuNode.value.name
      }
      menuSolve().renameDialog = {
        visible: true,
        path: currentMenuNode.value.path,
        name: name,
        fileExtension: ext,
        type: currentMenuNode.value.type,
      }
      break
    case 'visualize':
      tree.visualizeStructure(elementPath, path)
      break
  }
  closeContextMenu()
}

// 处理编译子菜单
const handleCompileWithViewType = (viewType: ViewType) => {
  const path = currentMenuNode.value?.path || ''
  // 静默更新viewtype
  menuSolve().setViewType(viewType)
  // 使用指定viewtype编译
  menuSolve().compileItemWithViewType(path, viewType)
  closeContextMenu()
}

// 确认删除函数
const confirmDelete = async (path: string, node: any) => {
  const isFolder = node.type === 'directory'
  const itemName = node.name
  const itemType = isFolder ? 'folder' : 'file'
  
  // 如果是文件夹，检查是否包含子文件
  let hasChildren = false
  if (isFolder && node.children && node.children.length > 0) {
    hasChildren = true
  }
  
  let message = `Are you sure to delete this ${itemType}?`
  if (isFolder && hasChildren) {
    message = `Are you sure to delete this folder and all its contents? This action cannot be undone.`
  } else if (isFolder) {
    message = `Are you sure to delete this empty folder?`
  } else {
    message = `Are you sure to delete this file? This action cannot be undone.`
  }
  
  try {
    await ElMessageBox.confirm(
      message,
      `Delete ${itemType.charAt(0).toUpperCase() + itemType.slice(1)}`,
      { 
        type: 'warning', 
        confirmButtonText: 'Delete', 
        cancelButtonText: 'Cancel',
        confirmButtonClass: 'el-button--danger'
      }
    )
    
    // 用户确认删除，执行删除操作
    tree.handleDirectoryAction('delete', path)
    
  } catch (error) {
    // 用户取消删除，不做任何操作
    console.log('Delete cancelled by user')
  }
}

// 多选删除确认函数
const confirmDeleteMultiple = async (nodePaths: string[]) => {
  const itemCount = nodePaths.length
  const itemType = itemCount === 1 ? 'item' : 'items'
  
  try {
    await ElMessageBox.confirm(
      `Are you sure to delete ${itemCount} ${itemType}? This action cannot be undone.`,
      `Delete ${itemCount} ${itemType}`,
      { 
        type: 'warning', 
        confirmButtonText: 'Delete', 
        cancelButtonText: 'Cancel',
        confirmButtonClass: 'el-button--danger'
      }
    )
    
    // 用户确认删除，执行删除操作
    await tree.deleteSelectedNodes(new Set(nodePaths))
    // 清除选择
    tree.selectedNodes.clear()
    tree.lastSelectedNode = null
    
  } catch (error) {
    // 用户取消删除，不做任何操作
    console.log('Delete cancelled by user')
  }
}

const expandedKeys = computed(() => {
  return Array.from(tree.expandedPaths)
})

const handleNodeExpand = (node: any) => {
  tree.expandedPaths.add(node.id)
}

const handleNodeCollapse = (node: any) => {
  tree.expandedPaths.delete(node.id)
}

// 目录树节点多选
const handleNodeClick = (node: any, event: MouseEvent) => {
  closeContextMenu()
  
  // 禁止根节点被选中（根节点的 path 为空字符串）
  if (node.path === '') {
    return
  }
  
  // 处理多选
  if (event.ctrlKey) {
    // Ctrl 点击：切换选中状态
    if (tree.selectedNodes.has(node.path)) {
      tree.selectedNodes.delete(node.path)
      // 如果删除的是最后选中的节点，清空最后选中节点
      if (tree.lastSelectedNode === node.path) {
        tree.lastSelectedNode = null
      }
    } else {
      tree.selectedNodes.add(node.path)
      tree.lastSelectedNode = node.path
    }
    return
  } else if (event.shiftKey && tree.lastSelectedNode) {
    // Shift 点击：范围选择
    const nodes = getAllNodes(tree.directoryTree)
    const lastSelectedIndex = nodes.findIndex(n => n.path === tree.lastSelectedNode)
    const currentIndex = nodes.findIndex(n => n.path === node.path)
    if (lastSelectedIndex !== -1 && currentIndex !== -1) {
      const start = Math.min(lastSelectedIndex, currentIndex)
      const end = Math.max(lastSelectedIndex, currentIndex)
      // 清除之前的选择（除了最后选中的节点）
      tree.selectedNodes.clear()
      tree.selectedNodes.add(tree.lastSelectedNode)
      // 添加范围内的所有节点（排除根节点）
      for (let i = start; i <= end; i++) {
        if (nodes[i].path !== '') { // 排除根节点
          tree.selectedNodes.add(nodes[i].path)
        }
      }
    }
    return
  } else {
    // 普通点击：清除选择并选中当前节点
    tree.selectedNodes.clear()
    tree.selectedNodes.add(node.path)
    tree.lastSelectedNode = node.path
  }
}

// 获取所有节点（扁平化）
const getAllNodes = (nodes: any[]): any[] => {
  const result: any[] = []
  const traverse = (nodeList: any[]) => {
    nodeList.forEach(node => {
      result.push(node)
      if (node.children && node.children.length > 0) {
        traverse(node.children)
      }
    })
  }
  traverse(nodes)
  return result
}

// 检查是否会导致循环拖拽
const isCircularDrag = (sourceNode: any, targetNode: any): boolean => {
  if (!sourceNode || !targetNode) return false
  // 如果目标节点是源节点的子节点，则会导致循环
  const isChildOf = (parent: any, child: any): boolean => {
    if (!parent.children) return false
    return parent.children.some((node: any) => {
      if (node.id === child.id) return true
      return isChildOf(node, child)
    })
  }
  return isChildOf(sourceNode, targetNode)
}

// 拖拽开始
const handleDragStart = (event: DragEvent, node: any) => {
  if (!event.dataTransfer) return
  const nodesToDrag = tree.selectedNodes.size > 0 && tree.selectedNodes.has(node.path)
    ? Array.from(tree.selectedNodes).map(path => findNodeByPath(tree.directoryTree, path)).filter(Boolean)
    : [node]
  dragData.value = nodesToDrag
  dragSourceNode.value = node
  event.dataTransfer.effectAllowed = 'move'
  event.dataTransfer.setData('text/plain', JSON.stringify(nodesToDrag.map(n => ({ id: n.id, name: n.name, type: n.type }))))
  
  isDraggingNodes.value = true
}

// 拖拽结束
const handleDragEnd = () => {
  // 只有在没有正在进行的拖拽操作时才清空数据
  if (!isDraggingNodes.value) {
    return
  }
  isDraggingNodes.value = false
  dragSourceNode.value = null
  dragTargetNode.value = null
  dragData.value = []
}

// 拖拽进入目标
const handleDragEnter = (event: DragEvent, node: any) => {
  event.preventDefault()
  if (event.dataTransfer) {
    event.dataTransfer.dropEffect = 'move'
  }
  dragTargetNode.value = node
}

// 拖拽离开目标
const handleDragLeave = (event: DragEvent) => {
  event.preventDefault()
  dragTargetNode.value = null
}

// 拖拽悬停
const handleDragOver = (event: DragEvent) => {
  event.preventDefault()
  if (event.dataTransfer) {
    event.dataTransfer.dropEffect = 'move'
  }
}

// 拖拽放置
const handleDrop = async (event: DragEvent, targetNode: any) => {
  event.preventDefault()
  if (!dragData.value.length || !targetNode) return
  if (targetNode.type == 'file') {
    menuSolve().addOutput('error', 'Can only move items into folders.')
    return
  }
  // 检查是否会导致循环拖拽
  for (const sourceNode of dragData.value) {
    if (isCircularDrag(sourceNode, targetNode)) {
      menuSolve().addOutput('error', 'Cannot move a folder into its own subfolder.')
      return
    }
  }
  // 二次确认
  const itemCount = dragData.value.length
  const itemType = itemCount === 1 ? (dragData.value[0].type === 'directory' ? 'folder' : 'file') : 'items'
  const targetName = targetNode.name
  // 保存拖拽数据的副本，防止在确认对话框期间被清空
  const nodesToMove = [...dragData.value]
  try {
    await ElMessageBox.confirm(
      `Are you sure to move ${itemCount} ${itemType} to "${targetName}"?`,
      'Confirm Move',
      {
        type: 'warning',
        confirmButtonText: 'Move',
        cancelButtonText: 'Cancel',
        confirmButtonClass: 'el-button--primary'
      }
    )
    // 执行移动操作
    await tree.moveNodes(nodesToMove, targetNode)
    // 清除选择
    tree.selectedNodes.clear()
  } catch (error) {
    // 用户取消操作
    console.log('Move cancelled by user')
  }
  // 手动清空拖拽状态
  isDraggingNodes.value = false
  dragSourceNode.value = null
  dragTargetNode.value = null
  dragData.value = []
}

// 根据路径查找节点
const findNodeByPath = (nodes: any[], path: string): any => {
  for (const node of nodes) {
    if (node.path === path) return node
    if (node.children) {
      const found = findNodeByPath(node.children, path)
      if (found) return found
    }
  }
  return null
}
// 获取节点的CSS类
const getNodeClass = (node: any) => {
  const classes = ['custom-tree-node']
  if (tree.selectedNodes.has(node.path)) {
    classes.push('selected-node')
  }
  if (isDraggingNodes.value && dragData.value.some(n => n.path === node.path)) {
    classes.push('dragging-node')
  }
  if (dragTargetNode.value && dragTargetNode.value.path === node.path) {
    classes.push('drag-target')
  }
  return classes.join(' ')
}
</script>

<template>
  <div class="tree-view">
    <!-- 顶部栏框 -->
    <div class="top-bar" >
      <!-- 左侧按钮 -->
      <div class="top-bar-side" ref="buttonContainer">
        <button class="main-button" @click="tree.compileProject()">Compile Project</button>
        <template v-for="(btn, index) in topBarButtons" :key="index">
          <button
              v-if="index < visibleButtons.length"
              class="small-button"
              :title="btn.title"
              @click="btn.action"
          >
            <svg class="small-button-icon" viewBox="0 0 24 24" fill="none" v-html="btn.icon"></svg>
          </button>
        </template>
        <!-- 额外扩展按钮 -->
        <el-dropdown v-if="hiddenButtons.length > 0" class="small-button" trigger="click" :title="'Others'">
          <svg class="small-button-icon" viewBox="0 0 24 24" fill="none">
            <circle cx="12" cy="5" r="2"/>
            <circle cx="12" cy="12" r="2"/>
            <circle cx="12" cy="19" r="2"/>
          </svg>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item v-for="(btn, index) in topBarButtons.slice(visibleButtons.length)"
                                :key="index" @click="btn.action" > {{ btn.title }} </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>
    <!-- 上部分：目录树 -->
    <div class="scroll-box"  :style="{ height: `${splitterY}%` }">
      <div class="tree-container">
        <div class="current-file-path">
          Current Path: {{ tree.getCurrentFilePath() }}
        </div>
        <el-tree
            v-if="tree.directoryTree.length > 0"
            class="tree-self"
            :props="{ label: 'name' }"
            :data="tree.directoryTree"
            node-key="id"
            :highlight-current="true"
            :current-node-key="tree.currentDirectoryNode?.id"
            :default-expanded-keys="expandedKeys"
            @node-click="(node: any) => {
              tree.handleDirectoryClick(node)}"
            @node-contextmenu="(e: any, node: any) => showContextMenu(e, 'directory', node)"
            @node-expand="handleNodeExpand"
            @node-collapse="handleNodeCollapse"
        >
          <template #default="{ node }">
            <span
              class="custom-tree-node"
              :class="[
                getNodeClass(node.data),
                node.data.path === '' ? 'root-node' : ''
              ]"
              :draggable="node.data.path !== ''"
              @click="(e) => handleNodeClick(node.data, e)"
              @dragstart="(e) => handleDragStart(e, node.data)"
              @dragend="handleDragEnd"
              @dragenter="(e) => handleDragEnter(e, node.data)"
              @dragleave="handleDragLeave"
              @dragover="handleDragOver"
              @drop="(e) => handleDrop(e, node.data)"
              style="position: relative;"
            >
              <el-tooltip :content="node.data.type" placement="top">
                <el-icon v-if="node.data.type === 'directory'">
                  <Folder />
                </el-icon>
                <el-icon v-else>
                  <Document />
                </el-icon>
              </el-tooltip>
              {{ node.data.name }}
            </span>
          </template>
        </el-tree>
        <div v-else class="empty-tip">Please upload a file or a folder.</div>
      </div>
    </div>
    <!-- 分割线 -->
    <div class="splitter" @mousedown="startDrag" ></div>
    <div class="top-bar">
      <div class="tabs">
        <el-button class="switch-button" size="small" :type="tree.activeLowerTree === 'structure' ? 'primary' : 'default'"
                   @click="tree.activeLowerTree = 'structure'">Structure</el-button>
      </div>

    </div>
    <!-- 下部分：结构树 -->
    <div class="scroll-box" :style="{ height: `calc(100% - ${splitterY}% - 36px)` }">
      <div class="tree-container">
        <template v-if="tree.activeLowerTree === 'structure'">
          <el-tree
              v-if="tree.structureTree.length > 0"
              class="tree-self"
              :props="{ label: 'name' }"
              :data="tree.structureTree"
              node-key="struPath"
              :highlight-current="true"
              :current-node-key="tree.currentStructureNode?.struPath"
              @node-click="(node: any) => {
              closeContextMenu()
              tree.handleStructureClick(node)
            }"
              @node-contextmenu="(e: any, node: any) => showContextMenu(e, 'structure', node)"
          >
            <template #default="{ node }">
              <span class="custom-tree-node">
                <el-tooltip :content="node.data.type" placement="top">
                  <el-icon>
                    <Menu />
                  </el-icon>
                </el-tooltip>
                {{ node.data.name }}
              </span>
            </template>
          </el-tree>
          <div v-else class="empty-tip">Please compile a model or a project.</div>
        </template>
      </div>
    </div>
    <!-- 右键菜单 -->
    <div
        v-if="contextMenuVisible"
        class="context-menu"
        :style="{ left: `${menuPosition.x}px`, top: `${menuPosition.y}px` }"
    >
      <!-- 目录树菜单 -->
      <template v-if="currentMenuType === 'directory'">
        <!-- 新建选项 -->
        <div v-if="currentMenuNode?.type !== 'file'" class="menu-item" @click="handleMenuAction('createFile')">New File</div>
        <div v-if="currentMenuNode?.type !== 'file'" class="menu-item" @click="handleMenuAction('createFolder')">New Folder</div>
        
        <!-- 复制选项（根节点不显示） -->
        <div v-if="currentMenuNode?.path !== ''" class="menu-item" @click="handleMenuAction('copy')">
          {{ tree.selectedNodes.has(currentMenuNode?.path) ? 'Copy Selected' : 'Copy' }}
        </div>
        
        <!-- 粘贴选项（只在文件夹节点显示，且需要先复制） -->
        <div 
          v-if="currentMenuNode?.type !== 'file' && tree.copiedNodes.length>0"
          class="menu-item" 
          @click="handleMenuAction('paste')"
        >
          Paste
        </div>
        
        <!-- 删除选项（根节点不显示） -->
        <div v-if="currentMenuNode?.path !== ''" class="menu-item" @click="handleMenuAction('delete')">
          {{ tree.selectedNodes.has(currentMenuNode?.path) ? 'Delete Selected' : 'Delete' }}
        </div>
        
        <!-- 编译选项 -->
        <div v-if="currentMenuNode?.type !== 'file'" class="menu-item compile-menu-item">
          <span>Compile</span>
          <div class="compile-submenu">
            <div 
              v-for="viewType in menuSolve().sortedViewTypeList" 
              :key="viewType"
              class="submenu-item"
              @click="handleCompileWithViewType(toViewType(viewType))"
            >
              {{ viewType.charAt(0).toUpperCase() + viewType.slice(1) }}
            </div>
          </div>
        </div>
        
        <!-- 重命名选项 -->
        <div v-if="currentMenuNode?.path !== ''" class="menu-item" @click="handleMenuAction('rename')">Rename</div>
        <div v-if="currentMenuNode?.path === ''" class="menu-item" @click="menuSolve().openRenameProjectDialog(fileSolve().currentProject?.id!!, fileSolve().currentProject?.name!!)">Rename</div>
      </template>
      
      <!-- 结构树菜单 -->
      <template v-if="currentMenuType === 'structure'">
        <div v-if="tree.canVisualPartial && getElementPath(currentMenuNode).length > 1" class="menu-item" @click="handleMenuAction('visualize')">Visualize</div>
      </template>
    </div>
  </div>
</template>

<style scoped>
@import "@/components/style/base.css";
.tree-view {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.top-bar {
  background-color: var(--topbar-background-grey-1);
  color: var(--topbar-text-white);
  height: 32px;
  padding: 0 12px;
  gap: 6px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
  overflow: hidden;
}

/* 统一top bar的图标颜色，以下svg与circle定义了下载与menu图标的填充色 */
.top-bar svg {
  fill: var(--button-background-grey-1);
  stroke: var(--button-icon-white);
}

.top-bar circle {
  fill: var(--button-icon-white);
}

.top-bar-side {
  display: flex;
  gap: 6px;
  flex: 1; /* 弹性布局 */
  min-width: 0;
}

/* Visualize按钮样式 */
.main-button {
  background-color: var(--button-background-blue-1); /* 绿色背景 */
  color: var(--button-text-white); /* 白色文字 */
  font-weight: bold; /* 粗体 */
  font-size: 14px;
  border: none; /* 无边框 */
  height: 28px; /* 固定高度 */
  margin-right: auto;
  cursor: pointer; /* 鼠标悬停时显示指针 */
  flex-shrink: 0; /* 不可收缩 */
  border-radius: 5px;
}

.main-button:hover {
  background-color: var(--button-background-blue-2); /* 鼠标悬停时的背景颜色 */
}

.small-button {
  background: none;
  border: none;
  cursor: pointer;
  width: 31px;
  height: 31px;
  padding: 6px;
  margin: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
}

.small-button:hover {
  background-color: var(--button-background-grey-2);
}

.small-button-icon {
  width: 18px;
  height: 18px;
  color: var(--button-icon-white);
}

.tree-container {
  position: relative;
  padding-left: 8px;
  padding-top: 8px;
  overflow: hidden;
  width: fit-content;
  min-width: 100%;
}

/* 树图之外的滚动条容器 */
.scroll-box:last-of-type {
  flex: 1; /* 占据剩余空间 */
}

.scroll-box {
  overflow: auto;
  background-color: var(--vt-c-white-mute);
}

.current-file-path{
  /* 隐藏滚动条 */
  overflow: auto;
  scrollbar-width: none; /* Firefox */
  -ms-overflow-style: none; /* IE/Edge */
  white-space: nowrap;
}

.tree-self {
  background-color: var(--vt-c-white-mute);
}

.splitter {
  position: relative;
  height: 4px;
  width: 100%;
  background-color: var(--button-background-grey-2);
  cursor: row-resize;
}

.tabs {
  display: flex;
  gap: 8px;
}

/* 覆盖element按钮样式 */
:deep(.el-button--primary) {
  background-color: var(--button-background-blue-1) !important;
  border-color: var(--button-background-blue-1) !important;
}

/* 覆盖当前树节点样式 */
:deep(.el-tree) {
  .is-current > .el-tree-node__content {
    background-color: rgba(135, 206, 235, 0.2) !important;
    color: #409eff !important;
  }
}

.switch-button:hover{
  background-color: var(--button-background-blue-2);
  border-color: var(--button-background-blue-2);
  color: var(--button-text-white);
}

.context-menu {
  position: fixed;
  background: white;
  border: 1px solid #ccc;
  border-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  z-index: 1000;
  min-width: 120px;
}

.menu-item {
  padding: 8px 12px;
  cursor: pointer;
  font-size: 14px;
  color: #333;
  transition: background-color 0.2s;
  position: relative;
}

.menu-item:hover {
  background-color: #f5f5f5;
}

.compile-menu-item {
  position: relative;
}

.compile-menu-item:hover .compile-submenu {
  display: block;
}

.compile-submenu {
  position: absolute;
  left: 100%;
  top: 0;
  background: white;
  border: 1px solid #ccc;
  border-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  min-width: 120px;
  display: none;
  z-index: 1001;
}

.submenu-item {
  padding: 8px 12px;
  cursor: pointer;
  font-size: 14px;
  color: #333;
  transition: background-color 0.2s;
}

.submenu-item:hover {
  background-color: #f5f5f5;
}

.custom-tree-node {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  user-select: none;
}

.custom-tree-node:hover {
  background-color: rgba(64, 158, 255, 0.1);
}

.custom-tree-node.selected-node {
  background-color: rgba(64, 158, 255, 0.2);
  border-radius: 4px;
}

.custom-tree-node.dragging-node {
  opacity: 0.5;
}

.custom-tree-node.drag-target {
  background-color: rgba(103, 194, 58, 0.2);
  border: 2px dashed #67c23a;
  border-radius: 4px;
}

.empty-tip {
  padding: 20px;
  text-align: left;
  color: var(--el-text-color-secondary);
  font-size: 16px;
}

/* 粘贴选项样式 */
.menu-item:disabled {
  color: #ccc;
  cursor: not-allowed;
}

.menu-item:disabled:hover {
  background-color: transparent;
}

/* 根节点不可选中的样式 */
.custom-tree-node.root-node {
  cursor: default;
  user-select: none;
}

.custom-tree-node.root-node:hover {
  background-color: transparent;
}
</style>