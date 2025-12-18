<script setup>
import { ref, onMounted } from "vue";
import { queryAllClazzApi } from "../../api/clazz";
import { Key, Phone } from "@element-plus/icons-vue";
import {
  queryPageApi,
  addApi,
  queryInfoApi,
  updateApi,
  deleteByIdApi,
  vioApi,
} from "../../api/student";
import { ElMessage, ElMessageBox } from "element-plus";

const studentform = ref({
  name: "",
  degree: "",
  clazzId: "",
});

//分页查询
const sreach = async () => {
  const result = await queryPageApi(
    studentform.value.name,
    studentform.value.degree,
    studentform.value.clazzId,
    currentPage.value,
    pageSize.value
  );
  if (result.code) {
    studentData.value = result.data.rows;
    total.value = result.data.total;
  }
};

const studentData = ref([]);

//清空
const clear = () => {
  studentform.value = {
    name: "",
    degree: "",
    clazzId: "",
  };
  sreach();
};

//创建班级列表
const clazzList = ref([]);
//查询所有班级信息
const queryAllClazz = async () => {
  const result = await queryAllClazzApi();
  if (result.code) {
    clazzList.value = result.data;
  }
};

//定义钩子函数
onMounted(() => {
  sreach();
  queryAllClazz(); //查询所有班级
});

const currentPage = ref(1);
const pageSize = ref(10);
const disabled = ref(false);
const handleSizeChange = (val) => {
  sreach();
};
const handleCurrentChange = (val) => {
  sreach();
};
const total = ref(0);

// 根据 clazzId 返回班级名称
const getClazzName = (id) => {
  const c = clazzList.value.find((item) => item.id === id);
  return c ? c.name : "";
};

//定义最高学历的数组
const degrees = ref([
  { name: "初中", value: 1 },
  { name: "高中", value: 2 },
  { name: "大专", value: 3 },
  { name: "本科", value: 4 },
  { name: "硕士", value: 5 },
  { name: "博士", value: 6 },
]);
//定义性别数组
const genders = ref([
  { name: "男", value: 1 },
  { name: "女", value: 2 },
]);
//是否院校选项
const isColleges = ref([
  { name: "是", value: 1 },
  { name: "否", value: 0 },
]);

const dialogFormVisible = ref(false);
const dialogTitle = ref();

//定义学生这个类
const student = ref({
  name: "",
  no: "",
  gender: "",
  phone: "",
  degree: "",
  clazzId: "",
  idCard: "",
  isCollege: "",
  address: "",
  graduationDate: "",
});

const addstudent = () => {
  dialogFormVisible.value = true;
  dialogTitle.value = "新增学生";
  student.value = {
    name: "",
    no: "",
    gender: "",
    phone: "",
    degree: "",
    clazzId: "",
    idCard: "",
    isCollege: "",
    address: "",
    graduationDate: "",
  };
  if (studentFormRef.value) {
    studentFormRef.value.resetFields();
  }
};

