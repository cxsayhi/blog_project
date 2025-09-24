<template>
  <div class="blog-stats-container">
    <div class="stats-header">
      <h2>数据统计</h2>
      <div class="time-filter">
        <el-select v-model="selectedPeriod" @change="handlePeriodChange" placeholder="选择时间范围">
          <el-option label="最近7天" value="7days" />
          <el-option label="最近30天" value="30days" />
          <el-option label="最近90天" value="90days" />
          <el-option label="全部" value="all" />
        </el-select>
      </div>
    </div>

    <!-- 概览统计卡片 -->
    <div class="overview-stats">
      <div class="stat-card">
        <div class="stat-icon likes-icon">
          <el-icon><Star /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-number">{{ totalStats.likes }}</div>
          <div class="stat-label">总点赞数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon views-icon">
          <el-icon><View /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-number">{{ totalStats.views }}</div>
          <div class="stat-label">总浏览数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon articles-icon">
          <el-icon><Document /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-number">{{ totalStats.articles }}</div>
          <div class="stat-label">文章总数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon avg-icon">
          <el-icon><TrendCharts /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-number">{{ avgStats }}</div>
          <div class="stat-label">平均点赞</div>
        </div>
      </div>
    </div>

    <!-- 趋势图表 -->
    <div class="charts-section">
      <div class="chart-container">
        <div class="chart-header">
          <h3>文章表现趋势</h3>
          <div class="chart-tabs">
            <button 
              :class="['tab-btn', { active: activeChart === 'trend' }]"
              @click="activeChart = 'trend'"
            >
              趋势图
            </button>
            <button 
              :class="['tab-btn', { active: activeChart === 'ranking' }]"
              @click="activeChart = 'ranking'"
            >
              排行榜
            </button>
          </div>
        </div>

        <!-- 趋势图 -->
        <div v-if="activeChart === 'trend'" class="trend-chart">
          <div class="chart-legend">
            <div class="legend-item">
              <span class="legend-color likes-color"></span>
              <span>点赞数</span>
            </div>
            <div class="legend-item">
              <span class="legend-color views-color"></span>
              <span>浏览数</span>
            </div>
          </div>
          <div class="chart-area">
            <div class="chart-grid">
              <div 
                v-for="(item, index) in chartData" 
                :key="index" 
                class="chart-bar-group"
              >
                <div class="bar-container">
                  <div 
                    class="chart-bar likes-bar" 
                    :style="{ height: getBarHeight(item.likes, maxLikes) + '%' }"
                    :title="`点赞数: ${item.likes}`"
                  ></div>
                  <div 
                    class="chart-bar views-bar" 
                    :style="{ height: getBarHeight(item.views, maxViews) + '%' }"
                    :title="`浏览数: ${item.views}`"
                  ></div>
                </div>
                <div class="chart-label">{{ item.title.substring(0, 8) }}...</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 排行榜 -->
        <div v-if="activeChart === 'ranking'" class="ranking-chart">
          <div class="ranking-tabs">
            <button 
              :class="['ranking-tab', { active: rankingType === 'likes' }]"
              @click="rankingType = 'likes'"
            >
              点赞排行
            </button>
            <button 
              :class="['ranking-tab', { active: rankingType === 'views' }]"
              @click="rankingType = 'views'"
            >
              浏览排行
            </button>
          </div>
          <div class="ranking-list">
            <div 
              v-for="(item, index) in getRankingData()" 
              :key="item.id" 
              class="ranking-item"
            >
              <div class="ranking-number">{{ index + 1 }}</div>
              <div class="ranking-content">
                <div class="ranking-title">{{ item.title }}</div>
                <div class="ranking-stats">
                  <span v-if="rankingType === 'likes'">{{ item.likes }} 点赞</span>
                  <span v-else>{{ item.views }} 浏览</span>
                  <span class="ranking-date">{{ formatDate(item.createdAt) }}</span>
                </div>
              </div>
              <div class="ranking-progress">
                <div 
                  class="progress-bar"
                  :style="{ 
                    width: getProgressWidth(item, rankingType) + '%',
                    backgroundColor: rankingType === 'likes' ? '#f56c6c' : '#409eff'
                  }"
                ></div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { Star, View, Document, TrendCharts } from '@element-plus/icons-vue'

// 类型定义
interface BlogStats {
  id: number
  title: string
  likes: number
  views: number
  createdAt: string
}

