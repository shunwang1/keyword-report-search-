package cn.caep.jiuyuanreportkeywordfiltersearch.Controller;

import cn.caep.jiuyuanreportkeywordfiltersearch.Common.Result;
import cn.caep.jiuyuanreportkeywordfiltersearch.Dictionary.ResponseCode;
import cn.caep.jiuyuanreportkeywordfiltersearch.Entity.Document.Keyword;
import cn.caep.jiuyuanreportkeywordfiltersearch.Exception.BusinessException;
import cn.caep.jiuyuanreportkeywordfiltersearch.Service.KeywordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class KeywordController {

    @Autowired
    private KeywordService keywordService;

    @GetMapping(value = "/keywords/query", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result queryKeywordsByCategory(@RequestParam("category") Long category) {
        if (category == null) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "category不能为空");
        }

        List<String> keywords = keywordService.findKeywordsByCategory(category);
        return Result.success(ResponseCode.SUCCESS, "查询成功", keywords, null);
    }

    @PostMapping(value = "/keywords/add", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result addKeyword(@RequestParam("category") Long category,
                             @RequestParam("keyword") String keyword) {
        if (category == null) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "category不能为空");
        }
        if (!StringUtils.hasText(keyword)) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "keyword不能为空");
        }

        Keyword word = new Keyword();
        word.setCategory(category);
        word.setKeyword(keyword.trim());
        keywordService.insertKeyword(word);
        return Result.success(ResponseCode.SUCCESS, "新增成功", null);
    }

    @DeleteMapping(value = "/keywords/delete", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result deleteKeyword(@RequestParam("category") Long category,
                                @RequestParam("keyword") String keyword) {
        if (category == null) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "category不能为空");
        }
        if (!StringUtils.hasText(keyword)) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "keyword不能为空");
        }

        keywordService.deleteKeywordByCategoryAndKeyword(category, keyword.trim());
        return Result.success(ResponseCode.SUCCESS, "删除成功", null);
    }

    @PatchMapping(value = "/keywords/update", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result updateKeyword(@RequestParam("category") Long category,
                                @RequestParam("oldKeyword") String oldKeyword,
                                @RequestParam("newKeyword") String newKeyword) {
        if (category == null) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "category不能为空");
        }
        if (!StringUtils.hasText(oldKeyword)) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "oldKeyword不能为空");
        }
        if (!StringUtils.hasText(newKeyword)) {
            throw new BusinessException(ResponseCode.BAD_REQUEST, "newKeyword不能为空");
        }

        keywordService.updateKeywordByCategoryAndKeyword(category, oldKeyword.trim(), newKeyword.trim());
        return Result.success(ResponseCode.SUCCESS, "更新成功", null);
    }

}
