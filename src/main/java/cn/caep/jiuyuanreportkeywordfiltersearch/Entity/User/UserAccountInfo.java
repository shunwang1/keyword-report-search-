package cn.caep.jiuyuanreportkeywordfiltersearch.Entity.User;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserAccountInfo {
    private Integer id;
    private String username;
    private String password;
    private Integer securityLevel;
    private Long departmentId;
    private Date createTime;
    private Integer status;
}
