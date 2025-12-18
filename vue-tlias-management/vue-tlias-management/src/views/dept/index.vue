<script setup>
//引入需要的组件
import { ref, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  queryAllApi,
  addApi,
  queryByIdApi,
  updateApi,
  deleteByIdApi,
} from "../../api/dept";

//显示列表函数
const sreach = async () => {
  const result = await queryAllApi();
  if (result.code) {
    deptList.value = result.data;
  }
};

//钩子函数
onMounted(() => {
  sreach();
});

//定义一个dept用来记录name
const dept = ref({
  name: "",
});

//定义一个数组用来存放部门列表
const deptList = ref([]);

//定义一个变量用来控制对话框的显示与隐藏
const dialogFormVisible = ref(false);

//为点击添加按钮
const add = () => {
  formTitle.value = "添加部门";
  dialogFormVisible.value = true;
  dept.value = {
    name: "",
  };
  if (deptFormRef.value) {
    deptFormRef.value.resetFields();
  }
};

//添加部门或更新部门
const save = async () => {
  //表单的校验
  if (!deptFormRef.value) return;
  deptFormRef.value.validate(async (valid) => {
    //valid表示是否校验通过：true/false
    if (valid) {
      //通过
      let result;
      if (dept.value.id) {
        result = await updateApi(dept.value);
      } else {
        result = await addApi(dept.value);
      }
      if (result.code) {
        ElMessage.success("操作成功");
        dialogFormVisible.value = false;
        sreach();
      } else {
        ElMessage.error(result.msg);
      }
    } else {
      ElMessage.error("表单校验不通过");
    }
  });
};

//定义一个变量用来存放对话框标题(即添加部门或编辑部门)
const formTitle = ref("");

//定义对话框限制规则
const rules = {
  name: [
    { required: true, message: "部门名称不能为空", trigger: "blur" },
    { min: 2, max: 10, message: "长度在 2 到 10 个字符", trigger: "blur" },
  ],
};

//定义一个ref用来获取表单
const deptFormRef = ref();

//编辑
const edit = async (id) => {
  const result = await queryByIdApi(id);
  formTitle.value = "编辑部门";
  if (deptFormRef.value) {
    deptFormRef.value.resetFields();
  }
  if (result.code) {
    dialogFormVisible.value = true;
    dept.value = result.data;
  }
};

//删除
const delById = async (id) => {
  //弹出确认框
  ElMessageBox.confirm("确定删除吗", "提示", {
    confirmButtonText: "确认",
    cancelButtonText: "取消",
    type: "warning",
  })
    .then(async () => {
      //确认
      const result = await deleteByIdApi(id);
      if (result.code) {
        ElMessage.success("删除成功");
        sreach();
      } else {
        ElMessage.error(result.msg);
      }
    })
    .catch(() => {
      //取消
      ElMessage.info("已取消删除");
    });
};
</script>

<template>
  <h2>部门管理</h2>
  <div class="container toolbar">
    <el-button type="primary" @click="add()">+ 添加部门</el-button>
  </div>

  <!-- 表格 -->
  <div class="container">
    <el-table :data="deptList" border style="width: 100%">
      <el-table-column type="index" label="序号" width="100" align="center" />
      <el-table-column
        prop="name"
        label="部门名称"
        width="260"
        align="center"
      />
      <el-table-column
        prop="updateTime"
        label="最后更改时间"
        width="300"
        align="center"
      />
      <el-table-column label="操作" align="center">
        <template #default="scope">
          <el-button type="primary" size="small" @click="edit(scope.row.id)"
            ><el-icon><EditPen /></el-icon>编辑</el-button
          >
          <el-button type="danger" size="small" @click="delById(scope.row.id)"
            ><el-icon><Delete /></el-icon>删除</el-button
          >
        </template>
      </el-table-column>
    </el-table>
  </div>

  <!-- 对话框 -->
  <el-dialog v-model="dialogFormVisible" :title="formTitle" width="500">
    <el-form :model="dept" :rules="rules" ref="deptFormRef">
      <el-form-item label="部门名称" label-width="80px" prop="name">
        <el-input v-model="dept.name" />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取消</el-button>
        <el-button type="primary" @click="save">确定</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<style scoped>
/* page header */
h2 {
  font-size: 22px;
  color: #2c3e50;
  margin: 8px 0 12px;
  font-weight: 600;
}

/* container spacing and toolbar layout */
.container {
  margin: 20px 0;
}
.container.toolbar {
  display: flex;
  justify-content: flex-end;
  align-items: center;
}

/* table card look */
.el-table {
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 6px 18px rgba(35, 47, 63, 0.06);
  background: #ffffff;
}
.el-table ::v-deep .el-table__header th {
  background: linear-gradient(90deg, #f7f9fb, #eef4fb);
  color: #34495e;
}
.el-table ::v-deep .cell {
  color: #2f3b4a;
}

/* buttons spacing inside actions */
.el-table ::v-deep .el-button {
  margin: 0 6px;
}

/* dialog footer alignment */
.dialog-footer {
  text-align: right;
}

/* small screens */
@media (max-width: 600px) {
  h2 {
    font-size: 18px;
  }
  .container.toolbar {
    justify-content: center;
  }
  .el-table {
    font-size: 13px;
  }
}
</style>
