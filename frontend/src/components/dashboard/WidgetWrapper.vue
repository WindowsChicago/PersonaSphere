<template>
  <div
    class="widget-wrapper"
    :class="[
      'widget-size-' + currentWidthLevel,
      {
        'widget-editing': editMode,
        'widget-dragging': isDragging,
        'widget-resizing': isResizing,
        'lg-rounded-card': themeStore.themeMode === 'liquidGlass'
      }
    ]"
    :style="wrapperStyle"
    :data-widget-id="widget.id"
    ref="wrapperRef"
    v-longpress.prevent="onWidgetLongPress"
    @mousedown.self="onWrapperMouseDown"
    @touchstart="onWrapperTouchSave"
  >
    <!-- 编辑模式：把手和按钮直接用 v-if 渲染，每个独立控制 -->
    <!-- 右下角缩放 -->
    <div v-if="editMode" class="widget-resize-handle widget-resize-se"
      @mousedown.prevent.stop="startResize($event)"
      @touchstart.stop="startResizeTouch($event)"
      title="拖动调整大小"></div>
    <!-- 右侧缩放 -->
    <div v-if="editMode" class="widget-resize-handle widget-resize-e"
      @mousedown.prevent.stop="startResizeHorizontal($event)"
      @touchstart.stop="startResizeHorizontalTouch($event)"
      title="拖动调整宽度"></div>
    <!-- 底部缩放 -->
    <div v-if="editMode" class="widget-resize-handle widget-resize-s"
      @mousedown.prevent.stop="startResizeVertical($event)"
      @touchstart.stop="startResizeVerticalTouch($event)"
      title="拖动调整高度"></div>
    <!-- 设置按钮 -->
    <button v-if="editMode" class="widget-settings-btn" @click.stop="openSettings($event)" title="设置">
      <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83-2.83l.06-.06A1.65 1.65 0 0 0 4.68 15a1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 2.83-2.83l.06.06A1.65 1.65 0 0 0 9 4.68a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 4 0v.09a1.65 1.65 0 0 0 1.08 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 2.83l-.06.06A1.65 1.65 0 0 0 19.4 9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1.08z"/>
      </svg>
    </button>
    <!-- 删除按钮（iOS 风格横杠） -->
    <button v-if="editMode" class="widget-remove-btn" @click.stop="removeWidget" title="移除小组件">
      <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round">
        <line x1="6" y1="12" x2="18" y2="12"/>
      </svg>
    </button>
    <!-- 宽度等级切换（分段控制器） -->
    <div v-if="editMode" class="widget-size-panel">
      <div class="widget-size-segmented">
        <template v-if="!isMobile">
          <button class="widget-size-seg" :class="{ active: currentWidthLevel === 'short' }" @click.stop="setWidthLevel('short')" title="25%">
            <svg width="14" height="10" viewBox="0 0 24 10" fill="currentColor"><rect x="1" y="1" width="4" height="8" rx="1"/><rect x="6" y="3" width="17" height="4" rx="1" opacity="0.15"/></svg>
          </button>
          <button class="widget-size-seg" :class="{ active: currentWidthLevel === 'medium' }" @click.stop="setWidthLevel('medium')" title="50%">
            <svg width="14" height="10" viewBox="0 0 24 10" fill="currentColor"><rect x="1" y="1" width="10" height="8" rx="1"/><rect x="12" y="3" width="11" height="4" rx="1" opacity="0.15"/></svg>
          </button>
          <button class="widget-size-seg" :class="{ active: currentWidthLevel === 'threeQuarter' }" @click.stop="setWidthLevel('threeQuarter')" title="75%">
            <svg width="14" height="10" viewBox="0 0 24 10" fill="currentColor"><rect x="1" y="1" width="16" height="8" rx="1"/><rect x="18" y="3" width="5" height="4" rx="1" opacity="0.15"/></svg>
          </button>
          <button class="widget-size-seg" :class="{ active: currentWidthLevel === 'long' }" @click.stop="setWidthLevel('long')" title="100%">
            <svg width="14" height="10" viewBox="0 0 24 10" fill="currentColor"><rect x="1" y="1" width="22" height="8" rx="1"/></svg>
          </button>
        </template>
        <template v-else>
          <button class="widget-size-seg" :class="{ active: currentWidthLevel === 'short' }" @click.stop="setWidthLevel('short')" title="半宽">
            <svg width="14" height="10" viewBox="0 0 14 10" fill="currentColor"><rect x="1" y="1" width="5.5" height="8" rx="1"/><rect x="7.5" y="1" width="5.5" height="8" rx="1" opacity="0.3"/></svg>
          </button>
          <button class="widget-size-seg" :class="{ active: currentWidthLevel === 'long' }" @click.stop="setWidthLevel('long')" title="全宽">
            <svg width="14" height="10" viewBox="0 0 14 10" fill="currentColor"><rect x="1" y="1" width="12" height="8" rx="1"/></svg>
          </button>
        </template>
      </div>
    </div>

    <!-- 小组件内容区 -->
    <div class="widget-content" :class="{ 'widget-content-editing': editMode }" ref="contentRef">
      <slot></slot>
    </div>
  </div>
</template>

<script>
import { theme } from '../../store/theme'
import { getWidget, changeWidgetSize, removeWidget as removeW, setCustomWidth, setRowHeight, widgets as ws, toggleEditMode, SIZE_MAP, MOBILE_SIZE_MAP } from '../../store/widgets'

