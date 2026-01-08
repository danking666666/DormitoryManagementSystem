<template>
    <div>
        <el-breadcrumb separator-icon="ArrowRight" style="margin: 16px">
            <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>个人信息</el-breadcrumb-item>
        </el-breadcrumb>
        <el-card style="margin: 15px; min-height: calc(100vh - 111px); border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.1);">
            <div style="display: flex; flex-direction: column; align-items: center; padding: 20px;">
                <!-- 个人信息概览卡片 -->
                <el-card class="profile-overview-card" shadow="hover" style="width: 100%; max-width: 800px; margin-bottom: 25px; border-radius: 10px;">
                    <template #header>
                        <div class="card-header">
                            <span style="font-size: 18px; font-weight: bold; color: #409EFF;">
                                <el-icon><User /></el-icon>
                                个人信息概览
                            </span>
                        </div>
                    </template>
                    <div class="profile-content">

                        
                        <el-descriptions :column="2" border>
                            <el-descriptions-item label="用户名">
                                <el-tag type="primary" size="large">{{ username }}</el-tag>
                            </el-descriptions-item>
                            <el-descriptions-item label="姓名">
                                <el-tag type="primary" size="large">{{ name }}</el-tag>
                            </el-descriptions-item>
                            <el-descriptions-item label="性别">
                                <el-tag type="success" size="large">{{ gender }}</el-tag>
                            </el-descriptions-item>
                            <el-descriptions-item label="年龄">
                                <el-tag type="success" size="large">{{ age }}</el-tag>
                            </el-descriptions-item>
                            <el-descriptions-item label="手机号">
                                <el-tag type="warning" size="large">{{ phoneNum }}</el-tag>
                            </el-descriptions-item>

                            <el-descriptions-item label="学院">
                                <el-tag type="warning" size="large">{{ college }}</el-tag>
                            </el-descriptions-item>
                        </el-descriptions>
                        
                        <div style="text-align: center; margin-top: 20px;">
                            <el-button icon="Edit" size="large" type="primary" @click="Edit" style="margin: 0 5px;">
                                修改信息
                            </el-button>
                        </div>
                    </div>
                </el-card>
            </div>
            
            <div>
                <!-- 弹窗 -->
                <el-dialog v-model="dialogVisible" title="修改个人信息" width="40%" @close="cancel" center>
                    <el-form ref="form" :model="form" :rules="rules" label-width="120px">
                        <el-form-item label="学号" prop="username">
                            <el-input v-model="form.username" disabled style="width: 80%"></el-input>
                        </el-form-item>
                        <el-form-item label="密码" prop="password">
                            <el-input v-model="form.password" :disabled="disabled" :show-password="showpassword"
                                      show-password
                                      style="width: 80%"></el-input>
                            <el-tooltip content="修改密码" placement="right">
                                <el-icon size="large" style="margin-left: 5px; cursor: pointer" @click="EditPass">
                                    <Edit />
                                </el-icon>
                            </el-tooltip>
                        </el-form-item>
                        <el-form-item :style="display" label="确认密码" prop="checkPass">
                            <el-input v-model="form.checkPass" show-password style="width: 80%"></el-input>
                        </el-form-item>
                        <el-form-item label="姓名" prop="name">
                            <el-input v-model="form.name" style="width: 80%"></el-input>
                        </el-form-item>
                        <el-form-item label="性别" prop="gender">
                            <el-radio-group v-model="form.gender">
                                <el-radio label="男">男</el-radio>
                                <el-radio label="女">女</el-radio>
                            </el-radio-group>
                        </el-form-item>
                        <el-form-item label="年龄" prop="age">
                            <el-input v-model.number="form.age" style="width: 80%"></el-input>
                        </el-form-item>
                        <el-form-item label="手机号" prop="phoneNum">
                            <el-input v-model.number="form.phoneNum" style="width: 80%"></el-input>
                        </el-form-item>

                        <el-form-item label="学院">
                            <el-input v-model="form.college" style="width: 80%"></el-input>
                        </el-form-item>
                    </el-form>
                    <template #footer>
                        <div style="text-align: center;">
                            <el-button @click="cancel" size="default">取 消</el-button>
                            <el-button type="primary" @click="save" size="default">确 定</el-button>
                        </div>
                    </template>
                </el-dialog>
            </div>
        </el-card>
    </div>
</template>

<script>
import { User, Edit, OfficeBuilding, Location, Tickets, Iphone, School } from '@element-plus/icons-vue'
import SelfInfo from '@/assets/js/SelfInfo.js'

export default {
  components: {
    User,
    Edit,
    OfficeBuilding,
    Location,
    Tickets,
    Iphone,
    School
  },
  mixins: [SelfInfo]
}
</script>
<style scoped>@import '../assets/css/SelfInfo.css';

.login-container {
    position: fixed;
    height: 100%;
    width: 100%;
    top: 0;
    left: 0;
    background: linear-gradient(
            135deg,
            hsl(170deg, 80%, 70%),
            hsl(190deg, 80%, 70%),
            hsl(250deg, 80%, 70%),
            hsl(320deg, 80%, 70%),
            hsl(320deg, 80%, 70%),
            hsl(250deg, 80%, 70%),
            hsl(190deg, 80%, 70%),
            hsl(190deg, 80%, 70%),
            hsl(170deg, 80%, 70%)
    );
    background-size: 600%;
    animation: myanimation 15s linear infinite;
}

@keyframes myanimation {
    0% {
        background-position: 0 0;
    }
    100% {
        background-position: 100% 100%;
    }
}</style>