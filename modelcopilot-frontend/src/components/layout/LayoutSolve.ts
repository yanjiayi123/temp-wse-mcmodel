import { defineStore } from 'pinia'

export const layoutSolve = defineStore('layout', {
    state: () => ({
        // 固定菜单高度40px
        menuHeight: 40,

        // 初始布局比例
        treeWidth: 20, // 树图宽20vw
        ediOutWidth: 55, // 编辑区域宽55vw
        diagramWidth: 25, // 图片区域宽25vw
        editorHeight: 70, // 编辑器占可用高度的70%
        outputHeight: 30, // 输出区占可用高度的30%

        // 伸缩状态
        isTreeExpanded: true,
        isOutputExpanded: true,
        isDiagramExpanded: true,

        // 保存收缩前的尺寸
        originalTreeWidth: 20,
        originalDiagramWidth: 25,
        originalOutputHeight: 30,

        // 拖动状态
        isDragging: false,
        dragType: '' as 'tree' | 'output' | 'diagram' | '',
        startX: 0,
        startY: 0
    }),
    actions: {
        /* 树图伸缩 */
        toggleTreePanel() {
            if (this.isTreeExpanded) {
                this.treeIndent()
            } else {
                this.treeExtend()
            }
        },
        treeExtend() {
            if (!this.isTreeExpanded) {
                this.treeWidth = this.originalTreeWidth
                this.isTreeExpanded = !this.isTreeExpanded
                this.ediOutWidth = 100 - this.treeWidth - this.diagramWidth // 中间区域同步变化
            }
        },
        treeIndent() {
            if (this.isTreeExpanded) {
                this.originalTreeWidth = this.treeWidth
                this.treeWidth = 0
                this.isTreeExpanded = !this.isTreeExpanded
                this.ediOutWidth = 100 - this.treeWidth - this.diagramWidth // 中间区域同步变化
            }
        },

        /* 输出栏伸缩 */
        toggleOutputPanel() {
            if (this.isOutputExpanded) {
                this.outputIndent()
            } else {
                this.outputExtend()
            }
        },
        outputExtend() {
            if (!this.isOutputExpanded) {
                this.outputHeight = this.originalOutputHeight
                this.isOutputExpanded = !this.isOutputExpanded
                this.editorHeight = 100 - this.outputHeight // 编辑区随输出区变化
            }
        },
        outputIndent() {
            if (this.isOutputExpanded) {
                this.originalOutputHeight = this.outputHeight
                this.outputHeight = 0
                this.isOutputExpanded = !this.isOutputExpanded
                this.editorHeight = 100 - this.outputHeight // 编辑区随输出区变化
            }
        },

        /* 图片栏伸缩 */
        toggleDiagramPanel() {
            if (this.isDiagramExpanded) {
                this.diagramIndent()
            } else {
                this.diagramExtend()
            }
        },
        diagramExtend() {
            if (!this.isDiagramExpanded) {
                this.diagramWidth = this.originalDiagramWidth
                this.isDiagramExpanded = !this.isDiagramExpanded
                this.ediOutWidth = 100 - this.treeWidth - this.diagramWidth // 中间区域同步变化
            }
        },
        diagramIndent() {
            if (this.isDiagramExpanded) {
                this.originalDiagramWidth = this.diagramWidth
                this.diagramWidth = 0
                this.isDiagramExpanded = !this.isDiagramExpanded
                this.ediOutWidth = 100 - this.treeWidth - this.diagramWidth // 中间区域同步变化
            }
        },

        /* 拖动处理逻辑 */
        startDrag(event: MouseEvent, type: 'tree' | 'output' | 'diagram') {
            this.isDragging = true
            this.dragType = type
            this.startX = event.clientX
            this.startY = event.clientY
            document.addEventListener('mousemove', this.handleDrag) // 鼠标移动
            document.addEventListener('mouseup', this.stopDrag) // 鼠标松开
        },
        handleDrag(event: MouseEvent) {
            if (!this.isDragging) return // 防止意外调用
            const deltaX = event.clientX - this.startX
            const deltaY = event.clientY - this.startY

            // 根据拖动类型计算比例变化
            switch (this.dragType) {
                case 'tree':
                    if (this.isTreeExpanded) {
                        this.treeWidth += (deltaX / window.innerWidth) * 100
                        this.treeWidth = Math.max(10, Math.min(35, this.treeWidth)) // 限制上下限
                        this.ediOutWidth = 100 - this.treeWidth - this.diagramWidth // 中间区域同步变化
                    }
                    break
                case 'diagram':
                    if (this.isDiagramExpanded) {
                        this.diagramWidth -= (deltaX / window.innerWidth) * 100
                        this.diagramWidth = Math.max(10, Math.min(55, this.diagramWidth)) // 限制上下限
                        this.ediOutWidth = 100 - this.treeWidth - this.diagramWidth // 中间区域同步变化
                    }
                    break
                case 'output':
                    if (this.isOutputExpanded) {
                        this.outputHeight -= (deltaY / (window.innerHeight - this.menuHeight)) * 100
                        this.outputHeight = Math.max(10, Math.min(60, this.outputHeight)) // 限制上下限
                        this.editorHeight = 100 - this.outputHeight // 编辑区随输出区变化
                    }
                    break
            }
            this.startX = event.clientX
            this.startY = event.clientY
        },
        stopDrag() {
            this.isDragging = false
            document.removeEventListener('mousemove', this.handleDrag)
            document.removeEventListener('mouseup', this.stopDrag)
        }
    }
})