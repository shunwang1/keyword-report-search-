package cn.caep.jiuyuanreportkeywordfiltersearch.Filter;

import cn.caep.jiuyuanreportkeywordfiltersearch.Dictionary.ResponseCode;
import cn.caep.jiuyuanreportkeywordfiltersearch.Exception.BusinessException;
import cn.caep.jiuyuanreportkeywordfiltersearch.UserSecurity.PathAllowed;
import cn.caep.jiuyuanreportkeywordfiltersearch.Utils.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class LoginCheckFilter extends OncePerRequestFilter {

    private final HandlerExceptionResolver resolver;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public LoginCheckFilter(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
        this.resolver = resolver;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            String method = request.getMethod();
            String uri = request.getRequestURI();

            if ("OPTIONS".equalsIgnoreCase(method)) {
                filterChain.doFilter(request, response);
                return;
            }

            if (matches(method, uri, PathAllowed.PUBLIC_PATHS)) {
                filterChain.doFilter(request, response);
                return;
            }

            String jwt = request.getHeader("token");
            if (!StringUtils.hasText(jwt)) {
                throw new BusinessException(ResponseCode.UNAUTHORIZED, "NO JWT FOUND");
            }

            Claims claims = JwtUtil.parseToken(jwt);
            Integer securityLevel = claims.get("securityLevel", Integer.class);
            request.setAttribute("currentUserId", claims.get("id", Integer.class));
            request.setAttribute("currentSecurityLevel", securityLevel);

            if (matches(method, uri, PathAllowed.ADMIN_ONLY_PATHS)
                    && (securityLevel == null || securityLevel != 0)) {
                throw new BusinessException(ResponseCode.FORBIDDEN, "NO PERMISSION");
            }

            if (securityLevel != null && securityLevel == 1
                    && !matches(method, uri, PathAllowed.USER_ALLOWED_PATHS)) {
                throw new BusinessException(ResponseCode.FORBIDDEN, "NO PERMISSION");
            }

            filterChain.doFilter(request, response);
        } catch (BusinessException e) {
            resolver.resolveException(request, response, null, e);
        } catch (Exception e) {
            resolver.resolveException(
                    request,
                    response,
                    null,
                    new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL ERROR", e)
            );
        }
    }

    private boolean matches(String method, String uri, java.util.List<PathAllowed.PathRule> rules) {
        for (PathAllowed.PathRule rule : rules) {
            if (rule.method().equalsIgnoreCase(method) && pathMatcher.match(rule.pattern(), uri)) {
                return true;
            }
        }
        return false;
    }
}
