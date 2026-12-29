<template>
  <div class="login">
    <!-- 背景装饰元素 -->
    <div class="background-decoration">
      <!-- 流动的数据流线条 -->
      <div class="data-flow-lines">
        <div class="flow-line line-1"></div>
        <div class="flow-line line-2"></div>
        <div class="flow-line line-3"></div>
        <div class="flow-line line-4"></div>
        <div class="flow-line line-5"></div>
      </div>
      
      <!-- 二进制代码装饰 -->
      <div class="binary-code">
        <span class="code-char">01</span>
        <span class="code-char">10</span>
        <span class="code-char">11</span>
        <span class="code-char">00</span>
        <span class="code-char">01</span>
        <span class="code-char">10</span>
      </div>
      
      <!-- 科技感几何图形 -->
      <div class="tech-shapes">
        <div class="shape shape-1"></div>
        <div class="shape shape-2"></div>
        <div class="shape shape-3"></div>
      </div>
      
      <!-- 网格线装饰 -->
      <div class="grid-lines">
        <div class="grid-line horizontal"></div>
        <div class="grid-line horizontal"></div>
        <div class="grid-line horizontal"></div>
        <div class="grid-line vertical"></div>
        <div class="grid-line vertical"></div>
      </div>
      
      <!-- 点状装饰 -->
      <div class="dot-decoration">
        <div class="dot dot-1"></div>
        <div class="dot dot-2"></div>
        <div class="dot dot-3"></div>
        <div class="dot dot-4"></div>
        <div class="dot dot-5"></div>
        <div class="dot dot-6"></div>
      </div>
    </div>

    <el-form ref="loginForm" :model="loginForm" :rules="loginRules" class="login-form">
      <h3 class="title">{{title}}</h3>
      <el-form-item prop="username">
        <el-input
          v-model="loginForm.username"
          type="text"
          auto-complete="off"
          placeholder="账号"
        >
          <svg-icon slot="prefix" icon-class="user" class="el-input__icon input-icon" />
        </el-input>
      </el-form-item>
      <el-form-item prop="password">
        <el-input
          v-model="loginForm.password"
          type="password"
          auto-complete="off"
          placeholder="密码"
          @keyup.enter.native="handleLogin"
        >
          <svg-icon slot="prefix" icon-class="password" class="el-input__icon input-icon" />
        </el-input>
      </el-form-item>
      <el-form-item prop="code" v-if="captchaEnabled">
        <el-input
          v-model="loginForm.code"
          auto-complete="off"
          placeholder="验证码"
          style="width: 63%"
          @keyup.enter.native="handleLogin"
        >
          <svg-icon slot="prefix" icon-class="validCode" class="el-input__icon input-icon" />
        </el-input>
        <div class="login-code">
          <img :src="codeUrl" @click="getCode" class="login-code-img"/>
        </div>
      </el-form-item>
      <el-checkbox v-model="loginForm.rememberMe" style="margin:0px 0px 25px 0px;">记住密码</el-checkbox>
      <el-form-item style="width:100%;">
        <el-button
          :loading="loading"
          size="medium"
          type="primary"
          style="width:100%;"
          @click.native.prevent="handleLogin"
        >
          <span v-if="!loading">登 录</span>
          <span v-else>登 录 中...</span>
        </el-button>
        <div style="float: right;" v-if="register">
          <router-link class="link-type" :to="'/register'">立即注册</router-link>
        </div>
      </el-form-item>
    </el-form>
    <!--  底部  -->
    <div class="el-login-footer">
      <span>Copyright © 2018-2025 ruoyi.vip All Rights Reserved.</span>
    </div>
  </div>
</template>

<script>
import { getCodeImg } from "@/api/login"
import Cookies from "js-cookie"
import { encrypt, decrypt } from '@/utils/jsencrypt'

