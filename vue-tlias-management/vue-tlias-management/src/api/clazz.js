import request from "../utils/request";

//分页查询列表
export const queryPageApi = (name, begin, end, page, pageSize) =>
  request.get(
    `/clazzs?name=${name}&begin=${begin}&end=${end}&page=${page}&pageSize=${pageSize}`
  );

//添加班级
export const addApi = (clazz) => request.post("/clazzs", clazz);

//根据id查询
export const queryInfoApi = (id) => request.get(`/clazzs/${id}`);

//更新班级
export const updateApi = (clazz) => request.put("/clazzs", clazz);

//删除班级
export const deleteByIdApi = (id) => request.delete(`/clazzs/${id}`);

//遍历所有班级
export const queryAllClazzApi = () => request.get("/clazzs/list");