export default {
  name: 'WidgetWrapper',
  props: {
    widget: { type: Object, required: true },
    isMobile: { type: Boolean, default: false }
  },
  emits: ['open-settings', 'size-changed', 'remove', 'longpress'],
  data() {
    return {
      themeStore: theme,
      isDragging: false,
      isResizing: false,
      dragStartX: 0,
      dragStartY: 0,
      dragOffsetX: 0,
      dragOffsetY: 0,
      dragClone: null,
      originalRect: null,
      customFlexBasis: null,
      customHeight: null,
      // 缓存当前行宽度，用于拖拽时计算视觉跨越列数
      _rowWidth: 0
    }
  },
  watch: {
    // 切换桌面/手机模式时清除本地缓存的自定义宽高，避免跨设备串数据
    isMobile() {
      this.customFlexBasis = null
      this.customHeight = null
      this._rowWidth = 0
    },
    // 自适应宽度（flexBasis 变成字符串）时锁定高度以防止内容重排窜高
    'widget.desktop.flexBasis': { handler(v) { if (typeof v === 'string') this._stabilizeHeight() }, deep: true },
    'widget.mobile.flexBasis':   { handler(v) { if (typeof v === 'string') this._stabilizeHeight() }, deep: true }
  },
  computed: {
    editMode() {
      return ws.editMode
    },
    currentWidthLevel() {
      const model = this.isMobile ? 'mobile' : 'desktop'
      return this.widget[model]?.widthLevel || 'short'
    },
    wrapperStyle() {
      const model = this.isMobile ? 'mobile' : 'desktop'
      const w = this.widget
      const style = {}

      // Grid 列定位：column + widthLevel → grid-column
      const col = w[model]?.column ?? 0

      // 拖拽时的临时宽度预览：动态计算视觉跨越列数，使网格区域与实际宽度匹配
      // 避免网格在原始小区域内居中溢出内容导致"左右延长"的视觉问题
      if (this.customFlexBasis != null) {
        let visualSpan = this._getGridColumnSpan()
        if (this._rowWidth > 0) {
          const maxCols = this.isMobile ? 2 : 4
          const gap = this.isMobile ? 10 : 16
          const colWidth = (this._rowWidth - gap * (maxCols - 1)) / maxCols
          // 计算当前像素宽度跨越的列数（向上取整），并限制不超过剩余列数
          const calculatedSpan = Math.ceil((this.customFlexBasis + gap) / (colWidth + gap))
          visualSpan = Math.min(maxCols - col, Math.max(1, calculatedSpan))
        }
        style.gridColumn = `${col + 1} / span ${visualSpan}`
        style.width = `${this.customFlexBasis}px`
        // 强制左对齐，防止 grid 居中导致往两边撑开
        style.justifySelf = 'start'
      } else {
        const span = this._getGridColumnSpan()
        style.gridColumn = `${col + 1} / span ${span}`
      }

      // 高度
      if (this.customHeight != null) {
        style.height = `${this.customHeight}px`
      } else if (w[model]?.rowHeight) {
        style.height = `${w[model].rowHeight}px`
      }

      // Fix: 不再设置 minWidth inline style，因为 CSS Grid 通过 gridColumn
      // 和默认的 min-width: auto 自然控制宽度。天气卡片自身有 min-width: 240px，
      // 显式设置 minWidth 会覆盖 auto 行为，导致网格轨道忽略内容尺寸而过度收缩。
      // _resizeMinWidth() 仅保留给把手挡位吸附约束使用。

      if (this.isDragging) {
        style.opacity = '0.35'
        style.filter = 'grayscale(0.3)'
      }

      return style
    }
  },
  methods: {
    // 长按手势处理：触摸→进入编辑+开始拖动；鼠标→仅进入编辑
    onWidgetLongPress(e) {
      if (this.isDragging) return
      // 触摸长按：进入编辑模式并立即在同一触摸上开始拖动
      if (e.touches || e.changedTouches) {
        const t = e.touches ? e.touches[0] : e.changedTouches[0]
        if (!this.editMode) toggleEditMode()
        this._createDragClone(t.clientX, t.clientY)
        this._startDragCommon()
        document.addEventListener('touchmove', this._onDocTouchMove, { passive: false })
        document.addEventListener('touchend', this._onDocTouchEnd)
        document.addEventListener('touchcancel', this._onDocTouchEnd)
        return
      }
      // 鼠标长按（极少触发）：仅进入编辑模式
      if (!this.editMode) toggleEditMode()
    },
    // 获取栅格列跨越数（根据 widthLevel）
    _getGridColumnSpan() {
      const model = this.isMobile ? 'mobile' : 'desktop'
      const level = this.widget[model]?.widthLevel || 'short'
      const sizeMap = this.isMobile ? MOBILE_SIZE_MAP : SIZE_MAP
      return sizeMap[level]?.span || 1
    },
    openSettings(e) {
      let originX, originY
      if (e?.currentTarget) {
        // 从齿轮按钮触发：使用按钮中心坐标
        const rect = e.currentTarget.getBoundingClientRect()
        originX = rect.left + rect.width / 2
        originY = rect.top + rect.height / 2
      } else {
        // 从二级界面触发：使用小组件自身中心坐标（与二级界面展开位置一致）
        const wrapper = this.$refs.wrapperRef
        if (wrapper) {
          const rect = wrapper.getBoundingClientRect()
          originX = rect.left + rect.width / 2
          originY = rect.top + rect.height / 2
        } else {
          originX = originY = 50
        }
      }
      this.$emit('open-settings', { id: this.widget.id, originX, originY })
    },
    removeWidget() {
      removeW(this.widget.id, this.isMobile)
      this.$emit('remove', this.widget.id)
    },

    // === 右下角拖拽 — 横向自由+吸附 + 纵向自由+设高 ===
    startResize(e) {
      this.isResizing = true
      this._disableTransition()
      this.dragStartX = e.clientX
      this.dragStartY = e.clientY
      const rect = this.$refs.wrapperRef.getBoundingClientRect()
      this.originalRect = rect
      this._cacheRowWidth()
      this._snapPending = false
      document.addEventListener('mousemove', this.onResizeCorner)
      document.addEventListener('mouseup', this.stopResizeCorner)
    },
    onResizeCorner(e) {
      if (!this.originalRect) return
      const newWidth = Math.max(this._resizeMinWidth(), this.originalRect.width + (e.clientX - this.dragStartX))
      const newHeight = Math.max(this._resizeMinHeight(), this.originalRect.height + (e.clientY - this.dragStartY))
      this.customFlexBasis = newWidth
      this.customHeight = newHeight
    },
    stopResizeCorner() {
      document.removeEventListener('mousemove', this.onResizeCorner)
      document.removeEventListener('mouseup', this.stopResizeCorner)
      // 横向吸附到挡位
      if (this.customFlexBasis) {
        this._snapWidthToLevel()
      }
      // 纵向直接设高
      if (this.customHeight) {
        this.$emit('row-height-changed', this.customHeight)
      }
      if (!this._snapPending) {
        this.customFlexBasis = null
        this.customHeight = null
        this._rowWidth = 0
        this.isResizing = false
        this._enableTransition()
      }
    },

    // 触摸版
    startResizeTouch(e) {
      this.isResizing = true
      this._disableTransition()
      const touch = e.touches[0]
      this.dragStartX = touch.clientX
      this.dragStartY = touch.clientY
      const rect = this.$refs.wrapperRef.getBoundingClientRect()
      this.originalRect = rect
      this._cacheRowWidth()
      this._snapPending = false
      document.addEventListener('touchmove', this.onResizeCornerTouch, { passive: false })
      document.addEventListener('touchend', this.stopResizeCornerTouch)
    },
    onResizeCornerTouch(e) {
      if (!this.originalRect) return
      e.preventDefault()
      const touch = e.touches[0]
      const newWidth = Math.max(this._resizeMinWidth(), this.originalRect.width + (touch.clientX - this.dragStartX))
      const newHeight = Math.max(this._resizeMinHeight(), this.originalRect.height + (touch.clientY - this.dragStartY))
      this.customFlexBasis = newWidth
      this.customHeight = newHeight
    },
    stopResizeCornerTouch() {
      document.removeEventListener('touchmove', this.onResizeCornerTouch)
      document.removeEventListener('touchend', this.stopResizeCornerTouch)
      if (this.customFlexBasis) {
        this._snapWidthToLevel()
      }
      if (this.customHeight) {
        this.$emit('row-height-changed', this.customHeight)
      }
      if (!this._snapPending) {
        this.customFlexBasis = null
        this.customHeight = null
        this._rowWidth = 0
        this.isResizing = false
        this._enableTransition()
      }
    },

    // 释放时横向宽度吸附到最近挡位（两步：先弹性过渡动画再到 grid 挡位）
    _snapWidthToLevel() {
      const row = this.$refs.wrapperRef?.closest('.widget-row')
      if (!row) return
      const rowWidth = row.getBoundingClientRect().width
      if (rowWidth <= 0) return
      const ratio = this.customFlexBasis / rowWidth
      const targetLevel = this._calcTargetLevel(ratio)
      if (targetLevel === this.currentWidthLevel) return
      // 第一步：用 ease-out 缓动将宽度过渡到目标挡位的标准像素宽度
      // 先快后慢平滑到位，无回弹
      const el = this.$refs.wrapperRef
      if (el) {
        el.style.transition = 'width 0.3s cubic-bezier(0.0, 0.0, 0.2, 1)'
      }
      const snappedWidth = this._calcLevelPixelWidth(targetLevel, rowWidth)
      this.customFlexBasis = snappedWidth
      // 第二步：过渡完成后切换 grid 挡位
      this._snapPending = true
      setTimeout(() => {
        if (!this._snapPending) return
        this._snapPending = false
        if (el) el.style.transition = ''
        this.customFlexBasis = null
        this.customHeight = null
        this._rowWidth = 0
        changeWidgetSize(this.widget.id, targetLevel, this.isMobile)
        this.isResizing = false
      }, 330)
    },

    // 设置宽度等级：清除本地拖拽缓存，切换等级后立即按等级宽度渲染
    setWidthLevel(level) {
      if (!this.editMode) return
      // 已经在该等级且有自定义宽度 → 重置为该等级标准宽度
      const model = this.isMobile ? 'mobile' : 'desktop'
      const w = getWidget(this.widget.id)
      if (w && (w[model]?.widthLevel || 'short') === level && w[model]?.flexBasis != null) {
        setCustomWidth(this.widget.id, null, this.isMobile)
        this.customFlexBasis = null
        this.customHeight = null
        return
      }
      this.customFlexBasis = null
      this.customHeight = null
      changeWidgetSize(this.widget.id, level, this.isMobile)

      // 切档后检查当前行高度是否满足新档位的最小高度，不满足则自动提升
      this.$nextTick(() => {
        const minH = this._resizeMinHeight()
        const currentH = w?.[model]?.rowHeight
        if (currentH != null && currentH < minH) {
          this.$emit('row-height-changed', minH)
        }
      })
    },

    // ── 最小横向宽度（统一使用手机半长档） ──
    _resizeMinWidth() {
      // 废除各组件特有的硬编码最小宽度，统一以手机半长档
      // （手机：1/2 行宽；电脑：1/4 行宽）作为最小横向长度
      const wrapper = this.$refs.wrapperRef
      if (wrapper) {
        const row = wrapper.closest('.widget-row')
        if (row) {
          const rowWidth = row.getBoundingClientRect().width
          if (rowWidth > 0) {
            const cols = this.isMobile ? 2 : 4
            const gap = this.isMobile ? 10 : 16
            const w = (rowWidth - gap * (cols - 1)) / cols
            return Math.max(w, 100)
          }
        }
      }
      // DOM 未就绪时返回一个合理的保底值
      return 100
    },

    // _syncWidthLevel 已废除（不再支持无极调节横向长度）

    // === 仅宽度调节（右侧把手）— 自由拖动 + 释放时自动吸附挡位 ===
    // 拖动时像无极调节一样自由跟随鼠标；释放时自动吸附到最近的标准挡位并播放平滑过渡
    startResizeHorizontal(e) {
      this.isResizing = true
      this._disableTransition()
      this.dragStartX = e.clientX
      const rect = this.$refs.wrapperRef.getBoundingClientRect()
      this.originalRect = rect
      this._cacheRowWidth()
      this._snapPending = false
      document.addEventListener('mousemove', this.onResizeHFree)
      document.addEventListener('mouseup', this.stopResizeHSnapToLevel)
    },
    onResizeHFree(e) {
      if (!this.originalRect) return
      const newWidth = Math.max(this._resizeMinWidth(), this.originalRect.width + (e.clientX - this.dragStartX))
      this.customFlexBasis = newWidth
    },
    stopResizeHSnapToLevel() {
      document.removeEventListener('mousemove', this.onResizeHFree)
      document.removeEventListener('mouseup', this.stopResizeHSnapToLevel)
      // 计算最终宽度对应的目标挡位，然后两步吸附
      this._snapToLevelOnRelease()
    },
    // 缓存在拖拽中使用的行宽，用于动态计算视觉跨列数
    _cacheRowWidth() {
      const row = this.$refs.wrapperRef?.closest('.widget-row')
      if (row) {
        this._rowWidth = row.getBoundingClientRect().width
      }
    },
    startResizeHorizontalTouch(e) {
      this.isResizing = true
      this._disableTransition()
      const touch = e.touches[0]
      this.dragStartX = touch.clientX
      const rect = this.$refs.wrapperRef.getBoundingClientRect()
      this.originalRect = rect
      this._cacheRowWidth()
      this._snapPending = false
      document.addEventListener('touchmove', this.onResizeHFreeTouch, { passive: false })
      document.addEventListener('touchend', this.stopResizeHSnapToLevelTouch)
    },
    onResizeHFreeTouch(e) {
      if (!this.originalRect) return
      e.preventDefault()
      const touch = e.touches[0]
      const newWidth = Math.max(this._resizeMinWidth(), this.originalRect.width + (touch.clientX - this.dragStartX))
      this.customFlexBasis = newWidth
    },
    stopResizeHSnapToLevelTouch() {
      document.removeEventListener('touchmove', this.onResizeHFreeTouch)
      document.removeEventListener('touchend', this.stopResizeHSnapToLevelTouch)
      this._snapToLevelOnRelease()
    },
    // 释放后统一处理：先过渡动画吸附到挡位宽度，再切换 grid 挡位
    _snapToLevelOnRelease() {
      if (this.customFlexBasis == null) {
        this._rowWidth = 0
        this.isResizing = false
        this._enableTransition()
        return
      }
      const row = this.$refs.wrapperRef?.closest('.widget-row')
      if (!row) {
        this.customFlexBasis = null
        this._rowWidth = 0
        this.isResizing = false
        this._enableTransition()
        return
      }
      const rowWidth = row.getBoundingClientRect().width
      if (rowWidth <= 0) {
        this.customFlexBasis = null
        this._rowWidth = 0
        this.isResizing = false
        this._enableTransition()
        return
      }
      const ratio = this.customFlexBasis / rowWidth
      const targetLevel = this._calcTargetLevel(ratio)

      if (targetLevel === this.currentWidthLevel) {
        // 同一挡位，直接还原
        this.customFlexBasis = null
        this._rowWidth = 0
        this.isResizing = false
        this._enableTransition()
        return
      }

      // 第一步：用 ease-out 缓动将宽度过渡到目标挡位的标准像素宽度
      // 先快后慢平滑到位，无回弹
      const el = this.$refs.wrapperRef
      if (el) {
        el.style.transition = 'width 0.3s cubic-bezier(0.0, 0.0, 0.2, 1)'
      }
      const snappedWidth = this._calcLevelPixelWidth(targetLevel, rowWidth)
      this.customFlexBasis = snappedWidth

      // 第二步：过渡完成后切换真正的 grid 挡位并清理
      this._snapPending = true
      setTimeout(() => {
        if (!this._snapPending) return
        this._snapPending = false
        if (el) el.style.transition = ''
        this.customFlexBasis = null
        this.customHeight = null
        this._rowWidth = 0
        changeWidgetSize(this.widget.id, targetLevel, this.isMobile)
        this.isResizing = false
      }, 330)
    },
    // 根据宽高比计算目标挡位
    _calcTargetLevel(ratio) {
      if (this.isMobile) {
        return ratio < 0.75 ? 'short' : 'long'
      }
      if (ratio < 0.375) return 'short'
      if (ratio < 0.625) return 'medium'
      if (ratio < 0.875) return 'threeQuarter'
      return 'long'
    },
    // 计算标准挡位的像素宽度
    _calcLevelPixelWidth(level, rowWidth) {
      const cols = this.isMobile ? 2 : 4
      const gap = this.isMobile ? 10 : 16
      const sizeMap = this.isMobile ? MOBILE_SIZE_MAP : SIZE_MAP
      const span = sizeMap[level]?.span || 1
      return (rowWidth - gap * (cols - 1)) / cols * span + gap * (span - 1)
    },

    // === 仅高度调节（底部把手） ===
    _resizeMinHeight() {
      const type = this.widget.type
      // 天气小组件：不同档位显示不同密度和天数，最小高度各不相同
      if (type === 'weather') {
        const model = this.isMobile ? 'mobile' : 'desktop'
        const level = this.widget[model]?.widthLevel || 'short'
        // short(25%): 紧凑模式, 2天预报 → 较小高度
        // medium(50%): 宽敞模式, 4天预报 → 中等高度
        // long(100%):  宽敞模式, 4天预报, 全宽 → 最大高度
        const MIN_HEIGHTS = { short: 160, medium: 180, threeQuarter: 190, long: 200 }
        return MIN_HEIGHTS[level] || 160
      }

      // 液态玻璃主题下底部空间更局促（padding 28px vs Metro 16px），额外补充
      const lgBonus = this.themeStore?.themeMode === 'liquidGlass' ? 24 : 0

      // 统计面板已统一为 180，不受液态玻璃影响
      if (type === 'stats') return 180
      // 日历小组件：内容固定高度较大
      if (type === 'calendarMini') return 280 + lgBonus
      // 各小组件显示一行元素的最小高度
      const ROW_MIN_HEIGHTS = {
        quickActions: 120,    // 一排操作按钮
        birthdays: 120,       // 一条生日条目
        upcomingMatters: 120, // 一条事项条目
        groupOverview: 120,   // 一条分组条目
        recentContacts: 120   // 一条联系人条目
      }
      if (ROW_MIN_HEIGHTS[type]) return ROW_MIN_HEIGHTS[type] + lgBonus
      // 其他小组件通用最小值
      return 80 + lgBonus
    },
    startResizeVertical(e) {
      this.isResizing = true
      this._disableTransition()
      this.dragStartY = e.clientY
      const rect = this.$refs.wrapperRef.getBoundingClientRect()
      this.originalRect = rect
      document.addEventListener('mousemove', this.onResizeV)
      document.addEventListener('mouseup', this.stopResizeV)
    },
    onResizeV(e) {
      if (!this.originalRect) return
      const newHeight = Math.max(this._resizeMinHeight(), this.originalRect.height + (e.clientY - this.dragStartY))
      this.customHeight = newHeight
    },
    stopResizeV() {
      document.removeEventListener('mousemove', this.onResizeV)
      document.removeEventListener('mouseup', this.stopResizeV)
      if (this.customHeight) {
        // 设置整行高度
        this.$emit('row-height-changed', this.customHeight)
      }
      this.isResizing = false
      this._enableTransition()
    },
    startResizeVerticalTouch(e) {
      this.isResizing = true
      this._disableTransition()
      const touch = e.touches[0]
      this.dragStartY = touch.clientY
      const rect = this.$refs.wrapperRef.getBoundingClientRect()
      this.originalRect = rect
      document.addEventListener('touchmove', this.onResizeVTouch, { passive: false })
      document.addEventListener('touchend', this.stopResizeVTouch)
    },
    onResizeVTouch(e) {
      if (!this.originalRect) return
      e.preventDefault()
      const touch = e.touches[0]
      const newHeight = Math.max(this._resizeMinHeight(), this.originalRect.height + (touch.clientY - this.dragStartY))
      this.customHeight = newHeight
    },
    stopResizeVTouch() {
      document.removeEventListener('touchmove', this.onResizeVTouch)
      document.removeEventListener('touchend', this.stopResizeVTouch)
      if (this.customHeight) this.$emit('row-height-changed', this.customHeight)
      this.isResizing = false
      this._enableTransition()
    },

    // === 创建浮动卡片克隆（鼠标/触摸通用） ===
    _createDragClone(clientX, clientY) {
      const rect = this.$refs.wrapperRef.getBoundingClientRect()
      const cs = getComputedStyle(this.$refs.wrapperRef)
      this.dragOffsetX = clientX - rect.left
      this.dragOffsetY = clientY - rect.top

      const clone = document.createElement('div')
      clone.className = 'widget-drag-clone'
      clone.style.width = rect.width + 'px'
      clone.style.height = rect.height + 'px'
      clone.style.left = (clientX - this.dragOffsetX) + 'px'
      clone.style.top = (clientY - this.dragOffsetY) + 'px'
      clone.style.background = cs.background
      clone.style.border = cs.border
      clone.style.borderRadius = cs.borderRadius

      const label = document.createElement('span')
      label.className = 'widget-drag-clone-label'
      label.textContent = this.widget.title
      clone.appendChild(label)

      document.body.appendChild(clone)
      this.dragClone = clone
    },
    _moveDragClone(clientX, clientY) {
      if (!this.dragClone) return
      this.dragClone.style.left = (clientX - this.dragOffsetX) + 'px'
      this.dragClone.style.top = (clientY - this.dragOffsetY) + 'px'
    },
    _removeDragClone() {
      if (this.dragClone) {
        this.dragClone.classList.add('widget-drag-clone-removing')
        const el = this.dragClone
        setTimeout(() => el.remove(), 180)
        this.dragClone = null
      }
    },
    _calcTargetRowIndex(clientY) {
      const grid = document.querySelector('.widget-grid')
      if (!grid) return -1
      const rows = Array.from(grid.querySelectorAll(':scope > .widget-row'))
      if (rows.length === 0) return 0
      const gridRect = grid.getBoundingClientRect()
      const gridStyle = getComputedStyle(grid)
      const gap = parseInt(gridStyle.rowGap || gridStyle.gap) || 16
      // 逐行比较 Y 坐标，找到鼠标落在哪一行或哪两行之间
      for (let i = 0; i < rows.length; i++) {
        const rowRect = rows[i].getBoundingClientRect()
        const midY = rowRect.top + rowRect.height / 2
        if (clientY <= midY) return i
      }
      // 在所有行下方 → 新行追加到末尾
      return rows.length
    },
    // 计算鼠标悬停在行内哪一列（栅格列索引）
    _calcTargetColumn(clientX, rowEl) {
      const rowRect = rowEl.getBoundingClientRect()
      const cols = this.isMobile ? 2 : 4
      const colWidth = rowRect.width / cols
      const relX = clientX - rowRect.left
      let col = Math.floor(relX / colWidth)
      // 边界保护
      if (col < 0) col = 0
      if (col >= cols) col = cols - 1
      return col
    },
    _clearInsertIndicator() {
      document.querySelectorAll('.widget-insert-indicator').forEach(el => el.remove())
    },
    _showInsertIndicator(targetRowIndex) {
      this._clearInsertIndicator()
      const grid = document.querySelector('.widget-grid')
      if (!grid) return
      const rows = grid.querySelectorAll(':scope > .widget-row')
      const indicator = document.createElement('div')
      indicator.className = 'widget-insert-indicator'
      if (targetRowIndex < rows.length) {
        // 插入到某行之前
        rows[targetRowIndex].before(indicator)
      } else {
        // 追加到末尾
        grid.appendChild(indicator)
      }
    },
    _highlightDropTarget(clientX, clientY) {
      this._clearInsertIndicator()
      document.querySelectorAll('.widget-row.drop-target').forEach(r => r.classList.remove('drop-target'))
      const el = document.elementFromPoint(clientX, clientY)
      if (!el) return
      const wrapper = el.closest('.widget-wrapper')
      const row = el.closest('.widget-row')
      if (wrapper && wrapper.dataset.widgetId !== this.widget.id) {
        // 悬停在另一个卡片上 → 高亮该卡片所在行
        const targetRow = wrapper.closest('.widget-row')
        if (targetRow) targetRow.classList.add('drop-target')
      } else if (row && !wrapper) {
        // 悬停在行内空白区域 → 计算目标列并高亮
        const col = this._calcTargetColumn(clientX, row)
        row.classList.add('drop-target')
        row.dataset.dropColumn = col
      } else {
        // 悬停在行间间隙 → 显示插入线
        const grid = el.closest('.widget-grid')
        if (grid) {
          const idx = this._calcTargetRowIndex(clientY)
          if (idx >= 0) this._showInsertIndicator(idx)
        }
      }
    },
    _resolveDropTarget(clientX, clientY) {
      // 🔧 先检查是否存在插入指示线（蓝线），再清除。
      // 若蓝线存在，说明用户拖到了行间缝隙，意图是插入到新行位置。
      // 必须在清除指示线之前检测，否则 elementFromPoint 会命中下方的卡片/行，
      // 导致永远触发交换/移入已有行，无法创建新行。
      const hasInsertIndicator = !!document.querySelector('.widget-insert-indicator')
      let gapRowIndex = -1
      if (hasInsertIndicator) {
        gapRowIndex = this._calcTargetRowIndex(clientY)
      }

      this._clearInsertIndicator()
      document.querySelectorAll('.widget-row.drop-target').forEach(r => r.classList.remove('drop-target'))

      // 优先处理行间缝隙插入（创建新行）
      if (gapRowIndex >= 0) {
        this.$emit('widget-move-to-row', { sourceId: this.widget.id, rowIndex: gapRowIndex })
        return
      }

      const el = document.elementFromPoint(clientX, clientY)
      if (!el) return
      const wrapper = el.closest('.widget-wrapper')
      const row = el.closest('.widget-row')
      if (wrapper && wrapper.dataset.widgetId !== this.widget.id) {
        // 放到另一个卡片上 → 交换
        this.$emit('widget-swap', { sourceId: this.widget.id, targetId: wrapper.dataset.widgetId })
      } else if (row && !wrapper) {
        // 放到某行空白处 → 计算目标列位置，移入该行
        const col = this._calcTargetColumn(clientX, row)
        this.$emit('widget-move-to-row', {
          sourceId: this.widget.id,
          rowIndex: this._findRowIndex(row),
          columnIndex: col
        })
      } else {
        // 放到行间间隙 → 计算目标行索引，创建新行
        const grid = el.closest('.widget-grid')
        if (grid) {
          const idx = this._calcTargetRowIndex(clientY)
          if (idx >= 0) {
            this.$emit('widget-move-to-row', { sourceId: this.widget.id, rowIndex: idx })
          }
        }
      }
    },
    _startDragCommon() {
      this.isDragging = true
      if (this.$refs.wrapperRef) {
        this.$refs.wrapperRef.classList.add('widget-being-dragged')
      }
      this.$emit('drag-start', this.widget.id)
    },
    _endDragCommon() {
      this.isDragging = false
      // Fix: 清除局部自定义宽度/高度缓存，防止跨行拖拽后残留旧值影响渲染
      this.customFlexBasis = null
      this.customHeight = null
      if (this.$refs.wrapperRef) {
        this.$refs.wrapperRef.classList.remove('widget-being-dragged')
      }
      this._removeDragClone()
      this.$emit('drag-end', this.widget.id)
      // Fix: 跨行拖拽后 DOM 尚未稳定，$nextTick 中重新校准高度
      this.$nextTick(() => {
        this._stabilizeHeight()
      })
    },

    // === 鼠标拖拽（使用 .self 修饰符，仅在点击 wrapper 本身时触发） ===
    onWrapperMouseDown(e) {
      if (!this.editMode || this.isDragging) return
      e.preventDefault()
      this._createDragClone(e.clientX, e.clientY)
      this._startDragCommon()
      const onMove = (ev) => {
        if (!this.isDragging) return
        this._moveDragClone(ev.clientX, ev.clientY)
        this._highlightDropTarget(ev.clientX, ev.clientY)
      }
      const onUp = (ev) => {
        document.removeEventListener('mousemove', onMove)
        document.removeEventListener('mouseup', onUp)
        if (!this.isDragging) return
        this._resolveDropTarget(ev.clientX, ev.clientY)
        this._endDragCommon()
      }
      document.addEventListener('mousemove', onMove)
      document.addEventListener('mouseup', onUp)
    },

    // === 触摸：仅保存事件引用，不触发任何操作（长按由 onWidgetLongPress 处理） ===
    onWrapperTouchSave(e) {
      // 什么都不做，仅阻止默认行为（如滚动）
    },
    _onDocTouchMove(e) {
      if (!this.isDragging) return
      e.preventDefault()
      const t = e.touches[0]; if (!t) return
      this._moveDragClone(t.clientX, t.clientY)
      this._highlightDropTarget(t.clientX, t.clientY)
    },
    _onDocTouchEnd(e) {
      document.removeEventListener('touchmove', this._onDocTouchMove)
      document.removeEventListener('touchend', this._onDocTouchEnd)
      document.removeEventListener('touchcancel', this._onDocTouchEnd)
      if (!this.isDragging) return
      const t = e.changedTouches[0]
      if (t) this._resolveDropTarget(t.clientX, t.clientY)
      this._endDragCommon()
    },
    _findRowIndex(rowEl) {
      const parent = rowEl.parentElement
      if (!parent) return -1
      return Array.from(parent.children).indexOf(rowEl)
    },
    // ── 拖拽时临时禁用 CSS transition，避免 flex/max-width 变化触发动画导致宽度突变 ──
    _disableTransition() {
      const el = this.$refs.wrapperRef
      if (el) el.style.transition = 'none'
    },
    _enableTransition() {
      const el = this.$refs.wrapperRef
      if (el) el.style.transition = ''
    },
    _stabilizeHeight() {
      this.$nextTick(() => {
        const wrapper = this.$refs.wrapperRef
        if (!wrapper) return
        // Fix 6: 使用 store 中的行号而非 DOM 行索引，
        // 避免拖拽后 DOM 异步更新导致行号偏移
        const model = this.isMobile ? 'mobile' : 'desktop'
        const rowIdx = this.widget[model]?.row
        if (rowIdx == null || rowIdx < 0) return
        const h = wrapper.getBoundingClientRect().height
        if (h > 0) {
          setRowHeight(rowIdx, Math.max(h, this._resizeMinHeight()), this.isMobile)
        }
      })
    }
  }
}
</script>

