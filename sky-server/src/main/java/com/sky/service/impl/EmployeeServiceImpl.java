package com.sky.service.impl;

import com.sky.constant.MessageConstant;
import com.sky.constant.PasswordConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.entity.Employee;
import com.sky.exception.AccountLockedException;
import com.sky.exception.AccountNotFoundException;
import com.sky.exception.PasswordErrorException;
import com.sky.mapper.EmployeeMapper;
import com.sky.service.EmployeeService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeMapper employeeMapper;

    /**
     * 员工登录
     *
     * @param employeeLoginDTO
     * @return
     */
    public Employee login(EmployeeLoginDTO employeeLoginDTO) {
        String username = employeeLoginDTO.getUsername();
        String password = employeeLoginDTO.getPassword();

        //1、根据用户名查询数据库中的数据
        Employee employee = employeeMapper.getByUsername(username);

        //2、处理各种异常情况（用户名不存在、密码不对、账号被锁定）
        if (employee == null) {
            //账号不存在
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);  //自定义异常
        }

        //密码比对
        password = DigestUtils.md5DigestAsHex(password.getBytes());  //将密码进行md5加密（密码要改成字符串类型）
        // TODO 后期需要进行md5加密，然后再进行比对
        if (!password.equals(employee.getPassword())) {
            //密码错误
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);  //自定义异常
        }

        if (employee.getStatus() == StatusConstant.DISABLE) {  //StatusConstant账号状态
            //账号被锁定，抛出异常
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);  //自定义异常
        }

        //3、返回实体对象
        return employee;
    }

    //新增员工方法（将DTO转为实体，并用mybatis保存到mysql）
    @Override
    public void save(EmployeeDTO employeeDTO) {
        Employee employee = new Employee();

        BeanUtils.copyProperties(employeeDTO,employee);//使用对象属性拷贝，将DTO转为实体类(前提是属性名一致)


        //实体类还有些属性DTO类没有，需要手动设置

        employee.setStatus(StatusConstant.ENABLE);  //设置账户状态，1为正常，2为锁定(StatusConstant内含ENABLE和DISABLE两个常量，对应1，0)
        employee.setPassword(DigestUtils.md5DigestAsHex(PasswordConstant.DEFAULT_PASSWORD.getBytes()));//设置默认密码，并md5加密（PasswordConstant内含默认密码123456）
        employee.setCreateTime(LocalDateTime.now());  //设置创建时间（当前）
        employee.setUpdateTime(LocalDateTime.now());  //设置更改时间（当前）

        //TODO 后期需要改为当前用户id，目前无法实现，需要新技术栈（已经实现）
        employee.setCreateUser(BaseContext.getCurrentId());  //设置创建人（id）,ThreadLocal取出当前用户id，实现动态id
        employee.setUpdateUser(BaseContext.getCurrentId());  //设置更改人(id) ,ThreadLocal取出当前用户id，实现动态id


        employeeMapper.insert(employee);  //调用Mapper的insert方法，将employee对象插入数据库


    }

}
