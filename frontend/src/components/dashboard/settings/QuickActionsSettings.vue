<template>
  <div class="settings-panel">
    <div class="settings-group">
      <label class="settings-label">快捷操作列表（拖拽排序）</label>
      <div class="action-list">
        <div
          v-for="(act, idx) in localActions"
          :key="act.id"
          class="action-item"
          draggable="true"
          @dragstart="onDragStart($event, idx)"
          @dragover.prevent="onDragOver($event, idx)"
          @dragend="onDragEnd"
        >
          <span class="action-drag">⠿</span>
          <input
            type="color"
            :value="act.color"
            @input="updateColor(idx, $event.target.value)"
            class="action-color-picker"
            title="颜色"
          />
          <input
            type="text"
            v-model="act.label"
            class="action-name-input"
            placeholder="操作名称"
          />
          <select v-model="act.icon" class="action-icon-select">
            <option value="contacts">联系人</option>
            <option value="add">添加</option>
            <option value="bell">通知</option>
            <option value="addMatter">添加事项</option>
            <option value="search">搜索</option>
            <option value="calendar">日历</option>
            <option value="weather">天气</option>
            <option value="block">屏蔽</option>
          </select>
          <select v-model="act.router" class="action-router-select">
            <option value="/ContactList">联系人列表</option>
            <option value="/AddNewCt">添加联系人</option>
            <option value="/Matter">事项提醒</option>
            <option value="/AddMatter">添加事项</option>
            <option value="/Weather">天气</option>
            <option value="/Calendar">日历</option>
            <option value="/BlackCtList">黑名单</option>
            <option value="/Profile">账户设置</option>
          </select>
          <button class="action-remove" @click="removeAction(idx)" title="移除">✕</button>
        </div>
      </div>
      <button class="btn btn-outline btn-sm" style="margin-top:8px;" @click="addAction">+ 添加快捷操作</button>
    </div>
    <div class="settings-actions">
      <button class="btn btn-primary btn-sm" @click="save">确定</button>
    </div>
  </div>
</template>

<script>
let _actionId = 100

export default {
  name: 'QuickActionsSettings',
  props: {
    settings: { type: Object, default: () => ({ actions: [] }) }
  },
  emits: ['save'],
  data() {
    return {
      localActions: (this.settings?.actions || []).map(a => ({ ...a })),
      dragIdx: null
    }
  },
  watch: {
    settings: {
      handler(n) { this.localActions = (n?.actions || []).map(a => ({ ...a })) },
      deep: true
    }
  },
  methods: {
    addAction() {
      this.localActions.push({
        id: 'qa_' + (++_actionId),
        label: '新操作',
        icon: 'contacts',
        color: '#1a73e8',
        router: '/ContactList'
      })
    },
    removeAction(idx) {
      this.localActions.splice(idx, 1)
    },
    updateColor(idx, color) {
      this.localActions[idx].color = color
    },
    onDragStart(e, idx) {
      this.dragIdx = idx
      e.dataTransfer.effectAllowed = 'move'
    },
    onDragOver(e, idx) {
      if (this.dragIdx === null || this.dragIdx === idx) return
      const item = this.localActions.splice(this.dragIdx, 1)[0]
      this.localActions.splice(idx, 0, item)
      this.dragIdx = idx
    },
    onDragEnd() { this.dragIdx = null },
    save() {
      this.$emit('save', { actions: this.localActions.map(a => ({ ...a })) })
    }
  }
}
</script>

<style scoped>
.settings-panel { padding: 4px 0; max-height: 400px; overflow-y: auto; }
.settings-group { margin-bottom: 12px; }
.settings-label { font-size: 12px; color: var(--text-secondary); margin-bottom: 6px; display: block; }
.action-list { display: flex; flex-direction: column; gap: 4px; }
.action-item {
  display: flex; align-items: center; gap: 4px;
  padding: 6px 8px; background: var(--bg-card-alt); cursor: grab; flex-wrap: wrap;
  border-radius: var(--item-radius, 0);
}
.action-item:active { cursor: grabbing; }
.action-drag { color: var(--text-muted); font-size: 14px; cursor: grab; flex-shrink: 0; }
.action-color-picker { width: 24px; height: 24px; border: none; padding: 0; cursor: pointer; flex-shrink: 0; border-radius: var(--ctrl-radius, 0); }
.action-name-input {
  flex: 1; min-width: 60px; padding: 4px 6px; border: 1px solid var(--border-light);
  background: var(--input-bg); color: var(--text-primary); font-size: 12px;
  border-radius: var(--ctrl-radius, 0);
}
.action-icon-select, .action-router-select {
  padding: 4px; border: 1px solid var(--border-light);
  background: var(--input-bg); color: var(--text-primary); font-size: 11px;
  max-width: 80px;
  border-radius: var(--ctrl-radius, 0);
}
.action-remove {
  background: none; border: none; color: #dc3545; cursor: pointer; font-size: 14px; padding: 4px;
}
.settings-actions { margin-top: 12px; display: flex; justify-content: flex-end; }
.settings-actions .btn,
.settings-group > .btn { border-radius: var(--btn-radius, 0); }
</style>

<!-- 全局主题适配 -->
<style>
.theme-liquid-glass .action-item {
  --item-radius: 10px;
  border: 1px solid rgba(255,255,255,0.15);
  background: rgba(255,255,255,0.2);
  backdrop-filter: blur(calc(6px * var(--glass-blur-scale)));
  -webkit-backdrop-filter: blur(calc(6px * var(--glass-blur-scale)));
}
.theme-liquid-glass.dark-mode .action-item {
  background: rgba(255,255,255,0.04);
  border-color: rgba(255,255,255,0.06);
}
.theme-liquid-glass {
  --ctrl-radius: 100px;
}
.theme-liquid-glass .settings-actions .btn,
.theme-liquid-glass .settings-group > .btn {
  --btn-radius: 100px;
  background: rgba(255,255,255,0.3);
  border: 1px solid rgba(255,255,255,0.25);
  backdrop-filter: blur(calc(12px * var(--glass-blur-scale)));
  -webkit-backdrop-filter: blur(calc(12px * var(--glass-blur-scale)));
  color: var(--text-primary);
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.6), 0 2px 8px rgba(0,0,0,0.06);
}
.theme-liquid-glass .settings-actions .btn:hover,
.theme-liquid-glass .settings-group > .btn:hover {
  background: var(--theme-primary-glass);
  border-color: var(--theme-primary);
  color: var(--theme-primary);
  box-shadow: inset 0 1px 0 rgba(255,255,255,0.7), 0 4px 16px var(--theme-primary-glow);
}
.theme-liquid-glass.dark-mode .settings-actions .btn,
.theme-liquid-glass.dark-mode .settings-group > .btn {
  background: rgba(255,255,255,0.06);
  border-color: rgba(255,255,255,0.08);
  color: #e0e0e0;
}
.theme-liquid-glass.dark-mode .settings-actions .btn:hover,
.theme-liquid-glass.dark-mode .settings-group > .btn:hover {
  background: rgba(255,255,255,0.1);
  color: var(--theme-primary);
}
</style>