<style scoped>
.widget-wrapper {
  position: relative;
  min-height: 80px;
  min-width: 0;
  transition: flex 0.25s ease, opacity 0.2s ease, background 0.3s, border-color 0.3s, width 0.25s ease;
  display: flex;
  flex-direction: column;
  /* ── 卡片基础样式（对应 global.css .card） ── */
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  padding: 16px 20px;
}

/* ── 天气卡片特殊处理：由 WeatherWidget 内部自行接管背景 */
.widget-wrapper:has(.weather-card) {
  padding: 0;
  border: none;
  background: none;
}
/* 编辑模式下天气卡片仍需边框提示 */
.widget-wrapper.widget-editing:has(.weather-card) {
  border: none;
  background: none;
}

/* ── 手机模式 ── */
@media (max-width: 768px) {
  .widget-wrapper {
    padding: 16px;
  }
  .widget-size-panel {
    top: auto;
    bottom: 6px;
  }
  /* 缩放把手指尖触碰范围增大 */
  .widget-resize-se {
    width: 22px;
    height: 22px;
    bottom: -9px;
    right: -9px;
  }
  .widget-resize-e {
    width: 18px;
    height: 40px;
    right: -9px;
  }
  .widget-resize-s {
    width: 40px;
    height: 18px;
    bottom: -9px;
  }
}
@media (max-width: 480px) {
  .widget-wrapper {
    padding: 10px 12px;
  }
}

