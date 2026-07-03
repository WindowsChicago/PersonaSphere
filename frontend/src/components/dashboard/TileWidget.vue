<template>
  <!-- Metro 主题：无底层包装，磁贴本体就是卡片 -->
  <template v-if="themeStore.themeMode === 'metro'">
    <div
      class="tile-metro"
      :class="'tile-category-' + (settings.category || 'quickAction')"
      :style="metroStyle"
      @click="onTileClick"
      :title="settings.desc || settings.label"
    >
      <div class="tile-m-logo" v-html="tileIconLarge"></div>
      <div class="tile-m-label">{{ settings.label }}</div>
    </div>
  </template>

  <!-- 液态玻璃主题 -->
  <template v-else>
    <div
      class="tile-liquid-glass"
      :style="lgStyle"
      @click="onTileClick"
      :title="settings.desc || settings.label"
    >
      <div class="tile-lg-glow"></div>
      <div class="tile-lg-logo" v-html="tileIconLarge"></div>
      <div class="tile-lg-label">{{ settings.label }}</div>
    </div>
  </template>
</template>

<script>
import { theme } from '../../store/theme'

export default {
  name: 'TileWidget',
  props: {
    settings: { type: Object, default: () => ({}) },
    widthLevel: { type: String, default: 'short' },
    isMobile: { type: Boolean, default: false }
  },
  data() {
    return {
      themeStore: theme
    }
  },
  computed: {
    metroStyle() {
      const color = this.settings.color || '#1a73e8'
      return {
        '--tile-color': color,
        '--tile-color-dark': this.adjustBrightness(color, -20)
      }
    },
    lgStyle() {
      return {
        '--tile-color': this.settings.color || '#1a73e8'
      }
    },
    tileIconLarge() {
      const icons = {
        contacts: '<svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7"/></svg>',
        add: '<svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.2" stroke-linecap="round"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-4 3.6-7 8-7s8 3 8 7"/><line x1="19" y1="2" x2="19" y2="8"/><line x1="16" y1="5" x2="22" y2="5"/></svg>',
        bell: '<svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.2" stroke-linecap="round"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/></svg>',
        addMatter: '<svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.2" stroke-linecap="round"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/><line x1="12" y1="14" x2="12" y2="18"/><line x1="10" y1="16" x2="14" y2="16"/></svg>',
        favorites: '<svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.2" stroke-linecap="round" stroke-linejoin="round"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>',
        pending: '<svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.2" stroke-linecap="round"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/></svg>',
        today: '<svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.2" stroke-linecap="round"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>',
        completed: '<svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.2" stroke-linecap="round"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>',
        blocked: '<svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.2" stroke-linecap="round"><circle cx="12" cy="12" r="10"/><line x1="4.9" y1="4.9" x2="19.1" y2="19.1"/></svg>'
      }
      return icons[this.settings.icon] || icons.contacts
    }
  },
  methods: {
    onTileClick() {
      if (this.settings.router) {
        this.$router.push(this.settings.router)
      }
    },
    adjustBrightness(hex, percent) {
      const num = parseInt(hex.replace('#', ''), 16)
      const r = Math.min(255, Math.max(0, (num >> 16) + percent))
      const g = Math.min(255, Math.max(0, ((num >> 8) & 0x00FF) + percent))
      const b = Math.min(255, Math.max(0, (num & 0x0000FF) + percent))
      return `#${((1 << 24) + (r << 16) + (g << 8) + b).toString(16).slice(1)}`
    }
  }
}
</script>

<style scoped>
/* ============================================
   Metro 主题：Windows 8 开始磁贴风格
   ============================================
   仅两层：
     第一层 — 纯色直角卡片背景（.tile-metro）
     第二层 — 大Logo居中 + 文字左下角
   ============================================ */
