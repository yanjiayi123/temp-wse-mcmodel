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


        // 最大化状态
        isTreeMax: false,
        isOutputMax: false,
        isDiagramMax: false,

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
        treeLarger() {
            if (this.treeWidth == 0) {
                if (this.originalTreeWidth + this.diagramWidth >= 90) {
                    this.treeWidth = (100 - this.diagramWidth) / 2
                } else {
                    this.treeWidth = this.originalTreeWidth
                }
                this.ediOutWidth = 100 - this.treeWidth - this.diagramWidth
            } else if (this.ediOutWidth == 0) {
                return
            } else {
                this.originalTreeWidth = this.treeWidth
                this.treeWidth = 100 - this.diagramWidth
                this.ediOutWidth = 100 - this.treeWidth - this.diagramWidth
            }
        },

        treeSmaller() {
            if (this.treeWidth == 0) {
                return
            } else if (this.ediOutWidth == 0) {
                if (this.treeWidth == this.originalTreeWidth) {
                    this.treeWidth /= 2
                } else {
                    this.treeWidth = this.originalTreeWidth
                }
                this.ediOutWidth = 100 - this.treeWidth - this.diagramWidth
            } else {
                this.originalTreeWidth = this.treeWidth
                this.treeWidth = 0
                this.ediOutWidth = 100 - this.treeWidth - this.diagramWidth
            }
        },

        outputLarger() {
            if (this.outputHeight == 0) {
                this.outputHeight = this.originalOutputHeight
                this.editorHeight = 100 - this.outputHeight
            } else if (this.editorHeight == 0) {
                return
            } else {
                this.originalOutputHeight = this.outputHeight
                this.outputHeight = 100
                this.editorHeight = 100 - this.outputHeight
            }
        },

        outputSmaller() {
            if (this.outputHeight == 0) {
                return
            } else if (this.editorHeight == 0) {
                this.outputHeight = this.originalOutputHeight
                this.editorHeight = 100 - this.outputHeight
            } else {
                this.originalOutputHeight = this.outputHeight
                this.outputHeight = 0
                this.editorHeight = 100 - this.outputHeight
            }
        },

        diagramLarger() {
            if (this.diagramWidth == 0) {
                if (this.originalDiagramWidth + this.treeWidth >= 90) {
                    this.diagramWidth = (100 - this.treeWidth) / 2
                } else {
                    this.diagramWidth = this.originalDiagramWidth
                }
                this.ediOutWidth = 100 - this.treeWidth - this.diagramWidth
            } else if (this.ediOutWidth == 0) {
                return
            } else {
                this.originalDiagramWidth = this.diagramWidth
                this.diagramWidth = 100 - this.treeWidth
                this.ediOutWidth = 100 - this.treeWidth - this.diagramWidth
            }
        },

        diagramSmaller() {
            if (this.diagramWidth == 0) {
                return
            } else if (this.ediOutWidth == 0) {
                if (this.diagramWidth == this.originalDiagramWidth) {
                    this.diagramWidth /= 2
                } else {
                    this.diagramWidth = this.originalDiagramWidth
                }
                this.ediOutWidth = 100 - this.treeWidth - this.diagramWidth
            } else {
                this.originalDiagramWidth = this.diagramWidth
                this.diagramWidth = 0
                this.ediOutWidth = 100 - this.treeWidth - this.diagramWidth
            }
        },

        /* 拖动处理逻辑 */
        startDrag(event: MouseEvent, type: 'tree' | 'output' | 'diagram') {
            this.isDragging = true
            this.dragType = type
            this.startX = event.clientX
            this.startY = event.clientY
            
            // 禁用文本选择
            document.body.style.userSelect = 'none'
            document.body.style.setProperty('-webkit-user-select', 'none')
            document.body.style.setProperty('-moz-user-select', 'none')
            document.body.style.setProperty('-ms-user-select', 'none')
            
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
                    if (this.treeWidth > 0  && this.ediOutWidth > 0) {
                        this.treeWidth += (deltaX / window.innerWidth) * 100
                        this.treeWidth = Math.max(0, Math.min(100 - this.diagramWidth, this.treeWidth)) // 限制上下限
                        this.ediOutWidth = 100 - this.treeWidth - this.diagramWidth // 中间区域同步变化
                    }
                    break
                case 'diagram':
                    if (this.diagramWidth > 0 && this.ediOutWidth > 0) {
                        this.diagramWidth -= (deltaX / window.innerWidth) * 100
                        this.diagramWidth = Math.max(0, Math.min(100 - this.treeWidth, this.diagramWidth)) // 限制上下限
                        this.ediOutWidth = 100 - this.treeWidth - this.diagramWidth // 中间区域同步变化
                    }
                    break
                case 'output':
                    if (this.editorHeight > 0 && this.editorHeight < 100) {
                        this.outputHeight -= (deltaY / (window.innerHeight - this.menuHeight)) * 100
                        this.outputHeight = Math.max(0, Math.min(100, this.outputHeight)) // 限制上下限
                        this.editorHeight = 100 - this.outputHeight // 编辑区随输出区变化
                    }
                    break
            }
            this.startX = event.clientX
            this.startY = event.clientY
        },
        stopDrag() {
            if (this.isDragging) {
                if (this.ediOutWidth > 0) {
                    if (this.treeWidth > 0 && this.treeWidth < 100) this.originalTreeWidth = this.treeWidth
                    if (this.diagramWidth > 0 && this.diagramWidth < 100) this.originalDiagramWidth = this.diagramWidth
                }
                if (this.editorHeight > 0 && this.editorHeight < 100) {
                    this.originalOutputHeight = this.outputHeight
                }
            }
            this.isDragging = false
            
            // 恢复文本选择
            document.body.style.userSelect = ''
            document.body.style.setProperty('-webkit-user-select', '')
            document.body.style.setProperty('-moz-user-select', '')
            document.body.style.setProperty('-ms-user-select', '')
            
            document.removeEventListener('mousemove', this.handleDrag)
            document.removeEventListener('mouseup', this.stopDrag)
        },
    }
})