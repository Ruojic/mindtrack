<template>
  <div class="patients-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>患者管理</span>
          <el-button type="primary" @click="showDialog()">
            <el-icon><Plus /></el-icon>
            添加患者
          </el-button>
        </div>
      </template>
      
      <el-table :data="patients" v-loading="loading">
        <el-table-column prop="name" label="姓名" />
        <el-table-column prop="diagnosis" label="诊断类型" />
        <el-table-column prop="gender" label="性别">
          <template #default="{ row }">
            {{ row.gender === 1 ? '男' : row.gender === 2 ? '女' : '未知' }}
          </template>
        </el-table-column>
        <el-table-column prop="birthDate" label="出生日期" />
        <el-table-column prop="notes" label="备注" show-overflow-tooltip />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button text type="primary" @click="selectPatient(row)">选择</el-button>
            <el-button text type="primary" @click="showDialog(row)">编辑</el-button>
            <el-button text type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑患者' : '添加患者'" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="诊断类型" prop="diagnosis">
          <el-input v-model="form.diagnosis" placeholder="如：抑郁症、双相情感障碍等" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio :value="1">男</el-radio>
            <el-radio :value="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="出生日期" prop="birthDate">
          <el-date-picker v-model="form.birthDate" type="date" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注" prop="notes">
          <el-input v-model="form.notes" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPatients, createPatient, updatePatient, deletePatient } from '../api'

const loading = ref(false)
const submitting = ref(false)
const patients = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const formRef = ref(null)

const form = reactive({
  name: '',
  diagnosis: '',
  gender: 1,
  birthDate: null,
  notes: ''
})

const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
}

const loadPatients = async () => {
  loading.value = true
  try {
    patients.value = await getPatients()
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const showDialog = (row = null) => {
  isEdit.value = !!row
  editId.value = row?.id || null
  
  if (row) {
    form.name = row.name
    form.diagnosis = row.diagnosis
    form.gender = row.gender || 1
    form.birthDate = row.birthDate
    form.notes = row.notes
  } else {
    form.name = ''
    form.diagnosis = ''
    form.gender = 1
    form.birthDate = null
    form.notes = ''
  }
  
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitting.value = true
  try {
    if (isEdit.value) {
      await updatePatient(editId.value, form)
      ElMessage.success('更新成功')
    } else {
      await createPatient(form)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadPatients()
  } catch (e) {
    console.error(e)
  } finally {
    submitting.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定删除该患者吗？', '提示', { type: 'warning' })
  try {
    await deletePatient(row.id)
    ElMessage.success('删除成功')
    loadPatients()
  } catch (e) {
    console.error(e)
  }
}

const selectPatient = (row) => {
  localStorage.setItem('currentPatientId', row.id)
  localStorage.setItem('currentPatientName', row.name)
  ElMessage.success(`已选择患者：${row.name}`)
}

onMounted(() => {
  loadPatients()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
