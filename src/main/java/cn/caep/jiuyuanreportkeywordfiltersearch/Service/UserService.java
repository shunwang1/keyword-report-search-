package cn.caep.jiuyuanreportkeywordfiltersearch.Service;

import cn.caep.jiuyuanreportkeywordfiltersearch.Entity.User.UserAccountInfo;
import cn.caep.jiuyuanreportkeywordfiltersearch.Entity.User.UserSummary;

import java.util.List;

public interface UserService {
    UserAccountInfo Login(UserAccountInfo userAccountInfo);
    void createUser(UserAccountInfo userAccountInfo);
    void updateUserSecurityLevel(Integer userId, Integer newSecurityLevel);
    void updateUserStatus(Integer userId, Integer status);
    List<UserSummary> listUsers();
}
