package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.User.*;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.UserService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
@Slf4j
@RestController
@RequestMapping("/user")
@Validated
public class UserController {
    @Autowired
    private UserService userService;

    //注册
    @PostMapping("/register")

    public ResponseResult register(@RequestBody UserRegisterDTO request) {
        return userService.register(request.getUsername(), request.getAccount(), request.getPassword());
    }

    //更新用户信息
    @PostMapping("/updateInfo")
    @RequireAuth
    public ResponseResult update(@RequestHeader("Authorization") String authHeader, @RequestBody UserUpdateDTO request) {
        try {
            return userService.updateInfo(request);
        } catch (Exception e) {
            log.error("出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    //修改密码
    @PostMapping("/changePassword")
    @RequireAuth
    public ResponseResult changePassword(@RequestHeader("Authorization") String authHeader, @RequestBody @Valid UserChangePwdDTO request) {
        try {
            return userService.changePassword(request);
        } catch (Exception e) {
            log.error("出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    @PostMapping("/getUserList")
    @RequireAuth
    public ResponseResult getUserList(@RequestHeader("Authorization") String authHeader, @RequestBody UserListDTO userListDTO) {
        try {
            return userService.getUserList(userListDTO);
        } catch (Exception e) {
            log.error("获取订单列表出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }


    //新增订单
    @PostMapping("/addUser")
    @RequireAuth
    public ResponseResult addUser(@RequestHeader("Authorization") String authHeader, @RequestBody AddUserDTO addUserDTO) {
        try {
            return userService.addUser(addUserDTO);
        } catch (Exception e) {
            log.error("出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    //编辑订单
    @PatchMapping("/updateUser")
    @RequireAuth
    public ResponseResult updateUser(@RequestHeader("Authorization") String authHeader, @RequestBody UpdateUserDTO updateUserDTO) {

        try {
            return userService.updateUser(updateUserDTO);
        } catch (Exception e) {
            log.error("出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }


}
