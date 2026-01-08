<template>
  <div>
    <el-breadcrumb separator-icon="ArrowRight" style="margin: 16px">
      <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item>宿舍管理</el-breadcrumb-item>
      <el-breadcrumb-item>退宿管理</el-breadcrumb-item>
    </el-breadcrumb>
    <el-card style="margin: 15px; min-height: calc(100vh - 111px); border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.1);">
      <div style="text-align: center; padding: 40px;">
        <h2>批量退宿管理</h2>
        <p style="color: #606266; margin: 20px 0;">根据入学年份对学生进行批量退宿操作</p>
        
        <div style="max-width: 500px; margin: 40px auto; display: flex; flex-direction: column; align-items: center;">
          <el-select 
            v-model="admissionYear" 
            placeholder="请选择入学年份" 
            style="width: 200px; margin-bottom: 20px; margin-right: 10px;"
            clearable
          >
            <el-option
              v-for="year in getYearOptions()"
              :key="year"
              :label="year"
              :value="year">
            </el-option>
          </el-select>
          
          <el-select 
            v-model="college" 
            placeholder="请选择学院" 
            style="width: 200px; margin-bottom: 20px;"
            clearable
            multiple
            collapse-tags
            collapse-tags-tooltip
          >
            <el-option
              v-for="item in collegeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value">
            </el-option>
          </el-select>
          
          <el-button 
            type="danger" 
            size="large" 
            :loading="loading"
            @click="batchLeaveByYear"
            :disabled="!admissionYear"
          >
            <span v-if="!loading">批量退宿</span>
            <span v-else>处理中...</span>
          </el-button>
          
          <div style="margin-top: 30px; text-align: left; background-color: #f5f7fa; padding: 15px; border-radius: 8px; width: 100%;">
            <h4 style="margin-top: 0; color: #e6a23c;">注意事项：</h4>
            <ul style="padding-left: 20px; color: #606266;">
              <li>此操作将对指定入学年份的所有在校学生进行退宿处理</li>
              <li>退宿后学生将从宿舍中移除，相关床位信息将被清空</li>
              <li>操作不可撤销，请谨慎选择年份</li>
              <li>适用于学生毕业、退学等场景</li>
            </ul>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>
<script src="@/assets/js/BatchLeaveRoom.js"></script>

<style scoped>
ul {
  margin: 10px 0;
  line-height: 1.6;
}
</style>