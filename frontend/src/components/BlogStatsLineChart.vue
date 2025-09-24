<template>
  <div class="line-chart-container">
    <div class="chart-header">
      <div class="header-left">
        <h2>文章数据趋势</h2>
        <p class="chart-subtitle">最近{{ chartData.length }}篇文章的点赞和浏览数对比</p>
      </div>
      <div class="header-right">
        <div class="chart-legend">
          <div class="legend-item">
            <span class="legend-dot likes-dot"></span>
            <span>点赞数</span>
          </div>
          <div class="legend-item">
            <span class="legend-dot views-dot"></span>
            <span>浏览数</span>
          </div>
        </div>
      </div>
    </div>

    <div v-if="chartData.length === 0" class="empty-chart">
      <el-empty description="暂无数据" />
    </div>

    <div v-else class="chart-content">
      <!-- SVG 折线图 -->
      <div class="chart-wrapper">
        <svg class="line-chart" :viewBox="`0 0 ${chartWidth} ${chartHeight}`">
          <!-- 网格线 -->
          <defs>
            <pattern id="grid" width="40" height="30" patternUnits="userSpaceOnUse">
              <path d="M 40 0 L 0 0 0 30" fill="none" stroke="#f0f0f0" stroke-width="1"/>
            </pattern>
          </defs>
          <rect width="100%" height="100%" fill="url(#grid)" />
          
          <!-- Y轴刻度线和标签 -->
          <g class="y-axis">
            <line 
              v-for="(tick, index) in yTicks" 
              :key="`y-tick-${index}`"
              :x1="chartPadding.left" 
              :y1="getYPosition(tick)" 
              :x2="chartWidth - chartPadding.right" 
              :y2="getYPosition(tick)"
              stroke="#e0e0e0" 
              stroke-width="1"
            />
            <text 
              v-for="(tick, index) in yTicks" 
              :key="`y-label-${index}`"
              :x="chartPadding.left - 10" 
              :y="getYPosition(tick) + 5"
              text-anchor="end" 
              class="axis-label"
            >
              {{ tick }}
            </text>
          </g>

          <!-- 点赞数折线 -->
          <polyline
            :points="likesLinePoints"
            fill="none"
            stroke="#f56c6c"
            stroke-width="3"
            class="line likes-line"
          />
          
          <!-- 浏览数折线 -->
          <polyline
            :points="viewsLinePoints"
            fill="none"
            stroke="#409eff"
            stroke-width="3"
            class="line views-line"
          />

          <!-- 点赞数数据点 -->
          <circle
            v-for="(point, index) in likesPoints"
            :key="`likes-point-${index}`"
            :cx="point.x"
            :cy="point.y"
            r="5"
            fill="#f56c6c"
            class="data-point likes-point"
            @mouseover="showTooltip($event, chartData[index], 'likes')"
            @mouseout="hideTooltip"
          />

          <!-- 浏览数数据点 -->
          <circle
            v-for="(point, index) in viewsPoints"
            :key="`views-point-${index}`"
            :cx="point.x"
            :cy="point.y"
            r="5"
            fill="#409eff"
            class="data-point views-point"
            @mouseover="showTooltip($event, chartData[index], 'views')"
            @mouseout="hideTooltip"
          />
        </svg>

        <!-- X轴标签 -->
        <div class="x-axis-labels">
          <div 
            v-for="(item, index) in chartData" 
            :key="`x-label-${index}`"
            class="x-label"
            :style="{ left: getXPosition(index) + 'px' }"
          >
            {{ formatTitle(item.title) }}
          </div>
        </div>
      </div>

      <!-- 工具提示 -->
      <div 
        v-if="tooltip.visible" 
        class="tooltip"
        :style="{ left: tooltip.x + 'px', top: tooltip.y + 'px' }"
      >
        <div class="tooltip-title">{{ tooltip.title }}</div>
        <div class="tooltip-content">
          <div v-if="tooltip.type === 'likes'" class="tooltip-item likes">
            <span class="tooltip-dot"></span>
            点赞数: {{ tooltip.value }}
          </div>
          <div v-else class="tooltip-item views">
            <span class="tooltip-dot"></span>
            浏览数: {{ tooltip.value }}
          </div>
        </div>
      </div>
    </div>

    <!-- 数据摘要 -->
    <div class="chart-summary">
      <div class="summary-item">
        <span class="summary-label">最高点赞:</span>
        <span class="summary-value likes">{{ maxLikes }}</span>
      </div>
      <div class="summary-item">
        <span class="summary-label">最高浏览:</span>
        <span class="summary-value views">{{ maxViews }}</span>
      </div>
      <div class="summary-item">
        <span class="summary-label">平均点赞:</span>
        <span class="summary-value">{{ avgLikes }}</span>
      </div>
      <div class="summary-item">
        <span class="summary-label">平均浏览:</span>
        <span class="summary-value">{{ avgViews }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, reactive } from 'vue'

