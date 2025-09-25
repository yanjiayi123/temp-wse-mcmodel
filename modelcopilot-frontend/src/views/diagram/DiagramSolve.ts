import { defineStore } from 'pinia'
import { ref, computed, nextTick } from 'vue'
import { type Image } from '@/components/file/FileSolve'

export const diagramSolve = defineStore('diagram', () => {
    // State
    const zoomLevel = ref(100) // 图片放缩比例
    const imageOffset = ref({ x: 0, y: 0 }) // 图片偏移位置
    const isDragging = ref(false) // 图片是否出于拖动状态
    const dragStart = ref({ x: 0, y: 0 }) // 图片拖动起点
    const isDropdownOpen = ref(false) // 下拉菜单是否打开
    const customZoomInput = ref('') // 当前放缩比例输入值
    const originalWidth = ref(0) // 图片原始宽度
    const originalHeight = ref(0) // 图片原始高度
    const containerRef = ref<HTMLElement | null>(null) // 当前容器
    let resizeObserver: ResizeObserver | null = null // 监测 containerRef 的尺寸变化，并在容器大小改变时自动调整图片视图

    //FileImage
    const imageList = ref<Image[]>([]); // 图片列表
    const currentIndex = ref(0); // 当前image序号

    const currentImage = computed(() => imageList.value[currentIndex.value] || {
        svgData: '',
        filePath: '',
        timestamp: 0
    }); // 当前图片信息

    const filePath = computed(() => currentImage.value.filePath);
    const timestamp = computed(() => currentImage.value.timestamp);
    const svgData = computed(() => currentImage.value.svgData);

    // Getters
    const scaledWidth = computed(() => originalWidth.value * (zoomLevel.value / 100)) // 放缩后图片宽度
    const scaledHeight = computed(() => originalHeight.value * (zoomLevel.value / 100)) // 放缩后图片高度
    const zoomOptions = [50, 75, 100, 150, 200, 400]
    const safeSVGData = computed(() => processSVG(svgData.value)) // 图片SVG代码

    // Actions
    // 展示前一张图片
    function previousImage() {
        if (currentIndex.value > 0) {
            currentIndex.value--;
            resetView();
        }
    }

    // 展示后一张图片
    function nextImage() {
        if (currentIndex.value < imageList.value.length - 1) {
            currentIndex.value++;
            resetView();
        }
    }

    // 图片展示恢复初始设置
    function resetView() {
        zoomLevel.value = 100;
        imageOffset.value = { x: 0, y: 0 };

        // 添加延迟确保DOM更新
        nextTick(() => {
            if (containerRef.value) {
                centerImage(
                    containerRef.value.clientWidth,
                    containerRef.value.clientHeight
                )
            }
        })
    }


    // 图片列表更新方法
    function updateImageList(newList: Image[]) {
        imageList.value = newList;
        currentIndex.value = 0;

        nextTick(() => {
            if (containerRef.value) {
                resetView()
                // 滚动到中心
                containerRef.value.scrollTo({
                    left: containerRef.value.scrollWidth / 2 - containerRef.value.clientWidth / 2,
                    top: containerRef.value.scrollHeight / 2 - containerRef.value.clientHeight / 2,
                    behavior: 'smooth'
                })
            }
        })
    }

    // 初始化容器
    function initContainer(el: HTMLElement) {
        containerRef.value = el
        resizeObserver = new ResizeObserver(() => {
            if (el) resetView()
        })
        resizeObserver.observe(el)
    }

    // 销毁容器
    function disposeContainer() {
        resizeObserver?.disconnect()
        containerRef.value = null
    }

    // 记录图片原始大小
    function setOriginalSize(width: number, height: number) {
        originalWidth.value = width
        originalHeight.value = height
    }

    /* 部分浏览器对未转义的字符敏感，使用正则表达式 [\u00A0-\u2666] 匹配 Unicode 范围从 \u00A0 到 \u2666 的所有字符。
     * 将这些字符转换为 HTML 实体形式（如 &#160;、&#9829;），避免 SVG 中的特殊字符破坏 XML 结构。
     * 通过 encodeURIComponent 对处理后的字符串进行 URL 编码，确保特殊字符（如 <, >, #）不会破坏 data: URL 的格式。
     * 最后拼接成能够在浏览器正确显示的 svg 编码。
     */
    function processSVG(svgString: string) {
        const cleanedSVG = svgString
            .replace(/[\u00A0-\u2666]/g, c => '&#' + c.charCodeAt(0) + ';');
        return `data:image/svg+xml;charset=utf-8,${encodeURIComponent(cleanedSVG)}`;
    }

    /*function updateSVGData(newSVGData: string, newFilePath: string, newTimestamp: number) {
        svgData.value = newSVGData;
        filePath.value = newFilePath;
        timestamp.value = newTimestamp;
    }*/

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

    // 直接选择指定索引的图片
    function selectImageByIndex(index: number) {
        if (index >= 0 && index < imageList.value.length) {
            currentIndex.value = index;
            resetView();
        }
    }

    // 清除所有图片
    function clearAllImages() {
        imageList.value = [];
        currentIndex.value = 0;
        resetView();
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
        imageList,
        currentIndex,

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
        previousImage,
        nextImage,
        updateImageList,
        initContainer,
        disposeContainer,
        resetView,
        clearAllImages,
        selectImageByIndex,
    }
})