.widget-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
  position: relative;
  z-index: 2;
}

/* 编辑模式 */
.widget-editing {
  position: relative;
}

.widget-editing.lg-rounded-card {
  outline-offset: 3px;
  border-radius: 28px;
}

/* 缩放把手 */
.widget-resize-handle {
  position: absolute;
  z-index: 55;
  opacity: 1;
  touch-action: none;
  transition: transform 0.15s, box-shadow 0.15s, background 0.15s;
}
.widget-resize-se {
  bottom: -6px;
  right: -6px;
  width: 14px;
  height: 14px;
  cursor: nwse-resize;
  background: var(--theme-primary);
  border: 2px solid #fff;
  border-radius: 3px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.2);
}
.widget-resize-se:hover {
  transform: scale(1.2);
}

.widget-resize-e {
  top: 50%;
  right: -6px;
  width: 10px;
  height: 28px;
  transform: translateY(-50%);
  cursor: ew-resize;
  background: var(--theme-primary);
  border: 2px solid #fff;
  border-radius: 3px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.2);
}
.widget-resize-e:hover {
  transform: translateY(-50%) scale(1.2);
}

.widget-resize-s {
  bottom: -6px;
  left: 50%;
  width: 28px;
  height: 10px;
  transform: translateX(-50%);
  cursor: ns-resize;
  background: var(--theme-primary);
  border: 2px solid #fff;
  border-radius: 3px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.2);
}
.widget-resize-s:hover {
  transform: translateX(-50%) scale(1.2);
}