interface TotalStats {
  likes: number
  views: number
  articles: number
}

// Props
interface Props {
  blogData: BlogStats[]
}

const props = withDefaults(defineProps<Props>(), {
  blogData: () => []
})

// 响应式数据
const selectedPeriod = ref('30days')
const activeChart = ref('trend')
const rankingType = ref('likes')

// 计算属性
const filteredData = computed(() => {
  if (selectedPeriod.value === 'all') {
    return props.blogData
  }
  
  const days = parseInt(selectedPeriod.value.replace('days', ''))
  const cutoffDate = new Date()
  cutoffDate.setDate(cutoffDate.getDate() - days)
  
  return props.blogData.filter(blog => 
    new Date(blog.createdAt) >= cutoffDate
  )
})

const totalStats = computed((): TotalStats => ({
  likes: filteredData.value.reduce((sum, blog) => sum + blog.likes, 0),
  views: filteredData.value.reduce((sum, blog) => sum + blog.views, 0),
  articles: filteredData.value.length
}))

const avgStats = computed(() => {
  if (totalStats.value.articles === 0) return 0
  return Math.round(totalStats.value.likes / totalStats.value.articles)
})

const chartData = computed(() => {
  return filteredData.value.slice(0, 10) // 显示最近10篇文章
})

const maxLikes = computed(() => {
  return Math.max(...chartData.value.map(item => item.likes), 1)
})

const maxViews = computed(() => {
  return Math.max(...chartData.value.map(item => item.views), 1)
})

// 方法
const getBarHeight = (value: number, max: number): number => {
  return Math.max((value / max) * 100, 2) // 最小高度2%
}

const getRankingData = () => {
  const sortedData = [...filteredData.value].sort((a, b) => {
    return rankingType.value === 'likes' 
      ? b.likes - a.likes 
      : b.views - a.views
  })
  return sortedData.slice(0, 5) // 显示前5名
}

const getProgressWidth = (item: BlogStats, type: string): number => {
  const maxValue = type === 'likes' 
    ? Math.max(...filteredData.value.map(blog => blog.likes), 1)
    : Math.max(...filteredData.value.map(blog => blog.views), 1)
  
  const value = type === 'likes' ? item.likes : item.views
  return Math.max((value / maxValue) * 100, 5) // 最小宽度5%
}

const formatDate = (dateString: string): string => {
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' })
}

const handlePeriodChange = () => {
  // 时间范围变化时的处理逻辑
  console.log('Period changed to:', selectedPeriod.value)
}

// 生命周期
onMounted(() => {
  console.log('BlogStatsComponent mounted with data:', props.blogData)
})
</script>

