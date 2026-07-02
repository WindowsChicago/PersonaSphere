<template>
  <Teleport to="body">
    <Transition name="spotlight">
      <div
        v-if="visible"
        class="spotlight-overlay"
        :class="[themeClass, darkClass, mobileClass]"
        @click.self="$emit('close')"
        @keydown="onKeydown"
      >
        <div class="spotlight-panel" ref="panel">
          <!-- ── 搜索输入行 ── -->
          <div class="sp-input-row">
            <svg class="sp-input-icon" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
              <circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>
            </svg>
            <input
              ref="input"
              v-model="query"
              class="sp-input"
              :placeholder="searchPlaceholder"
              @input="onInput"
              autocomplete="off"
              spellcheck="false"
            />
            <button class="sp-cancel-btn" @click="$emit('close')">取消</button>
          </div>

          <!-- ── 筛选条件切换按钮 ── -->
          <div class="sp-filter-bar">
            <button class="sp-filter-toggle" @click="showFilters = !showFilters" :class="{active:showFilters}">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M22 3H2l8 9.46V19l4 2v-8.54L22 3z"/></svg>
              筛选
              <span v-if="activeFilterCount" class="sp-filter-badge">{{ activeFilterCount }}</span>
            </button>
            <button v-if="activeFilterCount" class="sp-filter-clear-all" @click="clearAllFilters">清除筛选</button>
          </div>

          <!-- ── 筛选面板（点击式多条件选择） ── -->
          <Transition name="sp-fade">
          <div v-if="showFilters" class="sp-filter-panel">
            <div class="sp-filter-section">
              <div class="sp-filter-label">类型</div>
              <div class="sp-filter-options">
                <button v-for="opt in filterOpts.type" :key="opt.v"
                  class="sp-filter-btn" :class="{on:uiFilters.cat===opt.v}"
                  @click="toggleFilter('cat',opt.v)">{{ opt.l }}</button>
              </div>
            </div>
            <div class="sp-filter-section">
              <div class="sp-filter-label">性别</div>
              <div class="sp-filter-options">
                <button v-for="opt in filterOpts.gender" :key="opt.v"
                  class="sp-filter-btn" :class="{on:uiFilters.gender===opt.v}"
                  @click="toggleFilter('gender',opt.v)">{{ opt.l }}</button>
              </div>
            </div>
            <div class="sp-filter-section">
              <div class="sp-filter-label">收藏</div>
              <div class="sp-filter-options">
                <button class="sp-filter-btn" :class="{on:uiFilters.favorite===1}"
                  @click="toggleFilter('favorite',1)">★ 已收藏</button>
              </div>
            </div>
            <div class="sp-filter-section">
              <div class="sp-filter-label">分组</div>
              <div class="sp-filter-options">
                <select class="sp-filter-select" v-model="uiFilters.groupName" @change="onUiFilterChange">
                  <option value="">全部</option>
                  <option v-for="g in userGroups" :key="g.groupId" :value="g.groupName">{{ g.groupName }}</option>
                </select>
              </div>
            </div>
            <div v-if="uiFilters.cat==='matters'" class="sp-filter-section">
              <div class="sp-filter-label">事项状态</div>
              <div class="sp-filter-options">
                <button v-for="opt in filterOpts.ms" :key="opt.v"
                  class="sp-filter-btn" :class="{on:uiFilters.ms===opt.v}"
                  @click="toggleFilter('ms',opt.v)">{{ opt.l }}</button>
              </div>
            </div>
          </div>
          </Transition>

          <!-- ── 激活的筛选标签 ── -->
          <div v-if="activeFilterTags.length" class="sp-filter-tags">
            <span v-for="tag in activeFilterTags" :key="tag.key" class="sp-filter-tag">
              {{ tag.label }}
              <button class="sp-tag-close" @click="clearFilter(tag.key)">×</button>
            </span>
          </div>

          <!-- ── 加载 ── -->
          <div v-if="searching" class="sp-status">搜索中...</div>

          <!-- ── 空输入且无UI筛选：语法提示 ── -->
          <div v-else-if="!query && !activeFilterCount" class="sp-hint">
            <div class="sp-hint-label">搜索提示</div>
            <div class="sp-hint-items">
              <div class="sp-hint-item" @click="query='类型:联系人 '; onInput()"><span class="sp-hint-key">类型:联系人</span> 仅搜联系人</div>
              <div class="sp-hint-item" @click="query='类型:事项 '; onInput()"><span class="sp-hint-key">类型:事项</span> 仅搜事项</div>
              <div class="sp-hint-item" @click="query='类型:天气 '; onInput()"><span class="sp-hint-key">类型:天气</span> 仅搜天气</div>
              <div class="sp-hint-item" @click="query='收藏:是 '; onInput()"><span class="sp-hint-key">收藏:是</span> 筛选收藏</div>
              <div class="sp-hint-item" @click="query='状态:待办 '; onInput()"><span class="sp-hint-key">状态:待办</span> 筛选事项状态</div>
              <div class="sp-hint-item" @click="query='电话:'; onInput()"><span class="sp-hint-key">电话:</span> 按号码查找</div>
            </div>
            <div class="sp-hint-shortcuts">
              <span><kbd>↑↓</kbd>导航</span><span><kbd>↵</kbd>打开</span><span><kbd>Esc</kbd>关闭</span>
            </div>
          </div>

          <!-- ── 无结果 ── -->
          <div v-else-if="!searching && flatResults.length === 0" class="sp-status">无匹配结果</div>

          <!-- ── 结果列表 (macOS 风格) ── -->
          <div v-else-if="!searching && flatResults.length > 0" class="sp-results" ref="results">
            <div class="sp-section-label">{{ resultSummary }}</div>
            <div
              v-for="(item, idx) in flatResults"
              :key="item.uid"
              class="sp-result"
              :class="{ active: activeIdx === idx }"
              @click="select(item)"
              @mouseenter="activeIdx = idx"
              @mousedown.prevent
            >
              <!-- 左侧：分类图标 -->
              <span class="sp-result-icon" :class="'sp-icon-' + item.cat">
                <!-- 联系人/黑名单头像 -->
                <template v-if="item.cat === 'contacts' || item.cat === 'blacklist'">
                  <span class="sp-avatar-fb" :style="{background:item._color}">{{ item._char }}</span>
                  <img v-if="item._avatar" :src="item._avatar" class="sp-avatar sp-avatar-overlay"
                    @error="e=>e.target.classList.add('sp-avatar-hidden')"
                    @load="e=>e.target.classList.remove('sp-avatar-hidden')" alt="" />
                </template>
                <!-- 事项 -->
                <svg v-else-if="item.cat==='matters'" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/></svg>
                <!-- 天气 -->
                <span v-else-if="item.cat==='weather'" v-html="item._wicon || defaultWeatherIcon"></span>
              </span>
              <!-- 中间：标题+副标题 -->
              <div class="sp-result-body">
                <div class="sp-result-title" v-html="item._title"></div>
                <div class="sp-result-sub" v-html="item._sub"></div>
              </div>
              <!-- 右侧：操作提示 -->
              <span class="sp-result-hint">{{ item._hint }}</span>
            </div>
          </div>

          <!-- ── 底部 ── -->
          <div v-if="!searching && flatResults.length > 0 && !isMobileDevice" class="sp-footer">
            <span><kbd>↑↓</kbd>导航</span><span>{{ flatResults.length }} 个结果</span><span><kbd>↵</kbd>打开</span><span><kbd>Esc</kbd>关闭</span>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script>