/* 设置按钮 */
.widget-settings-btn {
  position: absolute;
  top: 6px;
  right: 36px;
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0,0,0,0.45);
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  z-index: 55;
  opacity: 1;
}
.widget-settings-btn:hover {
  background: var(--theme-primary);
}

/* 删除按钮 */
.widget-remove-btn {
  position: absolute;
  top: 6px;
  right: 6px;
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(220, 53, 69, 0.8);
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  z-index: 55;
  opacity: 1;
  transition: all 0.2s ease;
}
.widget-remove-btn:hover {
  background: #dc3545;
}

/* 拖拽/缩放状态 */
.widget-dragging {
  box-shadow: 0 8px 32px rgba(0,0,0,0.15);
}
.widget-being-dragged {
  opacity: 0.35 !important;
  transition: opacity 0.15s;
}

.widget-resizing {
  user-select: none;
  -webkit-user-select: none;
}

/* 手机模式宽度切换 — 分段控制器 */
.widget-size-panel {
  position: absolute;
  top: 6px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 56;
  opacity: 1;
}
.widget-size-segmented {
  display: flex;
  border-radius: 4px;
  overflow: hidden;
  background: rgba(0,0,0,0.35);
  box-shadow: 0 1px 4px rgba(0,0,0,0.15);
}
.widget-size-seg {
  height: 22px;
  min-width: 26px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  color: rgba(255,255,255,0.55);
  border: none;
  cursor: pointer;
  padding: 0 7px;
  transition: background 0.15s ease, color 0.15s ease;
  line-height: 1;
  position: relative;
}
.widget-size-seg svg {
  display: block;
}
/* 段间分隔线 */
.widget-size-seg + .widget-size-seg::before {
  content: '';
  position: absolute;
  left: 0;
  top: 5px;
  bottom: 5px;
  width: 1px;
  background: rgba(255,255,255,0.12);
  pointer-events: none;
}
/* 选中段 — 消除与相邻段的分隔线 */
.widget-size-seg.active {
  background: var(--theme-primary);
  color: #fff;
}
.widget-size-seg.active + .widget-size-seg::before {
  display: none;
}
.widget-size-seg:hover:not(.active) {
  background: rgba(255,255,255,0.1);
  color: rgba(255,255,255,0.85);
}

/* 手机模式 */

</style>

<style>
/* 编辑模式：内容区所有子元素不接收事件，穿透到 wrapper（非 scoped 确保覆盖 slot 内容） */
.widget-editing .widget-content,
.widget-editing .widget-content * {
  pointer-events: none;
}

/* ═══════════════════════════════════════════════
   卡片 — 液态玻璃核心（与 global.css .card 一致）
   边缘高光：border 用渐变模拟顶部/左侧亮，底部/右侧暗
   镜面反射：::before 伪元素模拟渐变边框，::after 模拟光源反射
   ═══════════════════════════════════════════════ */
