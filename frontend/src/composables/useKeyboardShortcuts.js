/**
 * 全局快捷键管理组合式函数
 *
 * 支持的快捷键：
 *   Ctrl+N   → 新建联系人（导航到 /AddNewCt）
 *   Ctrl+F   → 聚焦搜索 / 打开 Spotlight
 *   Ctrl+S   → 保存当前表单（由子组件注册回调）
 *
 * 用法（Options API）：
 *   // Layout.vue
 *   import { setupKeyboardShortcuts } from '../composables/useKeyboardShortcuts'
 *   mounted() {
 *     this._shortcutsCleanup = setupKeyboardShortcuts({
 *       onNewContact: () => this.$router.push('/AddNewCt'),
 *       onSearchFocus: () => this.openSpotlight()
 *     })
 *   }
 *   beforeDestroy() {
 *     if (this._shortcutsCleanup) this._shortcutsCleanup()
 *   }
 *
 *   // 表单组件 (AddNewCt, DetailCt 等)
 *   import { registerSaveShortcut, unregisterSaveShortcut } from '../composables/useKeyboardShortcuts'
 *   mounted() { registerSaveShortcut(this.handleAdd) }
 *   beforeDestroy() { unregisterSaveShortcut(this.handleAdd) }
 */

// ── 全局保存回调 ──
let _currentSaveFn = null

/** 注册 Ctrl+S 保存回调（表单组件在 mounted 中调用） */
export function registerSaveShortcut(fn) {
  _currentSaveFn = fn
}

/** 注销 Ctrl+S 保存回调（表单组件在 beforeDestroy 中调用） */
export function unregisterSaveShortcut(fn) {
  if (_currentSaveFn === fn) {
    _currentSaveFn = null
  }
}

/**
 * 在顶级组件（Layout）中调用，注册全局键盘监听
 * @param {Object} opts
 * @param {() => void} opts.onNewContact   - Ctrl+N 回调
 * @param {() => void} opts.onSearchFocus  - Ctrl+F 回调
 * @returns {() => void} cleanup 函数，在 beforeDestroy 中调用
 */
export function setupKeyboardShortcuts(opts = {}) {
  const { onNewContact, onSearchFocus } = opts

  function handler(e) {
    const ctrl = e.ctrlKey || e.metaKey

    // Ctrl+N → 新建联系人
    if (ctrl && e.key === 'n') {
      e.preventDefault()
      onNewContact?.()
      return
    }

    // Ctrl+F → 搜索
    if (ctrl && e.key === 'f') {
      e.preventDefault()
      onSearchFocus?.()
      return
    }

    // Ctrl+S → 保存表单
    if (ctrl && e.key === 's') {
      if (_currentSaveFn) {
        e.preventDefault()
        _currentSaveFn()
      }
    }
  }

  document.addEventListener('keydown', handler)

  // 返回 cleanup 函数
  return () => {
    document.removeEventListener('keydown', handler)
  }
}

/**
 * 在表单组件中调用，注册 Ctrl+S 保存回调
 * @param {() => void} saveFn - 保存函数
 */
export function useSaveShortcut(saveFn) {
  onMounted(() => {
    window.__saveShortcutHandler = saveFn
  })

  onBeforeUnmount(() => {
    if (window.__saveShortcutHandler === saveFn) {
      window.__saveShortcutHandler = null
    }
  })
}