export default {
  name: "Login",
  data() {
    return {
      title: process.env.VUE_APP_TITLE || '企业智能问答管理端',
      codeUrl: "",
      loginForm: {
        username: "admin",
        password: "admin123",
        rememberMe: false,
        code: "",
        uuid: ""
      },
      loginRules: {
        username: [
          { required: true, trigger: "blur", message: "请输入您的账号" }
        ],
        password: [
          { required: true, trigger: "blur", message: "请输入您的密码" }
        ],
        code: [{ required: true, trigger: "change", message: "请输入验证码" }]
      },
      loading: false,
      // 验证码开关
      captchaEnabled: true,
      // 注册开关
      register: false,
      redirect: undefined
    }
  },
  watch: {
    $route: {
      handler: function(route) {
        this.redirect = route.query && route.query.redirect
      },
      immediate: true
    }
  },
  created() {
    this.getCode()
    this.getCookie()
  },
  methods: {
    getCode() {
      getCodeImg().then(res => {
        this.captchaEnabled = res.captchaEnabled === undefined ? true : res.captchaEnabled
        if (this.captchaEnabled) {
          this.codeUrl = "data:image/gif;base64," + res.img
          this.loginForm.uuid = res.uuid
        }
      })
    },
    getCookie() {
      const username = Cookies.get("username")
      const password = Cookies.get("password")
      const rememberMe = Cookies.get('rememberMe')
      this.loginForm = {
        username: username === undefined ? this.loginForm.username : username,
        password: password === undefined ? this.loginForm.password : decrypt(password),
        rememberMe: rememberMe === undefined ? false : Boolean(rememberMe)
      }
    },
    handleLogin() {
      this.$refs.loginForm.validate(valid => {
        if (valid) {
          this.loading = true
          if (this.loginForm.rememberMe) {
            Cookies.set("username", this.loginForm.username, { expires: 30 })
            Cookies.set("password", encrypt(this.loginForm.password), { expires: 30 })
            Cookies.set('rememberMe', this.loginForm.rememberMe, { expires: 30 })
          } else {
            Cookies.remove("username")
            Cookies.remove("password")
            Cookies.remove('rememberMe')
          }
          this.$store.dispatch("Login", this.loginForm).then(() => {
            this.$router.push({ path: this.redirect || "/" }).catch(()=>{})
          }).catch(() => {
            this.loading = false
            if (this.captchaEnabled) {
              this.getCode()
            }
          })
        }
      })
    }
  }
}
</script>

<style rel="stylesheet/scss" lang="scss">
// CSS变量定义
:root {
  --primary-blue: #0A192F;
  --secondary-blue: #1a2a4a;
  --accent-blue: #2a3a5a;
  --light-cyan: #64FFDA;
  --light-purple: #8892B0;
}

.login {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  position: relative;
  overflow: hidden;
  
  // 深蓝色科技感背景
  background: linear-gradient(135deg, var(--primary-blue) 0%, var(--secondary-blue) 25%, var(--accent-blue) 50%, var(--secondary-blue) 75%, var(--primary-blue) 100%);
  
  // 叠加浅蓝和紫色柔和渐变
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: 
      radial-gradient(circle at 20% 80%, rgba(100, 255, 218, 0.25) 0%, transparent 60%),
      radial-gradient(circle at 80% 20%, rgba(136, 146, 176, 0.3) 0%, transparent 60%),
      radial-gradient(circle at 40% 40%, rgba(100, 255, 218, 0.2) 0%, transparent 70%),
      radial-gradient(circle at 70% 70%, rgba(136, 146, 176, 0.25) 0%, transparent 60%);
    pointer-events: none;
  }
}

// 背景装饰元素
.background-decoration {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 0;
}