.theme-liquid-glass .widget-wrapper {
  position: relative;
  background: rgba(255,255,255,calc(0.58 * var(--glass-opacity-scale)));
  backdrop-filter: blur(calc(44px * var(--glass-blur-scale))) saturate(190%);
  -webkit-backdrop-filter: blur(calc(44px * var(--glass-blur-scale))) saturate(190%);
  border-radius: 28px !important;
  padding: 28px 32px !important;
  border: 1px solid transparent !important;
  background-clip: padding-box;
  box-shadow:
    0 8px 56px rgba(0,0,0,0.06),
    0 2px 8px rgba(0,0,0,0.03),
    inset 0 1px 0 rgba(255,255,255,0.95),
    inset 1px 0 0 rgba(255,255,255,0.45),
    inset 0 -1px 0 rgba(0,0,0,0.03),
    inset -1px 0 0 rgba(0,0,0,0.015);
  transition: transform 0.5s cubic-bezier(0.22, 0.61, 0.36, 1),
              box-shadow 0.5s cubic-bezier(0.22, 0.61, 0.36, 1);
  /* 提升到独立 GPU 合成层，避免网格中多个 backdrop-filter 互相采样 */
  transform: translateZ(0);
  will-change: transform;
}
/* 伪元素绘制渐变边框（边缘高光） */
.theme-liquid-glass .widget-wrapper::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 28px;
  padding: 1px;
  background: linear-gradient(
    140deg,
    rgba(255,255,255,0.75) 0%,
    rgba(255,255,255,0.35) 20%,
    rgba(255,255,255,0.06) 45%,
    rgba(0,0,0,0.04) 70%,
    rgba(0,0,0,0.1) 100%
  );
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  mask-composite: exclude;
  pointer-events: none;
  z-index: 1;
}
/* 镜面反射光斑 — 更大更柔和 */
.theme-liquid-glass .widget-wrapper::after {
  content: '';
  position: absolute;
  top: -25%;
  left: 8%;
  width: 50%;
  height: 80%;
  background: radial-gradient(
    ellipse at center,
    rgba(255,255,255,0.3) 0%,
    rgba(255,255,255,0.08) 35%,
    transparent 65%
  );
  border-radius: 50%;
  pointer-events: none;
  z-index: 0;
  transform: rotate(-6deg);
}
.theme-liquid-glass .widget-wrapper:hover {
  box-shadow:
    0 16px 56px rgba(0,0,0,0.07),
    0 4px 12px rgba(0,0,0,0.04),
    inset 0 1px 0 rgba(255,255,255,1),
    inset 1px 0 0 rgba(255,255,255,0.55),
    inset 0 -1px 0 rgba(0,0,0,0.04),
    inset -1px 0 0 rgba(0,0,0,0.02);
  transform: translateY(-3px);
}
/* 内容通透度（与旧版 `.card` 直接装内容一致） */
.theme-liquid-glass .widget-wrapper .widget-content {
  opacity: 0.92;
}
/* 天气卡片保持实色不透明 */
.theme-liquid-glass .widget-wrapper:has(.weather-card) .widget-content {
  opacity: 1;
}
/* 深色模式卡片 */
.theme-liquid-glass.dark-mode .widget-wrapper {
  background: rgba(24,24,28,calc(0.55 * var(--glass-opacity-scale)));
  box-shadow:
    0 8px 48px rgba(0,0,0,0.4),
    0 2px 8px rgba(0,0,0,0.25),
    inset 0 1px 0 rgba(255,255,255,0.06),
    inset 1px 0 0 rgba(255,255,255,0.02),
    inset 0 -1px 0 rgba(0,0,0,0.35),
    inset -1px 0 0 rgba(0,0,0,0.25);
}
.theme-liquid-glass.dark-mode .widget-wrapper::before {
  background: linear-gradient(
    140deg,
    rgba(255,255,255,0.1) 0%,
    rgba(255,255,255,0.04) 20%,
    rgba(255,255,255,0.01) 45%,
    rgba(0,0,0,0.3) 70%,
    rgba(0,0,0,0.5) 100%
  );
}
.theme-liquid-glass.dark-mode .widget-wrapper::after {
  background: radial-gradient(
    ellipse at center,
    rgba(255,255,255,0.05) 0%,
    rgba(255,255,255,0.015) 35%,
    transparent 65%
  );
}
.theme-liquid-glass.dark-mode .widget-wrapper:hover {
  box-shadow:
    0 16px 56px rgba(0,0,0,0.5),
    0 4px 12px rgba(0,0,0,0.35),
    inset 0 1px 0 rgba(255,255,255,0.08),
    inset 1px 0 0 rgba(255,255,255,0.03),
    inset 0 -1px 0 rgba(0,0,0,0.4),
    inset -1px 0 0 rgba(0,0,0,0.3);
}
/* ── 性能分级：中/低档禁用昂贵伪元素 ── */
.lg-blur-low .theme-liquid-glass .widget-wrapper::before,
.lg-blur-low .theme-liquid-glass .widget-wrapper::after,
.lg-blur-medium .theme-liquid-glass .widget-wrapper::after {
  content: none;
}
/* ── 低档：关闭 blur + 极简阴影 ── */
.lg-blur-low.theme-liquid-glass .widget-wrapper {
  backdrop-filter: none !important;
  -webkit-backdrop-filter: none !important;
  background: rgba(255,255,255,calc(0.58 * var(--glass-opacity-scale))) !important;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04) !important;
}
.lg-blur-low.theme-liquid-glass.dark-mode .widget-wrapper {
  background: rgba(24,24,28,calc(0.55 * var(--glass-opacity-scale))) !important;
  box-shadow: 0 2px 12px rgba(0,0,0,0.18) !important;
}
.lg-blur-low.theme-liquid-glass .widget-wrapper::before { display: none !important; }
.lg-blur-low.theme-liquid-glass .widget-wrapper:hover {
  box-shadow: 0 2px 12px rgba(0,0,0,0.04) !important;
  transform: none !important;
}
/* ── 中档：中度 blur + 精简阴影 ── */
.lg-blur-medium.theme-liquid-glass .widget-wrapper {
  backdrop-filter: blur(calc(14px * var(--glass-blur-scale))) !important;
  -webkit-backdrop-filter: blur(calc(14px * var(--glass-blur-scale))) !important;
  box-shadow:
    0 4px 24px rgba(0,0,0,0.05),
    0 1px 4px rgba(0,0,0,0.025) !important;
}
.lg-blur-medium.theme-liquid-glass.dark-mode .widget-wrapper {
  box-shadow:
    0 4px 24px rgba(0,0,0,0.25),
    0 1px 4px rgba(0,0,0,0.15) !important;
}
.lg-blur-medium.theme-liquid-glass .widget-wrapper::after { display: none !important; }
/* ── 响应式适配（与 global.css .card 一致） ── */
@media (min-width: 1024px) {
  .theme-liquid-glass .widget-wrapper {
    padding: 26px 32px !important;
  }
}
@media (max-width: 768px) {
  .theme-liquid-glass .widget-wrapper {
    border-radius: 28px !important;
    padding: 16px !important;
  }
  .theme-liquid-glass .widget-wrapper::before {
    border-radius: 28px;
  }
  .theme-liquid-glass .widget-wrapper:hover {
    transform: none !important;
  }
  /* 768px 段内二次覆盖 */
  .theme-liquid-glass .widget-wrapper {
    padding: 15px 15px !important;
  }
}
/* 触摸设备禁用悬浮动画 */
@media (hover: none) and (pointer: coarse) {
  .theme-liquid-glass .widget-wrapper:hover {
    transform: none !important;
  }
  .theme-liquid-glass .widget-wrapper {
    transition: none !important;
  }
}
/* 液态玻璃下天气卡片由内部接管 */
.theme-liquid-glass .widget-wrapper:has(.weather-card) {
  background: none !important;
  backdrop-filter: none !important;
  -webkit-backdrop-filter: none !important;
  border: none !important;
  box-shadow: none !important;
  padding: 0 !important;
  overflow: visible !important;
  transform: none !important;
}
.theme-liquid-glass .widget-wrapper:has(.weather-card)::before,
.theme-liquid-glass .widget-wrapper:has(.weather-card)::after {
  content: none !important;
}

/* ── 拖拽放置指示器 ── */
.widget-row.drop-target {
  position: relative;
}
.widget-row.drop-target::after {
  content: '';
  position: absolute;
  inset: 0;
  border: 2px solid var(--theme-primary);
  background: var(--theme-primary-glass);
  pointer-events: none;
  z-index: 100;
  border-radius: 0;
}
.theme-liquid-glass .widget-row.drop-target::after {
  border-radius: 28px;
}

/* ── 拖拽浮动卡片克隆 ── */
.widget-drag-clone {
  position: fixed;
  z-index: 10000;
  pointer-events: none;
  opacity: 0.92;
  transform: scale(1.02);
  box-shadow: 0 16px 48px rgba(0,0,0,0.2), 0 6px 16px rgba(0,0,0,0.12);
  transition: box-shadow 0.15s;
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(4px);
  -webkit-backdrop-filter: blur(4px);
}
.widget-drag-clone-label {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary, #333);
  background: rgba(255,255,255,0.7);
  padding: 6px 16px;
  border-radius: 0;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  pointer-events: none;
}
.dark-mode .widget-drag-clone-label {
  background: rgba(30,30,35,0.85);
  color: #e0e0e0;
}
.theme-liquid-glass .widget-drag-clone-label {
  border-radius: 28px;
}
/* 松手消失动画 */
.widget-drag-clone-removing {
  opacity: 0 !important;
  transform: scale(0.95) !important;
  transition: opacity 0.18s ease, transform 0.18s ease;
}

