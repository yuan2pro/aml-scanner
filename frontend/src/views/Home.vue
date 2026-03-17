<template>
  <div class="home">
    <el-row :gutter="20">
      <el-col :xs="24" :sm="24" :md="12">
        <el-card class="box-card">
          <template #header>
            <div class="card-header">
              <el-icon><Search /></el-icon>
              <span>{{ $t('home.title') }}</span>
            </div>
          </template>
          <el-form :model="scanForm" label-width="100px">
            <el-form-item :label="$t('home.name')">
              <el-input 
                v-model="scanForm.keyword" 
                :placeholder="$t('home.name') + '/' + $t('home.nameEn') + '/' + $t('home.idNumber')"
                clearable
                @keyup.enter="handleScan"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleScan" :loading="scanning" :disabled="!scanForm.keyword">
                <el-icon><Search /></el-icon>
                {{ $t('home.scan') }}
              </el-button>
              <el-button @click="resetForm">
                <el-icon><Refresh /></el-icon>
                {{ $t('common.cancel') }}
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      
      <el-col :xs="24" :sm="24" :md="12">
        <el-card class="box-card">
          <template #header>
            <div class="card-header">
              <el-icon><DataAnalysis /></el-icon>
              <span>{{ $t('home.stats') }}</span>
            </div>
          </template>
          <div class="stats">
            <el-statistic :title="$t('home.totalEntries')" :value="stats.totalEntries" />
            <el-divider />
            <p>{{ $t('home.lastUpdate') }}：{{ lastUpdateTime }}</p>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 扫描结果 -->
    <el-card v-if="scanResult" class="result-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <el-icon><Warning /></el-icon>
          <span>{{ $t('home.result') }}</span>
          <el-tag :type="scanResult.hit ? 'danger' : 'success'">
            {{ scanResult.hit ? $t('home.hit') : $t('home.noHit') }}
          </el-tag>
        </div>
      </template>
      
      <el-alert
        v-if="scanResult.hit"
        :title="$t('home.warning')"
        type="warning"
        :closable="false"
        show-icon
        style="margin-bottom: 20px;"
      />
      
      <el-alert
        v-else
        :title="$t('home.noMatch')"
        type="success"
        :closable="false"
        show-icon
        style="margin-bottom: 20px;"
      />
      
      <div v-if="scanResult.matches && scanResult.matches.length > 0">
        <el-table :data="paginatedMatches" stripe @row-click="showDetail">
          <el-table-column prop="blacklistName" :label="$t('home.matchName')" min-width="150">
            <template #default="{ row }">
              <span v-html="formatMatchName(row)"></span>
            </template>
          </el-table-column>
          <el-table-column prop="score" :label="$t('home.matchScore')" width="150">
            <template #default="{ row }">
              <el-progress :percentage="Math.round(row.score)" :color="getScoreColor(row.score)" :format="() => Math.round(row.score) + '%'" />
            </template>
          </el-table-column>
          <el-table-column prop="matchType" :label="$t('home.matchType')" width="120" />
          <el-table-column prop="riskLevel" :label="$t('home.riskLevel')" width="100">
            <template #default="{ row }">
              <el-tag :type="getRiskType(row.riskLevel)" size="small">
                {{ getRiskLabel(row.riskLevel) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="remark" :label="$t('home.remark')" show-overflow-tooltip />
        </el-table>
        
        <!-- 分页 -->
        <div class="pagination-container" style="margin-top: 15px;">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[5, 10, 20, 50]"
            :total="scanResult.matches.length"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </div>
      
      <!-- 详情弹窗 -->
      <el-dialog v-model="detailVisible" :title="$t('blacklist.detail')" width="500px">
        <el-descriptions :column="1" border v-if="selectedMatch">
          <el-descriptions-item :label="$t('home.name')">{{ selectedMatch.blacklistName }}</el-descriptions-item>
          <el-descriptions-item :label="$t('home.matchScore')">
            <el-tag :type="getScoreColor(selectedMatch.score)" size="small">
              {{ selectedMatch.score.toFixed(1) }}%
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item :label="$t('home.matchType')">{{ selectedMatch.matchType }}</el-descriptions-item>
          <el-descriptions-item :label="$t('home.riskLevel')">
            <el-tag :type="getRiskType(selectedMatch.riskLevel)" size="small">
              {{ getRiskLabel(selectedMatch.riskLevel) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item :label="$t('home.matchedField')">{{ selectedMatch.matchedField }}</el-descriptions-item>
          <el-descriptions-item :label="$t('home.highlight')" v-if="selectedMatch.highlight">
            <span v-html="formatMatchName(selectedMatch)"></span>
          </el-descriptions-item>
          <el-descriptions-item :label="$t('home.remark')" v-if="selectedMatch.remark">{{ selectedMatch.remark }}</el-descriptions-item>
        </el-descriptions>
        <template #footer>
          <el-button @click="detailVisible = false">{{ $t('common.close') }}</el-button>
        </template>
      </el-dialog>
      
      <p style="margin-top: 10px; color: #999; text-align: right;">
        {{ $t('home.scanTime') }}：{{ scanResult.scanTimeMs }}ms
      </p>
    </el-card>
  </div>
</template>

<script>
import { Search, Refresh } from '@element-plus/icons-vue'
import api from '../api'

export default {
  name: 'Home',
  components: {
    Search,
    Refresh
  },
  data() {
    return {
      scanForm: {
        keyword: '',
        threshold: 0.6
      },
      scanning: false,
      scanResult: null,
      currentPage: 1,
      pageSize: 10,
      detailVisible: false,
      selectedMatch: null,
      stats: {
        totalEntries: 0
      },
      lastUpdateTime: ''
    }
  },
  computed: {
    paginatedMatches() {
      if (!this.scanResult || !this.scanResult.matches) return []
      const start = (this.currentPage - 1) * this.pageSize
      const end = start + this.pageSize
      return this.scanResult.matches.slice(start, end)
    }
  },
  mounted() {
    this.loadStats()
  },
  methods: {
    async loadStats() {
      try {
        const res = await api.getStats()
        this.stats = res.data
        this.lastUpdateTime = new Date().toLocaleString()
      } catch (error) {
        console.error('Failed to load stats', error)
      }
    },
    
    async handleScan() {
      if (!this.scanForm.keyword) {
        this.$message.warning(this.$t('validation.nameRequired'))
        return
      }
      
      this.scanning = true
      try {
        // 将关键词同时赋值给 name、nameEn 和 idNumber 进行扫描
        const scanData = {
          name: this.scanForm.keyword,
          nameEn: this.scanForm.keyword,
          idNumber: this.scanForm.keyword,
          threshold: this.scanForm.threshold
        }
        const res = await api.scan(scanData)
        this.scanResult = res.data
      } catch (error) {
        this.$message.error('扫描失败：' + error.message)
      } finally {
        this.scanning = false
      }
    },
    
    resetForm() {
      this.scanForm.keyword = ''
      this.scanResult = null
      this.currentPage = 1
    },
    
    handleSizeChange(val) {
      this.pageSize = val
      this.currentPage = 1
    },
    
    handleCurrentChange(val) {
      this.currentPage = val
    },
    
    showDetail(row) {
      this.selectedMatch = row
      this.detailVisible = true
    },
    
    getScoreColor(score) {
      if (score >= 90) return '#f56c6c'
      if (score >= 75) return '#e6a23c'
      return '#67c23a'
    },
    
    getRiskType(level) {
      if (level >= 3) return 'danger'
      if (level === 2) return 'warning'
      return 'info'
    },
    
    getRiskLabel(level) {
      if (level >= 3) return '高风险'
      if (level === 2) return '中风险'
      return '低风险'
    },
    
    highlightText(text) {
      // 将后端返回的 *text* 格式转换为高亮 HTML
      if (!text) return ''
      return text.replace(/\*(.*?)\*/g, '<mark style="background-color: #fff566; padding: 2px 4px; border-radius: 2px;">$1</mark>')
    },
    
    formatMatchName(row) {
      // 优先显示高亮文本，然后依次尝试其他字段
      let text = row.highlight || row.blacklistName || row.nameEn || ''
      
      // 如果都没有，尝试组合显示
      if (!text && row.name) {
        text = row.name
      }
      
      // 如果还是空，显示占位符
      if (!text) {
        text = '<span style="color: #999;">(无名称)</span>'
      }
      
      return this.highlightText(text)
    }
  }
}
</script>

<style scoped>
.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
}

.stats {
  text-align: center;
  padding: 20px;
}

.result-card {
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

/* 高亮文本样式 */
:deep(mark) {
  background-color: #fff566;
  padding: 2px 4px;
  border-radius: 2px;
  font-weight: 600;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
}

/* 桌面端卡片高度对齐 */
.box-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.box-card :deep(.el-card__body) {
  flex: 1;
}

/* 移动端适配 */
@media screen and (max-width: 768px) {
  .pagination-container {
    justify-content: center;
  }
  
  :deep(.el-pagination) {
    flex-wrap: wrap;
  }
  
  :deep(.el-card__header) {
    padding: 10px 15px;
  }
  
  :deep(.el-card__body) {
    padding: 15px;
  }
  
  /* 表单移动端垂直布局 */
  :deep(.el-form-item) {
    margin-bottom: 15px;
  }
  
  :deep(.el-form-item__label) {
    width: 100% !important;
    text-align: center !important;
    margin-bottom: 8px !important;
    font-weight: 500;
  }
  
  :deep(.el-form-item__content) {
    margin-left: 0 !important;
    width: 100%;
    max-width: 400px;
    margin: 0 auto;
    display: block;
  }
  
  :deep(.el-input__inner) {
    font-size: 14px;
    height: 40px;
  }
  
  :deep(.el-button) {
    padding: 10px 15px;
    min-width: 120px;
  }
  
  :deep(.el-form .el-form-item) {
    display: flex;
    flex-direction: column;
    align-items: center;
  }
}

@media screen and (max-width: 576px) {
  :deep(.el-button) {
    width: 80%;
    max-width: 300px;
    margin: 5px auto;
    display: block;
  }
  
  :deep(.el-input__inner) {
    height: 40px;
  }
  
  :deep(.el-form .el-form-item) {
    margin-bottom: 12px;
  }
}
</style>
