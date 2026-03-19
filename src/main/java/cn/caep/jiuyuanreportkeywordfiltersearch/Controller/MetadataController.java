package cn.caep.jiuyuanreportkeywordfiltersearch.Controller;

import cn.caep.jiuyuanreportkeywordfiltersearch.Common.Result;
import cn.caep.jiuyuanreportkeywordfiltersearch.Dictionary.ResponseCode;
import cn.caep.jiuyuanreportkeywordfiltersearch.Exception.BusinessException;
import cn.caep.jiuyuanreportkeywordfiltersearch.Service.MetadataService;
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
public class MetadataController {

    @Autowired
    private MetadataService metadataService;

    @GetMapping(value = "/component-categories/query", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result queryComponentCategories(@RequestParam("categoryId") Long categoryId) {
        return Result.success(ResponseCode.SUCCESS, "查询成功",
                metadataService.findComponentCategories(categoryId), null);
    }

    @PostMapping(value = "/component-categories/add", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result addComponentCategory(@RequestParam("categoryId") Long categoryId,
                                       @RequestParam("componentCategory") String componentCategory) {
        metadataService.addComponentCategory(categoryId, normalizeValue(componentCategory, "componentCategory不能为空"));
        return Result.success(ResponseCode.SUCCESS, "新增成功", null);
    }

    @DeleteMapping(value = "/component-categories/delete", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result deleteComponentCategory(@RequestParam("categoryId") Long categoryId,
                                          @RequestParam("componentCategory") String componentCategory) {
        metadataService.deleteComponentCategory(categoryId, normalizeValue(componentCategory, "componentCategory不能为空"));
        return Result.success(ResponseCode.SUCCESS, "删除成功", null);
    }

    @GetMapping(value = "/manufacturers/query", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result queryManufacturers(@RequestParam("categoryId") Long categoryId) {
        return Result.success(ResponseCode.SUCCESS, "查询成功",
                metadataService.findManufacturers(categoryId), null);
    }

    @PostMapping(value = "/manufacturers/add", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result addManufacturer(@RequestParam("categoryId") Long categoryId,
                                  @RequestParam("manufacturerName") String manufacturerName) {
        metadataService.addManufacturer(categoryId, normalizeValue(manufacturerName, "manufacturerName不能为空"));
        return Result.success(ResponseCode.SUCCESS, "新增成功", null);
    }

    @DeleteMapping(value = "/manufacturers/delete", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result deleteManufacturer(@RequestParam("categoryId") Long categoryId,
                                     @RequestParam("manufacturerName") String manufacturerName) {
        metadataService.deleteManufacturer(categoryId, normalizeValue(manufacturerName, "manufacturerName不能为空"));
        return Result.success(ResponseCode.SUCCESS, "删除成功", null);
    }

    @GetMapping(value = "/model-specs/query", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result queryModelSpecs(@RequestParam("categoryId") Long categoryId) {
        return Result.success(ResponseCode.SUCCESS, "查询成功",
                metadataService.findModelSpecs(categoryId), null);
    }

    @PostMapping(value = "/model-specs/add", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result addModelSpec(@RequestParam("categoryId") Long categoryId,
                               @RequestParam("modelSpec") String modelSpec) {
        metadataService.addModelSpec(categoryId, normalizeValue(modelSpec, "modelSpec不能为空"));
        return Result.success(ResponseCode.SUCCESS, "新增成功", null);
    }

    @DeleteMapping(value = "/model-specs/delete", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result deleteModelSpec(@RequestParam("categoryId") Long categoryId,
                                  @RequestParam("modelSpec") String modelSpec) {
        metadataService.deleteModelSpec(categoryId, normalizeValue(modelSpec, "modelSpec不能为空"));
        return Result.success(ResponseCode.SUCCESS, "删除成功", null);
    }

    @GetMapping(value = "/batch-numbers/query", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result queryBatchNumbers(@RequestParam("categoryId") Long categoryId) {
        return Result.success(ResponseCode.SUCCESS, "查询成功",
                metadataService.findBatchNumbers(categoryId), null);
    }

    @PostMapping(value = "/batch-numbers/add", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result addBatchNumber(@RequestParam("categoryId") Long categoryId,
                                 @RequestParam("batchNumber") String batchNumber) {
        metadataService.addBatchNumber(categoryId, normalizeValue(batchNumber, "batchNumber不能为空"));
        return Result.success(ResponseCode.SUCCESS, "新增成功", null);
    }

    @DeleteMapping(value = "/batch-numbers/delete", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result deleteBatchNumber(@RequestParam("categoryId") Long categoryId,
                                    @RequestParam("batchNumber") String batchNumber) {
        metadataService.deleteBatchNumber(categoryId, normalizeValue(batchNumber, "batchNumber不能为空"));
        return Result.success(ResponseCode.SUCCESS, "删除成功", null);
    }

    private String normalizeValue(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, message);
        }
        return value.trim();
    }
}
