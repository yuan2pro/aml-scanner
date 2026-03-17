<template>
  <div class="scan-page">
    <el-row :gutter="20">
      <el-col :xs="24" :sm="24" :md="16">
        <el-card>
          <template #header>
            <div class="scan-header">
              <span>名单扫描</span>
              <div class="scan-buttons">
                <el-button @click="downloadTemplate" size="small">
                  <el-icon><Download /></el-icon>
                  <span class="btn-text">下载模板</span>
                </el-button>
                <el-button type="success" @click="triggerImport" size="small">
                  <el-icon><Upload /></el-icon>
                  <span class="btn-text">Excel 导入</span>
                </el-button>
                <input
                  ref="importInput"
                  type="file"
                  accept=".xlsx,.xls"
                  style="display: none"
                  @change="handleImportScan"
                />
              </div>
            </div>
          </template>
          
          <el-form :model="scanForm" label-width="100px">
            <el-form-item label="姓名">
              <el-input v-model="scanForm.name" placeholder="支持中文、英文、拼音" clearable />
            </el-form-item>
            <el-form-item label="英文名">
              <el-input v-model="scanForm.nameEn" placeholder="English Name" clearable />
            </el-form-item>
            <el-form-item label="证件类型">
              <el-select v-model="scanForm.idType" placeholder="请选择" clearable>
                <el-option label="身份证" value="ID_CARD" />
                <el-option label="护照" value="PASSPORT" />
                <el-option label="军官证" value="MILITARY" />
                <el-option label="其他" value="OTHER" />
              </el-select>
            </el-form-item>
            <el-form-item label="证件号码">
              <el-input v-model="scanForm.idNumber" placeholder="请输入证件号码" clearable />
            </el-form-item>
            <el-form-item label="国家/地区">
              <el-input v-model="scanForm.country" placeholder="请输入国家或地区" clearable />
            </el-form-item>
            <el-form-item label="匹配阈值">
              <el-slider v-model="scanForm.threshold" :min="0.3" :max="0.95" :step="0.05" show-input />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" size="large" @click="handleScan" :loading="scanning">
                <el-icon><Search /></el-icon>
                开始扫描
              </el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      
      <el-col :xs="24" :sm="24" :md="8">
        <el-card>
          <template #header>
            <span>扫描说明</span>
          </template>
          <div class="help-text">
            <h4>📋 匹配规则</h4>
            <ul>
              <li>支持中文姓名精确匹配</li>
              <li>支持英文姓名匹配</li>
              <li>支持拼音匹配（含首字母）</li>
              <li>支持证件号码匹配</li>
              <li>模糊匹配算法计算相似度</li>
            </ul>
            
            <h4>⚡ 性能说明</h4>
            <ul>
              <li>基于 Lucene 全文检索</li>
              <li>实时更新索引</li>
              <li>毫秒级响应</li>
            </ul>
            
            <h4>🎯 匹配阈值</h4>
            <ul>
              <li>≥95%: 精确匹配</li>
              <li>≥85%: 高度相似</li>
              <li>≥75%: 中度相似</li>
              <li>≥60%: 低度相似</li>
            </ul>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 扫描结果 -->
    <el-card v-if="scanResult" style="margin-top: 20px;">
      <template #header>
        <div class="result-header">
          <span>扫描结果</span>
          <el-tag :type="scanResult.hit ? 'danger' : 'success'" size="large">
            {{ scanResult.hit ? '⚠️ 命中黑名单' : '✅ 未命中' }}
          </el-tag>
          <span>耗时：{{ scanResult.scanTimeMs }}ms</span>
        </div>
      </template>
      
      <el-alert
        v-if="scanResult.hit"
        title="发现匹配项！请人工核实以下名单，确认是否为同一人。"
        type="warning"
        :closable="false"
        show-icon
        style="margin-bottom: 20px;"
      />
      
      <el-alert
        v-else
        title="未发现匹配的黑名单记录"
        type="success"
        :closable="false"
        show-icon
        style="margin-bottom: 20px;"
      />
      
      <el-table 
        v-if="scanResult.matches && scanResult.matches.length > 0" 
        :data="scanResult.matches" 
        stripe
        border
      >
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="blacklistName" label="黑名单姓名" />
        <el-table-column label="匹配度" width="200">
          <template #default="{ row }">
            <div style="display: flex; align-items: center; gap: 10px;">
              <el-progress 
                :percentage="row.score" 
                :color="getScoreColor(row.score)"
                :format="p => p.toFixed(1) + '%'"
              />
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="matchType" label="匹配类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getMatchTypeTag(row.matchType)">
              {{ row.matchType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="riskLevel" label="风险等级" width="100">
          <template #default="{ row }">
            <el-tag :type="getRiskType(row.riskLevel)" effect="dark">
              {{ getRiskLabel(row.riskLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="matchedField" label="匹配字段" width="100" />
        <el-table-column prop="highlight" label="高亮显示" show-overflow-tooltip />
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
      </el-table>
    </el-card>
    
    <!-- 批量扫描结果 -->
    <el-card v-if="batchResults && batchResults.length > 0" style="margin-top: 20px;">
      <template #header>
        <div class="result-header">
          <span>批量扫描结果</span>
          <el-button @click="exportBatchResults" size="small" type="success">
            <el-icon><Download /></el-icon>
            导出结果
          </el-button>
        </div>
      </template>
      
      <el-table :data="batchResults" stripe border max-height="500">
        <el-table-column type="index" label="#" width="50" />
        <el-table-column label="输入数据" width="300">
          <template #default="{ row }">
            <div style="font-size: 12px;">
              <div v-if="row.input.name">姓名：{{ row.input.name }}</div>
              <div v-if="row.input.nameEn">英文名：{{ row.input.nameEn }}</div>
              <div v-if="row.input.idNumber">证件号：{{ row.input.idNumber }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="扫描结果" width="100">
          <template #default="{ row }">
            <el-tag :type="row.result?.hit ? 'danger' : 'success'">
              {{ row.result?.hit ? '命中' : '未命中' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="命中数量" width="100">
          <template #default="{ row }">
            {{ row.result?.matchCount || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="耗时" width="80">
          <template #default="{ row }">
            {{ row.result?.scanTimeMs || 0 }}ms
          </template>
        </el-table-column>
        <el-table-column label="详情" show-overflow-tooltip>
          <template #default="{ row }">
            <div v-if="row.result?.matches && row.result.matches.length > 0">
              <div v-for="(m, i) in row.result.matches" :key="i" style="font-size: 12px; margin: 5px 0;">
                <el-tag size="small" type="warning">{{ m.blacklistName }}</el-tag>
                <span style="margin-left: 5px;">{{ m.score.toFixed(1) }}%</span>
              </div>
            </div>
            <div v-else-if="row.error" style="color: #f56c6c;">{{ row.error }}</div>
            <div v-else style="color: #909399;">-</div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { Download, Upload } from '@element-plus/icons-vue'
import * as XLSX from 'xlsx'
import api from '../api'

export default {
  name: 'Scan',
  components: {
    Download,
    Upload
  },
  data() {
    return {
      scanForm: {
        name: '',
        nameEn: '',
        idType: '',
        idNumber: '',
        country: '',
        threshold: 0.6
      },
      scanning: false,
      scanResult: null,
      batchResults: []
    }
  },
  methods: {
    downloadTemplate() {
      const ws = XLSX.utils.json_to_sheet([
        {
          '姓名': '张三',
          '英文名': 'Zhang San',
          '证件类型': 'ID_CARD',
          '证件号码': '110101199001011234',
          '国家/地区': '中国'
        }
      ], { header: ['姓名', '英文名', '证件类型', '证件号码', '国家/地区'] })
      
      const wb = XLSX.utils.book_new()
      XLSX.utils.book_append_sheet(wb, ws, '扫描数据')
      
      const hints = [
        ['填写说明：'],
        ['1. 姓名为必填项'],
        ['2. 证件类型：ID_CARD(身份证)、PASSPORT(护照)、MILITARY(军官证)、OTHER(其他)'],
        ['3. 可以批量扫描多行数据']
      ]
      const hintsSheet = XLSX.utils.aoa_to_sheet(hints)
      XLSX.utils.book_append_sheet(wb, hintsSheet, '填写说明')
      
      XLSX.writeFile(wb, '批量扫描模板.xlsx')
    },
    
    triggerImport() {
      this.$refs.importInput.click()
    },
    
    async handleImportScan(event) {
      const file = event.target.files[0]
      if (!file) return
      
      const reader = new FileReader()
      reader.onload = async (e) => {
        try {
          const data = new Uint8Array(e.target.result)
          const workbook = XLSX.read(data, { type: 'array' })
          const sheetName = workbook.SheetNames[0]
          const worksheet = workbook.Sheets[sheetName]
          const jsonData = XLSX.utils.sheet_to_json(worksheet)
          
          if (jsonData.length === 0) {
            this.$message.warning('Excel 文件为空')
            return
          }
          
          const scanData = jsonData.map(row => ({
            name: row['姓名'] || '',
            nameEn: row['英文名'] || '',
            idType: row['证件类型'] || '',
            idNumber: row['证件号码'] || '',
            country: row['国家/地区'] || '',
            threshold: 0.6
          })).filter(item => item.name || item.nameEn || item.idNumber)
          
          if (scanData.length === 0) {
            this.$message.warning('没有有效的扫描数据')
            return
          }
          
          const confirmResult = await this.$confirm(
            `共解析到 ${scanData.length} 条数据，确认开始批量扫描？`,
            '扫描确认',
            {
              confirmButtonText: '确定',
              cancelButtonText: '取消',
              type: 'warning'
            }
          )
          
          if (confirmResult) {
            await this.batchScan(scanData)
          }
        } catch (error) {
          this.$message.error('导入失败：' + error.message)
        } finally {
          event.target.value = ''
        }
      }
      reader.readAsArrayBuffer(file)
    },
    
    async batchScan(data) {
      const loading = this.$loading({
        lock: true,
        text: `正在批量扫描 (${data.length}条)...`,
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })
      
      try {
        const results = []
        for (const item of data) {
          try {
            const res = await api.scan(item)
            results.push({
              input: item,
              result: res.data
            })
          } catch (error) {
            results.push({
              input: item,
              error: error.message
            })
          }
        }
        
        this.batchResults = results
        this.scanResult = null
        
        const hitCount = results.filter(r => r.result?.hit).length
        this.$message.success(`扫描完成！共 ${results.length} 条，命中 ${hitCount} 条`)
      } catch (error) {
        this.$message.error('批量扫描失败：' + error.message)
      } finally {
        loading.close()
      }
    },
    
    async handleScan() {
      if (!this.scanForm.name && !this.scanForm.nameEn && !this.scanForm.idNumber) {
        this.$message.warning('请至少输入姓名、英文名或证件号码')
        return
      }
      
      this.scanning = true
      try {
        const res = await api.scan(this.scanForm)
        this.scanResult = res.data
        
        if (this.scanResult.hit) {
          this.$notify({
            title: '警告',
            message: `发现 ${this.scanResult.matchCount} 个匹配项！`,
            type: 'warning',
            duration: 5000
          })
        }
      } catch (error) {
        this.$message.error('扫描失败：' + error.message)
      } finally {
        this.scanning = false
      }
    },
    
    handleReset() {
      this.scanForm = {
        name: '',
        nameEn: '',
        idType: '',
        idNumber: '',
        country: '',
        threshold: 0.6
      }
      this.scanResult = null
      this.batchResults = []
    },
    
    exportBatchResults() {
      const exportData = this.batchResults.map((r, i) => ({
        '序号': i + 1,
        '姓名': r.input.name || '',
        '英文名': r.input.nameEn || '',
        '证件号': r.input.idNumber || '',
        '结果': r.result?.hit ? '命中' : '未命中',
        '命中数量': r.result?.matchCount || 0,
        '耗时 (ms)': r.result?.scanTimeMs || 0,
        '详情': r.result?.matches?.map(m => `${m.blacklistName}(${m.score.toFixed(1)}%)`).join('; ') || ''
      }))
      
      const ws = XLSX.utils.json_to_sheet(exportData)
      const wb = XLSX.utils.book_new()
      XLSX.utils.book_append_sheet(wb, ws, '扫描结果')
      XLSX.writeFile(wb, '批量扫描结果.xlsx')
    },
    
    getScoreColor(score) {
      if (score >= 90) return '#f56c6c'
      if (score >= 75) return '#e6a23c'
      return '#67c23a'
    },
    
    getMatchTypeTag(type) {
      if (type.includes('精确')) return 'danger'
      if (type.includes('高度')) return 'warning'
      return 'info'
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
    }
  }
}
</script>

<style scoped>
.help-text h4 {
  margin: 15px 0 10px;
  color: #303133;
}

.help-text ul {
  padding-left: 20px;
  color: #606266;
  line-height: 1.8;
}

.result-header {
  display: flex;
  align-items: center;
  gap: 15px;
  justify-content: space-between;
}

.scan-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.scan-buttons {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.btn-text {
  display: inline;
}

/* 桌面端卡片高度对齐 */
:deep(.el-card) {
  height: 100%;
  display: flex;
  flex-direction: column;
}

:deep(.el-card__body) {
  flex: 1;
}

/* 移动端适配 */
@media screen and (max-width: 768px) {
  .scan-header {
    flex-direction: column;
    align-items: stretch;
  }
  
  .scan-buttons {
    justify-content: center;
  }
  
  .btn-text {
    display: inline;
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
  
  :deep(.el-table) {
    font-size: 12px;
  }
  
  :deep(.el-table th) {
    padding: 8px 5px;
  }
  
  :deep(.el-table td) {
    padding: 8px 5px;
  }
  
  :deep(.el-form .el-form-item) {
    display: flex;
    flex-direction: column;
    align-items: center;
  }
  
  :deep(.el-button) {
    min-width: 120px;
  }
}

@media screen and (max-width: 576px) {
  .btn-text {
    display: inline;
    font-size: 12px;
  }
  
  :deep(.el-button) {
    padding: 8px 12px;
    width: auto;
    min-width: 100px;
    margin: 5px;
    display: inline-flex;
    align-items: center;
    gap: 4px;
  }
  
  :deep(.el-table) {
    font-size: 11px;
  }
  
  :deep(.el-slider) {
    margin-right: 0;
    padding: 10px 0;
    width: 100%;
    max-width: 400px;
  }
  
  :deep(.el-form .el-form-item) {
    margin-bottom: 12px;
  }
}
</style>
