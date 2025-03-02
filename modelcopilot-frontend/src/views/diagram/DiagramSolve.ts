import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const diagramSolve = defineStore('diagram', () => {
    // State
    const zoomLevel = ref(100)
    const imageOffset = ref({ x: 0, y: 0 })
    const isDragging = ref(false)
    const dragStart = ref({ x: 0, y: 0 })
    const isDropdownOpen = ref(false)
    const customZoomInput = ref('')
    const originalWidth = ref(0)
    const originalHeight = ref(0)

    //FileImage
    const filePath = ref('@/assets/logo.svg')
    const timestamp = ref(0)
    const svgData = ref('<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 261.76 226.69"><path d="M161.096.001l-30.225 52.351L100.647.001H-.005l130.877 226.688L261.749.001z" fill="#41b883"/><path d="M161.096.001l-30.225 52.351L100.647.001H52.346l78.526 136.01L209.398.001z" fill="#34495e"/></svg>')

    // Getters
    const scaledWidth = computed(() => originalWidth.value * (zoomLevel.value / 100))
    const scaledHeight = computed(() => originalHeight.value * (zoomLevel.value / 100))
    const zoomOptions = [50, 75, 100, 150, 200, 400]
    const safeSVGData = computed(() => processSVG(svgData.value))

    // Actions
    function setOriginalSize(width: number, height: number) {
        originalWidth.value = width
        originalHeight.value = height
    }

    function processSVG(svgString: string) {
        const cleanedSVG = svgString
            .replace(/[\u00A0-\u2666]/g, c => '&#' + c.charCodeAt(0) + ';');
        return `data:image/svg+xml;charset=utf-8,${encodeURIComponent(cleanedSVG)}`;
    }

    function updateSVGData(newSVGData: string, newFilePath: string, newTimestamp: number) {
        svgData.value = newSVGData;
        filePath.value = newFilePath;
        timestamp.timestamp = newTimestamp;
    }

    function zoomTo(newZoom: number, container?: HTMLElement | null) {
        console.log('Zooming to:', newZoom, container)
        if (!container) {
            console.error('No container reference')
            return
        }

        // 保存缩放前可视区域中心
        const prevCenterX = container.scrollLeft + container.clientWidth/2
        const prevCenterY = container.scrollTop + container.clientHeight/2

        // 应用新缩放比例
        const oldZoom = zoomLevel.value
        zoomLevel.value = Math.min(Math.max(newZoom, 10), 600)

        // 计算缩放后的新中心位置
        const scaleFactor = zoomLevel.value / oldZoom
        const newCenterX = prevCenterX * scaleFactor
        const newCenterY = prevCenterY * scaleFactor

        // 更新滚动位置
        requestAnimationFrame(() => {
            container.scrollLeft = newCenterX - container.clientWidth/2
            container.scrollTop = newCenterY - container.clientHeight/2
        })

        // 更新居中位置
        centerImage(container.clientWidth, container.clientHeight)
    }

    function setZoomLevel(level: number, container?: HTMLElement | null) {
        console.log('Setting zoom level:', level, container)
        zoomTo(level, container)
    }

    function toggleDropdown() {
        console.log('toggle dropdown')
        isDropdownOpen.value = !isDropdownOpen.value
    }

    function startDrag(e: MouseEvent, currentOffset: { x: number; y: number }) {
        isDragging.value = true
        dragStart.value = {
            x: e.clientX - currentOffset.x,
            y: e.clientY - currentOffset.y
        }
    }

    function updateDragPosition(e: MouseEvent, container: HTMLElement) {
        if (!isDragging.value) return

        const deltaX = e.clientX - dragStart.value.x
        const deltaY = e.clientY - dragStart.value.y


        // 更新容器滚动位置
        container.scrollLeft -= deltaX
        container.scrollTop -= deltaY

        // 更新拖动起点
        dragStart.value = { x: e.clientX, y: e.clientY }
    }

    function stopDrag() {
        isDragging.value = false
    }

    function centerImage(containerWidth: number, containerHeight: number) {
        const offsetX = Math.max((containerWidth - scaledWidth.value) / 2, 0)
        const offsetY = Math.max((containerHeight - scaledHeight.value) / 2, 0)

        imageOffset.value = { x: offsetX, y: offsetY }
    }

    return {
        // State
        zoomLevel,
        imageOffset,
        isDragging,
        dragStart,
        isDropdownOpen,
        customZoomInput,
        originalWidth,
        originalHeight,
        svgData,

        // Getters
        scaledWidth,
        scaledHeight,
        zoomOptions,
        safeSVGData,

        // Actions
        setOriginalSize,
        zoomTo,
        setZoomLevel,
        toggleDropdown,
        startDrag,
        updateDragPosition,
        stopDrag,
        centerImage,
        updateSVGData,
    }
})