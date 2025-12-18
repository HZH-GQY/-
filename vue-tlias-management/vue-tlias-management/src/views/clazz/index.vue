<script setup>
import { ref, watch, onMounted } from "vue";
import {
  queryPageApi,
  addApi,
  queryInfoApi,
  updateApi,
  deleteByIdApi,
} from "../../api/clazz";
import { queryAllEmpApi } from "../../api/emp";
import { ElMessage, ElMessageBox } from "element-plus";

const clazzForm = ref({
  name: "",
  clazzDate: [],
  begin: "",
  end: "",
});

const subjects = ref([
  { name: "Java", value: "1" },
  { name: "前端", value: "2" },
  { name: "大数据", value: "3" },
  { name: "Python", value: "4" },
  { name: "Go", value: "5" },
  { name: "嵌入式", value: "6" },
]);

const clazzList = ref([]);

const currentPage = ref(1);
const pageSize = ref(10);
const background = ref(false);

const total = ref(0);

const handleSizeChange = (val) => {
  sreach();
};
const handleCurrentChange = (val) => {
  sreach();
};

//监听表单里的日期变化
watch(
  () => clazzForm.value.clazzDate,
  (newVal) => {
    if (newVal.length == 2) {
      clazzForm.value.begin = newVal[0];
      clazzForm.value.end = newVal[1];
    } else {
      clazzForm.value.begin = "";
      clazzForm.value.end = "";
    }
  }
);

//定义查询函数
const sreach = async () => {
  const result = await queryPageApi(
    clazzForm.value.name,
    clazzForm.value.begin,
    clazzForm.value.end,
    currentPage.value,
    pageSize.value
  );
  if (result.code) {
    clazzList.value = result.data.rows;
    total.value = result.data.total;
  }
};

//定义清空函数
const clear = () => {
  clazzForm.value = {
    name: "",
    clazzDate: [],
    begin: "",
    end: "",
  };
  sreach();
};

//定义钩子函数
onMounted(() => {
  sreach();
  queryAllEmp();
});

const dialogFormVisible = ref(false);
const dialogTitle = ref(false);

// 定义添加班级函数
const addClazz = () => {
  dialogTitle.value = "新增班级";
  dialogFormVisible.value = true;
  clazz.value = {
    name: "",
    room: "",
    beginDate: "",
    endDate: "",
    masterId: "",
    subject: "",
  };
  if (clazzFormRef.value) {
    clazzFormRef.value.resetFields();
  }
};

const clazz = ref({
  name: "",
  room: "",
  beginDate: "",
  endDate: "",
  masterId: "",
  subject: "",
});

