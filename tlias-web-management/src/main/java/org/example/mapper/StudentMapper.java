package org.example.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.example.pojo.Student;
import org.example.pojo.StudentQueryParam;

import java.util.List;
import java.util.Map;

@Mapper
public interface StudentMapper {
    //@Select("select s.id, s.name, s.no, s.gender, s.phone, s.id_card, s.is_college, s.address, s.degree, s.graduation_date,  s.violation_count, s.violation_score, s.create_time, s.update_time,c.name clazzName from student s left join clazz c on s.clazz_id = c.id ")
    List<Student> page(StudentQueryParam studentQueryParam);

    //@Insert("insert into student(name, no, gender, phone, id_card, is_college, address, degree, graduation_date, clazz_id) values (#{name},#{no},#{gender},#{idCard},#{isCollege},#{address},#{degree},#{graduationDate},#{clazzId})")
    void insert(Student student);

    Student findById(String id);

    void updateById(Student student);

    void deleteById(List<Integer> ids);

    void updateViolation(Integer id, Integer score);

    @MapKey("clazz")
    List<Map<String, Object>> countStudentClazzData();

    @MapKey("degree")
    List<Map<String, Object>> countStudentDegreeDate();
}
