<template>
  <div class="settings-panel">
    <div class="settings-info">
      <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" style="vertical-align:middle;margin-right:4px;"><circle cx="12" cy="12" r="10"/><line x1="12" y1="16" x2="12" y2="12"/><line x1="12" y1="8" x2="12.01" y2="8"/></svg>
      <span style="font-size:12px;color:var(--text-muted);">分组概览小组件暂无需要配置的选项</span>
    </div>
    <div class="settings-actions">
      <button class="btn btn-primary btn-sm" @click="save">确定</button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'GroupOverviewSettings',
  props: {
    settings: { type: Object, default: () => ({}) }
  },
  emits: ['save'],
  methods: {
    save() {
      this.$emit('save', {})
    }
  }
}
</script>

<style scoped>
.settings-panel { padding: 4px 0; }
.settings-group { margin-bottom: 12px; }
.settings-label { font-size: 12px; color: var(--text-secondary); margin-bottom: 6px; display: block; }
.range-labels { display: flex; justify-content: space-between; font-size: 10px; color: var(--text-muted); margin-top: 0; }
.settings-actions { margin-top: 12px; display: flex; justify-content: flex-end; }
.settings-actions .btn { border-radius: var(--btn-radius, 0); }
</style>

<!-- 全局主题适配 -->
<style>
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
