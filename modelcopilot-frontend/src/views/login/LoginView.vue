<template>
  <div id="login">
    <div class="login-box">
      <div class="logo">
        <el-image src='src/assets/logo_blue.png' fit="fill" :lazy="true"></el-image>
      </div>
      <el-form :model="form" :rules="rules" ref="formRef">
          <el-form-item prop="name">
            <el-input class="input" v-model="form.name" placeholder="name" :prefix-icon="Avatar"></el-input>
          </el-form-item>
        <template v-if="NowSignup || NowReset">
        <el-form-item prop="email">
          <el-input class="input" v-model="form.email" placeholder="email" :prefix-icon="Message"></el-input>
        </el-form-item>
        </template>
        <el-form-item prop="password">
          <el-input class="input" type="password" v-model="form.password" placeholder="password" :prefix-icon="Lock"></el-input>
        </el-form-item>
        <template v-if="NowSignup || NowReset">
          <el-form-item prop="repeat">
            <el-input class="input" type="password" v-model="form.repeat" placeholder="repeat password" :prefix-icon="MoreFilled"></el-input>
          </el-form-item>
        </template>
        <el-form-item v-if="NowSignup" prop="agree">
          <div class="custom-checkbox">
            <el-checkbox v-model="form.agree" />
            <span class="protocol-text">
              I have read and agree to
              <span class="protocol-link" @click.stop="protocolDialogVisible = true">User Service Agreement</span>
            </span>
          </div>
        </el-form-item>
        <div class="btns">
          <el-button type="primary" class="btn" @click="Login">Login</el-button>
          <el-button type="primary" class="btn" @click="Signup">Signup</el-button>
          <el-button type="primary" class="btn" @click="Reset">Retrieve</el-button>
        </div>
      </el-form>
    </div>
  </div>

  <!-- 协议弹窗 -->
  <el-dialog v-model="protocolDialogVisible" title="User Service Agreement" width="70%">
    <div class="protocol-content">
      <p>1. You agree to comply with all applicable laws and regulations and the terms of this platform;</p>
      <p>2. We commit to protecting your personal information security and will not disclose your privacy data to third parties;</p>
      <p>3. Users are responsible for all activities under their accounts and must not engage in any illegal or infringing behavior;</p>
      <p>4. The platform reserves the right to modify these terms of service at any time, and will notify users of such modifications;</p>
      <p>5. The final interpretation of these terms of service belongs to the platform operator.</p>
    </div>
  </el-dialog>
</template>

<script setup lang="ts">
import { Message, Lock, MoreFilled, Avatar } from '@element-plus/icons-vue'
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { rules } from '@/views/login/LoginRule'
import { login, signup, retrieval } from '@/views/menu/api'
import router from '@/router'
import type { FormInstance } from 'element-plus'
import { userSolve } from '@/views/login/UserInfo'

const formRef = ref<FormInstance>()

interface Form {
  name: string
  email: string
  password: string
  repeat: string
  agree: boolean
}

const form = ref<Form>({
  name: "",
  email: "",
  password: "",
  repeat: '',
  agree: false,
})

const NowSignup = ref(false)
const NowReset = ref(false)
const protocolDialogVisible = ref(false)

const Login = async () => {
  if (NowSignup.value || NowReset.value) {
    NowSignup.value = false
    NowReset.value = false
  } else {
    if (!await formRef.value?.validate()) return
    console.log(form.value)
    const res = await login({name: form.value.name,
      pwd: await userSolve().hashPassword(form.value.password)})
    if (res.message) {
      ElMessage.error(res.message)
    } else {
      if (res.id) {
        localStorage.setItem('token', res.id)
        userSolve().userInfo = res
        ElMessage.success('Login successfully！')
        await router.push('/home')
      } else ElMessage.error('Wrong username or password.')
    }
  }
}

const Reset = async () => {
  if (!NowReset.value) {
    NowReset.value = true
    NowSignup.value = false
  } else {
    if (!await formRef.value?.validate()) return
    if (form.value.password != form.value.repeat) {
      ElMessage.error('Please keep the password the same for both times.')
      return
    }
    const res = await retrieval({name: form.value.name,
      pwd: await userSolve().hashPassword(form.value.password), email: form.value.email})
    if (res.message) {
      ElMessage.error(res.message)
    } else {
      ElMessage.success('Retrieve successfully！')
      await router.push('/login')
    }
  }
}

const Signup = async () => {
  if (!NowSignup.value) {
    NowSignup.value = true
    NowReset.value = false
  } else {
    if (!await formRef.value?.validate()) return
    if (form.value.password != form.value.repeat) {
      ElMessage.error('Please keep the password the same for both times.')
      return
    }
    if (!form.value.agree) {
      ElMessage.error('Please read and agree to User Service Agreement.')
      return
    }
    const res = await signup({name: form.value.name,
      email: form.value.email, pwd: await userSolve().hashPassword(form.value.password)})
    if (res.message) {
      ElMessage.error(res.message)
    } else {
      ElMessage.success('Signup successfully！')
      await router.push('/login')
    }
  }
}

</script>

<style lang='scss' scoped>
#login {
  height: 100vh;
  background: linear-gradient(to right, #2b2c43, #1e3158);
  display: flex;
  justify-content: center;
  align-items: center;
  .login-box{
    width: 360px;
    height: 500px;
    background-color: #fff;
    border-radius: 10px;
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 20px;
    .logo {
      height: 64px;
      width: 226px;
      margin: 35px;
      overflow: hidden;
    }
    .logo-box {
      width: 200px;
      text-align: center;
      line-height: 60px;
      font-size: 35px;
      font-weight: bold;
      margin-bottom: 30px;
      margin-top: 30px;
      color: #e73267;
    }
    .el-form {
      width: 90%;
      margin-top: 0;
      .input {
        height: 40px;
        :deep(.el-input__wrapper) { // 样式穿透修改框架
          border-radius: 20px;
          border: 1px solid #000;
        }
      }
      .verify-input {
        display: flex;
        align-items: center;
      }
      .verify-input .input {
        flex: 1;
        margin-right: 10px; // 调整按钮与输入框之间的间距
      }
      .btns {
        display: flex;
        justify-content: center;
        align-items: center;
        .btn {
          width: 100%;
          height: 30px;
          border-radius: 20px;
          margin-bottom: 10px;
          cursor: pointer;
        }
      }
    }
  }
}

.custom-checkbox {
  display: flex;
  align-items: center;
  :deep(.el-checkbox) {
    margin-right: 8px;
    .el-checkbox__label {
      display: none; /* 隐藏默认标签 */
    }
  }
}

.protocol-text {
  color: inherit; /* 保持原始文本颜色 */
  font-size: 12px;
}

.protocol-link {
  color: #409eff;
  cursor: pointer;
  &:hover {
    text-decoration: underline;
    color: #66b1ff; /* 悬停颜色微调 */
  }
}

.protocol-content {
  line-height: 1.6;
  p {
    margin: 10px 0;
  }
}
</style>