<script setup lang="ts">
import { toRaw, computed, onMounted, ref, onUnmounted } from 'vue'
import CodeEditorView from '@/views/editor/codeEditor/CodeEditorView.vue'
import { codeEditorSolve } from '@/views/editor/codeEditor/CodeEditorSolve'
import { menuSolve } from '@/views/menu/MenuSolve'
import { fileSolve } from '@/components/file/FileSolve'
import { treeSolve } from '@/views/tree/TreeSolve'
import {type TreeNode} from '@/components/file/FileSolve'

// 调用codeEditor中实现的formatter功能
const codeEditorStore = codeEditorSolve();
const menuStore = menuSolve();
const fileStore = fileSolve();
const treeStore = treeSolve();

// 右键菜单状态
const contextMenuVisible = ref(false);
const contextMenuPosition = ref({ x: 0, y: 0 });
const contextMenuTarget = ref<TreeNode | null>(null);

// 显示右键菜单
const showContextMenu = (e: MouseEvent, node: TreeNode) => {
  e.preventDefault();
  contextMenuTarget.value = node;
  contextMenuPosition.value = { x: e.clientX, y: e.clientY };
  contextMenuVisible.value = true;
};

// 关闭右键菜单
const closeContextMenu = () => {
  contextMenuVisible.value = false;
  contextMenuTarget.value = null;
};

// 处理右键菜单操作
const handleContextMenuAction = (action: string) => {
  if (!contextMenuTarget.value) return;
  
  switch (action) {
    case 'close':
      closeFile(contextMenuTarget.value);
      break;
    case 'closeOthers':
      closeOtherFiles(contextMenuTarget.value);
      break;
    case 'closeAll':
      closeAllFiles();
      break;
  }
  closeContextMenu();
};

// 关闭其他文件
const closeOtherFiles = async (keepNode: TreeNode) => {
  // 只保留要保留的文件
  codeEditorStore.$patch(state => {
    state.openedFilesNode = state.openedFilesNode.filter(node => node.path === keepNode.path);
  });
  
  // 如果当前文件不是要保留的文件，切换到保留的文件
  if (codeEditorStore.filePath !== keepNode.path) {
    codeEditorStore.saveTimer = null;
    await codeEditorStore.disposeEditor();
    treeStore.handleDirectoryClick(keepNode);
  }
};

// 关闭所有文件
const closeAllFiles = async () => {
  // 直接清空所有文件，避免逐个关闭时的数组修改问题
  const allFiles = [...codeEditorStore.openedFilesNode];
  
  // 先清空数组
  codeEditorStore.$patch(state => {
    state.openedFilesNode = [];
  });
  
  // 清理编辑器
  codeEditorStore.saveTimer = null;
  await codeEditorStore.disposeEditor();
  
  // 重置状态
  codeEditorStore.setFile('', '', null);
  fileStore.setCurrentFile('');
  treeStore.closeCurrentFile();
};

// 处理滚轮事件
onMounted(() => {
  const tabsScroll = document.querySelector('.tabs-scroll');
  if (tabsScroll) {
    tabsScroll.addEventListener('wheel', (e: Event) => {
      const wheelEvent = e as WheelEvent;
      if (wheelEvent.deltaY !== 0) {
        e.preventDefault(); // 阻止默认的垂直滚动
        tabsScroll.scrollLeft += wheelEvent.deltaY; // 将垂直滚动转换为水平滚动
      }
    }, { passive: false }); // 添加passive: false以允许preventDefault
  }
  
  // 添加点击外部关闭右键菜单
  document.addEventListener('click', closeContextMenu);
});

// 组件卸载时移除事件监听器
onUnmounted(() => {
  document.removeEventListener('click', closeContextMenu);
});

// 关闭当前文件
const closeFile = async (node: TreeNode) => {
  try {
    //console.log(node)
    //console.log(codeEditorStore.openedFilesNode);
    const realNode = codeEditorStore.openedFilesNode
        .find(n => n.path === node.path); // 关键修改
    //console.log(realNode)
    if (realNode) {
      codeEditorStore.$patch(state => {
        state.openedFilesNode = state.openedFilesNode
            .filter(n => n.path !== realNode.path); // 使用实际引用
      });
    }
    //console.log(codeEditorStore.openedFilesNode);

    if (node.path === codeEditorStore.filePath) {
      codeEditorStore.saveTimer = null;
      await codeEditorStore.disposeEditor(); // 清理方法

      if (codeEditorStore.openedFilesNode.length === 0) {
        codeEditorStore.setFile('', '', null);
        fileStore.setCurrentFile('');
        treeStore.closeCurrentFile();
      } else {
        console.log(codeEditorStore.openedFilesNode);
        treeStore.handleDirectoryClick(codeEditorStore.openedFilesNode[0]);
      }
    }

    //console.log('Editor shutdown successfully');
  } catch (error) {
    console.warn('Graceful shutdown error:', error);
  }
}
</script>

