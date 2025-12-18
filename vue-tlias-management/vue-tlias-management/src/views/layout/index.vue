<script setup>
// layout script (no imports needed; icons are globally registered in main.js)
import { ElMessage, ElMessageBox } from "element-plus";
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import router from "../../router";

const loginUserName = ref("");

onMounted(() => {
  const loginUser = JSON.parse(localStorage.getItem("loginUser"));
  if (loginUser && loginUser.name) {
    loginUserName.value = loginUser.name;
  }
});

const logout = () => {
  ElMessageBox.confirm("确定登出吗", "提示", {
    confirmButtonText: "确认",
    cancelButtonText: "取消",
    type: "warning",
  })
    .then(async () => {
      //确认
      ElMessage.success("退出成功");
      localStorage.removeItem("loginUser");
      router.push("/login");
    })
    .catch(() => {
      //取消
      ElMessage.info("已取消退出");
    });
};
</script>

<template>
  <div class="common-layout">
    <el-container>
      <!-- Header 区域 -->
      <el-header class="header">
        <span class="title">Tlias智能学习辅助系统</span>
        <span class="right_tool">
          <a href="">
            <el-icon><EditPen /></el-icon> 修改密码 &nbsp;&nbsp;&nbsp; |
            &nbsp;&nbsp;&nbsp;
          </a>
          <a href="javascript:;" @click="logout">
            <el-icon><SwitchButton /></el-icon> 退出登录【{{ loginUserName }}】
          </a>
        </span>
      </el-header>

      <el-container>
        <!-- 左侧菜单 -->
        <el-menu router>
          <el-menu-item index="/index">
            <el-icon><Menu /></el-icon>首页
          </el-menu-item>

          <el-sub-menu index="/manage">
            <template #title>
              <el-icon><HomeFilled /></el-icon>班级学员管理
            </template>
            <el-menu-item index="/clazz"
              ><el-icon><HelpFilled /></el-icon>班级管理</el-menu-item
            >
            <el-menu-item index="/stu"
              ><el-icon><UserFilled /></el-icon>学员管理</el-menu-item
            >
          </el-sub-menu>
          <!-- 系统信息管理 -->
          <el-sub-menu index="/system">
            <template #title>
              <el-icon><HomeFilled /></el-icon>系统信息管理
            </template>
            <el-menu-item index="/dept"
              ><el-icon><HelpFilled /></el-icon>部门管理</el-menu-item
            >
            <el-menu-item index="/emp"
              ><el-icon><UserFilled /></el-icon>员工管理</el-menu-item
            >
          </el-sub-menu>
          <!-- 数据统计管理 -->
          <el-sub-menu index="/report">
            <template #title>
              <el-icon><HomeFilled /></el-icon>数据统计管理
            </template>
            <el-menu-item index="/empReport"
              ><el-icon><Picture /></el-icon>员工信息统计</el-menu-item
            >
            <el-menu-item index="/stuReport"
              ><el-icon><Picture /></el-icon>学员信息统计</el-menu-item
            >
            <el-menu-item index="/log"
              ><el-icon><Document /></el-icon>日志信息</el-menu-item
            >
          </el-sub-menu>
        </el-menu>

        <el-main>
          <router-view></router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<style scoped>
.header {
  background-image: linear-gradient(
    to right,
    #00547d,
    #007fa4,
    #00aaa0,
    #00d072,
    #a8eb12
  );
}

.title {
  color: white;
  font-size: 40px;
  font-family: 楷体;
  line-height: 60px;
  font-weight: bolder;
}

.right_tool {
  float: right;
  line-height: 60px;
}

a {
  color: white;
  text-decoration: none;
}

.aside {
  width: 220px;
  border-right: 1px solid #ccc;
  height: 730px;
}
</style>
