package org.example.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.example.pojo.Clazz;
import org.example.pojo.ClazzQueryParam;

import java.util.List;

@Mapper
public interface ClazzMapper {

    //@Select("select c.*,e.name masterName from clazz c left join emp e on c.master_id = e.id order by c.update_time")
    List<Clazz> list(ClazzQueryParam param);

    int countByClazzId(Integer id);

    @Delete("delete clazz from clazz where id = #{id};")
    void deleteById(Integer id);

    void insert(Clazz clazz);

    @Select("select id, name, room, begin_date, end_date, master_id, subject, create_time, update_time from clazz where id = #{id}")
    Clazz getInfoById(Integer id);

    void updateById(Clazz clazz);

    @Select("select id, name, room, begin_date, end_date, master_id, subject, create_time, update_time from clazz")
    List<Clazz> findAll();
}
