package cn.caep.jiuyuanreportkeywordfiltersearch.Exception;

import cn.caep.jiuyuanreportkeywordfiltersearch.Common.Result;
import cn.caep.jiuyuanreportkeywordfiltersearch.Dictionary.ResponseCode;
import cn.caep.jiuyuanreportkeywordfiltersearch.Utils.TraceIdUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public Result handleBusinessException(BusinessException e, HttpServletRequest request, HttpServletResponse response) {
        String traceId = traceId(request, response);
        log.warn("Business exception, traceId={}, method={}, uri={}, msg={}",
                traceId, request.getMethod(), request.getRequestURI(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage(), traceId);
    }

    @ExceptionHandler({
            MethodArgumentNotValidException.class,
            BindException.class,
            MissingServletRequestParameterException.class,
            HttpMessageNotReadableException.class,
            IllegalArgumentException.class
    })
    public Result handleBadRequest(Exception e, HttpServletRequest request, HttpServletResponse response) {
        String traceId = traceId(request, response);
        log.warn("Bad request, traceId={}, method={}, uri={}, msg={}",
                traceId, request.getMethod(), request.getRequestURI(), e.getMessage());
        return Result.error(ResponseCode.BAD_REQUEST, "请求参数错误", traceId);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public Result handleMethodNotAllowed(HttpRequestMethodNotSupportedException e, HttpServletRequest request, HttpServletResponse response) {
        String traceId = traceId(request, response);
        log.warn("Method not allowed, traceId={}, method={}, uri={}, msg={}",
                traceId, request.getMethod(), request.getRequestURI(), e.getMessage());
        return Result.error(ResponseCode.BAD_REQUEST, "请求方法不支持", traceId);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Result handleMaxUploadSize(MaxUploadSizeExceededException e, HttpServletRequest request, HttpServletResponse response) {
        String traceId = traceId(request, response);
        log.warn("Upload too large, traceId={}, method={}, uri={}, msg={}",
                traceId, request.getMethod(), request.getRequestURI(), e.getMessage());
        return Result.error(ResponseCode.BAD_REQUEST, "上传文件过大", traceId);
    }

    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e, HttpServletRequest request, HttpServletResponse response) {
        String traceId = traceId(request, response);
        log.error("Unhandled exception, traceId={}, method={}, uri={}",
                traceId, request.getMethod(), request.getRequestURI(), e);
        return Result.error(ResponseCode.INTERNAL_ERROR, "系统内部错误", traceId);
    }

    private String traceId(HttpServletRequest request, HttpServletResponse response) {
        String traceId = TraceIdUtil.resolveTraceId(request);
        response.setHeader(TraceIdUtil.TRACE_ID_HEADER, traceId);
        return traceId;
    }
}