import api from '../api'
import { theme } from '../store/theme'
import { getWeatherIcon } from '../utils/weatherIcons'

// ── 工具 ──
function esc(s){return s.replace(/[.*+?^${}()|[\]\\]/g,'\\$&')}
function escHtml(s){return s.replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;').replace(/'/g,'&#39;')}
function clr(s){let h=0;for(let i=0;i<s.length;i++)h=s.charCodeAt(i)+((h<<5)-h);return['#1a73e8','#16a34a','#ea580c','#db2777','#7c3aed','#0891b2','#4b5563'][Math.abs(h)%7]}

// ── 过滤器解析（语法 → 结构化参数，传给后端 API） ──
const FILTERS=[
  {re:/类型[:：]\s*(联系人|contact|ct|联系)/i,          h:(m,f)=>f.cat='contacts'},
  {re:/类型[:：]\s*(黑名单|blacklist|bl|block|屏蔽)/i,   h:(m,f)=>f.cat='blacklist'},
  {re:/类型[:：]\s*(事项|matter|mt|待办)/i,             h:(m,f)=>f.cat='matters'},
  {re:/类型[:：]\s*(天气|weather|wt)/i,                h:(m,f)=>f.cat='weather'},
  {re:/收藏[:：]\s*(是|1|true|yes)/i,                  h:(m,f)=>{f.favorite=1}},
  {re:/fav[:：]\s*(true|yes|1|是)/i,                    h:(m,f)=>{f.favorite=1}},
  {re:/状态[:：]\s*(待办|pending|0)/i,                  h:(m,f)=>f.ms=0},
  {re:/状态[:：]\s*(取消|cancelled|cancel|1)/i,         h:(m,f)=>f.ms=1},
  {re:/状态[:：]\s*(完成|done|completed|2)/i,           h:(m,f)=>f.ms=2},
  {re:/status[:：]\s*(pending|0|待办)/i,                h:(m,f)=>f.ms=0},
  {re:/status[:：]\s*(done|completed|2)/i,              h:(m,f)=>f.ms=2},
  {re:/性别[:：]\s*(男|male)/i,                          h:(m,f)=>f.gender='男'},
  {re:/性别[:：]\s*(女|female)/i,                         h:(m,f)=>f.gender='女'},
  {re:/分组[:：]\s*(\S+)/i,  h:(m,f)=>{f.groupName=m[1].trim()}},
  {re:/(?:电话|手机|phone)[:：]\s*(\S+)/i, h:(m,f)=>{f.phone=m[1].trim()}},
]
function parse(raw){
  let s=raw;const f={};for(const p of FILTERS){const m=s.match(p.re);if(m){p.h(m,f);s=s.replace(m[0],' ')}}
  return{kw:s.replace(/\s+/g,' ').trim().substring(0,200),f}
}

