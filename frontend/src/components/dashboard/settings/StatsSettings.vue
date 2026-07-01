<template>
  <div class="settings-panel">
    <div class="settings-group">
      <label class="settings-label">显示统计胶囊（拖拽排序）</label>
      <p style="font-size:11px;color:var(--text-muted);margin-bottom:8px;">勾选显示，上下拖拽调整顺序</p>
      <div class="capsule-list">
        <div
          v-for="(cap, idx) in orderedCapsules"
          :key="cap.key"
          class="capsule-item"
          draggable="true"
          @dragstart="onDragStart($event, idx)"
          @dragover.prevent="onDragOver($event, idx)"
          @dragend="onDragEnd"
        >
          <input
            type="checkbox"
            :checked="localVisible.includes(cap.key)"
            @change="toggleCapsule(cap.key)"
          />
          <span class="capsule-color" :style="{ background: cap.color }"></span>
          <span class="capsule-label">{{ cap.label }}</span>
          <span class="capsule-drag">⠿</span>
        </div>
      </div>
    </div>
    <div class="settings-actions">
      <button class="btn btn-primary btn-sm" @click="save">确定</button>
    </div>
  </div>
</template>

<script>
const ALL_CAPSULES = [
  { key: 'contacts',  label: '联系人',   color: '#e3f2fd' },
  { key: 'favorites', label: '收藏',     color: '#fff8e1' },
  { key: 'pending',   label: '待办事项', color: '#fff3e0' },
  { key: 'today',     label: '今日事项', color: '#fce4ec' },
  { key: 'completed', label: '已完成',   color: '#e8f5e9' },
  { key: 'blocked',   label: '黑名单',   color: '#f3e5f5' }
]

export default {
  name: 'StatsSettings',
  props: {
    settings: { type: Object, default: () => ({ visibleCapsules: [], capsuleOrder: [] }) }
  },
  emits: ['save'],
  data() {
    const visible = this.settings?.visibleCapsules?.length > 0
      ? [...this.settings.visibleCapsules]
      : ALL_CAPSULES.map(c => c.key)
    const order = this.settings?.capsuleOrder?.length > 0
      ? [...this.settings.capsuleOrder]
      : ALL_CAPSULES.map(c => c.key)
    return {
      localVisible: visible,
      localOrder: order,
      dragIdx: null
    }
  },
  watch: {
    settings: {
      handler(n) {
        this.localVisible = n?.visibleCapsules?.length > 0 ? [...n.visibleCapsules] : ALL_CAPSULES.map(c => c.key)
        this.localOrder = n?.capsuleOrder?.length > 0 ? [...n.capsuleOrder] : ALL_CAPSULES.map(c => c.key)
      },
      deep: true
    }
  },
  computed: {
    orderedCapsules() {
      const map = {}
      ALL_CAPSULES.forEach(c => { map[c.key] = c })
      return this.localOrder.map(k => map[k]).filter(Boolean)
    }
  },
  methods: {
    toggleCapsule(key) {
      const idx = this.localVisible.indexOf(key)
      if (idx >= 0) this.localVisible.splice(idx, 1)
      else this.localVisible.push(key)
    },
    onDragStart(e, idx) {
      this.dragIdx = idx
      e.dataTransfer.effectAllowed = 'move'
      e.dataTransfer.setData('text/plain', idx)
    },
    onDragOver(e, idx) {
      if (this.dragIdx === null || this.dragIdx === idx) return
      const item = this.localOrder.splice(this.dragIdx, 1)[0]
      this.localOrder.splice(idx, 0, item)
      this.dragIdx = idx
    },
    onDragEnd() { this.dragIdx = null },
    save() {
      this.$emit('save', {
        visibleCapsules: [...this.localVisible],
        capsuleOrder: [...this.localOrder]
      })
    }
  }
}
</script>

<style scoped>
.settings-panel { padding: 4px 0; }
.settings-group { margin-bottom: 12px; }
.settings-label { font-size: 12px; color: var(--text-secondary); margin-bottom: 6px; display: block; }
.capsule-list { display: flex; flex-direction: column; gap: 4px; }
.capsule-item {
  display: flex; align-items: center; gap: 8px;
  padding: 8px 10px; background: var(--bg-card-alt); cursor: grab;
  font-size: 13px;
  border-radius: var(--item-radius, 0);
}
.capsule-item:active { cursor: grabbing; }
.capsule-color { width: 12px; height: 12px; border-radius: 2px; flex-shrink: 0; }
.capsule-label { flex: 1; color: var(--text-primary); }
.capsule-drag { color: var(--text-muted); font-size: 16px; }
.settings-actions { margin-top: 12px; display: flex; justify-content: flex-end; }
.settings-actions .btn { border-radius: var(--btn-radius, 0); }
</style>

<!-- 全局主题适配 -->
<style>
.theme-liquid-glass .capsule-item {
  --item-radius: 12px;
  border: 1px solid rgba(255,255,255,0.15);
  background: rgba(255,255,255,0.2);
  backdrop-filter: blur(calc(8px * var(--glass-blur-scale)));
  -webkit-backdrop-filter: blur(calc(8px * var(--glass-blur-scale)));
}
.theme-liquid-glass.dark-mode .capsule-item {
  background: rgba(255,255,255,0.04);
  border-color: rgba(255,255,255,0.06);
}
.theme-liquid-glass .settings-actions .btn {
  --btn-radius: 100px;
  background: rgba(255,255,255,0.3);
  border: 1px solid rgba(255,255,255,0.25);
  backdrop-filter: blur(calc(12px * var(--glass-blur-scale)));
  -webkit-backdrop-filter: blur(calc(12px * var(--glass-blur-scale)));
  color: var(--text-primary);
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.6), 0 2px 8px rgba(0,0,0,0.06);
}
.theme-liquid-glass .settings-actions .btn:hover {
  background: var(--theme-primary-glass);
  border-color: var(--theme-primary);
  color: var(--theme-primary);
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.7), 0 4px 16px var(--theme-primary-glow);
}
.theme-liquid-glass.dark-mode .settings-actions .btn {
  background: rgba(255,255,255,0.06);
  border-color: rgba(255,255,255,0.08);
  color: #e0e0e0;
}
.theme-liquid-glass.dark-mode .settings-actions .btn:hover {
  background: rgba(255,255,255,0.1);
  color: var(--theme-primary);
}
</style>
