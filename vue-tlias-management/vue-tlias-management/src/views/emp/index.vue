<script setup>
import { ref, watch, onMounted } from "vue";
import {
  queryPageApi,
  addApi,
  queryInfoApi,
  updateApi,
  deleteApi,
} from "@/api/emp";
import { queryAllApi as queryAllDeptApi } from "@/api/dept";
import { ElMessage, ElMessageBox } from "element-plus";

//定义元数据
//职位列表数据
const jobs = ref([
  { name: "班主任", value: 1 },
  { name: "讲师", value: 2 },
  { name: "学工主管", value: 3 },
  { name: "教研主管", value: 4 },
  { name: "咨询师", value: 5 },
  { name: "其他", value: 6 },
  { name: "校长", value: 7 },
]);
//性别列表数据
const genders = ref([
  { name: "男", value: 1 },
  { name: "女", value: 2 },
]);

//token
const token = ref("");

//获取token
const getToken = () => {
  const loginUser = JSON.parse(localStorage.getItem("loginUser"));
  if (loginUser && loginUser.token) {
    token.value = loginUser.token;
  }
};

//声明表单搜索框里的数据存放的位置
const empForm = ref({
  name: "",
  gender: "",
  date: [],
  begin: "",
  end: "",
});
//监听表单里日期的变化
watch(
  () => empForm.value.date,
  (newValue) => {
    if (newValue.length == 2) {
      empForm.value.begin = newValue[0];
      empForm.value.end = newValue[1];
    } else {
      empForm.value.begin = "";
      empForm.value.end = "";
    }
  }
);

//定义查询的函数
const sreach = async () => {
  const result = await queryPageApi(
    empForm.value.name,
    empForm.value.gender,
    empForm.value.begin,
    empForm.value.end,
    currentPage.value,
    pageSize.value
  );
  if (result.code) {
    empList.value = result.data.rows;
    total.value = result.data.total;
  }
};

//定义钩子函数
onMounted(() => {
  sreach(); //插叙员工数据
  queryAllDepts(); //查询部门数据
  getToken(); //获取token
});

//查询所有部门信息
const deptList = ref([]);
const queryAllDepts = async () => {
  const result = await queryAllDeptApi();
  if (result.code) {
    deptList.value = result.data;
  }
};

//定义清空的函数
const clear = () => {
  empForm.value = {
    name: "",
    gender: "",
    date: [],
    begin: "",
    end: "",
  };
  sreach();
};

//声明表格展示的数据
const empList = ref([]);

const currentPage = ref(1); //页数
const pageSize = ref(10); //每页条数
const background = ref(false); //背景色

const total = ref(0); //总条数

//改变每页条数
const handleSizeChange = (val) => {
  sreach();
};
//改变页数
const handleCurrentChange = (val) => {
  sreach();
};

//新增员工
const addEmp = () => {
  dialogVisible.value = true;
  dialogTitle.value = "新增员工";
  employee.value = {
    username: "",
    name: "",
    gender: "",
    phone: "",
    job: "",
    salary: "",
    deptId: "",
    entryDate: "",
    image: "",
    exprList: [],
  };
  if (employeeFormRef.value) {
    employeeFormRef.value.resetFields();
  }
};

//新增/修改表单
const employeeFormRef = ref(); //表单引用
const employee = ref({
  username: "",
  name: "",
  gender: "",
  phone: "",
  job: "",
  salary: "",
  deptId: "",
  entryDate: "",
  image: "",
  exprList: [],
});

// 控制弹窗
const dialogVisible = ref(false);
const dialogTitle = ref("新增员工");

//文件上传
// 图片上传成功后触发
const handleAvatarSuccess = (response, uploadFile) => {
  employee.value.image = response.data;
};
// 文件上传之前触发
const beforeAvatarUpload = (rawFile) => {
  if (rawFile.type !== "image/jpeg" && rawFile.type !== "image/png") {
    ElMessage.error("只支持上传图片");
    return false;
  } else if (rawFile.size / 1024 / 1024 > 10) {
    ElMessage.error("只能上传10M以内图片");
    return false;
  }
  return true;
};

//添加工作经理
const addExprItem = () => {
  employee.value.exprList.push({
    company: "",
    job: "",
    begin: "",
    end: "",
    exprDate: [],
  });
};

//删除工作经历
const delExprItem = (index) => {
  employee.value.exprList.splice(index, 1);
};

