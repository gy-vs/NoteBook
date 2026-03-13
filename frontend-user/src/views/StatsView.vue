<template>
  <div class="stats-container">
    <div class="stats-header">
      <h1 class="stats-title">数据统计</h1>
      <p class="stats-subtitle">笔记数据概览与分析</p>
    </div>

    <div class="stats-grid">
      <div class="stat-card stat-total">
        <div class="stat-icon">
          <FileText class="w-6 h-6" />
        </div>
        <div class="stat-info">
          <span class="stat-label">全部笔记</span>
          <span class="stat-value">{{ overview.total || 0 }}</span>
        </div>
        <div class="stat-decoration"></div>
      </div>

      <div class="stat-card stat-favorite">
        <div class="stat-icon">
          <Star class="w-6 h-6" />
        </div>
        <div class="stat-info">
          <span class="stat-label">收藏笔记</span>
          <span class="stat-value">{{ overview.favorited || 0 }}</span>
        </div>
        <div class="stat-decoration"></div>
      </div>

      <div class="stat-card stat-today">
        <div class="stat-icon">
          <PlusCircle class="w-6 h-6" />
        </div>
        <div class="stat-info">
          <span class="stat-label">今日新增</span>
          <span class="stat-value">{{ overview.todayCreated || 0 }}</span>
        </div>
        <div class="stat-decoration"></div>
      </div>

      <div class="stat-card stat-edit">
        <div class="stat-icon">
          <Edit3 class="w-6 h-6" />
        </div>
        <div class="stat-info">
          <span class="stat-label">今日编辑</span>
          <span class="stat-value">{{ overview.todayUpdated || 0 }}</span>
        </div>
        <div class="stat-decoration"></div>
      </div>

      <div class="stat-card stat-archived">
        <div class="stat-icon">
          <Archive class="w-6 h-6" />
        </div>
        <div class="stat-info">
          <span class="stat-label">已归档</span>
          <span class="stat-value">{{ overview.archived || 0 }}</span>
        </div>
        <div class="stat-decoration"></div>
      </div>

      <div class="stat-card stat-deleted">
        <div class="stat-icon">
          <Trash2 class="w-6 h-6" />
        </div>
        <div class="stat-info">
          <span class="stat-label">回收站</span>
          <span class="stat-value">{{ overview.deleted || 0 }}</span>
        </div>
        <div class="stat-decoration"></div>
      </div>
    </div>

    <div class="charts-section">
      <div class="chart-card chart-trend">
        <div class="chart-header">
          <div class="chart-title-wrapper">
            <TrendingUp class="w-5 h-5 text-indigo-400" />
            <h3 class="chart-title">创建趋势</h3>
          </div>
          <div class="chart-controls">
            <button 
              v-for="opt in trendOptions" 
              :key="opt.value"
              class="trend-btn"
              :class="{ active: trendDays === opt.value }"
              @click="changeTrendDays(opt.value)"
            >
              {{ opt.label }}
            </button>
          </div>
        </div>
        
        <div class="trend-chart">
          <div class="trend-y-axis">
            <span class="y-label">{{ maxTrendCount }}</span>
            <span class="y-label">{{ Math.ceil(maxTrendCount / 2) }}</span>
            <span class="y-label">0</span>
          </div>
          <div class="trend-main">
            <div class="trend-grid-lines">
              <div class="grid-line"></div>
              <div class="grid-line"></div>
              <div class="grid-line"></div>
            </div>
            <div class="trend-bars-area">
              <div 
                v-for="(item, index) in filledTrend" 
                :key="item.date"
                class="trend-bar-col"
              >
                <div class="trend-tooltip">
                  <span class="tooltip-date">{{ formatFullDate(item.date) }}</span>
                  <span class="tooltip-value">{{ item.count }} 条</span>
                </div>
                <div class="bar-container">
                  <div 
                    class="trend-bar"
                    :class="{ 'has-data': item.count > 0 }"
                    :style="{ 
                      height: `${getBarHeight(item.count)}%`,
                      animationDelay: `${index * 50}ms`
                    }"
                  ></div>
                </div>
              </div>
            </div>
            <div class="trend-x-axis">
              <span 
                v-for="item in filledTrend" 
                :key="'x-' + item.date"
                class="x-label"
              >{{ formatDate(item.date) }}</span>
            </div>
          </div>
        </div>
        
        <div class="trend-summary">
          <div class="summary-item">
            <span class="summary-label">总计创建</span>
            <span class="summary-value">{{ totalTrendCount }} 条</span>
          </div>
          <div class="summary-item">
            <span class="summary-label">日均创建</span>
            <span class="summary-value">{{ avgTrendCount }} 条</span>
          </div>
          <div class="summary-item">
            <span class="summary-label">最高单日</span>
            <span class="summary-value">{{ maxTrendCount }} 条</span>
          </div>
        </div>
      </div>

      <div class="chart-row">
        <div class="chart-card chart-category">
          <div class="chart-header">
            <div class="chart-title-wrapper">
              <FolderOpen class="w-5 h-5 text-emerald-400" />
              <h3 class="chart-title">分类统计</h3>
            </div>
            <span class="chart-count">{{ categoryStats.length }} 个分类</span>
          </div>
          
          <div v-if="categoryStats.length === 0" class="chart-empty">
            <FolderOpen class="w-10 h-10 opacity-30" />
            <p>暂无分类数据</p>
          </div>
          <div v-else class="category-list">
            <div 
              v-for="(item, index) in categoryStats" 
              :key="item.id" 
              class="category-item"
              :style="{ animationDelay: `${index * 80}ms` }"
            >
              <div class="category-info">
                <div class="category-dot" :style="{ backgroundColor: item.color }"></div>
                <span class="category-name">{{ item.name }}</span>
                <span class="category-count">{{ item.count }}</span>
              </div>
              <div class="category-bar-bg">
                <div 
                  class="category-bar"
                  :style="{ 
                    width: `${(item.count / maxCategoryCount) * 100}%`,
                    backgroundColor: item.color
                  }"
                ></div>
              </div>
            </div>
          </div>
        </div>

        <div class="chart-card chart-tags">
          <div class="chart-header">
            <div class="chart-title-wrapper">
              <Tags class="w-5 h-5 text-amber-400" />
              <h3 class="chart-title">标签统计</h3>
            </div>
            <span class="chart-count">{{ tagStats.length }} 个标签</span>
          </div>
          
          <div v-if="tagStats.length === 0" class="chart-empty">
            <Tags class="w-10 h-10 opacity-30" />
            <p>暂无标签数据</p>
          </div>
          <div v-else class="tag-cloud">
            <span 
              v-for="(item, index) in tagStats" 
              :key="item.id"
              class="tag-item"
              :style="{ 
                backgroundColor: item.color + '20',
                color: item.color,
                borderColor: item.color + '40',
                fontSize: `${getTagSize(item.count)}px`,
                animationDelay: `${index * 60}ms`
              }"
            >
              <span class="tag-name">{{ item.name }}</span>
              <span class="tag-count">{{ item.count }}</span>
            </span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { statsApi } from '@/api'