// 流动的数据流线条
.data-flow-lines {
  position: absolute;
  width: 100%;
  height: 100%;
  
  .flow-line {
    position: absolute;
    background: linear-gradient(90deg, transparent, rgba(100, 255, 218, 0.3), transparent);
    height: 2px;
    width: 200px;
    opacity: 0.4;
    
    &.line-1 {
      bottom: 20%;
      left: -200px;
      animation: flowLeftToRight 8s linear infinite;
      animation-delay: 0s;
    }
    
    &.line-2 {
      bottom: 35%;
      left: -200px;
      animation: flowLeftToRight 10s linear infinite;
      animation-delay: 2s;
    }
    
    &.line-3 {
      bottom: 50%;
      left: -200px;
      animation: flowLeftToRight 12s linear infinite;
      animation-delay: 4s;
    }
    
    &.line-4 {
      bottom: 65%;
      left: -200px;
      animation: flowLeftToRight 9s linear infinite;
      animation-delay: 6s;
    }
    
    &.line-5 {
      bottom: 80%;
      left: -200px;
      animation: flowLeftToRight 11s linear infinite;
      animation-delay: 1s;
    }
  }
}

// 二进制代码装饰
.binary-code {
  position: absolute;
  font-family: 'Courier New', monospace;
  font-size: 14px;
  color: rgba(100, 255, 218, 0.4);
  pointer-events: none;
  
  .code-char {
    position: absolute;
    animation: fadeInOut 4s ease-in-out infinite;
    
    &:nth-child(1) {
      top: 15%;
      left: 10%;
      animation-delay: 0s;
    }
    
    &:nth-child(2) {
      top: 25%;
      right: 15%;
      animation-delay: 1s;
    }
    
    &:nth-child(3) {
      top: 45%;
      left: 5%;
      animation-delay: 2s;
    }
    
    &:nth-child(4) {
      top: 55%;
      right: 10%;
      animation-delay: 3s;
    }
    
    &:nth-child(5) {
      top: 75%;
      left: 20%;
      animation-delay: 0.5s;
    }
    
    &:nth-child(6) {
      top: 85%;
      right: 5%;
      animation-delay: 1.5s;
    }
  }
}

// 科技感几何图形
.tech-shapes {
  position: absolute;
  width: 100%;
  height: 100%;
  
  .shape {
    position: absolute;
    border: 2px solid rgba(100, 255, 218, 0.4);
    opacity: 0.6;
    
    &.shape-1 {
      top: 10%;
      right: 10%;
      width: 60px;
      height: 60px;
      border-radius: 50%;
      animation: rotate 20s linear infinite;
    }
    
    &.shape-2 {
      bottom: 15%;
      left: 15%;
      width: 40px;
      height: 40px;
      transform: rotate(45deg);
      animation: pulse 6s ease-in-out infinite;
    }
    
    &.shape-3 {
      top: 60%;
      right: 25%;
      width: 80px;
      height: 3px;
      animation: expand 8s ease-in-out infinite;
    }
  }
}

// 网格线装饰
.grid-lines {
  position: absolute;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 1;

  .grid-line {
    position: absolute;
    background-color: rgba(100, 255, 218, 0.1);
    opacity: 0.5;

    &.horizontal {
      width: 100%;
      height: 1px;
      
      &:nth-child(1) {
        top: 25%;
      }
      
      &:nth-child(2) {
        top: 50%;
      }
      
      &:nth-child(3) {
        top: 75%;
      }
    }

    &.vertical {
      width: 1px;
      height: 100%;
      
      &:nth-child(4) {
        left: 25%;
      }
      
      &:nth-child(5) {
        left: 75%;
      }
    }
  }
}

// 点状装饰
.dot-decoration {
  position: absolute;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 1;

  .dot {
    position: absolute;
    background-color: rgba(100, 255, 218, 0.1);
    border-radius: 50%;
    opacity: 0.5;

    &.dot-1 {
      top: 10%;
      left: 20%;
      width: 10px;
      height: 10px;
      animation: pulse 4s ease-in-out infinite;
    }

    &.dot-2 {
      top: 30%;
      right: 20%;
      width: 8px;
      height: 8px;
      animation: pulse 5s ease-in-out infinite;
    }

    &.dot-3 {
      bottom: 15%;
      left: 40%;
      width: 12px;
      height: 12px;
      animation: pulse 6s ease-in-out infinite;
    }

    &.dot-4 {
      top: 50%;
      left: 60%;
      width: 15px;
      height: 15px;
      animation: pulse 7s ease-in-out infinite;
    }

    &.dot-5 {
      bottom: 35%;
      right: 50%;
      width: 10px;
      height: 10px;
      animation: pulse 8s ease-in-out infinite;
    }

    &.dot-6 {
      top: 70%;
      left: 80%;
      width: 18px;
      height: 18px;
      animation: pulse 9s ease-in-out infinite;
    }
  }
}

