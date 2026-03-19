package cn.caep.jiuyuanreportkeywordfiltersearch.Mapper.UserMappers;
import cn.caep.jiuyuanreportkeywordfiltersearch.Entity.User.UserAccountInfo;
import cn.caep.jiuyuanreportkeywordfiltersearch.Entity.User.UserSummary;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface UserAccountMapper {

    @Select("select * from WEB_SEARCH_KEYWORD.USER_INFO where USERNAME =  #{username}")
    UserAccountInfo getUserAccountInfo(String username);

    @Select("select * from WEB_SEARCH_KEYWORD.USER_INFO where ID = #{id}")
    UserAccountInfo getUserById(Integer id);

    @Select("""
    SELECT USERNAME AS username,
           SECURITY_LEVEL AS securityLevel,
           DEPARTMENT_ID AS departmentId
    FROM WEB_SEARCH_KEYWORD.USER_INFO
    ORDER BY ID DESC
    """)
    List<UserSummary> listUsers();

    @Insert("""
    INSERT INTO WEB_SEARCH_KEYWORD.USER_INFO
    (USERNAME, PASSWORD, SECURITY_LEVEL, DEPARTMENT_ID, STATUS)
    VALUES
    (#{username}, #{password}, #{securityLevel}, #{departmentId}, #{status})
    """)
    int insertUser(UserAccountInfo userAccountInfo);

    @Update("""
    UPDATE WEB_SEARCH_KEYWORD.USER_INFO
    SET SECURITY_LEVEL = #{securityLevel}
    WHERE ID = #{id}
    """)
    int updateSecurityLevelById(UserAccountInfo userAccountInfo);

    @Update("""
    UPDATE WEB_SEARCH_KEYWORD.USER_INFO
    SET STATUS = #{status}
    WHERE ID = #{id}
    """)
    int updateStatusById(UserAccountInfo userAccountInfo);

    @Select("""
    SELECT COUNT(1)
    FROM WEB_SEARCH_KEYWORD.USER_INFO
    WHERE DEPARTMENT_ID = #{departmentId}
    """)
    int countByDepartmentId(@Param("departmentId") Long departmentId);

}
