import request from "../utils/request";

//查询列表
export const queryAllApi = () => request.get("/depts");

//添加
export const addApi = (dept) => request.post("/depts", dept);

//根据id查询
export const queryByIdApi = (id) => request.get(`/depts/${id}`);

//编辑
export const updateApi = (dept) => request.put("/depts", dept);

//删除
export const deleteByIdApi = (id) => request.delete(`/depts?id=${id}`);
