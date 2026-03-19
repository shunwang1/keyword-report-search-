package cn.caep.jiuyuanreportkeywordfiltersearch.Entity.User;

import lombok.Data;

@Data
public class UserSummary {
    private String username;
    private Integer securityLevel;
    private Long departmentId;
}