/**
 * 将解析后的过滤器对象转为后端 advancedSearch API 的请求体
 * 后端 SQL 层处理：keyword、gender、favorite、groupName
 */
function buildAdvancedParams(userId, kw, filters, ctDelete){
  const params={userId, page:1, pageSize:50, ctDelete}
  if(kw) params.keyword=kw
  if(filters.gender) params.gender=filters.gender
  if(filters.favorite!==undefined) params.favorite=filters.favorite
  if(filters.groupName) params.groupName=filters.groupName
  if(filters.phone) params.keyword=(kw?kw+' ':'')+filters.phone
  return params
}

const REP={'daily':'每天','weekly':'每周','monthly':'每月','yearly':'每年'}
const MS={0:'待办',1:'已取消',2:'已完成'}

export default {
  name:'SpotlightSearch',
  props:{visible:Boolean,userId:String},
  emits:['close'],
  data(){return{
    query:'',searching:false,activeIdx:-1,
    _inputTimer:null,_filterTimer:null,
    rawContacts:[],rawBlacklist:[],rawMatters:[],rawWeather:[],
    // ── UI 筛选面板 ──
    showFilters:false,
    uiFilters:{gender:'',favorite:undefined,groupName:'',cat:'',ms:undefined},
    userGroups:[]
  }},
  computed:{
    filterOpts(){return{
      type:[
        {l:'联系人',v:'contacts'},{l:'黑名单',v:'blacklist'},
        {l:'事项',v:'matters'},{l:'天气',v:'weather'}
      ],
      gender:[{l:'男',v:'男'},{l:'女',v:'女'}],
      ms:[{l:'待办',v:0},{l:'已完成',v:2},{l:'已取消',v:1}]
    }},
    /** 当前激活的 UI 筛选条件数量 */
    activeFilterCount(){
      const u=this.uiFilters
      let n=0
      if(u.gender)n++
      if(u.favorite!==undefined)n++
      if(u.groupName)n++
      if(u.cat)n++
      if(u.ms!==undefined)n++
      return n
    },
    /** 激活的筛选标签列表，用于展示 */
    activeFilterTags(){
      const u=this.uiFilters
      const tags=[]
      if(u.cat){
        const m={contacts:'联系人',blacklist:'黑名单',matters:'事项',weather:'天气'}
        tags.push({key:'cat',label:'类型: '+(m[u.cat]||u.cat)})
      }
      if(u.gender) tags.push({key:'gender',label:'性别: '+u.gender})
      if(u.favorite!==undefined) tags.push({key:'favorite',label:'★ 已收藏'})
      if(u.groupName) tags.push({key:'groupName',label:'分组: '+u.groupName})
      if(u.ms!==undefined){
        const m={0:'待办',1:'已取消',2:'已完成'}
        tags.push({key:'ms',label:'状态: '+(m[u.ms]||u.ms)})
      }
      return tags
    },
    themeClass(){return theme.themeMode==='liquidGlass'?'sp-lg':'sp-metro'},
    searchPlaceholder(){return theme.themeMode==='liquidGlass'?'Spotlight 搜索':'全局搜索'},
    darkClass(){return theme.darkMode?'sp-dark':''},
    mobileClass(){return theme.isMobile?'sp-mobile':''},
    isMobileDevice(){return theme.isMobile},
    defaultWeatherIcon(){return'<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="5"/><path d="M12 1v2m0 18v2M4.22 4.22l1.42 1.42m12.72 12.72l1.42 1.42M1 12h2m18 0h2M4.22 19.78l1.42-1.42M18.36 5.64l1.42-1.42"/></svg>'},
    resultSummary(){
      const cs=this.flatResults.filter(r=>r.cat==='contacts').length
      const ms=this.flatResults.filter(r=>r.cat==='matters').length
      const ws=this.flatResults.filter(r=>r.cat==='weather').length
      const bs=this.flatResults.filter(r=>r.cat==='blacklist').length
      const p=[];if(cs)p.push('联系人');if(ms)p.push('事项');if(ws)p.push('天气');if(bs)p.push('黑名单')
      return '最佳结果'+(p.length?' — ':'')+p.join(' · ')
    },
    /** 合并语法解析的过滤器 + UI 面板筛选条件 */
    mergedFilters(){
      const{kw,f}=parse(this.query)
      const u=this.uiFilters
      // UI 筛选覆盖语法筛选
      if(u.gender) f.gender=u.gender
      if(u.favorite!==undefined) f.favorite=u.favorite
      if(u.groupName) f.groupName=u.groupName
      if(u.cat) f.cat=u.cat
      if(u.ms!==undefined) f.ms=u.ms
      // 无任何条件时返回 null
      if(!kw&&Object.keys(f).length===0) return null
      return{kw, f}
    },
    flatResults(){
      const merged=this.mergedFilters
      if(!merged)return[]
      const{kw,f}=merged
      const q=kw.toLowerCase()
      const results=[]

      // ── 联系人（后端已按多条件过滤，直接渲染） ──
      if(!f.cat||f.cat==='contacts'){
        this.rawContacts.slice(0,8).forEach(ct=>{
          const score=(ct.ctFavorite===1?100:0)+((ct.ctName||'').toLowerCase().includes(q)?50:0)
          results.push({
            uid:'ct-'+ct.ctId,cat:'contacts',score,
            _title:this.hl(ct.ctName||'无名称'),
            _sub:this.hl([ct.ctPhone,ct.ctEm].filter(Boolean).join(' · ')||'无联系方式'),
            _avatar:ct.picName?`/uploads/${ct.picName}`:'',_color:clr(ct.ctName||'?'),_char:(ct.ctName||'?')[0].toUpperCase(),
            _hint:ct.ctFavorite===1?'★ 收藏':'',
            route:'/DetailCt?ctId='+ct.ctId
          })
        })
      }

      // ── 黑名单（后端已过滤） ──
      if(!f.cat||f.cat==='blacklist'){
        this.rawBlacklist.slice(0,4).forEach(ct=>{
          results.push({
            uid:'bl-'+ct.ctId,cat:'blacklist',score:30,
            _title:this.hl(ct.ctName||'无名称'),
            _sub:this.hl([ct.ctPhone,ct.ctEm].filter(Boolean).join(' · ')||'无联系方式'),
            _avatar:ct.picName?`/uploads/${ct.picName}`:'',_color:clr(ct.ctName||'?'),_char:(ct.ctName||'?')[0].toUpperCase(),
            _hint:'已屏蔽',route:'/DetailCt?ctId='+ct.ctId+'&ctDelete=1'
          })
        })
      }

      // ── 事项（后端搜索，前端按状态筛选） ──
      if(!f.cat||f.cat==='matters'){
        this.rawMatters.filter(m=>{
          if(f.ms!==undefined&&m.matterDelete!==f.ms)return false
          if(!q)return true
          const fields=[m.matter,m.ctName,m.matterTime,REP[m.repeatType]||'',m.repeatEnd||'']
          return fields.filter(Boolean).join(' ').toLowerCase().includes(q)
        }).sort((a,b)=>{
          if(a.matterDelete!==b.matterDelete){if(a.matterDelete===0)return -1;if(b.matterDelete===0)return 1}
          return((b.matter||'').toLowerCase().includes(q)?1:0)-((a.matter||'').toLowerCase().includes(q)?1:0)
        }).slice(0,8).forEach(m=>{
          const pending=m.matterDelete===0
          results.push({
            uid:'mt-'+m.matterId,cat:'matters',score:pending?80:20,
            _title:this.hl(m.matter||'无标题'),
            _sub:this.hl((m.ctName||'')+(m.matterTime?' · '+m.matterTime:'')),
            _hint:MS[m.matterDelete]||'待办',route:'/DetailMatter?matterId='+m.matterId
          })
        })
      }

      // ── 天气（本地） ──
      if(!f.cat||f.cat==='weather'){
        this.rawWeather.filter(c=>{
          if(!q)return true
          return[c.name,c.district||'',c.desc||'',c.temp||''].filter(Boolean).join(' ').toLowerCase().includes(q)
        }).slice(0,4).forEach((c,i)=>{
          results.push({
            uid:'wt-'+i,cat:'weather',score:10,
            _title:this.hl(c.name),
            _sub:this.hl([c.district,c.temp].filter(Boolean).join(' · ')),
            _wicon:c.desc?getWeatherIcon(c.desc,theme.themeMode!=='liquidGlass'):null,
            _hint:i===0?'当前':'',route:'/Weather'
          })
        })
      }

      return results.sort((a,b)=>b.score-a.score)
    }
  },
  watch:{
    visible(v){
      if(v){
        this.query='';this.activeIdx=-1
        this.showFilters=false
        this.clearAllFilters()
        this.loadGroups()
        this.$nextTick(()=>this.$refs.input?.focus())
      }
    }
  },
  methods:{
    hl(t){if(!t)return'';const safe=escHtml(t);const q=this.query.trim();if(!q)return safe;try{return safe.replace(new RegExp(`(${esc(escHtml(q))})`,'gi'),'<mark class="sp-hl">$1</mark>')}catch(e){return safe}},
    // ── UI 筛选面板方法 ──
    toggleFilter(key, value){
      if(this.uiFilters[key]===value){
        // 再次点击取消
        if(key==='favorite'){this.uiFilters[key]=undefined}
        else if(key==='ms'){this.uiFilters[key]=undefined}
        else{this.uiFilters[key]=''}
      } else {
        this.uiFilters[key]=value
      }
      this.onUiFilterChange()
    },
    clearFilter(key){
      if(key==='favorite'||key==='ms') this.uiFilters[key]=undefined
      else this.uiFilters[key]=''
      this.onUiFilterChange()
    },
    clearAllFilters(){
      this.uiFilters={gender:'',favorite:undefined,groupName:'',cat:'',ms:undefined}
      this.onUiFilterChange()
    },
    onUiFilterChange(){
      this.activeIdx=-1
      clearTimeout(this._filterTimer)
      this.searching=true
      this._filterTimer=setTimeout(()=>this.doSearch(),200)
    },
    async loadGroups(){
      if(!this.userId)return
      try{
        const res=await api.getUserGroups(this.userId)
        this.userGroups=res.data||[]
      }catch(e){this.userGroups=[]}
    },
    // ── 搜索 ──
    onInput(){
      this.activeIdx=-1
      clearTimeout(this._inputTimer)
      const q=this.query.trim()
      if(!q&&!this.activeFilterCount){this.searching=false;return}
      this.searching=true
      this._inputTimer=setTimeout(()=>this.doSearch(),200)
    },
    async doSearch(){
      if(!this.userId){this.searching=false;return}
      const merged=this.mergedFilters
      if(!merged){this.rawContacts=[];this.rawBlacklist=[];this.rawMatters=[];this.rawWeather=[];this.searching=false;return}
      const{kw,f}=merged
      try{
        // ── 联系人搜索 ──
        const hasFilters = f.gender || f.favorite!==undefined || f.groupName
        const contactPromise = hasFilters || f.cat==='contacts' || !f.cat
          ? (hasFilters
              ? api.advancedSearchContact(buildAdvancedParams(this.userId, kw, f, 0))
              : api.searchContact(this.userId, kw||'', 1, 50, 0))
          : Promise.resolve({data:{list:[]}})
        const blacklistPromise = !f.cat||f.cat==='blacklist'
          ? api.searchContact(this.userId, kw||'', 1, 20, 1)
          : Promise.resolve({data:{list:[]}})
        const matterPromise = !f.cat||f.cat==='matters'
          ? api.searchMatters(this.userId, kw||'')
          : Promise.resolve({data:[]})

        const[cr,br,mr]=await Promise.all([contactPromise,blacklistPromise,matterPromise])
        this.rawContacts=cr.data?.list||cr.data||[]
        this.rawBlacklist=br.data?.list||br.data||[]
        const rm=mr.data||mr;this.rawMatters=Array.isArray(rm)?rm:[]
      }catch(e){this.rawContacts=[];this.rawBlacklist=[];this.rawMatters=[]}
      // 天气本地
      if(!f.cat||f.cat==='weather'){
        try{
          let cities=theme._weatherCities||[]
          if(!cities.length){try{const s=localStorage.getItem('app-theme');if(s){const p=JSON.parse(s);if(p._weatherCities){theme._weatherCities=p._weatherCities;cities=p._weatherCities}}}catch(e){/* localStorage损坏，忽略 */}}
          const cache=this._wc()
          this.rawWeather=cities.map(c=>{const fc=cache?cache.find(x=>x.city===c.name):null;return{...c,desc:fc?fc.dayDesc:'',temp:fc?fc.dayTemp+'°':''}})
        }catch(e){this.rawWeather=[]}
      } else {
        this.rawWeather=[]
      }
      this.searching=false
    },
    _wc(){try{const r=localStorage.getItem('weatherCache___auto__');if(!r)return null;const d=JSON.parse(r);if(!d||Date.now()-d.time>3600000)return null;return d.raw||null}catch(e){return null}},
    onKeydown(e){
      const n=this.flatResults.length
      if(e.key==='Escape'){e.preventDefault();this.$emit('close');return}
      if(n===0)return
      if(e.key==='ArrowDown'){e.preventDefault();this.activeIdx=(this.activeIdx+1)%n;this.$nextTick(()=>this.scroll())}
      else if(e.key==='ArrowUp'){e.preventDefault();this.activeIdx=(this.activeIdx-1+n)%n;this.$nextTick(()=>this.scroll())}
      else if(e.key==='Enter'){e.preventDefault();const i=this.activeIdx>=0?this.activeIdx:0;if(this.flatResults[i])this.select(this.flatResults[i])}
    },
    scroll(){const el=this.$refs.results?.querySelector('.sp-result.active');if(el)el.scrollIntoView({block:'nearest',behavior:'smooth'})},
    select(item){this.$emit('close');if(this.$router&&item.route)this.$router.push(item.route)}
  }
}
</script>

