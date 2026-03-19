package cn.caep.jiuyuanreportkeywordfiltersearch.Controller;

import cn.caep.jiuyuanreportkeywordfiltersearch.Dictionary.ResponseCode;
import cn.caep.jiuyuanreportkeywordfiltersearch.Common.Result;
import cn.caep.jiuyuanreportkeywordfiltersearch.Entity.User.UserAccountInfo;
import cn.caep.jiuyuanreportkeywordfiltersearch.Entity.User.UserSummary;
import cn.caep.jiuyuanreportkeywordfiltersearch.Exception.BusinessException;
import cn.caep.jiuyuanreportkeywordfiltersearch.Service.DepartmentService;
import cn.caep.jiuyuanreportkeywordfiltersearch.Service.UserService;
import cn.caep.jiuyuanreportkeywordfiltersearch.Utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1")
public class UserController {

    @Autowired
    UserService userService;

    @Autowired
    DepartmentService departmentService;

    @PostMapping(value="/auth/login", produces = "application/json")
    public Result login(@RequestBody UserAccountInfo userAccountInfo) {
        UserAccountInfo user = userService.Login(userAccountInfo);
        if(user==null){
            throw new BusinessException(ResponseCode.NOT_FOUND, "无用户或账户密码有误");
        }
        if(user.getStatus()==0){
            throw new BusinessException(ResponseCode.FROZEN_ACCOUNT, "账号被封禁，请联系管理员");
        }
        if(user.getUsername().isEmpty()){
            throw new BusinessException(ResponseCode.CREDENTIAL_ERROR, "密码错误");
        }
        else{
            //login sucessfully
            Map<String, Object> map = new HashMap<>();
            map.put("id",user.getId());
            map.put("username",user.getUsername());
            map.put("role",user.getSecurityLevel());
            map.put("dept",user.getDepartmentId());
            map.put("securityLevel",user.getSecurityLevel());
            String jwt = JwtUtil.generateToken(map);
            System.out.println(user.getSecurityLevel());
            System.out.println(user.getDepartmentId());
            return Result.success(ResponseCode.SUCCESS,"登录成功",jwt,null);
        }
    }

    @PostMapping(value="/auth/loginOut", produces = "application/json")
    public Result logout() {
        // 前端删除本地 JWT 即可完成登出（JWT 为无状态）
        return Result.success(ResponseCode.SUCCESS, "退出登录成功", null);
    }

//    @GetMapping(value = "/me",produces = "application/json")
//    public Result getCurrentUser(@RequestBody UserAccountInfo userAccountInfo) {
//        UserAccountInfo user = userService.Login(userAccountInfo);
//        if(user==null){
//            throw new BusinessException(ResponseCode.NOT_FOUND, "无用户或账户密码有误");
//        }
//        else{
//            return Result.success(ResponseCode.SUCCESS,"登录成功",user,"");
//        }
//    }

    @PostMapping(value = "/auth/users/add", produces = "application/json")
    public Result addUser(@RequestBody UserAccountInfo userAccountInfo) {
        if (!StringUtils.hasText(userAccountInfo.getUsername())) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "username不能为空");
        }
        if (!StringUtils.hasText(userAccountInfo.getPassword())) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "password不能为空");
        }
        Integer level = userAccountInfo.getSecurityLevel();
        if (level == null || (level != 0 && level != 1 && level != 2)) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "securityLevel不合法");
        }

        userService.createUser(userAccountInfo);
        return Result.success(ResponseCode.SUCCESS, "用户创建成功", null);
    }

    @PatchMapping(value = "/auth/users/{id}/security-level", produces = "application/json")
    public Result updateUserSecurityLevel(@PathVariable("id") Integer userId,
                                          @RequestParam("securityLevel") Integer newSecurityLevel) {
        userService.updateUserSecurityLevel(userId, newSecurityLevel);
        return Result.success(ResponseCode.SUCCESS, "用户权限更新成功", null);
    }

    @PatchMapping(value = "/auth/users/{id}/status", produces = "application/json")
    public Result updateUserStatus(@PathVariable("id") Integer userId,
                                   @RequestParam("status") Integer status) {
        userService.updateUserStatus(userId, status);
        return Result.success(ResponseCode.SUCCESS, "用户状态更新成功", null);
    }

    @GetMapping(value = "/auth/users/query", produces = "application/json")
    public Result listUsers() {
        List<UserSummary> users = userService.listUsers();
        return Result.success(ResponseCode.SUCCESS, "查询成功", users, null);
    }

    @GetMapping(value = "/departments/query", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result queryDepartments() {
        return Result.success(ResponseCode.SUCCESS, "查询成功", departmentService.findAllDepartments(), null);
    }

    @PostMapping(value = "/departments/add", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result addDepartment(@RequestParam("name") String name) {
        departmentService.addDepartment(normalizeDepartmentName(name));
        return Result.success(ResponseCode.SUCCESS, "新增成功", null);
    }

    @DeleteMapping(value = "/departments/delete", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result deleteDepartment(@RequestParam("id") Long id) {
        if (id == null) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "id不能为空");
        }
        departmentService.deleteDepartment(id);
        return Result.success(ResponseCode.SUCCESS, "删除成功", null);
    }

    private String normalizeDepartmentName(String name) {
        if (!StringUtils.hasText(name)) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "name不能为空");
        }
        return name.trim();
    }

}
