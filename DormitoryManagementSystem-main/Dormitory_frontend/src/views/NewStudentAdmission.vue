<template>
  <div>
    <el-breadcrumb separator-icon="ArrowRight" style="margin: 16px">
      <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item>宿舍管理</el-breadcrumb-item>
      <el-breadcrumb-item>新生入住</el-breadcrumb-item>
    </el-breadcrumb>
    <el-card style="margin: 15px; min-height: calc(100vh - 111px); border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.1);">
      <div style="text-align: center; padding: 40px;">
        <h2>新生入住床位分配</h2>
        <p style="color: #606266; margin: 20px 0;">选择学院查看学生，然后选择楼栋为对应性别的学生分配床位</p>
        
        <div style="max-width: 600px; margin: 40px auto; display: flex; flex-direction: column; align-items: center; gap: 20px;">
          <!-- 选择学院 -->
          <el-select 
            v-model="college" 
            placeholder="请选择学院" 
            style="width: 300px;"
            clearable
            filterable
            @change="loadStudents"
          >
            <el-option
              v-for="college in colleges"
              :key="college"
              :label="college"
              :value="college">
            </el-option>
          </el-select>
          
          <!-- 选择入学年份 -->
          <el-select 
            v-model="admissionYear" 
            placeholder="请选择入学年份" 
            style="width: 300px;"
            clearable
            @change="loadStudents"
          >
            <el-option
              v-for="year in getYearOptions()"
              :key="year"
              :label="year"
              :value="year">
            </el-option>
          </el-select>
          
          <!-- 加载学生信息 -->
          <div v-if="college && admissionYear" style="width: 100%; margin-top: 20px;">
            <h3>学生列表（{{ college }} - {{ admissionYear }}级）</h3>
            <el-table :data="students" style="width: 100%; margin-top: 10px;" max-height="300">
              <el-table-column prop="username" label="学号" width="120"></el-table-column>
              <el-table-column prop="name" label="姓名" width="120"></el-table-column>
              <el-table-column prop="gender" label="性别" width="80">
                <template #default="scope">
                  <el-tag :type="scope.row.gender === '男' ? 'primary' : 'danger'">
                    {{ scope.row.gender }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="college" label="学院" width="150"></el-table-column>
            </el-table>
            <p style="margin-top: 10px; color: #909399;">共 {{ students.length }} 名学生</p>
          </div>
          
          <!-- 选择楼栋 -->
          <el-select 
            v-model="selectedBuilding" 
            placeholder="请选择楼栋" 
            style="width: 300px; margin-top: 20px;"
            clearable
            filterable
            @change="loadBuildingInfo"
          >
            <el-option
              v-for="building in allBuildings"
              :key="building.dormBuildId"
              :label="`${building.dormBuildName} (${building.dormBuildDetail})`"
              :value="building.dormBuildId">
            </el-option>
          </el-select>
          
          <!-- 楼栋信息 -->
          <div v-if="selectedBuildingInfo" style="width: 100%; margin-top: 20px; padding: 15px; background-color: #f5f7fa; border-radius: 8px;">
            <h4>楼栋信息</h4>
            <p>楼栋名称: {{ selectedBuildingInfo.dormBuildName }}</p>
            <p>楼栋类型: {{ selectedBuildingInfo.dormBuildDetail }}</p>
            <p v-if="selectedBuildingInfo.college">所属学院: {{ selectedBuildingInfo.college }}</p>
          </div>
          
          <!-- 分配按钮 -->
          <el-button 
            type="primary" 
            size="large" 
            :loading="loading"
            @click="executeAdmission"
            :disabled="!college || !admissionYear || !selectedBuilding || students.length === 0"
            style="margin-top: 20px;"
          >
            <span v-if="!loading">为所选楼栋分配学生</span>
            <span v-else>处理中...</span>
          </el-button>
        </div>
        
        <div style="margin-top: 30px; text-align: left; background-color: #f5f7fa; padding: 20px; border-radius: 8px; width: 80%; max-width: 800px; margin-left: auto; margin-right: auto;">
          <h4 style="margin-top: 0; color: #409EFF;">操作说明：</h4>
          <ul style="padding-left: 20px; color: #606266; line-height: 1.8;">
            <li>此功能将为指定学院和入学年份的学生分配到指定楼栋的空床位</li>
            <li>系统会自动验证学生性别与楼栋性别要求是否匹配</li>
            <li>仅对尚未分配床位的学生进行分配</li>
            <li>操作不可撤销，请谨慎执行</li>
            <li>适用于新生入住、学生重新分配宿舍等场景</li>
          </ul>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script src="@/assets/js/NewStudentAdmission.js"></script>

<style scoped>
ul {
  margin: 10px 0;
  line-height: 1.6;
}
</style>