// 类型定义
interface BlogStats {
  id: number
  title: string
  likes: number
  views: number
  createdAt: string
}

interface Props {
  blogData: BlogStats[]
}

const props = withDefaults(defineProps<Props>(), {
  blogData: () => []
})

// 图表配置
const chartWidth = 800
const chartHeight = 400
const chartPadding = {
  top: 20,
  right: 20,
  bottom: 60,
  left: 60
}

// 响应式数据
const tooltip = reactive({
  visible: false,
  x: 0,
  y: 0,
  title: '',
  value: 0,
  type: 'likes' as 'likes' | 'views'
})

// 计算属性
const chartData = computed(() => {
  return props.blogData.slice(0, 10).reverse() // 最近10篇，按时间正序排列
})

const maxLikes = computed(() => Math.max(...chartData.value.map(item => item.likes), 1))
const maxViews = computed(() => Math.max(...chartData.value.map(item => item.views), 1))
const maxValue = computed(() => Math.max(maxLikes.value, maxViews.value))

const avgLikes = computed(() => {
  if (chartData.value.length === 0) return 0
  return Math.round(chartData.value.reduce((sum, item) => sum + item.likes, 0) / chartData.value.length)
})

const avgViews = computed(() => {
  if (chartData.value.length === 0) return 0
  return Math.round(chartData.value.reduce((sum, item) => sum + item.views, 0) / chartData.value.length)
})

// Y轴刻度
const yTicks = computed(() => {
  const ticks = []
  const step = Math.ceil(maxValue.value / 5)
  for (let i = 0; i <= 5; i++) {
    ticks.push(i * step)
  }
  return ticks.reverse()
})

// 计算点的位置
const getXPosition = (index: number): number => {
  const chartAreaWidth = chartWidth - chartPadding.left - chartPadding.right
  const stepWidth = chartAreaWidth / Math.max(chartData.value.length - 1, 1)
  return chartPadding.left + index * stepWidth
}

const getYPosition = (value: number): number => {
  const chartAreaHeight = chartHeight - chartPadding.top - chartPadding.bottom
  const ratio = value / maxValue.value
  return chartPadding.top + chartAreaHeight * (1 - ratio)
}

// 折线点数据
const likesPoints = computed(() => {
  return chartData.value.map((item, index) => ({
    x: getXPosition(index),
    y: getYPosition(item.likes)
  }))
})

const viewsPoints = computed(() => {
  return chartData.value.map((item, index) => ({
    x: getXPosition(index),
    y: getYPosition(item.views)
  }))
})

// 折线路径
const likesLinePoints = computed(() => {
  return likesPoints.value.map(point => `${point.x},${point.y}`).join(' ')
})

const viewsLinePoints = computed(() => {
  return viewsPoints.value.map(point => `${point.x},${point.y}`).join(' ')
})

// 方法
const formatTitle = (title: string): string => {
  return title.length > 8 ? title.substring(0, 8) + '...' : title
}

