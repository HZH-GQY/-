import request from "../utils/request";

//学员学历信息统计
export const studentDegreeData = () => request.get("/report/studentDegreeData");

//班级人数统计
export const studentCountData = () => request.get("/report/studentCountData");