import dayjs from 'dayjs'
import { 
  FileText, Star, PlusCircle, Edit3, Archive, Trash2,
  FolderOpen, Tags, TrendingUp 
} from 'lucide-vue-next'

const overview = ref({})
const categoryStats = ref([])
const tagStats = ref([])
const trend = ref([])
const trendDays = ref(7)

const trendOptions = [
  { label: '7天', value: 7 },
  { label: '14天', value: 14 },
  { label: '30天', value: 30 }
]

const maxCategoryCount = computed(() => {
  return Math.max(...categoryStats.value.map(i => i.count), 1)
})

const maxTrendCount = computed(() => {
  const counts = filledTrend.value.map(i => i.count)
  return Math.max(...counts, 1)
})

const totalTrendCount = computed(() => {
  return filledTrend.value.reduce((sum, item) => sum + item.count, 0)
})

const avgTrendCount = computed(() => {
  if (filledTrend.value.length === 0) return 0
  return (totalTrendCount.value / filledTrend.value.length).toFixed(1)
})

const filledTrend = computed(() => {
  const result = []
  const today = dayjs()
  const dataMap = new Map()
  
  trend.value.forEach(item => {
    const dateKey = item.date || item.DATE
    const countVal = item.count || item.COUNT || 0
    if (dateKey) {
      dataMap.set(dateKey, Number(countVal))
    }
  })
  
  for (let i = trendDays.value - 1; i >= 0; i--) {
    const date = today.subtract(i, 'day').format('YYYY-MM-DD')
    result.push({
      date,
      count: dataMap.get(date) || 0
    })
  }
  
  return result
})

function getBarHeight(count) {
  if (maxTrendCount.value === 0) return 4
  if (count === 0) return 4
  return Math.max(8, (count / maxTrendCount.value) * 100)
}

