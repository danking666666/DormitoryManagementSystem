<template>
  <div>
    <el-breadcrumb separator-icon="ArrowRight" style="margin: 16px">
      <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item>申请管理</el-breadcrumb-item>
      <el-breadcrumb-item>调宿申请</el-breadcrumb-item>
    </el-breadcrumb>
    <el-card style="margin: 15px; min-height: calc(100vh - 111px); border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.1);">
      <div>
        <!-- 功能区 -->
        <div style="margin: 10px 0; display: flex; justify-content: space-between; align-items: center;">
          <!-- 搜索区 -->
          <div style="display: flex; gap: 10px;">
            <el-input v-model="search" clearable placeholder="请输入学号" prefix-icon="Search" style="width: 250px;" @keyup.enter="load"/>
            <el-button icon="Search" type="primary" @click="load">搜索</el-button>
            <el-button icon="refresh-left" @click="reset">重置</el-button>
          </div>
        </div> 
        <!-- 表格 -->
        <el-table v-loading="loading" :data="tableData" border stripe max-height="705" style="width: 100%; margin-top: 20px; border-radius: 8px; overflow: hidden;">
          <el-table-column label="#" type="index" width="60" align="center"/>
          <el-table-column label="学号" prop="username" sortable width="120"/>
          <el-table-column label="姓名" prop="name" width="120"/>
          <el-table-column label="当前房间号" prop="currentRoomId" sortable width="130"/>
          <el-table-column label="当前床位号" prop="currentBedId" sortable width="130"/>
          <el-table-column label="目标房间号" prop="towardsRoomId" sortable width="130"/>
          <el-table-column label="目标床位号" prop="towardsBedId" sortable width="130"/>
          <el-table-column
              :filter-method="filterTag"
              :filters="[
              { text: '未处理', value: '未处理' },
              { text: '通过', value: '通过' },
              { text: '驳回', value: '驳回' },
            ]"
              filter-placement="bottom-end"
              label="申请状态"
              prop="state"
              sortable
              width="120"
          >
            <template #default="scope">
              <el-tag :type="scope.row.state === '通过' ? 'success' : (scope.row.state === '驳回' ? 'danger' : 'info')"
                      size="small"
                      disable-transitions
              >{{ scope.row.state }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="申请时间" prop="applyTime" sortable width="180"/>
          <el-table-column label="处理时间" prop="finishTime" sortable width="180"/>
          <!--      操作栏-->
          <el-table-column label="操作" width="280" align="center">
            <template #default="scope">
              <el-button-group size="small">
                <el-button v-if="scope.row.state==='通过' ||scope.row.state==='驳回'" icon="more-filled" type="default"
                           @click="showDetail(scope.row)">详情</el-button>
                <!-- 学生编辑/删除自己的申请 -->
                <el-button v-if="scope.row.state!=='通过' && scope.row.username===currentUser.username" icon="Edit" type="primary"
                           @click="handleEdit(scope.row)">编辑</el-button>
                <el-button v-if="scope.row.state==='未处理' && scope.row.username===currentUser.username" icon="Delete" type="danger"
                           @click="handleDelete(scope.row.id)">删除</el-button>
                <!-- 管理员审批操作 -->
                <el-button v-if="scope.row.state==='未处理' && currentUser.username.startsWith('admin') || currentUser.username.startsWith('dorm')" 
                           icon="Select" type="success" @click="approveApplication(scope.row)">通过</el-button>
                <el-button v-if="scope.row.state==='未处理' && currentUser.username.startsWith('admin') || currentUser.username.startsWith('dorm')" 
                           icon="Close" type="danger" @click="rejectApplication(scope.row)">驳回</el-button>
              </el-button-group>
            </template>
          </el-table-column>
        </el-table>
        <!--分页-->
        <div style="margin: 20px 0; display: flex; justify-content: center;">
          <el-pagination
              v-model:currentPage="currentPage"
              :page-size="pageSize"
              :page-sizes="[10, 20, 50, 100, 200]"
              :total="total"
              layout="total, sizes, prev, pager, next, jumper"
              @update:page-size="handleSizeChange"
              @update:current-page="handleCurrentChange"
          >
          </el-pagination>
        </div>
        <div>
          <!--      弹窗-->
          <el-dialog v-model="dialogVisible" title="调宿申请" width="40%" :before-close="cancel" :close-on-click-modal="false">
            <el-form ref="form" :model="form" :rules="rules" label-width="120px">
              <el-form-item label="学号" prop="username">
                <el-input v-model="form.username" disabled style="width: 100%"></el-input>
              </el-form-item>
              <el-form-item label="姓名" prop="name">
                <el-input v-model="form.name" disabled style="width: 100%"></el-input>
              </el-form-item>
              <el-form-item disabled label="当前房间号" prop="currentRoomId">
                <el-input v-model="form.currentRoomId" disabled style="width: 100%"></el-input>
              </el-form-item>
              <el-form-item label="当前床位号" prop="currentBedId">
                <el-input v-model="form.currentBedId" disabled style="width: 100%"></el-input>
              </el-form-item>
              <el-form-item label="目标房间号" prop="towardsRoomId">
                <el-input v-model="form.towardsRoomId" style="width: 100%"></el-input>
              </el-form-item>
              <el-form-item label="目标床位号" prop="towardsBedId">
                <el-input v-model="form.towardsBedId" style="width: 100%"></el-input>
              </el-form-item>
              <el-form-item label="申请时间" prop="applyTime" style="margin-top: 27px">
                <el-date-picker
                    v-model="form.applyTime"
                    clearable
                    disabled
                    placeholder="选择时间"
                    style="width: 100%"
                    type="datetime"
                    value-format="YYYY-MM-DD HH:mm:ss"
                ></el-date-picker>
              </el-form-item>
              <el-form-item label="申请状态" prop="state">
                <el-radio v-model="form.state" label="通过">通过</el-radio>
                <el-radio v-if="this.form.state!=='通过'" v-model="form.state" label="驳回">驳回</el-radio>
              </el-form-item>
              <el-form-item label="处理时间" prop="finishTime" style="margin-top: 27px">
                <el-date-picker
                    v-model="form.finishTime"
                    clearable
                    placeholder="选择时间"
                    style="width: 100%"
                    type="datetime"
                    value-format="YYYY-MM-DD HH:mm:ss"
                ></el-date-picker>
              </el-form-item>
            </el-form>
            <template #footer>
              <span class="dialog-footer">
                <el-button @click="cancel">取 消</el-button>
                <el-button type="primary" @click="save">确 定</el-button>
              </span>
            </template>
          </el-dialog>
          
          <!--详情信息弹窗-->
          <el-dialog v-model="detailDialog" title="申请详情" width="40%" :before-close="cancel">
            <el-descriptions :column="1" border>
              <el-descriptions-item label="学号">{{ form.username }}</el-descriptions-item>
              <el-descriptions-item label="姓名">{{ form.name }}</el-descriptions-item>
              <el-descriptions-item label="当前房间号">{{ form.currentRoomId }}</el-descriptions-item>
              <el-descriptions-item label="当前床位号">{{ form.currentBedId }}</el-descriptions-item>
              <el-descriptions-item label="目标房间号">{{ form.towardsRoomId }}</el-descriptions-item>
              <el-descriptions-item label="目标床位号">{{ form.towardsBedId }}</el-descriptions-item>
              <el-descriptions-item label="申请时间">{{ form.applyTime }}</el-descriptions-item>
              <el-descriptions-item label="申请状态">
                <el-tag :type="form.state === '通过' ? 'success' : (form.state === '驳回' ? 'danger' : 'info')">
                  {{ form.state }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="处理时间">{{ form.finishTime || '暂无' }}</el-descriptions-item>
            </el-descriptions>
          </el-dialog>
        </div>
      </div>
    </el-card>
  </div>
</template>
<script src="@/assets/js/AdjustRoomInfo.js"></script>

<style scoped>
.button-group .el-button {
  margin-right: 6px;
}

.button-group .el-button:last-child {
  margin-right: 0;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>