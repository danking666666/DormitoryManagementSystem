<template>
    <div class="login-background">
        <div class="container">
            <div class="heading">宿舍管理系统</div>
            <el-form ref="form" :model="form" :rules="rules" class="form" @submit.prevent="login">
                <el-form-item prop="username">
                    <el-input
                        v-model="form.username"
                        class="input"
                        placeholder="用户名"
                        clearable
                        @blur="validateForm"
                    ></el-input>
                </el-form-item>
                <el-form-item prop="password">
                    <el-input
                        v-model="form.password"
                        class="input"
                        type="password"
                        placeholder="密码"
                        show-password
                        @blur="validateForm"
                    ></el-input>
                </el-form-item>
                <el-form-item prop="identity">
                    <div class="identity-selection">
                        <el-radio-group v-model="form.identity" @change="validateForm">
                            <el-radio label="stu" size="small" class="identity-radio">学生</el-radio>
                            <el-radio label="dormManager" size="small" class="identity-radio">宿舍管理员</el-radio>
                            <el-radio label="admin" size="small" class="identity-radio">系统管理员</el-radio>
                        </el-radio-group>
                    </div>
                </el-form-item>
                <el-button
                    type="primary"
                    class="login-button"
                    :disabled="!disabled"
                    @click="login"
                >登 录</el-button>
            </el-form>
        </div>
    </div>
</template>
<script src="@/assets/js/Login.js"></script>
<style scoped>
.login-background {
    position: fixed;
    height: 100%;
    width: 100%;
    top: 0;
    left: 0;
    display: flex;
    justify-content: center;
    align-items: center;
    background: #f0f8ff; /* 恒定的浅蓝色背景 */
}

.container {
  max-width: 420px; /* 350px * 1.2，缩小一些 */
  background: #F8F9FD;
  background: linear-gradient(0deg, rgb(255, 255, 255) 0%, rgb(244, 247, 251) 100%);
  border-radius: 48px; /* 40px * 1.2 */
  padding: 30px 42px; /* 25px/35px * 1.2 */
  border: 6px solid rgb(255, 255, 255); /* 5px * 1.2 */
  box-shadow: rgba(133, 189, 215, 0.8784313725) 0px 36px 36px -24px; /* 30px/20px * 1.2 */
  margin: 24px auto; /* 20px * 1.2 */
}

.heading {
  text-align: center;
  font-weight: 900;
  font-size: 36px; /* 30px * 1.2 */
  color: rgb(16, 137, 211);
}

.form {
  margin-top: 24px; /* 20px * 1.2 */
  display: flex;
  flex-direction: column;
  min-height: 300px;
  justify-content: space-between;
}

/* 覆盖Element Plus输入框默认样式 */
:deep(.el-input__wrapper) {
  background: white;
  border: none;
  padding: 18px 24px; /* 15px/20px * 1.2 */
  border-radius: 24px !important; /* 20px * 1.2 */
  margin-top: 18px; /* 15px * 1.2 */
  box-shadow: #cff0ff 0px 12px 12px -6px; /* 10px/5px * 1.2 */
  border: 2.4px solid transparent !important; /* 2px * 1.2 */
  min-height: 0;
}

/* 确保密码输入框的图标可见 */
:deep(.el-input__suffix) {
  display: flex;
  align-items: center;
  padding-right: 10px;
}

:deep(.el-input__inner) {
  padding: 0;
  font-size: 18px; /* 增大字体 */
}

:deep(.el-input__wrapper):focus {
  outline: none;
  border: 2.4px solid #12B1D1 !important; /* 2px * 1.2 */
}

:deep(.el-input__wrapper.is-focus) {
  border: 2.4px solid #12B1D1 !important; /* 2px * 1.2 */
  box-shadow: 0 0 0 2.4px rgba(18, 177, 209, 0.2) !important;
}

.identity-selection {
  margin-top: 18px; /* 15px * 1.2 */
  display: flex;
  justify-content: center;
  flex-wrap: nowrap;
}

.identity-radio {
  margin-right: 5px;
}

.identity-radio:last-child {
  margin-right: 0;
}

:deep(.el-radio) {
  color: #606266;
  --el-radio-font-size: 14px; /* 减小字体大小 */
  margin-right: 10px;
}

:deep(.el-radio__input.is-checked .el-radio__inner) {
  background-color: #1089d3;
  border-color: #1089d3;
  width: 22px;
  height: 22px;
}

:deep(.el-radio__input .el-radio__inner) {
  width: 22px;
  height: 22px;
}

:deep(.el-radio__input.is-checked + .el-radio__label) {
  color: #1089d3;
  font-weight: bold;
}

:deep(.el-radio__label) {
  padding-left: 4px;
  font-size: 14px !important; /* 减小标签字体 */
}

.form .login-button {
  display: block;
  width: 100%;
  font-weight: bold;
  background: linear-gradient(45deg, rgb(16, 137, 211) 0%, rgb(18, 177, 209) 100%);
  color: white;
  padding-block: 24px; /* 增大垂直内边距 */
  margin: 60px auto 30px; /* 调整为上间距60px，下间距30px */
  border-radius: 28px; /* 增大圆角 */
  box-shadow: rgba(133, 189, 215, 0.8784313725) 0px 24px 12px -18px; /* 20px/10px/15px * 1.2 */
  border: none;
  transition: all 0.2s ease-in-out;
  font-size: 22px; /* 增大字体 */
  cursor: pointer;
  text-align: center; /* 文字居中 */
  align-self: center;
}

.form .login-button:hover {
  transform: scale(1.03);
  box-shadow: rgba(133, 189, 215, 0.8784313725) 0px 34.5px 15px -30px; /* 23px/10px/20px * 1.5 */
}

.form .login-button:active {
  transform: scale(0.95);
  box-shadow: rgba(133, 189, 215, 0.8784313725) 0px 22.5px 15px -15px; /* 15px/10px/10px * 1.5 */
}

.form .login-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
  box-shadow: rgba(133, 189, 215, 0.8784313725) 0px 15px 15px -15px; /* 10px/10px/10px * 1.5 */
}

/* 隐藏Element Plus按钮默认样式 */
:deep(.el-button) {
  border: none;
  border-radius: 30px; /* 20px * 1.5 */
}

:deep(.el-button.is-disabled) {
  opacity: 0.6;
}
</style>