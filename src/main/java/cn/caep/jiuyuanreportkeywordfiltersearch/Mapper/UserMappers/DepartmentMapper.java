package cn.caep.jiuyuanreportkeywordfiltersearch.Mapper.UserMappers;

import cn.caep.jiuyuanreportkeywordfiltersearch.Entity.User.DepartmentInfo;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DepartmentMapper {

    @Select("""
        SELECT ID AS id, NAME AS name
        FROM WEB_SEARCH_KEYWORD.DEPARTMENT_INFO
        ORDER BY ID
    """)
    List<DepartmentInfo> findAll();

    @Select("""
        SELECT COUNT(1)
        FROM WEB_SEARCH_KEYWORD.DEPARTMENT_INFO
        WHERE ID = #{id}
    """)
    int countById(@Param("id") Long id);

    @Select("""
        SELECT COUNT(1)
        FROM WEB_SEARCH_KEYWORD.DEPARTMENT_INFO
        WHERE NAME = #{name}
    """)
    int countByName(@Param("name") String name);

    @Insert("""
        INSERT INTO WEB_SEARCH_KEYWORD.DEPARTMENT_INFO (NAME)
        VALUES (#{name})
    """)
    int insert(@Param("name") String name);

    @Delete("""
        DELETE FROM WEB_SEARCH_KEYWORD.DEPARTMENT_INFO
        WHERE ID = #{id}
    """)
    int deleteById(@Param("id") Long id);
}