const empList = ref([]);
//查询所有员工
const queryAllEmp = async () => {
  const result = await queryAllEmpApi();
  if (result.code) {
    empList.value = result.data;
  }
};
//定义保存班级函数
const save = async () => {
  if (!clazzFormRef.value) return;
  clazzFormRef.value.validate(async (valid) => {
    if (valid) {
      let result;
      if (clazz.value.id) {
        const subject = subjects.value.find(
          (s) => s.name == clazz.value.subject
        );
        if (subject) {
          // 将 clazz.subject 设置为 value
          clazz.value.subject = subject.value;
        }

        result = await updateApi(clazz.value);
      } else {
        result = await addApi(clazz.value);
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

// 验证规则
const rules = ref({
  name: [
    { required: true, message: "请输入班级名字", trigger: "blur" },
    {
      min: 2,
      max: 20,
      message: "用户名长度应在2到10个字符之间",
      trigger: "blur",
    },
  ],
  room: [
    { required: true, message: "请输入教室", trigger: "blur" },
    {
      min: 2,
      max: 10,
      message: "姓名长度应在2到10个字符之间",
      trigger: "blur",
    },
  ],
  beginDate: [{ required: true, message: "请选择开课时间", trigger: "change" }],
  endDate: [{ required: true, message: "请选择结课时间", trigger: "change" }],
  subject: [{ required: true, message: "请选择学科", trigger: "change" }],
});

const clazzFormRef = ref();

//编辑班级
const edit = async (id) => {
  const result = await queryInfoApi(id);
  if (result.code) {
    dialogFormVisible.value = true;
    dialogTitle.value = "修改班级";
    clazz.value = result.data;
    const subject = subjects.value.find((s) => s.value == clazz.value.subject);
    if (subject) {
      // 若找到，将学科字段替换为课程名称
      clazz.value.subject = subject.name;
    }
  }
};

//删除班级
const deleteById = (id) => {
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
  <h2>班级管理</h2>
  <!-- 搜索框 -->
  <div class="container">
    <el-form :inline="true" :model="clazzForm" class="demo-form-inline">
      <el-form-item label="班级名称">
        <el-input
          v-model="clazzForm.name"
          placeholder="请输入班级名称"
          clearable
        />
      </el-form-item>
      <el-form-item label="结课时间">
        <el-date-picker
          v-model="clazzForm.clazzDate"
          type="daterange"
          range-separator="至"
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

  <!-- 添加班级的按钮 -->
  <div class="container">
    <el-button type="primary" @click="addClazz">+新增班级</el-button>
  </div>

  <!--班级表格-->
  <div class="container">
    <el-table :data="clazzList" border style="width: 100%">
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column
        prop="name"
        label="班级名称"
        width="180"
        align="center"
      />
      <el-table-column
        prop="room"
        label="班级教室"
        width="100"
        align="center"
      />
      <el-table-column
        prop="masterName"
        label="班主任"
        width="100"
        align="center"
      />
      <el-table-column
        prop="beginDate"
        label="开课时间"
        width="150"
        align="center"
      />
      <el-table-column
        prop="endDate"
        label="结课时间"
        width="150"
        align="center"
      />
      <el-table-column prop="status" label="状态" width="100" align="center" />
      <el-table-column
        prop="updateTime"
        label="最后修改时间"
        width="180"
        align="center"
      />
      <el-table-column label="操作" align="center">
        <template #default="scope">
          <el-button type="primary" @click="edit(scope.row.id)"
            ><el-icon><EditPen /></el-icon>编辑</el-button
          >
          <el-button type="danger" @click="deleteById(scope.row.id)"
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
      :page-sizes="[5, 10, 20, 50, 100]"
      :background="background"
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />
  </div>

  <!-- 对话框 -->
  <el-dialog v-model="dialogFormVisible" :title="dialogTitle">
    <el-form
      ref="clazzFormRef"
      :rules="rules"
      :model="clazz"
      label-width="80px"
    >
      <el-form-item label="班级名称" prop="name" :label-width="formLabelWidth">
        <el-input
          v-model="clazz.name"
          placeholder="请输入班级名称"
          autocomplete="off"
        />
      </el-form-item>
      <el-form-item label="班级教室" prop="room" :label-width="formLabelWidth">
        <el-input
          v-model="clazz.room"
          placeholder="请输入教师名称"
          autocomplete="off"
        />
      </el-form-item>
      <el-form-item
        label="开课时间"
        prop="beginDate"
        :label-width="formLabelWidth"
      >
        <el-date-picker
          v-model="clazz.beginDate"
          type="date"
          placeholder="选择一个时间"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item
        label="结课时间"
        prop="endDate"
        :label-width="formLabelWidth"
      >
        <el-date-picker
          v-model="clazz.endDate"
          type="date"
          placeholder="选择一个时间"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="班主任" :label-width="formLabelWidth">
        <el-select
          v-model="clazz.masterId"
          placeholder="选择一个班主任"
          style="width: 100%"
        >
          <el-option
            v-for="emp in empList"
            :key="emp.id"
            :label="emp.name"
            :value="emp.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="学科" prop="subject" :label-width="formLabelWidth">
        <el-select
          v-model="clazz.subject"
          placeholder="选择一个学科"
          style="width: 100%"
        >
          <el-option
            v-for="s in subjects"
            :key="s.value"
            :label="s.name"
            :value="s.value"
          />
        </el-select>
      </el-form-item>
    </el-form>

    <template #footer>
      <span class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取消</el-button>
        <el-button type="primary" @click="save">确认</el-button>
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
