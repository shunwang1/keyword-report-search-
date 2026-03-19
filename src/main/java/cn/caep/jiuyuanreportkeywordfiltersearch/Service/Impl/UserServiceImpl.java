package cn.caep.jiuyuanreportkeywordfiltersearch.Service.Impl;

import cn.caep.jiuyuanreportkeywordfiltersearch.Dictionary.AccountCode;
import cn.caep.jiuyuanreportkeywordfiltersearch.Dictionary.ResponseCode;
import cn.caep.jiuyuanreportkeywordfiltersearch.Entity.User.UserAccountInfo;
import cn.caep.jiuyuanreportkeywordfiltersearch.Entity.User.UserSummary;
import cn.caep.jiuyuanreportkeywordfiltersearch.Exception.BusinessException;
import cn.caep.jiuyuanreportkeywordfiltersearch.Mapper.UserMappers.UserAccountMapper;
import cn.caep.jiuyuanreportkeywordfiltersearch.Service.DepartmentService;
import cn.caep.jiuyuanreportkeywordfiltersearch.Service.UserService;
import cn.caep.jiuyuanreportkeywordfiltersearch.Utils.BCryptUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Resource
    private UserAccountMapper userMapper;

    @Resource
    private DepartmentService departmentService;

    private BCryptUtil BCryptUtil = new BCryptUtil();

    @Override
    public UserAccountInfo Login(UserAccountInfo userAccountInfo) {
        UserAccountInfo userAccount = userMapper.getUserAccountInfo(userAccountInfo.getUsername());
        System.out.println(userAccount);
        if(userAccount==null){
            return null;
        } else if (BCryptUtil.matches(userAccountInfo.getPassword(), userAccount.getPassword())) {
            userAccount.setPassword("");
            return userAccount;
        }
        else{
            userAccount.setUsername("");
            return userAccount;
        }

    }

    @Override
    public void createUser(UserAccountInfo userAccountInfo) {
        UserAccountInfo existing = userMapper.getUserAccountInfo(userAccountInfo.getUsername());
        if (existing != null) {
            throw new BusinessException(ResponseCode.CONFLICT, "用户名已存在");
        }
        if (userAccountInfo.getDepartmentId() == null) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "departmentId不能为空");
        }
        if (!departmentService.existsById(userAccountInfo.getDepartmentId())) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "departmentId不存在");
        }

        String encodedPassword = BCryptUtil.encode(userAccountInfo.getPassword());
        userAccountInfo.setPassword(encodedPassword);
        userAccountInfo.setStatus(AccountCode.VALID);
        int affected = userMapper.insertUser(userAccountInfo);
        if (affected == 0) {
            throw new BusinessException(ResponseCode.FAILURE, "用户创建失败");
        }
    }

    @Override
    public void updateUserSecurityLevel(Integer userId, Integer newSecurityLevel) {
        if (newSecurityLevel == null || (newSecurityLevel != 0 && newSecurityLevel != 1)) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "securityLevel不合法");
        }

        UserAccountInfo target = userMapper.getUserById(userId);
        if (target == null) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "用户不存在");
        }
        if (target.getSecurityLevel() == null || (target.getSecurityLevel() != 0 && target.getSecurityLevel() != 1)) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "目标用户角色不支持该操作");
        }

        if (target.getSecurityLevel() == 0 && newSecurityLevel == 1) {
            throw new BusinessException(ResponseCode.FORBIDDEN, "admin不能降级为普通用户");
        }
        if (target.getSecurityLevel() == 1 && newSecurityLevel == 0) {
            UserAccountInfo update = new UserAccountInfo();
            update.setId(userId);
            update.setSecurityLevel(0);
            int affected = userMapper.updateSecurityLevelById(update);
            if (affected == 0) {
                throw new BusinessException(ResponseCode.FAILURE, "用户权限更新失败");
            }
            return;
        }

        if (target.getSecurityLevel() == newSecurityLevel) {
            return;
        }
        throw new BusinessException(ResponseCode.FORBIDDEN, "仅支持普通用户升级为admin");
    }

    @Override
    public void updateUserStatus(Integer userId, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "status不合法");
        }

        UserAccountInfo target = userMapper.getUserById(userId);
        if (target == null) {
            throw new BusinessException(ResponseCode.NOT_FOUND, "用户不存在");
        }
        if (target.getSecurityLevel() == null || target.getSecurityLevel() != 1) {
            throw new BusinessException(ResponseCode.FORBIDDEN, "仅可修改普通用户状态");
        }

        UserAccountInfo update = new UserAccountInfo();
        update.setId(userId);
        update.setStatus(status);
        int affected = userMapper.updateStatusById(update);
        if (affected == 0) {
            throw new BusinessException(ResponseCode.FAILURE, "用户状态更新失败");
        }
    }

    @Override
    public List<UserSummary> listUsers() {
        return userMapper.listUsers();
    }
}
