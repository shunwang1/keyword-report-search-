package cn.caep.jiuyuanreportkeywordfiltersearch.Utils;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;
import org.springframework.util.StringUtils;

import java.util.UUID;

public class TraceIdUtil {
    public static final String TRACE_ID_KEY = "traceId";
    public static final String TRACE_ID_HEADER = "X-Trace-Id";

    private TraceIdUtil() {
    }

    public static String resolveOrCreateTraceId(HttpServletRequest request) {
        String traceId = request.getHeader(TRACE_ID_HEADER);
        if (!StringUtils.hasText(traceId)) {
            traceId = UUID.randomUUID().toString().replace("-", "");
        }
        request.setAttribute(TRACE_ID_KEY, traceId);
        return traceId;
    }

    public static String currentTraceId() {
        return MDC.get(TRACE_ID_KEY);
    }

    public static String resolveTraceId(HttpServletRequest request) {
        String traceId = currentTraceId();
        if (StringUtils.hasText(traceId)) {
            return traceId;
        }
        Object requestTraceId = request.getAttribute(TRACE_ID_KEY);
        if (requestTraceId instanceof String && StringUtils.hasText((String) requestTraceId)) {
            return (String) requestTraceId;
        }
        String headerTraceId = request.getHeader(TRACE_ID_HEADER);
        if (StringUtils.hasText(headerTraceId)) {
            return headerTraceId;
        }
        return UUID.randomUUID().toString().replace("-", "");
    }
}
