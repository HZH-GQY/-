import request from "../utils/request";

//分页查询
export const queryPageApi = (name, degree, clazzId, page, pageSize) =>
  request.get(
    `/students?name=${name}&degree=${degree}&clazzId=${clazzId}&page=${page}&pageSize=${pageSize}`
  );

//添加学生
export const addApi = (student) => request.post("/students", student);

//根据id查询学生
export const queryInfoApi = (id) => request.get(`/students/${id}`);

//更新学生
export const updateApi = (student) => request.put("/students", student);

//删除学生
export const deleteByIdApi = (ids) => request.delete(`/students/${ids}`);

//学生违纪
export const vioApi = (id, score) =>
  request.put(`/students/violation/${id}/${score}`);