.tile-metro {
  position: relative;
  width: 100%;
  height: 100%;
  background: var(--tile-color, #1a73e8);
  cursor: pointer;
  overflow: hidden;
  border-radius: 0;       /* 直角 */
  transition: transform 0.15s ease, box-shadow 0.15s ease;
  /* 磁贴本体就是卡片，内容直接定位在其中 */
}
.tile-metro:hover {
  transform: scale(1.03);
  box-shadow: 0 6px 20px rgba(0,0,0,0.25);
}
.tile-metro:active {
  transform: scale(0.96);
}

/* 统计类磁贴 — 双色渐变底（Win8 风格） */
.tile-category-stat.tile-metro {
  background: linear-gradient(160deg, var(--tile-color) 0%, var(--tile-color-dark, #333) 100%);
}

/* 大Logo — 居中 */
.tile-m-logo {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  align-items: center;
  justify-content: center;
  width: 56px;
  height: 56px;
  color: rgba(255, 255, 255, 0.92);
}
.tile-m-logo :deep(svg) {
  width: 48px;
  height: 48px;
  display: block;
}

/* 文字描述 — 左下角 */
.tile-m-label {
  position: absolute;
  bottom: 10px;
  left: 12px;
  right: 12px;
  font-size: 11px;
  font-weight: 600;
  color: #fff;
  text-shadow: 0 1px 3px rgba(0,0,0,0.3);
  letter-spacing: 0.3px;
  line-height: 1.2;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  pointer-events: none;
}

/* ============================================
   液态玻璃主题：圆角透明大按钮风格
   ============================================ */
.tile-liquid-glass {
  position: relative;
  width: 100%;
  height: 100%;
  cursor: pointer;
  border-radius: 28px;
  background: rgba(255, 255, 255, 0.55);
  backdrop-filter: blur(calc(36px * var(--glass-blur-scale, 1))) saturate(180%);
  -webkit-backdrop-filter: blur(calc(36px * var(--glass-blur-scale, 1))) saturate(180%);
  border: 1px solid rgba(255, 255, 255, 0.45);
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.7), 0 4px 20px rgba(0,0,0,0.06);
  overflow: hidden;
  transition: transform 0.18s ease, box-shadow 0.2s ease, background 0.2s ease;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px;
  /* 独立 GPU 合成层，防止自身 backdrop-filter 缓存脏快照 */
  transform: translateZ(0);
  will-change: transform;
}
.tile-liquid-glass:hover {
  transform: translateY(-2px) translateZ(0);
  background: rgba(255, 255, 255, 0.7);
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.85), 0 8px 28px rgba(0,0,0,0.1);
}
.tile-liquid-glass:active {
  transform: scale(0.94) translateZ(0);
  background: rgba(255, 255, 255, 0.45);
}



/* 彩色光晕装饰 — 模拟按钮下的色光透出 */
.tile-lg-glow {
  position: absolute;
  top: -30%;
  right: -30%;
  width: 90%;
  height: 90%;
  border-radius: 50%;
  background: radial-gradient(circle, var(--tile-color) 0%, transparent 65%);
  opacity: 0.18;
  pointer-events: none;
  transition: opacity 0.3s ease;
}
.tile-liquid-glass:hover .tile-lg-glow {
  opacity: 0.28;
}

.tile-lg-logo {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 52px;
  height: 52px;
  color: var(--tile-color, #1a73e8);
  opacity: 0.85;
}
.tile-lg-logo :deep(svg) {
  width: 44px;
  height: 44px;
  display: block;
}

.tile-lg-label {
  font-size: 12px;
  font-weight: 600;
  text-align: center;
  line-height: 1.25;
  color: var(--text-primary);
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* ============================================
   深色模式（液态玻璃）
   ============================================ */
:deep(.dark-mode) .tile-liquid-glass,
.dark-mode .tile-liquid-glass {
  background: rgba(255, 255, 255, 0.06);
  border-color: rgba(255, 255, 255, 0.08);
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.04), 0 4px 20px rgba(0,0,0,0.3);
}
:deep(.dark-mode) .tile-liquid-glass:hover,
.dark-mode .tile-liquid-glass:hover {
  background: rgba(255, 255, 255, 0.12);
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.06), 0 8px 28px rgba(0,0,0,0.4);
}

/* ============================================
   响应式
   ============================================ */
@media (max-width: 768px) {
  .tile-m-logo { width: 44px; height: 44px; }
  .tile-m-logo :deep(svg) { width: 38px; height: 38px; }
  .tile-m-label { bottom: 8px; left: 10px; font-size: 10px; }
  .tile-lg-logo { width: 42px; height: 42px; }
  .tile-lg-logo :deep(svg) { width: 36px; height: 36px; }
  .tile-lg-label { font-size: 11px; }
}
</style>

<style>
/* 非 scoped：深色模式全局覆盖 */
.theme-liquid-glass.dark-mode .tile-liquid-glass {
  background: rgba(255, 255, 255, 0.06);
  border-color: rgba(255, 255, 255, 0.08);
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.04), 0 4px 20px rgba(0,0,0,0.3);
}
.theme-liquid-glass.dark-mode .tile-liquid-glass:hover {
  background: rgba(255, 255, 255, 0.12);
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.06), 0 8px 28px rgba(0,0,0,0.4);
}
</style>
