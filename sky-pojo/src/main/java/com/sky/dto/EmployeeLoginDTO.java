package com.sky.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(description = "员工登录时传递的数据模型")  //Swagger注解，用于说明这个类是数据模型
public class EmployeeLoginDTO implements Serializable {

    @ApiModelProperty("用户名")  //Swagger注解，用于说明这个字段是用户名
    private String username;

    @ApiModelProperty("密码")  //Swagger注解，用于说明这个字段是密码
    private String password;

}
