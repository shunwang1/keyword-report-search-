package cn.caep.jiuyuanreportkeywordfiltersearch.Service;

import cn.caep.jiuyuanreportkeywordfiltersearch.Entity.User.DepartmentInfo;

import java.util.List;

public interface DepartmentService {
    List<DepartmentInfo> findAllDepartments();
    void addDepartment(String name);
    void deleteDepartment(Long id);
    boolean existsById(Long id);
}