function getTagSize(count) {
  const maxCount = Math.max(...tagStats.value.map(t => t.count), 1)
  const minSize = 12
  const maxSize = 18
  return minSize + (count / maxCount) * (maxSize - minSize)
}

function changeTrendDays(days) {
  trendDays.value = days
  fetchTrend()
}

onMounted(async () => {
  await Promise.all([
    fetchOverview(),
    fetchCategoryStats(),
    fetchTagStats(),
    fetchTrend()
  ])
})

async function fetchOverview() {
  try {
    const res = await statsApi.overview()
    overview.value = res.data || {}
  } catch (e) {
    console.error('获取概览失败:', e)
  }
}

async function fetchCategoryStats() {
  try {
    const res = await statsApi.category()
    categoryStats.value = res.data || []
  } catch (e) {
    console.error('获取分类统计失败:', e)
  }
}

async function fetchTagStats() {
  try {
    const res = await statsApi.tag()
    tagStats.value = res.data || []
  } catch (e) {
    console.error('获取标签统计失败:', e)
  }
}

async function fetchTrend() {
  try {
    const res = await statsApi.trend(trendDays.value)
    trend.value = res.data || []
  } catch (e) {
    console.error('获取趋势数据失败:', e)
  }
}

function formatDate(date) {
  return dayjs(date).format('MM/DD')
}

function formatFullDate(date) {
  return dayjs(date).format('YYYY年MM月DD日')
}
</script>

<style scoped>
.stats-container {
  min-height: 100%;
  padding: 24px 32px;
  background: linear-gradient(180deg, rgba(15, 23, 42, 0) 0%, rgba(15, 23, 42, 0.5) 100%);
}

.stats-header {
  margin-bottom: 28px;
}

.stats-title {
  font-size: 26px;
  font-weight: 700;
  color: #f1f5f9;
  margin-bottom: 6px;
}

