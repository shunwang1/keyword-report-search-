package cn.caep.jiuyuanreportkeywordfiltersearch.Controller;

import cn.caep.jiuyuanreportkeywordfiltersearch.Common.Result;
import cn.caep.jiuyuanreportkeywordfiltersearch.Dictionary.ResponseCode;
import cn.caep.jiuyuanreportkeywordfiltersearch.Exception.BusinessException;
import cn.caep.jiuyuanreportkeywordfiltersearch.Service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping(value = "/categories/query", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result queryCategories() {
        return Result.success(ResponseCode.SUCCESS, "查询成功", categoryService.findAllCategories(), null);
    }

    @PostMapping(value = "/categories/add", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result addCategory(@RequestParam("category") String category) {
        String normalized = normalizeCategory(category);
        categoryService.addCategory(normalized);
        return Result.success(ResponseCode.SUCCESS, "新增成功", null);
    }

    @DeleteMapping(value = "/categories/delete", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result deleteCategory(@RequestParam("category") String category) {
        String normalized = normalizeCategory(category);
        categoryService.deleteCategory(normalized);
        return Result.success(ResponseCode.SUCCESS, "删除成功", null);
    }

    private String normalizeCategory(String category) {
        if (!StringUtils.hasText(category)) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "category不能为空");
        }
        return category.trim();
    }
}
