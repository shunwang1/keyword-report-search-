package cn.caep.jiuyuanreportkeywordfiltersearch.Service.Impl;

import cn.caep.jiuyuanreportkeywordfiltersearch.Dictionary.ResponseCode;
import cn.caep.jiuyuanreportkeywordfiltersearch.Entity.User.DepartmentInfo;
import cn.caep.jiuyuanreportkeywordfiltersearch.Exception.BusinessException;
import cn.caep.jiuyuanreportkeywordfiltersearch.Mapper.UserMappers.DepartmentMapper;
import cn.caep.jiuyuanreportkeywordfiltersearch.Mapper.UserMappers.UserAccountMapper;
import cn.caep.jiuyuanreportkeywordfiltersearch.Service.DepartmentService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class DepartmentServiceImpl implements DepartmentService {

    @Resource
    private DepartmentMapper departmentMapper;

    @Resource
    private UserAccountMapper userAccountMapper;

    @Override
    public List<DepartmentInfo> findAllDepartments() {
        try {
            return departmentMapper.findAll();
        } catch (Exception e) {
            log.error("query departments failed", e);
            throw new BusinessException(ResponseCode.FAILURE, "部门查询失败");
        }
    }

    @Override
    public void addDepartment(String name) {
        try {
            if (departmentMapper.countByName(name) > 0) {
                throw new BusinessException(ResponseCode.CONFLICT, "部门已存在");
            }
            departmentMapper.insert(name);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("add department failed, name={}", name, e);
            throw new BusinessException(ResponseCode.FAILURE, "部门新增失败");
        }
    }

    @Override
    public void deleteDepartment(Long id) {
        try {
            if (userAccountMapper.countByDepartmentId(id) > 0) {
                throw new BusinessException(ResponseCode.CONFLICT, "部门仍被用户使用，不能删除");
            }
            int affected = departmentMapper.deleteById(id);
            if (affected == 0) {
                throw new BusinessException(ResponseCode.NOT_FOUND, "部门不存在");
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("delete department failed, id={}", id, e);
            throw new BusinessException(ResponseCode.FAILURE, "部门删除失败");
        }
    }

    @Override
    public boolean existsById(Long id) {
        return id != null && departmentMapper.countById(id) > 0;
    }
}