<style scoped>
/* ============================================
   macOS Spotlight 风格
   ============================================ */

.sp-overlay,.spotlight-overlay{
  position:fixed;inset:0;z-index:9999;
  display:flex;align-items:flex-start;justify-content:center;padding-top:16vh;
  background:rgba(0,0,0,.32);
  backdrop-filter:blur(14px) saturate(180%);
  -webkit-backdrop-filter:blur(14px) saturate(180%);
}
.sp-dark{background:rgba(0,0,0,.55);backdrop-filter:blur(18px) saturate(140%);-webkit-backdrop-filter:blur(18px) saturate(140%);}

/* ── 面板 ── */
.sp-panel,.spotlight-panel{
  width:640px;max-width:calc(100vw - 32px);max-height:60vh;
  display:flex;flex-direction:column;
  background:rgba(250,250,252,.88);
  border-radius:12px;overflow:hidden;
  box-shadow:0 2px 8px rgba(0,0,0,.06),0 12px 40px rgba(0,0,0,.14),0 0 0 .5px rgba(0,0,0,.1);
  backdrop-filter:blur(40px) saturate(200%);
  -webkit-backdrop-filter:blur(40px) saturate(200%);
  border:1px solid rgba(255,255,255,.5);
}
.sp-dark .sp-panel,.sp-dark .spotlight-panel{
  background:rgba(36,36,40,.9);
  box-shadow:0 2px 8px rgba(0,0,0,.3),0 12px 40px rgba(0,0,0,.5),0 0 0 .5px rgba(255,255,255,.06);
  border-color:rgba(255,255,255,.08);
}

