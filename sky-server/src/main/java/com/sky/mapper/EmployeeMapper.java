package com.sky.mapper;

import com.sky.entity.Employee;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface EmployeeMapper {

    /**
     * 根据用户名查询员工
     * @param username
     * @return
     */
    @Select("select * from employee where username = #{username}")  //#{。。。}表示内容由方法行参传入
    Employee getByUsername(String username);


    /**
     * 新增员工
     * @param employee
     */
    //#{}是mybatis的用法.#{}中填入的属性，自动从对象中取出名字相同的属性（#{name}表示从employee对象取出name属性）
    @Insert("insert into employee(name , username , password , phone , sex , id_number,create_time,update_time,create_user,update_user) " +
            "values (#{name}, #{username}, #{password}, #{phone}, #{sex}, #{idNumber}, #{createTime}, #{updateTime}, #{createUser}, #{updateUser})")
    public void insert(Employee employee);

}