// 动画定义
@keyframes flowLeftToRight {
  0% {
    transform: translateX(0);
    opacity: 0;
  }
  10% {
    opacity: 0.4;
  }
  90% {
    opacity: 0.4;
  }
  100% {
    transform: translateX(calc(100vw + 200px));
    opacity: 0;
  }
}

@keyframes fadeInOut {
  0%, 100% {
    opacity: 0.2;
  }
  50% {
    opacity: 0.6;
  }
}

@keyframes rotate {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

@keyframes pulse {
  0%, 100% {
    transform: rotate(45deg) scale(1);
    opacity: 0.6;
  }
  50% {
    transform: rotate(45deg) scale(1.2);
    opacity: 0.8;
  }
}

@keyframes expand {
  0%, 100% {
    width: 80px;
    opacity: 0.6;
  }
  50% {
    width: 120px;
    opacity: 0.8;
  }
}

.title {
  margin: 0px auto 30px auto;
  text-align: center;
  color: #333;
  font-weight: 600;
  font-size: 24px;
}

.login-form {
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  width: 400px;
  padding: 30px 30px 20px 30px;
  z-index: 10;
  box-shadow: 0 20px 40px rgba(10, 25, 47, 0.3);
  border: 1px solid rgba(100, 255, 218, 0.2);
  
  .el-input {
    height: 42px;
    input {
      height: 42px;
      border-radius: 8px;
      border: 1px solid #e4e7ed;
      transition: all 0.3s ease;
      
      &:focus {
        border-color: #64FFDA;
        box-shadow: 0 0 0 2px rgba(100, 255, 218, 0.2);
      }
    }
  }
  
  .input-icon {
    height: 42px;
    width: 16px;
    margin-left: 4px;
    color: #8892B0;
  }
  
  .el-button--primary {
    background: linear-gradient(135deg, #64FFDA 0%, #4ECDC4 100%);
    border: none;
    border-radius: 8px;
    height: 42px;
    font-weight: 600;
    transition: all 0.3s ease;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 8px 25px rgba(100, 255, 218, 0.4);
    }
  }
}

.login-tip {
  font-size: 13px;
  text-align: center;
  color: #bfbfbf;
}

.login-code {
  width: 33%;
  height: 42px;
  float: right;
  
  img {
    cursor: pointer;
    vertical-align: middle;
    border-radius: 6px;
  }
}

.el-login-footer {
  height: 40px;
  line-height: 40px;
  position: fixed;
  bottom: 0;
  width: 100%;
  text-align: center;
  color: rgba(100, 255, 218, 0.8);
  font-family: Arial;
  font-size: 12px;
  letter-spacing: 1px;
  z-index: 10;
  background: rgba(10, 25, 47, 0.8);
  backdrop-filter: blur(10px);
}

.login-code-img {
  height: 42px;
}

// 响应式设计
@media (max-width: 768px) {
  .login-form {
    width: 90%;
    margin: 0 20px;
    padding: 25px 20px 15px 20px;
  }
  
  .data-flow-lines .flow-line {
    width: 150px;
  }
  
  .tech-shapes .shape {
    &.shape-1 {
      width: 40px;
      height: 40px;
    }
    
    &.shape-2 {
      width: 30px;
      height: 30px;
    }
    
    &.shape-3 {
      width: 60px;
    }
  }
}
</style>
