<template>
  <el-card style="margin: 15px; min-height: calc(100vh - 80px)">
    <!--    头部数据-->
    <div>
      <el-row :gutter="20" class="topInfo">
        <el-col :span="6">
          <div id="stuNumDiv" class="el-colDiv">
            <div id="ssv1-main-text" class="nowDiv">实时</div>
            <span class="title">学生统计</span><br/>
            <span class="digital">{{ this.studentNum }}</span><br/>

          </div>
        </el-col>
        <el-col :span="6">
          <div id="haveRoomDiv" class="el-colDiv">
            <div id="ssv2-main-text" class="nowDiv">实时</div>
            <span class="title">住宿人数</span><br/>
            <span class="digital">{{ this.haveRoomStudentNum }}</span><br/>

          </div>
        </el-col>
        <el-col :span="6">
          <div id="repairNum" class="el-colDiv">
            <div id="ssv3-main-text" class="nowDiv">实时</div>
            <span class="title">报修统计</span><br/>
            <span class="digital">{{ this.repairOrderNum }}</span><br/>

          </div>
        </el-col>
        <el-col :span="6">
          <div id="emptyRoom" class="el-colDiv">
            <div id="ssv4-main-text" class="nowDiv">实时</div>
            <span class="title">空床位统计</span><br/>
            <span class="digital">{{ this.noFullRoomNum }}</span><br/>

          </div>
        </el-col>
      </el-row>
    </div>
    <!-- 下部-->
    <div style="display: flex; width: 100%; margin-top: 40px; align-items: flex-start; justify-content: flex-start;">
      <!--   左侧 宿舍通告-->
      <div style="flex: 1; margin-right: 2%;">
        <span style="font-size: 22px;display: block;margin-bottom: 30px;margin-left: 10px;">宿舍通知</span>
        <el-timeline>
          <el-timeline-item v-for="(activity, index) in activities.slice(0, 8)" :key="index"
                            :timestamp="activity.releaseTime">
            <span style="font-size: 15px; cursor: pointer; color: #409EFF;" @click="showNoticeDetail(activity)">{{ activity.title }}</span><br/>
          </el-timeline-item>
        </el-timeline>
        <!-- 公告详情弹窗 -->
        <el-dialog v-model="noticeDetailDialog" title="公告详情" width="50%" :show-close="true">
          <div>
            <h3>{{ noticeDetail.title }}</h3>
            <div style="margin: 15px 0; color: #909399;">
              <span>发布人：{{ noticeDetail.author }}</span>
              <span style="margin-left: 20px;">发布时间：{{ noticeDetail.releaseTime }}</span>
            </div>
            <div v-html="noticeDetail.content" style="margin-top: 15px; line-height: 1.6;"></div>
          </div>
          <template #footer>
                        <span class="dialog-footer">
                            <el-button type="primary" @click="noticeDetailDialog = false">关闭</el-button>
                        </span>
          </template>
        </el-dialog>
      </div>
      <!--   中部-->
      <div style="flex: 1; height: 520px; display: flex; flex-direction: column; align-items: center;">
        <span style="font-size: 22px; display: block; margin-bottom: 30px; text-align: center; width: 100%;">宿舍学生人数分布</span>
        <div style="width: 80%; height: 100%;">
          <home_echarts/>
        </div>
      </div>
      <!--  右侧-->
      <div style="flex: 0 0 auto; margin-left: 5%">
        <!--    日历组件-->
        <el-card style="width: 380px; max-height: 440px; margin-top: 17px">
          <Calender/>
        </el-card>
      </div>
    </div>
  </el-card>
</template>

<script src="@/assets/js/Home.js"></script>
<style scoped>@import '../assets/css/Home.css';</style>