/* ── 行间插入指示线 ── */
.widget-insert-indicator {
  height: 4px;
  background: var(--theme-primary);
  border-radius: 2px;
  margin: 6px 0;
  box-shadow: 0 0 12px var(--theme-primary-glow, rgba(26,115,232,0.5));
  animation: insert-pulse 0.8s ease-in-out infinite alternate;
}
@keyframes insert-pulse {
  from { opacity: 0.6; transform: scaleY(1); }
  to   { opacity: 1;   transform: scaleY(1.6); }
}

/* ═══════════════════════════════════════════════
   液态玻璃 — 删除按钮（iOS 桌面抖动模式风格）
   圆形玻璃按钮 + 横杠图标，与标题栏关闭按钮同款质感
   ═══════════════════════════════════════════════ */
.theme-liquid-glass .widget-remove-btn {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  border: 1px solid transparent;
  background-clip: padding-box;
  color: var(--text-secondary);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.8),
    inset 0 -1px 0 rgba(0, 0, 0, 0.06),
    0 2px 8px rgba(0, 0, 0, 0.05);
  position: absolute;
  z-index: 55;
  transition:
    background 0.25s ease,
    color 0.25s ease,
    box-shadow 0.25s ease,
    transform 0.25s cubic-bezier(0.22, 0.61, 0.36, 1);
}
/* 渐变边框 */
.theme-liquid-glass .widget-remove-btn::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 50%;
  padding: 1px;
  background: linear-gradient(140deg,
    rgba(255, 255, 255, 0.85) 0%,
    rgba(255, 255, 255, 0.4) 20%,
    rgba(255, 255, 255, 0.06) 50%,
    rgba(0, 0, 0, 0.06) 75%,
    rgba(0, 0, 0, 0.15) 100%);
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  mask-composite: exclude;
  pointer-events: none;
  z-index: 1;
}
/* 顶部镜面高光 */
.theme-liquid-glass .widget-remove-btn::after {
  content: '';
  position: absolute;
  top: 2px;
  left: 5px;
  right: 5px;
  height: 7px;
  border-radius: 50%;
  background: radial-gradient(ellipse at 50% 0%,
    rgba(255, 255, 255, 0.55) 0%,
    rgba(255, 255, 255, 0.15) 35%,
    transparent 60%);
  pointer-events: none;
  z-index: 2;
}
.theme-liquid-glass .widget-remove-btn svg {
  position: relative;
  z-index: 3;
  width: 14px;
  height: 14px;
}
.theme-liquid-glass .widget-remove-btn:hover {
  background: rgba(255, 255, 255, 0.5);
  color: var(--text-primary);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.9),
    inset 0 -1px 0 rgba(0, 0, 0, 0.08),
    0 4px 16px rgba(0, 0, 0, 0.08);
  transform: scale(1.08);
}
.theme-liquid-glass .widget-remove-btn:active {
  transform: scale(0.92);
}

/* 液态玻璃深色模式 */
.theme-liquid-glass.dark-mode .widget-remove-btn {
  background: rgba(255, 255, 255, 0.06);
  color: var(--text-secondary);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.05),
    inset 0 -1px 0 rgba(0, 0, 0, 0.4),
    0 2px 8px rgba(0, 0, 0, 0.3);
}
.theme-liquid-glass.dark-mode .widget-remove-btn::before {
  background: linear-gradient(140deg,
    rgba(255, 255, 255, 0.1) 0%,
    rgba(255, 255, 255, 0.04) 20%,
    rgba(255, 255, 255, 0.005) 50%,
    rgba(0, 0, 0, 0.25) 75%,
    rgba(0, 0, 0, 0.5) 100%);
}
.theme-liquid-glass.dark-mode .widget-remove-btn::after {
  background: radial-gradient(ellipse at 50% 0%,
    rgba(255, 255, 255, 0.06) 0%,
    transparent 55%);
}
.theme-liquid-glass.dark-mode .widget-remove-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: var(--text-primary);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.08),
    inset 0 -1px 0 rgba(0, 0, 0, 0.5),
    0 4px 16px rgba(0, 0, 0, 0.4);
}

/* 液态玻璃下设置按钮也统一为玻璃风格 */
.theme-liquid-glass .widget-settings-btn {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  border: 1px solid transparent;
  background-clip: padding-box;
  color: var(--text-secondary);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.8),
    inset 0 -1px 0 rgba(0, 0, 0, 0.06),
    0 2px 8px rgba(0, 0, 0, 0.05);
  transition:
    background 0.25s ease,
    color 0.25s ease,
    box-shadow 0.25s ease,
    transform 0.25s cubic-bezier(0.22, 0.61, 0.36, 1);
}
.theme-liquid-glass .widget-settings-btn::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 50%;
  padding: 1px;
  background: linear-gradient(140deg,
    rgba(255, 255, 255, 0.85) 0%,
    rgba(255, 255, 255, 0.4) 20%,
    rgba(255, 255, 255, 0.06) 50%,
    rgba(0, 0, 0, 0.06) 75%,
    rgba(0, 0, 0, 0.15) 100%);
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  mask-composite: exclude;
  pointer-events: none;
  z-index: 1;
}
.theme-liquid-glass .widget-settings-btn::after {
  content: '';
  position: absolute;
  top: 2px;
  left: 5px;
  right: 5px;
  height: 7px;
  border-radius: 50%;
  background: radial-gradient(ellipse at 50% 0%,
    rgba(255, 255, 255, 0.55) 0%,
    rgba(255, 255, 255, 0.15) 35%,
    transparent 60%);
  pointer-events: none;
  z-index: 2;
}
.theme-liquid-glass .widget-settings-btn svg {
  position: relative;
  z-index: 3;
}
.theme-liquid-glass .widget-settings-btn:hover {
  background: rgba(255, 255, 255, 0.5);
  color: var(--theme-primary);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.9),
    inset 0 -1px 0 rgba(0, 0, 0, 0.08),
    0 4px 16px rgba(0, 0, 0, 0.08);
  transform: scale(1.08);
}
.theme-liquid-glass .widget-settings-btn:active {
  transform: scale(0.92);
}
.theme-liquid-glass.dark-mode .widget-settings-btn {
  background: rgba(255, 255, 255, 0.06);
  color: var(--text-secondary);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.05),
    inset 0 -1px 0 rgba(0, 0, 0, 0.4),
    0 2px 8px rgba(0, 0, 0, 0.3);
}
.theme-liquid-glass.dark-mode .widget-settings-btn::before {
  background: linear-gradient(140deg,
    rgba(255, 255, 255, 0.1) 0%,
    rgba(255, 255, 255, 0.04) 20%,
    rgba(255, 255, 255, 0.005) 50%,
    rgba(0, 0, 0, 0.25) 75%,
    rgba(0, 0, 0, 0.5) 100%);
}
.theme-liquid-glass.dark-mode .widget-settings-btn::after {
  background: radial-gradient(ellipse at 50% 0%,
    rgba(255, 255, 255, 0.06) 0%,
    transparent 55%);
}
.theme-liquid-glass.dark-mode .widget-settings-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: var(--text-primary);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.08),
    inset 0 -1px 0 rgba(0, 0, 0, 0.5),
    0 4px 16px rgba(0, 0, 0, 0.4);
}

/* ═══════════════════════════════════════════════
   液态玻璃 — 缩放把手
   移至卡片内部（不被 overflow:hidden 裁剪）
   iOS 风格圆角 + 玻璃质感
   ═══════════════════════════════════════════════ */