/* ── Metro ── */
.sp-metro .sp-panel,.sp-metro .spotlight-panel{border-radius:2px;background:rgba(255,255,255,.94);border:1px solid rgba(0,0,0,.12);}
.sp-metro.sp-dark .sp-panel,.sp-metro.sp-dark .spotlight-panel{background:rgba(44,44,48,.96);border-color:rgba(255,255,255,.06);}

/* ── Liquid Glass ── */
.sp-lg .sp-panel,.sp-lg .spotlight-panel{
  border-radius:28px;
  background:rgba(255,255,255,calc(.45*var(--glass-opacity-scale,1)));
  border:1px solid rgba(255,255,255,.5);
  box-shadow:0 0 0 1px rgba(255,255,255,.25) inset,0 1px 0 rgba(255,255,255,.5) inset,0 4px 24px rgba(0,0,0,.06),0 12px 48px rgba(0,0,0,.1);
}
.sp-lg.sp-dark .sp-panel,.sp-lg.sp-dark .spotlight-panel{
  background:rgba(28,28,32,calc(.55*var(--glass-opacity-scale,1)));
  border-color:rgba(255,255,255,.06);
  box-shadow:0 0 0 1px rgba(255,255,255,.02) inset,0 1px 0 rgba(255,255,255,.03) inset,0 4px 24px rgba(0,0,0,.2),0 12px 48px rgba(0,0,0,.3);
}