//监听-employee员工对象中的工作经历数据
watch(
  () => employee.value.exprList,
  (newValue) => {
    if (employee.value.exprList && employee.value.exprList.length > 0) {
      newValue.forEach((expr) => {
        expr.begin = expr.exprDate[0];
        expr.end = expr.exprDate[1];
      });
    }
  },
  { deep: true }
);

//保存/修改员工
const save = async () => {
  //表单校验
  if (!employeeFormRef.value) return;
  employeeFormRef.value.validate(async (valid) => {
    if (valid) {
      let result;
      if (employee.value.id) {
        result = await updateApi(employee.value);
      } else {
        result = await addApi(employee.value);
      }
      if (result.code) {
        ElMessage.success("保存成功");
        dialogVisible.value = false;
        sreach();
      } else {
        ElMessage.error(result.msg);
      }
    } else {
      ElMessage.error("表单校验不通过");
    }
  });
};

// 验证规则
const rules = ref({
  username: [
    { required: true, message: "请输入用户名", trigger: "blur" },
    {
      min: 2,
      max: 20,
      message: "用户名长度应在2到20个字符之间",
      trigger: "blur",
    },
  ],
  name: [
    { required: true, message: "请输入姓名", trigger: "blur" },
    {
      min: 2,
      max: 10,
      message: "姓名长度应在2到10个字符之间",
      trigger: "blur",
    },
  ],
  gender: [{ required: true, message: "请选择性别", trigger: "change" }],
  phone: [
    { required: true, message: "请输入手机号", trigger: "blur" },
    { pattern: /^1\d{10}$/g, message: "请输入有效的手机号", trigger: "blur" },
  ],
});

//编辑员工
const edit = async (id) => {
  const result = await queryInfoApi(id);
  if (result.code) {
    dialogVisible.value = true;
    dialogTitle.value = "修改员工";
    employee.value = result.data;
  }
  //对工作经历进行处理
  let exprList = employee.value.exprList;
  if (exprList && exprList.length > 0) {
    exprList.forEach((expr) => {
      expr.exprDate = [expr.begin, expr.end];
    });
  }
};