const showTooltip = (event: MouseEvent, item: BlogStats, type: 'likes' | 'views') => {
  const rect = (event.target as Element).getBoundingClientRect()
  const container = (event.target as Element).closest('.chart-wrapper')?.getBoundingClientRect()
  
  if (container) {
    tooltip.visible = true
    tooltip.x = rect.left - container.left + 10
    tooltip.y = rect.top - container.top - 10
    tooltip.title = item.title
    tooltip.value = type === 'likes' ? item.likes : item.views
    tooltip.type = type
  }
}

const hideTooltip = () => {
  tooltip.visible = false
}
</script>

<style scoped>
.line-chart-container {
  background: white;
  border-radius: 16px;
  padding: 30px;
  margin-bottom: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: 1px solid #f0f0f0;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 30px;
}

.header-left h2 {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0 0 5px 0;
}

.chart-subtitle {
  font-size: 14px;
  color: #666;
  margin: 0;
}

.chart-legend {
  display: flex;
  gap: 20px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #666;
}

.legend-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

.likes-dot {
  background-color: #f56c6c;
}

.views-dot {
  background-color: #409eff;
}

.empty-chart {
  height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.chart-content {
  position: relative;
}

.chart-wrapper {
  position: relative;
  width: 100%;
  height: 400px;
  overflow: hidden;
}

.line-chart {
  width: 100%;
  height: 100%;
  display: block;
}

.axis-label {
  font-size: 12px;
  fill: #666;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

.line {
  stroke-linecap: round;
  stroke-linejoin: round;
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.1));
}

.likes-line {
  stroke: #f56c6c;
}

.views-line {
  stroke: #409eff;
}

.data-point {
  cursor: pointer;
  transition: all 0.2s ease;
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.2));
}

.data-point:hover {
  r: 7;
  filter: drop-shadow(0 4px 8px rgba(0, 0, 0, 0.3));
}

.likes-point {
  fill: #f56c6c;
}

.views-point {
  fill: #409eff;
}

.x-axis-labels {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 60px;
  pointer-events: none;
}

.x-label {
  position: absolute;
  bottom: 10px;
  transform: translateX(-50%);
  font-size: 12px;
  color: #666;
  text-align: center;
  max-width: 80px;
  word-break: break-all;
  line-height: 1.2;
}

.tooltip {
  position: absolute;
  background: rgba(0, 0, 0, 0.8);
  color: white;
  padding: 10px 12px;
  border-radius: 8px;
  font-size: 12px;
  pointer-events: none;
  z-index: 1000;
  backdrop-filter: blur(10px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
}

.tooltip-title {
  font-weight: 600;
  margin-bottom: 5px;
  max-width: 150px;
  word-break: break-all;
}

.tooltip-content {
  display: flex;
  align-items: center;
  gap: 8px;
}

.tooltip-item {
  display: flex;
  align-items: center;
  gap: 5px;
}

.tooltip-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.tooltip-item.likes .tooltip-dot {
  background-color: #f56c6c;
}

.tooltip-item.views .tooltip-dot {
  background-color: #409eff;
}

.chart-summary {
  display: flex;
  justify-content: space-around;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.summary-item {
  text-align: center;
}

.summary-label {
  display: block;
  font-size: 12px;
  color: #999;
  margin-bottom: 5px;
}

.summary-value {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.summary-value.likes {
  color: #f56c6c;
}

.summary-value.views {
  color: #409eff;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .line-chart-container {
    padding: 20px;
  }

  .chart-header {
    flex-direction: column;
    gap: 15px;
  }

  .chart-legend {
    justify-content: center;
  }

  .chart-wrapper {
    height: 300px;
  }

  .chart-summary {
    flex-wrap: wrap;
    gap: 15px;
  }

  .summary-item {
    flex: 1;
    min-width: 120px;
  }
}

@media (max-width: 480px) {
  .chart-wrapper {
    height: 250px;
  }

  .chart-summary {
    flex-direction: column;
    gap: 10px;
  }

  .summary-item {
    min-width: auto;
  }
}
</style>
