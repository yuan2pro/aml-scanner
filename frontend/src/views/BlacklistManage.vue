<template>
  <div class="blacklist-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>黑名单管理</span>
          <div class="header-actions">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索姓名、拼音、证件号..."
              clearable
              @input="filterData"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-button @click="downloadTemplate">
              <el-icon><Download /></el-icon>
              下载模板
            </el-button>
            <el-button type="success" @click="triggerImport">
              <el-icon><Upload /></el-icon>
              导入 Excel
            </el-button>
            <el-button type="primary" @click="openDialog()">
              <el-icon><Plus /></el-icon>
              添加黑名单
            </el-button>
            <input
              ref="importInput"
              type="file"
              accept=".xlsx,.xls"
              style="display: none"
              @change="handleImport"
            />
          </div>
        </div>
      </template>
      
      <!-- 桌面端表格视图 -->
      <el-table :data="paginatedData" v-loading="loading" stripe style="width: 100%" class="desktop-table">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="name" label="姓名" min-width="100" />
        <el-table-column prop="nameEn" label="英文名" min-width="100" show-overflow-tooltip />
        <el-table-column prop="namePinyin" label="拼音" min-width="120" show-overflow-tooltip />
        <el-table-column prop="idNumber" label="证件号码" min-width="160" show-overflow-tooltip />
        <el-table-column prop="riskLevel" label="风险等级" width="90">
          <template #default="{ row }">
            <el-tag :type="getRiskType(row.riskLevel)" size="small">
              {{ getRiskLabel(row.riskLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.active ? 'success' : 'info'" size="small">
              {{ row.active ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="快捷操作" width="100">
          <template #default="{ row }">
            <el-switch
              v-model="row.active"
              :active-value="true"
              :inactive-value="false"
              @change="toggleStatus(row)"
              inline-prompt
              active-text="启用"
              inactive-text="禁用"
              style="--el-switch-on-color: #13ce66; --el-switch-off-color: #909399"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 移动端卡片视图 -->
      <div class="mobile-cards" v-if="isMobile">
        <el-card v-for="item in paginatedData" :key="item.id" class="mobile-card" shadow="hover">
          <div class="card-row">
            <span class="card-label">ID:</span>
            <span class="card-value">{{ item.id }}</span>
          </div>
          <div class="card-row" v-if="item.name">
            <span class="card-label">姓名:</span>
            <span class="card-value">{{ item.name }}</span>
          </div>
          <div class="card-row" v-if="item.nameEn">
            <span class="card-label">英文名:</span>
            <span class="card-value">{{ item.nameEn }}</span>
          </div>
          <div class="card-row">
            <span class="card-label">证件号:</span>
            <span class="card-value">{{ item.idNumber }}</span>
          </div>
          <div class="card-row">
            <span class="card-label">风险等级:</span>
            <el-tag :type="getRiskType(item.riskLevel)" size="small">
              {{ getRiskLabel(item.riskLevel) }}
            </el-tag>
          </div>
          <div class="card-row">
            <span class="card-label">状态:</span>
            <el-tag :type="item.active ? 'success' : 'info'" size="small">
              {{ item.active ? '启用' : '禁用' }}
            </el-tag>
          </div>
          <div class="card-actions">
            <el-button size="small" @click="openDialog(item)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(item)">删除</el-button>
            <el-switch
              v-model="item.active"
              :active-value="true"
              :inactive-value="false"
              @change="toggleStatus(item)"
              inline-prompt
              active-text="启用"
              inactive-text="禁用"
              style="margin-left: 10px;"
            />
          </div>
        </el-card>
      </div>
      
      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="filteredData.length"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 添加/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑黑名单' : '添加黑名单'" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名（必填）" />
        </el-form-item>
        <el-form-item label="英文名" prop="nameEn">
          <el-input v-model="form.nameEn" placeholder="请输入英文名" />
        </el-form-item>
        <el-form-item label="证件类型">
          <el-select v-model="form.idType" placeholder="请选择">
            <el-option label="身份证" value="ID_CARD" />
            <el-option label="护照" value="PASSPORT" />
            <el-option label="军官证" value="MILITARY" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="证件号码">
          <el-input v-model="form.idNumber" placeholder="请输入证件号码" />
        </el-form-item>
        <el-form-item label="国家/地区">
          <el-input v-model="form.country" placeholder="请输入国家或地区" />
        </el-form-item>
        <el-form-item label="风险等级">
          <el-rate v-model="form.riskLevel" :max="3" :colors="['#67c23a', '#e6a23c', '#f56c6c']" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注信息" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.active" active-text="启用" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { Search, Download, Upload } from '@element-plus/icons-vue'
import * as XLSX from 'xlsx'
import api from '../api'

export default {
  name: 'BlacklistManage',
  components: {
    Search,
    Download,
    Upload
  },
  data() {
    return {
      blacklist: [],
      filteredData: [],
      searchKeyword: '',
      currentPage: 1,
      pageSize: 10,
      isMobile: false,
      loading: false,
      dialogVisible: false,
      isEdit: false,
      submitting: false,
      importInput: null,
      form: {
        id: null,
        name: '',
        nameEn: '',
        idType: '',
        idNumber: '',
        country: '',
        riskLevel: 1,
        remark: '',
        active: true
      },
      rules: {
        name: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
      }
    }
  },
  computed: {
    paginatedData() {
      const start = (this.currentPage - 1) * this.pageSize
      const end = start + this.pageSize
      return this.filteredData.slice(start, end)
    }
  },
  mounted() {
    this.checkMobile()
    this.loadBlacklist()
    window.addEventListener('resize', this.checkMobile)
  },
  beforeUnmount() {
    window.removeEventListener('resize', this.checkMobile)
  },
  methods: {
    checkMobile() {
      this.isMobile = window.innerWidth <= 768
    },
    
    filterData() {
      if (!this.searchKeyword) {
        this.filteredData = [...this.blacklist]
      } else {
        const keyword = this.searchKeyword.toLowerCase()
        this.filteredData = this.blacklist.filter(item => 
          item.name?.toLowerCase().includes(keyword) ||
          item.namePinyin?.toLowerCase().includes(keyword) ||
          item.nameEn?.toLowerCase().includes(keyword) ||
          item.idNumber?.toLowerCase().includes(keyword)
        )
      }
    },
    async loadBlacklist() {
      this.loading = true
      try {
        const res = await api.getBlacklist()
        this.blacklist = res.data
        this.filteredData = [...this.blacklist]
        this.searchKeyword = ''
        this.currentPage = 1
      } catch (error) {
        this.$message.error('加载失败：' + error.message)
      } finally {
        this.loading = false
      }
    },
    
    downloadTemplate() {
      const ws = XLSX.utils.json_to_sheet([
        {
          '姓名': '张三',
          '英文名': 'Zhang San',
          '证件类型': 'ID_CARD',
          '证件号码': '110101199001011234',
          '国家/地区': '中国',
          '风险等级': 3,
          '备注': '涉嫌洗钱案件',
          '状态': '启用'
        }
      ], { header: ['姓名', '英文名', '证件类型', '证件号码', '国家/地区', '风险等级', '备注', '状态'] })
      
      const wb = XLSX.utils.book_new()
      XLSX.utils.book_append_sheet(wb, ws, '模板')
      
      const hints = [
        ['填写说明：'],
        ['1. 姓名为必填项'],
        ['2. 证件类型：ID_CARD(身份证)、PASSPORT(护照)、MILITARY(军官证)、OTHER(其他)'],
        ['3. 风险等级：1(低风险)、2(中风险)、3(高风险)'],
        ['4. 状态：启用/禁用'],
        ['5. 风险等级为数字，其他为文本']
      ]
      const hintsSheet = XLSX.utils.aoa_to_sheet(hints)
      XLSX.utils.book_append_sheet(wb, hintsSheet, '填写说明')
      
      XLSX.writeFile(wb, '黑名单导入模板.xlsx')
    },
    
    triggerImport() {
      this.$refs.importInput.click()
    },
    
    async handleImport(event) {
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
          
          const importData = jsonData.map(row => ({
            name: row['姓名'] || '',
            nameEn: row['英文名'] || '',
            idType: this.mapIdType(row['证件类型']),
            idNumber: row['证件号码'] || '',
            country: row['国家/地区'] || '',
            riskLevel: parseInt(row['风险等级']) || 1,
            remark: row['备注'] || '',
            active: row['状态'] === '启用'
          })).filter(item => item.name)
          
          if (importData.length === 0) {
            this.$message.warning('没有有效的数据')
            return
          }
          
          const confirmResult = await this.$confirm(
            `共解析到 ${importData.length} 条数据，确认导入？`,
            '导入确认',
            {
              confirmButtonText: '确定',
              cancelButtonText: '取消',
              type: 'warning'
            }
          )
          
          if (confirmResult) {
            await this.batchImport(importData)
          }
        } catch (error) {
          this.$message.error('导入失败：' + error.message)
        } finally {
          event.target.value = ''
        }
      }
      reader.readAsArrayBuffer(file)
    },
    
    mapIdType(type) {
      if (!type) return 'OTHER'
      const typeMap = {
        '身份证': 'ID_CARD',
        '护照': 'PASSPORT',
        '军官证': 'MILITARY',
        '其他': 'OTHER',
        'ID_CARD': 'ID_CARD',
        'PASSPORT': 'PASSPORT',
        'MILITARY': 'MILITARY',
        'OTHER': 'OTHER'
      }
      return typeMap[type] || 'OTHER'
    },
    
    async batchImport(data) {
      const loading = this.$loading({
        lock: true,
        text: `正在导入 (${data.length}条)...`,
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })
      
      try {
        let success = 0
        let failed = 0
        
        for (const item of data) {
          try {
            await api.addBlacklist(item)
            success++
          } catch (error) {
            failed++
            console.error('导入失败:', item, error)
          }
        }
        
        this.$message.success(`导入完成！成功：${success}条，失败：${failed}条`)
        this.loadBlacklist()
      } catch (error) {
        this.$message.error('批量导入失败：' + error.message)
      } finally {
        loading.close()
      }
    },
    
    handleSizeChange(val) {
      this.pageSize = val
      this.currentPage = 1
    },
    
    handleCurrentChange(val) {
      this.currentPage = val
    },
    
    openDialog(row = null) {
      this.isEdit = !!row
      if (row) {
        this.form = {
          id: row.id,
          name: row.name || '',
          nameEn: row.nameEn || '',
          idType: row.idType || '',
          idNumber: row.idNumber || '',
          country: row.country || '',
          riskLevel: row.riskLevel || 1,
          remark: row.remark || '',
          active: row.active !== undefined ? row.active : true
        }
      } else {
        this.form = {
          id: null,
          name: '',
          nameEn: '',
          idType: '',
          idNumber: '',
          country: '',
          riskLevel: 1,
          remark: '',
          active: true
        }
      }
      this.dialogVisible = true
    },
    
    async toggleStatus(row) {
      try {
        const updateData = { ...row, active: row.active }
        await api.updateBlacklist(row.id, updateData)
        this.$message.success(row.active ? '已启用' : '已禁用')
        this.loadBlacklist()
      } catch (error) {
        this.$message.error('操作失败：' + error.message)
        row.active = !row.active
      }
    },
    
    async handleDelete(row) {
      try {
        await this.$confirm(`确定要删除黑名单 "${row.name}" 吗？此操作不可恢复！`, '警告', {
          type: 'warning',
          confirmButtonText: '确定删除',
          cancelButtonText: '取消',
          confirmButtonClass: 'el-button--danger'
        })
        
        await api.deleteBlacklist(row.id)
        this.$message.success('删除成功')
        this.loadBlacklist()
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败：' + error.message)
        }
      }
    },
    
    async handleSubmit() {
      try {
        await this.$refs.formRef.validate()
        this.submitting = true
        
        if (this.isEdit) {
          await api.updateBlacklist(this.form.id, this.form)
          this.$message.success('更新成功')
        } else {
          await api.addBlacklist(this.form)
          this.$message.success('添加成功')
        }
        
        this.dialogVisible = false
        this.loadBlacklist()
      } catch (error) {
        if (error.message !== 'validate fail') {
          this.$message.error('操作失败：' + error.message)
        }
      } finally {
        this.submitting = false
      }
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
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.header-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.header-actions .el-input {
  flex: 1;
  min-width: 200px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 移动端卡片样式 */
.mobile-cards {
  display: none;
}

.mobile-card {
  margin-bottom: 15px;
}

.mobile-card .card-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}

.mobile-card .card-row:last-child {
  border-bottom: none;
}

.mobile-card .card-label {
  font-weight: bold;
  color: #606266;
  margin-right: 10px;
  min-width: 70px;
}

.mobile-card .card-value {
  flex: 1;
  text-align: right;
  word-break: break-all;
}

.mobile-card .card-actions {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 8px;
  padding-top: 10px;
  margin-top: 10px;
  border-top: 1px solid #f0f0f0;
}

/* 移动端适配 */
@media screen and (max-width: 768px) {
  /* 隐藏桌面表格 */
  .desktop-table {
    display: none !important;
  }
  
  /* 显示卡片视图 */
  .mobile-cards {
    display: block;
  }
  
  .card-header {
    flex-direction: column;
    align-items: stretch;
    gap: 15px;
  }
  
  .card-header > span {
    font-size: 18px;
    font-weight: bold;
  }
  
  .card-header > div {
    justify-content: space-between;
    width: 100%;
  }
  
  .card-header .el-input {
    flex: 1;
    min-width: 150px;
  }
  
  .pagination-container {
    justify-content: center;
    overflow-x: auto;
  }
  
  :deep(.el-pagination) {
    flex-wrap: wrap;
    justify-content: center;
  }
  
  :deep(.el-pagination button),
  :deep(.el-pagination span) {
    font-size: 12px;
  }
  
  :deep(.el-dialog) {
    width: 95% !important;
    max-width: 95% !important;
    margin: 10px auto !important;
  }
  
  :deep(.el-dialog__body) {
    padding: 15px 10px;
    max-height: 60vh;
    overflow-y: auto;
  }
  
  :deep(.el-form-item__label) {
    font-size: 13px;
  }
  
  :deep(.el-input__inner),
  :deep(.el-textarea__inner) {
    font-size: 13px;
  }
  
  :deep(.el-form-item) {
    margin-bottom: 15px;
  }
}

@media screen and (max-width: 576px) {
  .card-header > span {
    font-size: 16px;
  }
  
  .mobile-card .card-label {
    min-width: 60px;
    font-size: 12px;
  }
  
  .mobile-card .card-value {
    font-size: 13px;
  }
  
  .mobile-card .card-actions {
    flex-wrap: wrap;
  }
  
  :deep(.el-pagination) {
    font-size: 11px;
  }
}
</style>