//删除员工
const deleteById = async (id) => {
  ElMessageBox.confirm("确定删除吗", "提示", {
    confirmButtonText: "确认",
    cancelButtonText: "取消",
    type: "warning",
  })
    .then(async () => {
      //确认
      const result = await deleteApi(id);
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

//批量删除员工
const SelectedIds = ref([]); //存放选中数据
//复选框勾选后执行的函数,value为选中的数据(数组)
const handleSelectionChange = (val) => {
  SelectedIds.value = val.map((emp) => {
    return emp.id;
  });
};

const deleteByIds = async () => {
  ElMessageBox.confirm("确定删除吗", "提示", {
    confirmButtonText: "确认",
    cancelButtonText: "取消",
    type: "warning",
  })
    .then(async () => {
      //确认
      if (SelectedIds.value && SelectedIds.value.length > 0) {
        const result = await deleteApi(SelectedIds.value);
        if (result.code) {
          ElMessage.success("删除成功");
          sreach();
        } else {
          ElMessage.error(result.msg);
        }
      } else {
        ElMessage.info("您没有选择要删除的数据");
      }
    })
    .catch(() => {
      //取消
      ElMessage.info("已取消删除");
    });
};
</script>

<template>
  <h2>员工管理</h2>
  <!-- 表单的搜索框 -->
  <div class="container">
    <el-form :inline="true" :model="empForm" class="demo-form-inline">
      <el-form-item label="姓名">
        <el-input v-model="empForm.name" placeholder="请输入姓名" clearable />
      </el-form-item>

      <el-form-item label="性别">
        <el-select v-model="empForm.gender" placeholder="请选择" clearable>
          <el-option label="男" value="1" />
          <el-option label="女" value="2" />
        </el-select>
      </el-form-item>

      <el-form-item label="入职日期">
        <el-date-picker
          v-model="empForm.date"
          type="daterange"
          range-separator="到"
          start-placeholder="开始时间"
          end-placeholder="结束时间"
          value-format="YYYY-MM-DD"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="sreach">查询</el-button>
        <el-button type="info" @click="clear">清空</el-button>
      </el-form-item>
    </el-form>
  </div>

  <!-- 添加和删除按钮 -->
  <div class="container">
    <el-button type="primary" @click="addEmp">+添加员工</el-button>
    <el-button type="danger" @click="deleteByIds">-删除员工</el-button>
  </div>

  <!-- 员工列表的显示 -->
  <div class="container">
    <el-table
      :data="empList"
      border
      style="width: 100%"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column prop="name" label="姓名" width="100" align="center" />
      <el-table-column label="性别" width="100" align="center">
        <template #default="scope">
          {{ scope.row.gender === 1 ? "男" : "女" }}
        </template>
      </el-table-column>
      <el-table-column label="头像" width="180" align="center">
        <template #default="scope">
          <img :src="scope.row.image" height="50px" />
        </template>
      </el-table-column>
      <el-table-column
        prop="deptName"
        label="所属部门"
        width="180"
        align="center"
      />
      <el-table-column label="职位" width="150" align="center">
        <template #default="scope">
          <span v-if="scope.row.job == 1">班主任</span>
          <span v-else-if="scope.row.job == 2">讲师</span>
          <span v-else-if="scope.row.job == 3">学工主管</span>
          <span v-else-if="scope.row.job == 4">教研主管</span>
          <span v-else-if="scope.row.job == 5">咨询师</span>
          <span v-else>其他</span>
        </template>
      </el-table-column>
      <el-table-column
        prop="entryDate"
        label="入职时间"
        width="180"
        align="center"
      />
      <el-table-column
        prop="updateTime"
        label="最后操作时间"
        width="180"
        align="center"
      />
      <el-table-column label="操作" align="center">
        <template #default="scope">
          <el-button type="primary" size="small" @click="edit(scope.row.id)"
            ><el-icon><EditPen /></el-icon>编辑</el-button
          >
          <el-button
            type="danger"
            size="small"
            @click="deleteById(scope.row.id)"
            ><el-icon><Delete /></el-icon>删除</el-button
          >
        </template>
      </el-table-column>
    </el-table>
  </div>

  <!-- 分页 -->
  <div class="container">
    <el-pagination
      v-model:current-page="currentPage"
      v-model:page-size="pageSize"
      :page-sizes="[5, 10, 20, 50, 75, 100]"
      :background="background"
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />
  </div>

  <!-- 新增/修改员工的对话框 -->
  <el-dialog v-model="dialogVisible" :title="dialogTitle">
    <el-form
      ref="employeeFormRef"
      :rules="rules"
      :model="employee"
      label-width="80px"
    >
      <!-- 基本信息 -->
      <!-- 第一行 -->
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="用户名" prop="username">
            <el-input
              v-model="employee.username"
              placeholder="请输入员工用户名，2-20个字"
            ></el-input>
          </el-form-item>
        </el-col>

        <el-col :span="12">
          <el-form-item label="姓名" prop="name">
            <el-input
              v-model="employee.name"
              placeholder="请输入员工姓名，2-10个字"
            ></el-input>
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 第二行 -->
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="性别" prop="gender">
            <el-select
              v-model="employee.gender"
              placeholder="请选择性别"
              style="width: 100%"
            >
              <el-option
                v-for="g in genders"
                :key="g.value"
                :label="g.name"
                :value="g.value"
              ></el-option>
            </el-select>
          </el-form-item>
        </el-col>

        <el-col :span="12">
          <el-form-item label="手机号" prop="phone">
            <el-input
              v-model="employee.phone"
              placeholder="请输入员工手机号"
            ></el-input>
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 第三行 -->
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="职位">
            <el-select
              v-model="employee.job"
              placeholder="请选择职位"
              style="width: 100%"
            >
              <el-option
                v-for="j in jobs"
                :key="j.value"
                :label="j.name"
                :value="j.value"
              ></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="薪资">
            <el-input
              v-model="employee.salary"
              placeholder="请输入员工薪资"
            ></el-input>
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 第四行 -->
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="所属部门">
            <el-select
              v-model="employee.deptId"
              placeholder="请选择部门"
              style="width: 100%"
            >
              <el-option
                v-for="d in deptList"
                :key="d.id"
                :label="d.name"
                :value="d.id"
              ></el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="入职日期">
            <el-date-picker
              v-model="employee.entryDate"
              type="date"
              style="width: 100%"
              placeholder="选择日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
            ></el-date-picker>
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 第五行 -->
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="头像">
            <el-upload
              class="avatar-uploader"
              action="/api/upload"
              :headers="{ token: token }"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
              :before-upload="beforeAvatarUpload"
            >
              <img v-if="employee.image" :src="employee.image" class="avatar" />
              <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
            </el-upload>
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 工作经历 -->
      <!-- 第六行 -->
      <el-row :gutter="10">
        <el-col :span="24">
          <el-form-item label="工作经历">
            <el-button type="success" size="small" @click="addExprItem"
              >+ 添加工作经历</el-button
            >
          </el-form-item>
        </el-col>
      </el-row>

      <!-- 第七行 ...  工作经历 -->
      <el-row :gutter="3" v-for="(expr, index) in employee.exprList">
        <el-col :span="10">
          <el-form-item size="small" label="时间" label-width="80px">
            <el-date-picker
              type="daterange"
              v-model="expr.exprDate"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
            ></el-date-picker>
          </el-form-item>
        </el-col>

        <el-col :span="6">
          <el-form-item size="small" label="公司" label-width="60px">
            <el-input
              placeholder="请输入公司名称"
              v-model="expr.company"
            ></el-input>
          </el-form-item>
        </el-col>

        <el-col :span="6">
          <el-form-item size="small" label="职位" label-width="60px">
            <el-input placeholder="请输入职位" v-model="expr.job"></el-input>
          </el-form-item>
        </el-col>

        <el-col :span="2">
          <el-form-item size="small" label-width="0px">
            <el-button type="danger" @click="delExprItem(index)"
              >- 删除</el-button
            >
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>

    <!-- 底部按钮 -->
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </span>
    </template>
  </el-dialog>
</template>

<style scoped>
/* page background and header */
:root {
  --card-bg: #ffffff;
  --muted: #6b7280;
}

h2 {
  font-size: 22px;
  font-weight: 700;
  margin: 12px 0 8px;
  padding: 12px 18px;
  background: linear-gradient(
    90deg,
    rgba(59, 130, 246, 0.12),
    rgba(99, 102, 241, 0.06)
  );
  border-radius: 8px;
  color: #334155;
  box-shadow: 0 1px 0 rgba(0, 0, 0, 0.02) inset;
}

/* container becomes a card with padding */
.container {
  margin: 14px 0;
  background: var(--card-bg);
  padding: 14px;
  border-radius: 10px;
  box-shadow: 0 6px 18px rgba(16, 24, 40, 0.04);
  border: 1px solid rgba(15, 23, 42, 0.03);
}

/* form spacing tweaks */
.demo-form-inline .el-form-item {
  margin-bottom: 12px;
}

.demo-form-inline .el-button {
  margin-right: 8px;
}

/* action buttons */
.container > .el-button + .el-button {
  margin-left: 8px;
}

/* table appearance */
.el-table {
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid rgba(15, 23, 42, 0.04);
}

.el-table th {
  background: linear-gradient(180deg, #fbfdff, #f6f9ff);
  color: #475569;
  font-weight: 600;
}

.el-table td,
.el-table th {
  text-align: center;
  vertical-align: middle;
}

.el-table__row:hover td {
  background: rgba(99, 102, 241, 0.04);
}

/* avatar and uploader */
.avatar {
  height: 48px;
  border-radius: 6px;
  object-fit: cover;
  box-shadow: 0 2px 8px rgba(2, 6, 23, 0.06);
}
.avatar-uploader .avatar {
  width: 86px;
  height: 86px;
  display: block;
  border-radius: 8px;
}
.avatar-uploader .el-upload {
  border: 1px dashed var(--el-border-color);
  border-radius: 8px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: border-color 0.18s ease, box-shadow 0.18s ease;
  padding: 6px;
}
.avatar-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
  box-shadow: 0 6px 18px rgba(59, 130, 246, 0.06);
}
.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 86px;
  height: 86px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 6px;
  border: 1px dashed var(--el-border-color);
}

/* dialog tweaks */
.el-dialog__body {
  padding: 18px 24px;
}
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding: 12px 24px 18px;
}

/* work experience rows */
[v-for] .el-form-item {
  margin-bottom: 8px;
}

/* pagination */
.el-pagination {
  display: flex;
  justify-content: center;
  padding: 8px 0;
}

/* responsive */
@media (max-width: 920px) {
  .container {
    padding: 12px;
  }
  h2 {
    font-size: 18px;
  }
  .avatar-uploader .avatar,
  .el-icon.avatar-uploader-icon {
    width: 64px;
    height: 64px;
  }
}
</style>