/* ── 输入行 ── */
.sp-input-row{display:flex;align-items:center;gap:12px;padding:16px 20px;border-bottom:1px solid rgba(0,0,0,.07);}
.sp-dark .sp-input-row{border-bottom-color:rgba(255,255,255,.06);}
.sp-input-icon{color:var(--text-muted,#999);opacity:.5;flex-shrink:0;}
.sp-input{flex:1;border:none;background:transparent;font-size:20px;font-weight:400;color:var(--text-primary,#1a1a1a);outline:none;padding:0;font-family:inherit;letter-spacing:-.2px;}
.sp-input::placeholder{color:var(--text-muted,#aaa);opacity:.45;}
.sp-dark .sp-input{color:#f0f0f0;}
.sp-cancel-btn{display:none;border:none;background:none;color:var(--theme-primary,#1a73e8);font-size:16px;font-weight:500;cursor:pointer;padding:4px 0;white-space:nowrap;flex-shrink:0;}

/* ── 状态文本 ── */
.sp-status{display:flex;align-items:center;justify-content:center;padding:32px 20px;font-size:14px;color:var(--text-muted,#999);opacity:.6;}

/* ── 提示面板 ── */
.sp-hint{padding:16px 20px;display:flex;flex-direction:column;gap:10px;}
.sp-hint-label{font-size:10px;font-weight:700;text-transform:uppercase;letter-spacing:1px;color:var(--text-muted,#999);opacity:.5;}
.sp-hint-items{display:grid;grid-template-columns:1fr 1fr;gap:4px 16px;}
.sp-hint-item{font-size:13px;color:var(--text-secondary,#666);cursor:pointer;padding:4px 8px;border-radius:4px;transition:background .1s;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;}
.sp-hint-item:hover{background:rgba(0,0,0,.04);}
.sp-dark .sp-hint-item:hover{background:rgba(255,255,255,.05);}
.sp-hint-key{color:var(--theme-primary,#1a73e8);font-weight:600;}
.sp-hint-shortcuts{display:flex;gap:14px;font-size:11px;color:var(--text-muted,#999);opacity:.4;padding-top:6px;border-top:1px solid rgba(0,0,0,.04);}
.sp-dark .sp-hint-shortcuts{border-top-color:rgba(255,255,255,.04);}

/* ── 结果区 ── */
.sp-results{overflow-y:auto;padding:6px 0;flex:1;}
.sp-section-label{padding:8px 20px 4px;font-size:10px;font-weight:700;text-transform:uppercase;letter-spacing:.8px;color:var(--text-muted,#999);opacity:.5;}

/* ── 单条结果 ── */
.sp-result{display:flex;align-items:center;gap:12px;padding:8px 20px;cursor:pointer;transition:background .08s;margin:1px 8px;border-radius:6px;min-height:48px;}
.sp-result:hover,.sp-result.active{background:rgba(0,0,0,.05);}
.sp-dark .sp-result:hover,.sp-dark .sp-result.active{background:rgba(255,255,255,.07);}

/* Metro active */
.sp-metro .sp-result{border-radius:0;margin:0;}
.sp-metro .sp-result:hover,.sp-metro .sp-result.active{background:var(--theme-primary,#1a73e8);color:#fff;}
.sp-metro .sp-result:hover .sp-result-sub,.sp-metro .sp-result.active .sp-result-sub{color:rgba(255,255,255,.7);}

/* Liquid Glass active */
.sp-lg .sp-result{border-radius:10px;}
.sp-lg .sp-result:hover,.sp-lg .sp-result.active{background:var(--theme-primary-glass,rgba(26,115,232,.1));}

/* ── 图标 ── */
.sp-result-icon{width:32px;height:32px;display:flex;align-items:center;justify-content:center;flex-shrink:0;color:var(--text-muted,#999);opacity:.7;position:relative;}
.sp-avatar{width:32px;height:32px;border-radius:50%;object-fit:cover;background:var(--border-color,#e0e0e0);}
.sp-avatar-fb{width:32px;height:32px;border-radius:50%;display:flex;align-items:center;justify-content:center;color:#fff;font-size:14px;font-weight:600;flex-shrink:0;}
.sp-avatar-overlay{position:absolute;top:0;left:0;z-index:1;}
.sp-avatar-hidden{display:none!important;}

/* ── 内容 ── */
.sp-result-body{flex:1;min-width:0;display:flex;flex-direction:column;gap:2px;}
.sp-result-title{font-size:15px;font-weight:500;color:var(--text-primary,#1a1a1a);overflow:hidden;text-overflow:ellipsis;white-space:nowrap;}
.sp-dark .sp-result-title{color:#f0f0f0;}
.sp-result-sub{font-size:12px;color:var(--text-muted,#999);overflow:hidden;text-overflow:ellipsis;white-space:nowrap;}

/* ── 右侧提示 ── */
.sp-result-hint{font-size:11px;color:var(--text-muted,#bbb);opacity:.5;flex-shrink:0;white-space:nowrap;}

/* ── 高亮 ── */
:deep(.sp-hl){background:rgba(255,193,7,.35);color:inherit;border-radius:2px;padding:0 1px;font-weight:600;}
.sp-dark :deep(.sp-hl){background:rgba(255,193,7,.28);}

/* ── 底部 ── */
.sp-footer{display:flex;align-items:center;justify-content:center;gap:14px;padding:8px 20px;border-top:1px solid rgba(0,0,0,.05);font-size:11px;color:var(--text-muted,#999);opacity:.45;}
.sp-dark .sp-footer{border-top-color:rgba(255,255,255,.05);}
kbd{display:inline-block;padding:1px 5px;font-size:10px;font-family:inherit;background:rgba(0,0,0,.05);border-radius:3px;border:1px solid rgba(0,0,0,.08);color:var(--text-muted,#999);}
.sp-dark kbd{background:rgba(255,255,255,.06);border-color:rgba(255,255,255,.08);}

/* ── 动画 ── */
.spotlight-enter-active{transition:opacity .18s ease;}
.spotlight-enter-active .sp-panel,.spotlight-enter-active .spotlight-panel{transition:transform .22s cubic-bezier(.22,.61,.36,1),opacity .18s ease;}
.spotlight-leave-active{transition:opacity .12s ease;}
.spotlight-leave-active .sp-panel,.spotlight-leave-active .spotlight-panel{transition:transform .12s ease,opacity .1s ease;}
.spotlight-enter-from{opacity:0;}
.spotlight-enter-from .sp-panel,.spotlight-enter-from .spotlight-panel{transform:translateY(-16px) scale(.97);opacity:0;}
.spotlight-leave-to{opacity:0;}
.spotlight-leave-to .sp-panel,.spotlight-leave-to .spotlight-panel{transform:translateY(-8px) scale(.98);opacity:0;}

/* ── 移动端 ── 搜索栏固定在顶部 */
@media(max-width:767px){
  .sp-overlay,.spotlight-overlay{align-items:flex-start;padding:calc(env(safe-area-inset-top,0px) + 12px) 12px calc(env(safe-area-inset-bottom,0px) + 12px);background:rgba(0,0,0,.3);}
  .sp-panel,.spotlight-panel{width:100%;max-width:100%;max-height:100%;border-radius:12px;margin:0;}
  .sp-lg .sp-panel,.sp-lg .spotlight-panel{border-radius:28px;}
  .sp-metro .sp-panel,.sp-metro .spotlight-panel{border-radius:2px;}
  .sp-input{font-size:17px;}
  .sp-input-row{padding:12px 16px;gap:8px;}
  .sp-cancel-btn{display:block;font-size:15px;margin-left:0;}
  .sp-result{padding:12px 16px;min-height:52px;margin:0;border-radius:0;}
  .sp-metro .sp-result,.sp-lg .sp-result{border-radius:0;margin:0;}
  .sp-result-title{font-size:16px;}
  .sp-result-sub{font-size:13px;}
  .sp-result-hint{font-size:12px;opacity:.6;}
  .sp-hint{padding:14px 16px;}
  .sp-hint-items{grid-template-columns:1fr;}
  .sp-hint-item{font-size:14px;padding:6px 8px;}
  .sp-status{padding:28px 16px;}
  .sp-section-label{padding:6px 16px 2px;}
  .sp-result-icon{width:36px;height:36px;}
  .sp-result-icon svg{width:22px;height:22px;}
  .sp-avatar,.sp-avatar-fb{width:36px;height:36px;font-size:15px;}
  /* 移动端筛选面板 */
  .sp-filter-bar{padding:0 16px 6px;}
  .sp-filter-panel{padding:0 16px 10px;}
  .sp-filter-section{flex-wrap:wrap;gap:6px;}
  .sp-filter-label{min-width:auto;width:100%;font-size:11px;}
  .sp-filter-tags{padding:0 16px 6px;}
}

/* ============================================
   筛选面板
   ============================================ */

/* ── 筛选栏 ── */
.sp-filter-bar{
  display:flex;align-items:center;gap:8px;
  padding:0 16px 8px;
}
.sp-filter-toggle{
  display:inline-flex;align-items:center;gap:6px;
  padding:5px 12px;border-radius:8px;
  font-size:13px;cursor:pointer;
  border:1px solid rgba(128,128,128,.2);
  background:transparent;color:inherit;
  transition:all .15s;
}
.sp-filter-toggle:hover,.sp-filter-toggle.active{
  background:rgba(26,115,232,.1);
  border-color:rgba(26,115,232,.3);
  color:#1a73e8;
}
.sp-filter-badge{
  display:inline-flex;align-items:center;justify-content:center;
  min-width:18px;height:18px;border-radius:9px;
  background:#1a73e8;color:#fff;
  font-size:11px;font-weight:600;padding:0 5px;
}
.sp-filter-clear-all{
  padding:5px 10px;border-radius:8px;
  font-size:12px;cursor:pointer;
  border:none;background:rgba(255,0,0,.08);color:#e53935;
  transition:all .15s;
}
.sp-filter-clear-all:hover{background:rgba(255,0,0,.15);}

/* ── 筛选面板 ── */
.sp-filter-panel{
  padding:0 16px 12px;
  border-bottom:1px solid rgba(128,128,128,.12);
}
.sp-filter-section{
  display:flex;align-items:center;gap:10px;
  padding:4px 0;
}
.sp-filter-label{
  font-size:12px;font-weight:500;color:var(--text-muted,#888);
  min-width:48px;flex-shrink:0;
}
.sp-filter-options{
  display:flex;flex-wrap:wrap;gap:6px;flex:1;
}
.sp-filter-btn{
  padding:4px 12px;border-radius:14px;
  font-size:12px;cursor:pointer;
  border:1px solid rgba(128,128,128,.2);
  background:transparent;color:inherit;
  transition:all .15s;
}
.sp-filter-btn:hover{border-color:rgba(26,115,232,.4);color:#1a73e8;}
.sp-filter-btn.on{
  background:#1a73e8;color:#fff;
  border-color:#1a73e8;
}
.sp-filter-select{
  padding:4px 10px;border-radius:8px;
  font-size:12px;border:1px solid rgba(128,128,128,.2);
  background:transparent;color:inherit;
  cursor:pointer;outline:none;min-width:120px;
}
.sp-dark .sp-filter-select option{background:#222;color:#eee;}

/* ── Metro：筛选按钮直角 ── */
.sp-metro .sp-filter-toggle,
.sp-metro .sp-filter-clear-all,
.sp-metro .sp-filter-btn,
.sp-metro .sp-filter-select,
.sp-metro .sp-filter-tag{border-radius:0;}

/* ── Liquid Glass：筛选按钮胶囊圆角 ── */
.sp-lg .sp-filter-toggle,
.sp-lg .sp-filter-clear-all,
.sp-lg .sp-filter-btn{border-radius:999px;padding-left:16px;padding-right:16px;}
.sp-lg .sp-filter-select{border-radius:999px;padding-left:14px;padding-right:14px;}
.sp-lg .sp-filter-tag{border-radius:999px;}

/* ── 激活筛选标签 ── */
.sp-filter-tags{
  display:flex;flex-wrap:wrap;gap:6px;
  padding:0 16px 8px;
}
.sp-filter-tag{
  display:inline-flex;align-items:center;gap:4px;
  padding:3px 8px 3px 10px;border-radius:12px;
  font-size:12px;font-weight:500;
  background:rgba(26,115,232,.12);color:#1a73e8;
}
.sp-tag-close{
  display:inline-flex;align-items:center;justify-content:center;
  width:16px;height:16px;border-radius:50%;
  border:none;background:rgba(0,0,0,.1);color:inherit;
  font-size:12px;line-height:1;cursor:pointer;padding:0;
  transition:background .15s;
}
.sp-tag-close:hover{background:rgba(0,0,0,.2);}

/* ── 筛选面板过渡 ── */
.sp-fade-enter-active,.sp-fade-leave-active{transition:opacity .15s ease,max-height .15s ease;}
.sp-fade-enter-from,.sp-fade-leave-to{opacity:0;max-height:0;overflow:hidden;}
.sp-fade-enter-to,.sp-fade-leave-from{opacity:1;max-height:300px;}

/* ── 移动端动画：从顶部滑入 ── */
@media(max-width:767px){
  .spotlight-enter-active .sp-panel,.spotlight-enter-active .spotlight-panel{transition:transform .28s cubic-bezier(.22,.61,.36,1),opacity .2s ease;}
  .spotlight-leave-active .sp-panel,.spotlight-leave-active .spotlight-panel{transition:transform .2s ease,opacity .15s ease;}
  .spotlight-enter-from .sp-panel,.spotlight-enter-from .spotlight-panel{transform:translateY(-100%);opacity:0;}
  .spotlight-leave-to .sp-panel,.spotlight-leave-to .spotlight-panel{transform:translateY(-10%);opacity:0;}
}
</style>
