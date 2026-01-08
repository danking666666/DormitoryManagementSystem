<template>
  <div>
    <el-breadcrumb separator-icon="ArrowRight" style="margin: 16px">
      <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item>我的宿舍</el-breadcrumb-item>
    </el-breadcrumb>
    <el-card style="margin: 15px; min-height: calc(100vh - 111px); border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.1);">
      <div style="display: flex; flex-direction: column; align-items: center; padding: 20px;">
        <!-- 宿舍概览卡片 -->
        <el-card class="room-overview-card" shadow="hover" style="width: 100%; margin-bottom: 25px; border-radius: 10px;">
          <template #header>
            <div class="card-header">
              <span style="font-size: 18px; font-weight: bold; color: #409EFF;">
                <el-icon><House /></el-icon>
                宿舍概览
              </span>
            </div>
          </template>
          <div class="overview-content">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="楼宇号">
                <el-tag type="info" size="large">{{ this.room.dormBuildId }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="房间号">
                <el-tag type="success" size="large">{{ this.room.dormRoomId }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="楼层">
                <el-tag type="warning" size="large">{{ this.room.floorNum }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="宿舍状态">
                <el-tag :type="roomStatusType" size="large">{{ roomStatus }}</el-tag>
              </el-descriptions-item>
            </el-descriptions>
            
            <!-- 统计数据展示 -->
            <div class="stats-container">
              <el-statistic :value="room.currentCapacity" title="已住人数">
                <template #prefix>
                  <el-icon style="color: #409EFF;"><User /></el-icon>
                </template>
              </el-statistic>
              <el-statistic :value="room.maxCapacity" title="总床位数">
                <template #prefix>
                  <el-icon style="color: #67C23A;"><OfficeBuilding /></el-icon>
                </template>
              </el-statistic>
              <el-statistic :value="room.maxCapacity - room.currentCapacity" title="空床位数">
                <template #prefix>
                  <el-icon style="color: #E6A23C;"><List /></el-icon>
                </template>
              </el-statistic>
            </div>
          </div>
        </el-card>

        <!-- 床位信息卡片 -->
        <el-card class="bed-info-card" shadow="hover" style="width: 100%; border-radius: 10px;">
          <template #header>
            <div class="card-header">
              <span style="font-size: 18px; font-weight: bold; color: #67C23A;">
                <el-icon><User /></el-icon>
                床位信息
              </span>
            </div>
          </template>
          
          <div class="beds-grid">
            <el-descriptions :column="1" border>
              <el-descriptions-item>
                <template #label>
                  <div class="bed-label">
                    <el-icon><User /></el-icon>
                    一号床位
                  </div>
                </template>
                <el-tag
                    v-if="this.room.firstBed != null"
                    :type="this.name === this.room.firstBed ? 'primary':'info'"
                    disable-transitions
                    size="large"
                >{{ this.room.firstBed }}</el-tag>
                <el-tag v-else type="success" size="large">空床位</el-tag>
              </el-descriptions-item>
              <el-descriptions-item>
                <template #label>
                  <div class="bed-label">
                    <el-icon><Location /></el-icon>
                    二号床位
                  </div>
                </template>
                <el-tag
                    v-if="this.room.secondBed != null"
                    :type="this.name === this.room.secondBed ? 'primary':'info'"
                    disable-transitions
                    size="large"
                >{{ this.room.secondBed }}</el-tag>
                <el-tag v-else type="success" size="large">空床位</el-tag>
              </el-descriptions-item>
              <el-descriptions-item>
                <template #label>
                  <div class="bed-label">
                    <el-icon><Tickets /></el-icon>
                    三号床位
                  </div>
                </template>
                <el-tag
                    v-if="this.room.thirdBed != null"
                    :type="this.name === this.room.thirdBed ? 'primary':'info'"
                    disable-transitions
                    size="large"
                >{{ this.room.thirdBed }}</el-tag>
                <el-tag v-else type="success" size="large">空床位</el-tag>
              </el-descriptions-item>
              <el-descriptions-item>
                <template #label>
                  <div class="bed-label">
                    <el-icon><OfficeBuilding /></el-icon>
                    四号床位
                  </div>
                </template>
                <el-tag
                    v-if="this.room.fourthBed != null"
                    :type="this.name === this.room.fourthBed ? 'primary':'info'"
                    disable-transitions
                    size="large"
                >{{ this.room.fourthBed }}</el-tag>
                <el-tag v-else type="success" size="large">空床位</el-tag>
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </el-card>
      </div>
    </el-card>
  </div>
</template>

<script>
import { House, User, OfficeBuilding, List, Location, Tickets } from '@element-plus/icons-vue'
import MyRoomInfo from '@/assets/js/MyRoomInfo.js'

export default {
  components: {
    House,
    User,
    OfficeBuilding,
    List,
    Location,
    Tickets
  },
  mixins: [MyRoomInfo]
}
</script>