.theme-liquid-glass .widget-resize-handle {
  z-index: 57;
}
.theme-liquid-glass .widget-resize-se {
  bottom: 6px;
  right: 6px;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background: rgba(255,255,255,0.35);
  border: 1px solid transparent;
  background-clip: padding-box;
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.7),
    inset 0 -1px 0 rgba(0,0,0,0.05),
    0 2px 8px rgba(0,0,0,0.06);
}
.theme-liquid-glass .widget-resize-se::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 50%;
  padding: 1px;
  background: linear-gradient(140deg,
    rgba(255,255,255,0.85) 0%,
    rgba(255,255,255,0.4) 20%,
    rgba(255,255,255,0.06) 50%,
    rgba(0,0,0,0.06) 75%,
    rgba(0,0,0,0.15) 100%);
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  mask-composite: exclude;
  pointer-events: none;
}
.theme-liquid-glass .widget-resize-se::after {
  content: '';
  position: absolute;
  inset: 4px;
  border-radius: 50%;
  background: rgba(128,128,128,0.35);
  mask: radial-gradient(circle at 60% 60%, transparent 55%, #000 56%);
  -webkit-mask: radial-gradient(circle at 60% 60%, transparent 55%, #000 56%);
  pointer-events: none;
}
.theme-liquid-glass .widget-resize-se:hover {
  transform: scale(1.15);
  background: rgba(255,255,255,0.5);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.85),
    inset 0 -1px 0 rgba(0,0,0,0.06),
    0 4px 14px rgba(0,0,0,0.1);
}

.theme-liquid-glass .widget-resize-e {
  top: 50%;
  right: 4px;
  width: 6px;
  height: 36px;
  transform: translateY(-50%);
  border-radius: 100px;
  background: rgba(255,255,255,0.3);
  border: 1px solid transparent;
  background-clip: padding-box;
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.6),
    inset 0 -1px 0 rgba(0,0,0,0.04),
    0 1px 4px rgba(0,0,0,0.04);
}
.theme-liquid-glass .widget-resize-e:hover {
  transform: translateY(-50%) scale(1.3);
  background: rgba(255,255,255,0.5);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.8),
    inset 0 -1px 0 rgba(0,0,0,0.06),
    0 2px 8px rgba(0,0,0,0.08);
}

.theme-liquid-glass .widget-resize-s {
  bottom: 4px;
  left: 50%;
  width: 36px;
  height: 6px;
  transform: translateX(-50%);
  border-radius: 100px;
  background: rgba(255,255,255,0.3);
  border: 1px solid transparent;
  background-clip: padding-box;
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.6),
    inset 0 -1px 0 rgba(0,0,0,0.04),
    0 1px 4px rgba(0,0,0,0.04);
}
.theme-liquid-glass .widget-resize-s:hover {
  transform: translateX(-50%) scale(1.3);
  background: rgba(255,255,255,0.5);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.8),
    inset 0 -1px 0 rgba(0,0,0,0.06),
    0 2px 8px rgba(0,0,0,0.08);
}

/* 液态玻璃深色模式 — 缩放把手 */
.theme-liquid-glass.dark-mode .widget-resize-se {
  background: rgba(255,255,255,0.06);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.05),
    inset 0 -1px 0 rgba(0,0,0,0.4),
    0 2px 8px rgba(0,0,0,0.3);
}
.theme-liquid-glass.dark-mode .widget-resize-se::before {
  background: linear-gradient(140deg,
    rgba(255,255,255,0.1) 0%,
    rgba(255,255,255,0.04) 20%,
    rgba(255,255,255,0.005) 50%,
    rgba(0,0,0,0.25) 75%,
    rgba(0,0,0,0.5) 100%);
}
.theme-liquid-glass.dark-mode .widget-resize-se::after {
  background: rgba(200,200,200,0.3);
}
.theme-liquid-glass.dark-mode .widget-resize-se:hover {
  background: rgba(255,255,255,0.1);
}
.theme-liquid-glass.dark-mode .widget-resize-e,
.theme-liquid-glass.dark-mode .widget-resize-s {
  background: rgba(255,255,255,0.06);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.04),
    inset 0 -1px 0 rgba(0,0,0,0.35),
    0 1px 4px rgba(0,0,0,0.2);
}
.theme-liquid-glass.dark-mode .widget-resize-e:hover,
.theme-liquid-glass.dark-mode .widget-resize-s:hover {
  background: rgba(255,255,255,0.1);
}

/* ═══════════════════════════════════════════════
   Metro 主题 — 扁平方正风格
   无阴影、无圆角、主题色边框
   ═══════════════════════════════════════════════ */
.theme-metro .widget-wrapper.widget-editing {
  outline: 2px solid var(--theme-primary);
  outline-offset: 0;
}
.theme-metro .widget-wrapper.widget-editing.lg-rounded-card {
  outline-offset: 0;
  border-radius: 0;
}

/* ── 扁平缩放把手 ── */
.theme-metro .widget-resize-handle {
  border-radius: 0 !important;
  border: none !important;
  box-shadow: none !important;
  background: var(--theme-primary) !important;
}
.theme-metro .widget-resize-handle::before,
.theme-metro .widget-resize-handle::after {
  display: none !important;
}
.theme-metro .widget-resize-se {
  width: 12px;
  height: 12px;
  bottom: 0;
  right: 0;
}
.theme-metro .widget-resize-se:hover {
  transform: scale(1.15);
}
.theme-metro .widget-resize-e {
  width: 8px;
  height: 24px;
  right: 0;
  top: 50%;
  transform: translateY(-50%);
}
.theme-metro .widget-resize-e:hover {
  transform: translateY(-50%) scaleX(1.3);
}
.theme-metro .widget-resize-s {
  width: 24px;
  height: 8px;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
}
.theme-metro .widget-resize-s:hover {
  transform: translateX(-50%) scaleY(1.3);
}

/* ── 设置/删除按钮 — 扁平方形，置于左上角 ── */
.theme-metro .widget-settings-btn,
.theme-metro .widget-remove-btn {
  border-radius: 0 !important;
  border: 1px solid var(--theme-primary) !important;
  background: var(--bg-card) !important;
  color: var(--theme-primary) !important;
  box-shadow: none !important;
  right: auto !important;
}
.theme-metro .widget-remove-btn {
  left: 0;
  top: 0;
}
.theme-metro .widget-settings-btn {
  left: 30px;
  top: 0;
}
.theme-metro .widget-settings-btn:hover,
.theme-metro .widget-remove-btn:hover {
  background: var(--theme-primary) !important;
  color: #fff !important;
  transform: none !important;
}

/* ═══════════════════════════════════════════════
   液态玻璃 — 分段控制器（iOS 风格玻璃胶囊）
   ═══════════════════════════════════════════════ */
.theme-liquid-glass .widget-size-segmented {
  border-radius: 100px;
  background: rgba(255,255,255,0.35);
  backdrop-filter: blur(calc(16px * var(--glass-blur-scale))) saturate(180%);
  -webkit-backdrop-filter: blur(calc(16px * var(--glass-blur-scale))) saturate(180%);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.6),
    inset 0 -1px 0 rgba(0,0,0,0.05),
    0 2px 10px rgba(0,0,0,0.08);
  padding: 2px;
  gap: 0;
}
.theme-liquid-glass .widget-size-seg {
  min-width: 26px;
  height: 20px;
  border-radius: 100px;
  background: transparent;
  color: rgba(0,0,0,0.5);
  padding: 0 6px;
  transition: background 0.25s ease, color 0.25s ease, box-shadow 0.25s ease;
}
.theme-liquid-glass .widget-size-seg + .widget-size-seg::before {
  display: none;
}
.theme-liquid-glass .widget-size-seg.active {
  background: rgba(255,255,255,0.5);
  color: var(--text-primary);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.8),
    inset 0 -1px 0 rgba(0,0,0,0.06),
    0 2px 8px rgba(0,0,0,0.06);
}
.theme-liquid-glass .widget-size-seg:hover:not(.active) {
  background: rgba(0,0,0,0.06);
  color: var(--text-primary);
}

/* 液态玻璃深色模式 */
.theme-liquid-glass.dark-mode .widget-size-segmented {
  background: rgba(255,255,255,0.08);
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.05),
    inset 0 -1px 0 rgba(0,0,0,0.35),
    0 2px 10px rgba(0,0,0,0.35);
}
.theme-liquid-glass.dark-mode .widget-size-seg {
  color: var(--text-secondary);
}
.theme-liquid-glass.dark-mode .widget-size-seg.active {
  background: rgba(255,255,255,0.15);
  color: #fff;
  box-shadow:
    inset 0 1px 0 rgba(255,255,255,0.08),
    inset 0 -1px 0 rgba(0,0,0,0.3),
    0 2px 8px rgba(0,0,0,0.2);
}
.theme-liquid-glass.dark-mode .widget-size-seg:hover:not(.active) {
  background: rgba(255,255,255,0.06);
  color: #fff;
}

/* ── 分段控制器 Metro 扁平 ── */
.theme-metro .widget-size-segmented {
  border-radius: 0 !important;
  box-shadow: none !important;
}
.theme-metro .widget-size-seg {
  border-radius: 0 !important;
}
.theme-metro .widget-size-seg.active {
  box-shadow: none !important;
}
</style>