<template>
  <div class="editor-container">
    <!-- 顶部栏 -->
    <div class="top-bar">
      <!-- 文件标签容器 -->
      <div class="tabs-container">
        <div class="tabs-scroll">
          <div
              v-for="node in codeEditorStore.openedFilesNode"
              :key="node.path"
              class="file-tab"
              :class="{ 'active': node.path === codeEditorStore.filePath }"
              @click="treeStore.handleDirectoryClick(node)"
              @contextmenu="showContextMenu($event, node)">
          >
            <span class="file-name">{{ node.name }}</span>
            <button class="close-button" @click.stop="closeFile(node)">×</button>
          </div>
        </div>
      </div>

      <!-- 右侧不同按钮 -->
      <div class="right-controls">
        <button
          title="Format"
          class="format-button"
          @click="codeEditorStore.formatDocument"
        >
          <svg class="format-icon" viewBox="0 0 24 24" fill="none">
            <path d="M4 7h16M4 12h12M4 17h8"
                  stroke="currentColor"
                  stroke-width="2"
                  stroke-linecap="round"
                  stroke-linejoin="round"/>
            <path d="M19 5l-4 4m4-4l-4-4"
                  stroke="currentColor"
                  stroke-width="1.5"
                  stroke-linecap="round"
                  transform="translate(0 14)"/>
          </svg>
        </button>
        <button
            class="compile-button"
            @click="menuStore.compileModel"
        >
          Compile Model
        </button>
      </div>
    </div>
    <!-- 编辑器内容区域 -->
    <div class="editor-content">
      <CodeEditorView/>
    </div>
    
    <!-- 右键菜单 -->
    <div
      v-if="contextMenuVisible"
      class="context-menu"
      :style="{ left: `${contextMenuPosition.x}px`, top: `${contextMenuPosition.y}px` }"
      @click="closeContextMenu"
    >
      <div class="menu-item" @click.stop="handleContextMenuAction('close')">Close</div>
      <div class="menu-item" @click.stop="handleContextMenuAction('closeOthers')">Close Others</div>
      <div class="menu-item" @click.stop="handleContextMenuAction('closeAll')">Close All</div>
    </div>
  </div>
</template>

<style scoped>
@import "@/components/style/base.css";

.file-tab {
  flex-shrink: 0;
  min-width: 120px;
  position: relative;
  display: flex;
  align-items: center;
  height: 28px;
  background: var(--tab-background);
  border-radius: 4px;
  padding: 0 28px 0 12px;
  transition: all 0.2s ease;
}

.file-tab:hover {
  background: var(--tab-active-background);
}

.file-tab.active {
  background: var(--tab-active-background);
}

.file-name {
  font-size: 13px;
  color: var(--tab-text);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.close-button {
  position: absolute;
  right: 6px;
  top: 50%;
  transform: translateY(-50%);
  width: 18px;
  height: 18px;
  border: none; /* 移除边框 */
  padding: 0; /* 移除内边距 */
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--tab-close);
  background: transparent; /* 新增透明背景 */
  cursor: pointer;
}

.close-button:hover {
  background: var(--tab-background);
  color: var(--tab-close-hover);
}

.editor-container {
  width: 100%; /* 确保容器宽度随父元素变化 */
  height: 100%;
  display: flex;
  flex-direction: column;
}

.top-bar {
  width: 100%; /* 宽度随容器变化 */
  position: relative;
  height: 32px;
  padding: 0 12px;
  background-color: var(--topbar-background-grey-1);
  display: flex;
  justify-content: space-between;
  z-index: 1000;
  align-items: center;
  gap: 20px;
  overflow: hidden; /* 防止内容溢出 */
}

.tabs-container {
  flex: 1;
  overflow: hidden;
  position: relative;
  margin-right: 6px;
}

.tabs-scroll {
  display: flex;
  gap: 4px;
  overflow-x: auto;
  overflow-y: hidden;
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.tabs-scroll::-webkit-scrollbar {
  display: none;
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
}

.menu-item:hover {
  background-color: #f5f5f5;
}

.right-controls {
  flex-shrink: 0;
  display: flex;
  gap: 8px;
  align-items: center;
  background: var(--topbar-background-grey-1);
  position: sticky;
  right: 0;
  z-index: 1;
  padding-left: 10px; /* 防止标签覆盖 */
  margin-left: auto;
}

.format-button {
  background: none;
  border: none;
  cursor: pointer;
  width: 31px;
  height: 31px;
  padding: 6px;
  margin: 0; /* 调整边距 */
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
}

.format-button:hover {
  background-color: var(--button-background-grey-2); /* 鼠标悬停时的背景颜色 */
}

.format-icon {
  width: 18px;
  height: 18px;
  color: var(--button-icon-white); /* 确保图标是浅色的 */
}

.compile-button {
  height: 28px;
  padding: 0 16px;
  border: none;
  font-weight: bold;
  font-size: 14px;
  border-radius: 5px;
  background-color: var(--button-background-blue-1);
  color: white;
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.compile-button:hover {
  background-color: var(--button-background-blue-2);
}

.editor-content {
  flex: 1;
  position: relative;
  overflow: hidden;
}

</style>