<style scoped>
.blog-stats-container {
  background-color: #fff;
  border-radius: 12px;
  padding: 30px;
  margin-bottom: 30px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.stats-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.stats-header h2 {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.time-filter {
  min-width: 120px;
}

/* 概览统计卡片 */
.overview-stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 40px;
}

.stat-card {
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 15px;
  transition: all 0.3s ease;
  border: 1px solid #e4e7ed;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: #fff;
}

.likes-icon {
  background: linear-gradient(135deg, #f56c6c, #f78989);
}

.views-icon {
  background: linear-gradient(135deg, #409eff, #66b1ff);
}

.articles-icon {
  background: linear-gradient(135deg, #67c23a, #85ce61);
}

.avg-icon {
  background: linear-gradient(135deg, #e6a23c, #ebb563);
}

.stat-content {
  flex: 1;
}

.stat-number {
  font-size: 28px;
  font-weight: 700;
  color: #333;
  line-height: 1;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #666;
  font-weight: 500;
}

/* 图表区域 */
.charts-section {
  margin-top: 30px;
}

.chart-container {
  border: 1px solid #e4e7ed;
  border-radius: 12px;
  overflow: hidden;
}

.chart-header {
  background-color: #f8f9fa;
  padding: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #e4e7ed;
}

.chart-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.chart-tabs {
  display: flex;
  gap: 10px;
}

.tab-btn {
  padding: 8px 16px;
  border: 1px solid #dcdfe6;
  background-color: #fff;
  color: #606266;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 14px;
}

.tab-btn:hover {
  color: #409eff;
  border-color: #c6e2ff;
}

.tab-btn.active {
  background-color: #409eff;
  color: #fff;
  border-color: #409eff;
}

/* 趋势图样式 */
.trend-chart {
  padding: 30px;
}

.chart-legend {
  display: flex;
  justify-content: center;
  gap: 30px;
  margin-bottom: 30px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #666;
}

.legend-color {
  width: 12px;
  height: 12px;
  border-radius: 2px;
}

.likes-color {
  background-color: #f56c6c;
}

.views-color {
  background-color: #409eff;
}

.chart-area {
  height: 300px;
  position: relative;
}

.chart-grid {
  display: flex;
  align-items: end;
  justify-content: space-around;
  height: 100%;
  padding: 20px 0;
}

.chart-bar-group {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1;
  max-width: 60px;
}

.bar-container {
  display: flex;
  align-items: end;
  gap: 4px;
  height: 200px;
  margin-bottom: 10px;
}

.chart-bar {
  width: 20px;
  border-radius: 4px 4px 0 0;
  transition: all 0.3s ease;
  cursor: pointer;
}

.likes-bar {
  background: linear-gradient(to top, #f56c6c, #f78989);
}

.views-bar {
  background: linear-gradient(to top, #409eff, #66b1ff);
}

.chart-bar:hover {
  opacity: 0.8;
  transform: scaleY(1.05);
}

.chart-label {
  font-size: 12px;
  color: #666;
  text-align: center;
  word-break: break-all;
  line-height: 1.2;
}

/* 排行榜样式 */
.ranking-chart {
  padding: 30px;
}

.ranking-tabs {
  display: flex;
  justify-content: center;
  gap: 10px;
  margin-bottom: 30px;
}

.ranking-tab {
  padding: 10px 20px;
  border: 1px solid #dcdfe6;
  background-color: #fff;
  color: #606266;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 14px;
  font-weight: 500;
}

.ranking-tab:hover {
  color: #409eff;
  border-color: #c6e2ff;
}

.ranking-tab.active {
  background-color: #409eff;
  color: #fff;
  border-color: #409eff;
}

.ranking-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.ranking-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background-color: #f8f9fa;
  border-radius: 10px;
  transition: all 0.3s ease;
}

.ranking-item:hover {
  background-color: #e9ecef;
  transform: translateX(5px);
}

.ranking-number {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: linear-gradient(135deg, #409eff, #66b1ff);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 14px;
  flex-shrink: 0;
}

.ranking-item:first-child .ranking-number {
  background: linear-gradient(135deg, #f56c6c, #f78989);
}

.ranking-item:nth-child(2) .ranking-number {
  background: linear-gradient(135deg, #e6a23c, #ebb563);
}

.ranking-item:nth-child(3) .ranking-number {
  background: linear-gradient(135deg, #67c23a, #85ce61);
}

.ranking-content {
  flex: 1;
  min-width: 0;
}

.ranking-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 5px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.ranking-stats {
  display: flex;
  align-items: center;
  gap: 15px;
  font-size: 14px;
  color: #666;
}

.ranking-date {
  color: #999;
  font-size: 12px;
}

.ranking-progress {
  width: 100px;
  height: 6px;
  background-color: #e4e7ed;
  border-radius: 3px;
  overflow: hidden;
  flex-shrink: 0;
}

.progress-bar {
  height: 100%;
  border-radius: 3px;
  transition: width 0.3s ease;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .blog-stats-container {
    padding: 20px;
  }

  .stats-header {
    flex-direction: column;
    gap: 15px;
    align-items: stretch;
  }

  .overview-stats {
    grid-template-columns: repeat(2, 1fr);
    gap: 15px;
  }

  .stat-card {
    padding: 15px;
  }

  .stat-number {
    font-size: 24px;
  }

  .chart-header {
    flex-direction: column;
    gap: 15px;
    align-items: stretch;
  }

  .chart-tabs {
    justify-content: center;
  }

  .trend-chart,
  .ranking-chart {
    padding: 20px;
  }

  .chart-legend {
    gap: 20px;
  }

  .ranking-item {
    padding: 12px;
  }

  .ranking-progress {
    width: 80px;
  }
}

@media (max-width: 480px) {
  .overview-stats {
    grid-template-columns: 1fr;
  }

  .stat-card {
    flex-direction: column;
    text-align: center;
    gap: 10px;
  }

  .chart-grid {
    padding: 10px 0;
  }

  .bar-container {
    height: 150px;
  }

  .ranking-stats {
    flex-direction: column;
    align-items: flex-start;
    gap: 5px;
  }
}
</style>
