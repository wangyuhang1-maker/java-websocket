package com.joker.websocket.controller;

import com.joker.websocket.pojo.Result;
import jakarta.servlet.http.HttpSession;
import com.joker.websocket.pojo.User;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {
    //登录
    //提交用户数据。包括用户名和密码
    @PostMapping("/login")
    public Result login(@RequestBody User user, HttpSession session) {
        Result result = new Result();
        if (user != null && "123".equals(user.getPassword())) {
            result.setFlag(true);
            //将数据存储到session中
            session.setAttribute("user", user.getUsername());
        }else {
            result.setFlag(false);
            result.setMessage("登录失败");
        }
        return result;
    }

    @GetMapping("/getUsername")
    public String getUsername(HttpSession session) {
        return (String) session.getAttribute("user");
    }
}