.stats-subtitle {
  font-size: 14px;
  color: #64748b;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

@media (max-width: 1400px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 900px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

.stat-card {
  position: relative;
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 20px;
  background: rgba(30, 41, 59, 0.5);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 16px;
  overflow: hidden;
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  border-color: rgba(255, 255, 255, 0.1);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
}

.stat-decoration {
  position: absolute;
  top: 0;
  right: 0;
  width: 80px;
  height: 80px;
  border-radius: 50%;
  filter: blur(40px);
  opacity: 0.15;
  pointer-events: none;
}

.stat-total .stat-icon { background: rgba(99, 102, 241, 0.15); color: #818cf8; }
.stat-total .stat-decoration { background: #6366f1; }

.stat-favorite .stat-icon { background: rgba(251, 191, 36, 0.15); color: #fbbf24; }
.stat-favorite .stat-decoration { background: #fbbf24; }

.stat-today .stat-icon { background: rgba(34, 197, 94, 0.15); color: #22c55e; }
.stat-today .stat-decoration { background: #22c55e; }

.stat-edit .stat-icon { background: rgba(6, 182, 212, 0.15); color: #06b6d4; }
.stat-edit .stat-decoration { background: #06b6d4; }

.stat-archived .stat-icon { background: rgba(139, 92, 246, 0.15); color: #a78bfa; }
.stat-archived .stat-decoration { background: #8b5cf6; }

.stat-deleted .stat-icon { background: rgba(239, 68, 68, 0.15); color: #f87171; }
.stat-deleted .stat-decoration { background: #ef4444; }

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
  position: relative;
  z-index: 1;
}

.stat-label {
  font-size: 13px;
  color: #94a3b8;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #f1f5f9;
  line-height: 1;
}

.charts-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.chart-card {
  background: rgba(30, 41, 59, 0.5);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 20px;
  padding: 24px;
}

.chart-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.chart-title-wrapper {
  display: flex;
  align-items: center;
  gap: 10px;
}

.chart-title {
  font-size: 17px;
  font-weight: 600;
  color: #f1f5f9;
}

.chart-count {
  font-size: 13px;
  color: #64748b;
}

.chart-controls {
  display: flex;
  gap: 4px;
  background: rgba(15, 23, 42, 0.5);
  padding: 4px;
  border-radius: 10px;
}

.trend-btn {
  padding: 6px 14px;
  font-size: 13px;
  color: #94a3b8;
  background: transparent;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.trend-btn:hover {
  color: #e2e8f0;
}

.trend-btn.active {
  background: rgba(99, 102, 241, 0.2);
  color: #818cf8;
}

.trend-chart {
  display: flex;
  gap: 8px;
}

.trend-y-axis {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  align-items: flex-end;
  width: 36px;
  padding-bottom: 32px;
  flex-shrink: 0;
}

.y-label {
  font-size: 12px;
  color: #64748b;
  line-height: 1;
}

.trend-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  position: relative;
  min-height: 180px;
}

.trend-grid-lines {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 32px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  pointer-events: none;
}

.grid-line {
  height: 1px;
  background: rgba(255, 255, 255, 0.06);
}

.trend-bars-area {
  flex: 1;
  display: flex;
  align-items: flex-end;
  gap: 6px;
  padding: 0 4px;
}

.trend-bar-col {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  height: 100%;
}

.bar-container {
  flex: 1;
  width: 100%;
  display: flex;
  align-items: flex-end;
  justify-content: center;
}

.trend-tooltip {
  position: absolute;
  bottom: 100%;
  left: 50%;
  transform: translateX(-50%);
  margin-bottom: 8px;
  padding: 8px 12px;
  background: rgba(15, 23, 42, 0.95);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  white-space: nowrap;
  opacity: 0;
  visibility: hidden;
  transition: all 0.2s;
  z-index: 20;
  display: flex;
  flex-direction: column;
  gap: 2px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
}

.trend-bar-col:hover .trend-tooltip {
  opacity: 1;
  visibility: visible;
}

.tooltip-date {
  font-size: 11px;
  color: #94a3b8;
}

.tooltip-value {
  font-size: 14px;
  font-weight: 600;
  color: #f1f5f9;
}

.trend-bar {
  width: 100%;
  max-width: 32px;
  min-height: 4px;
  background: rgba(71, 85, 105, 0.4);
  border-radius: 4px 4px 0 0;
  transition: all 0.4s ease;
  animation: growUp 0.5s ease forwards;
  transform-origin: bottom;
}

.trend-bar.has-data {
  background: linear-gradient(180deg, #a5b4fc 0%, #6366f1 100%);
  box-shadow: 0 -4px 16px rgba(99, 102, 241, 0.25);
}

.trend-bar-col:hover .trend-bar.has-data {
  background: linear-gradient(180deg, #c7d2fe 0%, #818cf8 100%);
  box-shadow: 0 -4px 20px rgba(99, 102, 241, 0.4);
}

@keyframes growUp {
  from {
    transform: scaleY(0);
  }
  to {
    transform: scaleY(1);
  }
}

.trend-x-axis {
  display: flex;
  height: 32px;
  align-items: center;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  margin-top: 4px;
  padding: 0 4px;
}

.x-label {
  flex: 1;
  text-align: center;
  font-size: 11px;
  color: #64748b;
}

.trend-summary {
  display: flex;
  justify-content: center;
  gap: 48px;
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
}

.summary-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.summary-label {
  font-size: 12px;
  color: #64748b;
}

.summary-value {
  font-size: 18px;
  font-weight: 600;
  color: #e2e8f0;
}

.chart-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

@media (max-width: 1024px) {
  .chart-row {
    grid-template-columns: 1fr;
  }
}

.chart-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 48px 0;
  color: #64748b;
  gap: 12px;
}

.chart-empty p {
  font-size: 14px;
}

.category-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.category-item {
  animation: fadeInUp 0.4s ease forwards;
  opacity: 0;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.category-info {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.category-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  flex-shrink: 0;
}

.category-name {
  flex: 1;
  font-size: 14px;
  color: #e2e8f0;
}

.category-count {
  font-size: 14px;
  font-weight: 600;
  color: #94a3b8;
}

.category-bar-bg {
  height: 8px;
  background: rgba(71, 85, 105, 0.2);
  border-radius: 4px;
  overflow: hidden;
}

.category-bar {
  height: 100%;
  border-radius: 4px;
  transition: width 0.8s ease;
}

.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.tag-item {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  border-radius: 20px;
  border: 1px solid;
  transition: all 0.2s;
  animation: fadeInUp 0.4s ease forwards;
  opacity: 0;
  cursor: default;
}

.tag-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.tag-name {
  font-weight: 500;
}

.tag-count {
  font-size: 11px;
  opacity: 0.7;
}

@media (max-width: 640px) {
  .stats-container {
    padding: 16px;
  }
  
  .stats-grid {
    grid-template-columns: 1fr 1fr;
    gap: 12px;
  }
  
  .stat-card {
    padding: 16px;
  }
  
  .stat-value {
    font-size: 24px;
  }
  
  .trend-summary {
    gap: 24px;
  }
  
  .chart-row {
    grid-template-columns: 1fr;
  }
}
</style>