//定义添加/编辑的确认按钮
const save = async () => {
  if (!studentFormRef.value) return;
  studentFormRef.value.validate(async (valid) => {
    if (valid) {
      let result;
      if (student.value.id) {
        result = await updateApi(student.value);
      } else {
        result = await addApi(student.value);
      }
      if (result.code) {
        ElMessage.success("保存成功");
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

const edit = async (id) => {
  const result = await queryInfoApi(id);
  if (result.code) {
    dialogFormVisible.value = true;
    dialogTitle.value = "修改班级";
    student.value = result.data;
  }
  if (studentFormRef.value) {
    studentFormRef.value.resetFields();
  }
};

//获取表单引用
const studentFormRef = ref();
//验证规则
const rules = ref({
  name: [
    { required: true, message: "请输入姓名", trigger: "blur" },
    {
      min: 2,
      max: 20,
      message: "姓名长度应在2到10个字符之间",
      trigger: "blur",
    },
  ],
  no: [
    { required: true, message: "请输入学号", trigger: "blur" },
    { pattern: /^.{10}$/, message: "学号必须为10个字符", trigger: "blur" },
  ],
  gender: [{ required: true, message: "请选择性别", trigger: "change" }],
  phone: [
    { required: true, message: "请输入手机号", trigger: "blur" },
    { pattern: /^1\d{10}$/g, message: "请输入有效的手机号", trigger: "blur" },
  ],
  idCard: [
    { required: true, message: "请输入身份证号", trigger: "blur" },
    {
      pattern:
        /(^[1-9]\d{5}(18|19|([23]\d))\d{2}((0[1-9])|(10|11|12))(([0-2][1-9])|10|20|30|31)\d{3}[0-9Xx]$)|(^[1-9]\d{5}\d{2}((0[1-9])|(10|11|12))(([0-2][1-9])|10|20|30|31)\d{3}$)/,
      message: "请输入有效的身份证号",
      trigger: "blur",
    },
  ],
  isCollege: [{ required: true, message: "请选择", trigger: "change" }],
});

//删除学生
const delById = async (id) => {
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

//批量删除

//批量删除员工
const SelectedIds = ref([]); //存放选中数据
//复选框勾选后执行的函数,val为选中的数据(数组)
const handleSelectionChange = (val) => {
  SelectedIds.value = val.map((student) => {
    return student.id;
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
        const result = await deleteByIdApi(SelectedIds.value);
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

const vioForm = ref({
  score: "0",
});

const dialogVio = ref(false);
// 当前处理违纪的学生 id
const currentVioId = ref(null);

// 打开违纪对话框（只在前端收集分数）
const openVio = (id) => {
  currentVioId.value = id;
  vioForm.value.score = "0";
  dialogVio.value = true;
};

// 发送违纪分数到后端并处理返回
const submitVio = async () => {
  if (!currentVioId.value) return;
  const score = vioForm.value.score;
  const result = await vioApi(currentVioId.value, score);
  if (result && result.code) {
    ElMessage.success("违纪处理成功");
    dialogVio.value = false;
    sreach();
  } else {
    ElMessage.error(result.msg || "处理失败");
  }
};

// 兼容现有调用：直接调用 vioApi（保留）
const vio = async (id, score) => {
  return await vioApi(id, score);
};
</script>

<template>
  <h2>学员管理</h2>
  <!-- 表单 -->
  <div class="container">
    <el-form :inline="true" :model="studentform" class="demo-form-inline">
      <el-form-item label="姓名：">
        <el-input
          v-model="studentform.name"
          placeholder="请输入姓名"
          clearable
        />
      </el-form-item>
      <el-form-item label="最高学历">
        <el-select v-model="studentform.degree" placeholder="请选择" clearable>
          <el-option
            v-for="d in degrees"
            :key="d.value"
            :label="d.name"
            :value="d.value"
          ></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="班级">
        <el-select v-model="studentform.clazzId" placeholder="请选择" clearable>
          <el-option
            v-for="clazz in clazzList"
            :key="clazz.id"
            :label="clazz.name"
            :value="clazz.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="sreach">查询</el-button>
        <el-button type="info" @click="clear">清空</el-button>
      </el-form-item>
    </el-form>
  </div>

  <!-- 增加/批量删除按钮 -->
  <div class="container">
    <el-button type="success" @click="addstudent">+ 添加学员</el-button>
    <el-button type="danger" @click="deleteByIds">- 批量删除</el-button>
  </div>

  <!-- 表格 -->
  <div class="container">
    <el-table
      :data="studentData"
      border
      style="width: 100%"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="30" align="center" />
      <el-table-column prop="name" label="姓名" width="90" align="center" />
      <el-table-column prop="no" label="学号" width="130" align="center" />
      <el-table-column prop="clazzId" label="班级" width="150" align="center">
        <template #default="scope">
          {{ getClazzName(scope.row.clazzId) }}
        </template>
      </el-table-column>
      <el-table-column label="性别" width="80" align="center">
        <template #default="scope">
          {{ scope.row.gender === 1 ? "男" : "女" }}
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号" width="150" align="center" />
      <el-table-column label="最高学历" width="90" align="center">
        <template #default="scope">
          <span v-if="scope.row.degree == 1">初中</span>
          <span v-else-if="scope.row.degree == 2">高中</span>
          <span v-else-if="scope.row.degree == 3">大专</span>
          <span v-else-if="scope.row.degree == 4">本科</span>
          <span v-else-if="scope.row.degree == 5">硕士</span>
          <span v-else-if="scope.row.degree == 6">博士</span>
          <span v-else>其他</span>
        </template>
      </el-table-column>
      <el-table-column
        prop="violationCount"
        label="违纪次数"
        width="80"
        align="center"
      />
      <el-table-column
        prop="violationScore"
        label="违纪扣分"
        width="80"
        align="center"
      />
      <el-table-column
        prop="updateTime"
        label="最后修改时间"
        width="180"
        align="center"
      />
      <el-table-column label="操作" align="center">
        <template #default="scope">
          <el-button type="success" @click="edit(scope.row.id)">编辑</el-button>
          <el-button type="warning" @click="openVio(scope.row.id)"
            >违纪</el-button
          >
          <el-button type="danger" @click="delById(scope.row.id)"
            >删除</el-button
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
      :page-sizes="[5, 10, 15, 20, 50, 100]"
      :background="background"
      :disabled="disabled"
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />
  </div>

  <!-- 新增学生/编辑的对话框 -->
  <el-dialog v-model="dialogFormVisible" :title="dialogTitle">
    <el-form
      ref="studentFormRef"
      :model="student"
      :rules="rules"
      label-width="120px"
      size="large"
    >
      <el-row :gutter="28">
        <el-col :xs="24" :sm="12">
          <el-form-item label="姓名" prop="name">
            <el-input
              v-model="student.name"
              size="large"
              placeholder="请输入学生姓名"
              clearable
            ></el-input>
          </el-form-item>
        </el-col>

        <el-col :xs="24" :sm="12">
          <el-form-item label="学号" prop="no">
            <el-input
              v-model="student.no"
              size="large"
              placeholder="请输入学生学号"
              clearable
            ></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="28">
        <el-col :xs="24" :sm="12">
          <el-form-item label="性别" prop="gender">
            <el-select
              v-model="student.gender"
              placeholder="请选择性别"
              size="large"
              clearable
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

        <el-col :xs="24" :sm="12">
          <el-form-item label="手机号" prop="phone">
            <el-input
              v-model="student.phone"
              size="large"
              placeholder="请输入学生手机号"
              clearable
            ></el-input>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="28">
        <el-col :xs="24" :sm="12">
          <el-form-item label="身份证" prop="idCard">
            <el-input
              v-model="student.idCard"
              size="large"
              placeholder="请输入学生身份证"
              clearable
            ></el-input>
          </el-form-item>
        </el-col>

        <el-col :xs="24" :sm="12">
          <el-form-item label="是否院校" prop="isCollege">
            <el-select
              v-model="student.isCollege"
              placeholder="请选择"
              size="large"
              clearable
              style="width: 100%"
            >
              <el-option
                v-for="c in isColleges"
                :key="c.value"
                :label="c.name"
                :value="c.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="28">
        <el-col :xs="24" :sm="12">
          <el-form-item label="联系地址" prop="address">
            <el-input
              v-model="student.address"
              size="large"
              placeholder="请输入学生联系地址"
              clearable
            ></el-input>
          </el-form-item>
        </el-col>

        <el-col :xs="24" :sm="12">
          <el-form-item label="最高学历" prop="degree">
            <el-select
              v-model="student.degree"
              placeholder="请选择最高学历"
              size="large"
              clearable
              style="width: 100%"
            >
              <el-option
                v-for="d in degrees"
                :key="d.value"
                :label="d.name"
                :value="d.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="28">
        <el-col :xs="24" :sm="12">
          <el-form-item label="毕业时间" prop="graduation">
            <el-date-picker
              v-model="student.graduationDate"
              type="date"
              size="large"
              placeholder="选择毕业时间"
              style="width: 100%"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
            >
            </el-date-picker>
          </el-form-item>
        </el-col>

        <el-col :xs="24" :sm="12">
          <el-form-item label="所属班级" prop="classId">
            <el-select
              v-model="student.clazzId"
              placeholder="请选择班级"
              size="large"
              clearable
              style="width: 100%"
            >
              <el-option
                v-for="c in clazzList"
                :key="c.id"
                :label="c.name"
                :value="c.id"
              ></el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取消</el-button>
        <el-button type="primary" @click="save">确认</el-button>
      </div>
    </template>
  </el-dialog>

  <!-- 违纪对话框 -->
  <el-dialog v-model="dialogVio" title="违纪扣分" width="500">
    <el-form :model="vioForm">
      <el-form-item label="请输入违纪扣分" :label-width="formLabelWidth">
        <el-input v-model="vioForm.score" autocomplete="off" />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogVio = false">取消</el-button>
        <el-button type="primary" @click="submitVio">确认</el-button>
      </div>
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
