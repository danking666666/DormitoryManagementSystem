<template>
  <div>
    <el-breadcrumb separator-icon="ArrowRight" style="margin: 16px">
      <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item>申请管理</el-breadcrumb-item>
      <el-breadcrumb-item>调宿申请</el-breadcrumb-item>
    </el-breadcrumb>
    <el-card style="margin: 15px; min-height: calc(100vh - 111px); border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.1);">
      <div>
        <!--    功能区-->
        <div style="margin: 10px 0; display: flex; justify-content: space-between; align-items: center;">
          <!--    搜索区-->
          <div style="display: flex; gap: 10px;">
            <el-input v-model="search" clearable placeholder="请输入学号" prefix-icon="Search" style="width: 250px;" @keyup.enter="load"/>
            <el-button icon="Search" type="primary" @click="load">搜索</el-button>
            <el-button icon="refresh-left" @click="resetSearch">重置</el-button>
          </div>
          
          <div>
            <el-button icon="plus" type="primary" @click="add" :disabled="hasPendingApplication">新增申请</el-button>
          </div>
        </div>
        
        <!--    表格-->
        <el-table v-loading="loading" :data="tableData" border stripe max-height="705" style="width: 100%; margin-top: 20px; border-radius: 8px; overflow: hidden;">
          <el-table-column label="#" type="index" width="60" align="center"/>
          <el-table-column label="学号" prop="username" sortable width="120"/>
          <el-table-column label="姓名" prop="name" width="120"/>
          <el-table-column label="当前房间号" prop="currentRoomId" sortable width="130"/>
          <el-table-column label="当前床位号" prop="currentBedId" sortable width="130"/>
          <el-table-column label="目标房间号" prop="towardsRoomId" sortable width="130"/>
          <el-table-column label="目标床位号" prop="towardsBedId" sortable width="130"/>
          <el-table-column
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
                <el-button icon="more-filled" type="default" @click="showDetail(scope.row)">详情</el-button>
                <!-- 学生提交申请后不能编辑，只能撤回未处理的申请 -->
                <el-button v-if="scope.row.state==='未处理' && scope.row.username===currentUser.username" 
                           icon="Delete" type="danger" @click="withdrawApply(scope.row)">撤回</el-button>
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
                <el-input 
                  v-model.number="form.towardsRoomId" 
                  @click="openRoomSelectDialog" 
                  placeholder="点击选择房间" 
                  :readonly="!judgeOption || form.state !== undefined && form.state !== '未处理'"
                  style="width: 100%"
                  :prefix-icon="Search"
                  :disabled="!judgeOption || form.state !== undefined && form.state !== '未处理'"
                ></el-input>
              </el-form-item>
              <el-form-item label="目标床位号" prop="towardsBedId">
                <el-input v-model.number="form.towardsBedId" :disabled="!judgeOption || form.state !== undefined && form.state !== '未处理'" style="width: 100%"></el-input>
              </el-form-item>
              <el-form-item label="申请时间" prop="applyTime">
                <el-date-picker
                    v-model="form.applyTime"
                    :disabled="!judgeOption || form.state !== undefined && form.state !== '未处理'"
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
                <el-button v-if="judgeOption" type="primary" @click="save">确 定</el-button>
              </span>
            </template>
          </el-dialog>

          <!-- 选择有空床位的宿舍对话框 -->
          <el-dialog title="选择有空床位的宿舍" v-model="roomSelectDialogVisible" width="80%" :close-on-click-modal="false">
            <el-table 
              :data="availableRooms" 
              style="width: 100%" 
              @row-click="handleRoomClick"
              highlight-current-row
            >
              <el-table-column prop="dormRoomId" label="房间号" width="120"></el-table-column>
              <el-table-column prop="currentNum" label="当前人数" width="120"></el-table-column>
              <el-table-column prop="totalBed" label="总床位数" width="120"></el-table-column>
              <el-table-column prop="floor" label="楼层" width="120"></el-table-column>
              <el-table-column prop="buildingName" label="楼栋" width="120"></el-table-column>
              <el-table-column label="操作" width="120">
                <template #default="{ row }">
                  <el-button type="primary" size="small" @click.stop="handleRoomClick(row)">选择</el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-pagination
              @size-change="handleRoomSizeChange"
              @current-change="handleRoomCurrentChange"
              :current-page="roomPageNum"
              :page-sizes="[10, 20, 50, 100, 200]"
              :page-size="roomPageSize"
              layout="total, sizes, prev, pager, next, jumper"
              :total="roomTotal"
              style="margin-top: 20px; text-align: center"
            ></el-pagination>
            <template #footer>
              <span class="dialog-footer">
                <el-button @click="roomSelectDialogVisible = false">关闭</el-button>
              </span>
            </template>
          </el-dialog>

          <!-- 选择床位对话框 -->
          <el-dialog title="选择床位" v-model="bedSelectDialogVisible" width="50%" :close-on-click-modal="false">
            <div style="display: flex; flex-wrap: wrap; gap: 20px; justify-content: center; margin: 20px 0;">
              <div
                v-for="i in 4"
                :key="i"
                class="bed-item"
                :class="{ 
                  'bed-available': getBedStatus(i) === 'available', 
                  'bed-occupied': getBedStatus(i) === 'occupied', 
                  'bed-locked': getBedStatus(i) === 'locked',
                  'bed-selected': selectedBed === i 
                }"
                @click="selectBed(i)"
                :style="{ cursor: getBedStatus(i) === 'locked' ? 'not-allowed' : (getBedStatus(i) === 'available' ? 'pointer' : 'not-allowed'), opacity: getBedStatus(i) === 'locked' ? 0.5 : (getBedStatus(i) === 'available' ? 1 : 0.5) }"
              >
                <div class="bed-number">床位 {{ i }}</div>
                <div class="bed-status">{{ getBedStatus(i) === 'available' ? '空闲' : (getBedStatus(i) === 'occupied' ? '已占用' : (getBedStatus(i) === 'locked' ? '已锁定' : '未知')) }}</div>
              </div>
            </div>
            <template #footer>
              <span class="dialog-footer">
                <el-button @click="bedSelectDialogVisible = false">取消</el-button>
                <el-button type="primary" @click="confirmBedSelection" :disabled="!selectedBed">确认选择</el-button>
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
<script src="@/assets/js/ApplyChangeRoom.js"></script>

<style scoped>
/* 床位选择样式 */
.bed-item {
  width: 120px;
  height: 120px;
  border: 2px solid #ccc;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  transition: all 0.3s ease;
}

.bed-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.bed-available {
  border-color: #67C23A;
  background-color: rgba(103, 194, 58, 0.1);
}

.bed-available:hover {
  background-color: rgba(103, 194, 58, 0.2);
}

.bed-occupied {
  border-color: #F56C6C;
  background-color: rgba(245, 108, 108, 0.1);
}

.bed-occupied:hover {
  background-color: rgba(245, 108, 108, 0.2);
}

.bed-locked {
  border-color: #E6A23C;
  background-color: rgba(230, 162, 60, 0.3);
}

.bed-locked .bed-status {
  color: #E6A23C;
}

.bed-selected {
  border-color: #409EFF;
  background-color: rgba(64, 158, 255, 0.3);
  transform: scale(1.05);
  box-shadow: 0 0 10px rgba(64, 158, 255, 0.5);
}

.bed-number {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 8px;
}

.bed-status {
  font-size: 14px;
  color: #666;
}

.bed-available .bed-status {
  color: #67C23A;
}

.bed-occupied .bed-status {
  color: #F56C6C;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>