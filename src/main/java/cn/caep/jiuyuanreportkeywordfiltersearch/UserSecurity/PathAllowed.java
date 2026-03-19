package cn.caep.jiuyuanreportkeywordfiltersearch.UserSecurity;

import java.util.List;

public class PathAllowed {

    private PathAllowed() {
    }

    public record PathRule(String method, String pattern) {
        public static PathRule of(String method, String pattern) {
            return new PathRule(method, pattern);
        }
    }

    public static final List<PathRule> PUBLIC_PATHS = List.of(
            PathRule.of("POST", "/api/v1/auth/login"),
            PathRule.of("POST", "/api/v1/auth/loginOut")
    );

    public static final List<PathRule> USER_ALLOWED_PATHS = List.of(
            PathRule.of("POST", "/api/v1/auth/loginOut"),
            PathRule.of("POST", "/api/v1/upload"),
            PathRule.of("POST", "/api/v1/reports/upload"),
            PathRule.of("POST", "/api/v1/reports/upl1oad"),
            PathRule.of("POST", "/api/v1/reports/search"),
            PathRule.of("GET", "/api/v1/reports/manufacturers"),
            PathRule.of("GET", "/api/v1/reports/status"),
            PathRule.of("GET", "/api/v1/reports/file"),
            PathRule.of("GET", "/api/v1/reports/preview"),
            PathRule.of("GET", "/api/v1/reports/*/keywords"),
            PathRule.of("GET", "/api/v1/keywords/query"),
            PathRule.of("GET", "/api/v1/departments/query"),
            PathRule.of("GET", "/api/v1/categories/query"),
            PathRule.of("GET", "/api/v1/component-categories/query"),
            PathRule.of("POST", "/api/v1/component-categories/add"),
            PathRule.of("GET", "/api/v1/manufacturers/query"),
            PathRule.of("POST", "/api/v1/manufacturers/add"),
            PathRule.of("GET", "/api/v1/model-specs/query"),
            PathRule.of("POST", "/api/v1/model-specs/add"),
            PathRule.of("GET", "/api/v1/batch-numbers/query"),
            PathRule.of("POST", "/api/v1/batch-numbers/add")
    );

    // 需要管理员权限的接口（统一在 LoginCheckFilter 中拦截）
    public static final List<PathRule> ADMIN_ONLY_PATHS = List.of(
            PathRule.of("POST", "/api/v1/auth/users/add"),
            PathRule.of("GET", "/api/v1/auth/users/query"),
            PathRule.of("PATCH", "/api/v1/auth/users/*/security-level"),
            PathRule.of("PATCH", "/api/v1/auth/users/*/status"),
            PathRule.of("POST", "/api/v1/keywords/add"),
            PathRule.of("PATCH", "/api/v1/keywords/update"),
            PathRule.of("DELETE", "/api/v1/keywords/delete"),
            PathRule.of("POST", "/api/v1/departments/add"),
            PathRule.of("DELETE", "/api/v1/departments/delete"),
            PathRule.of("POST", "/api/v1/categories/add"),
            PathRule.of("DELETE", "/api/v1/categories/delete"),
            PathRule.of("DELETE", "/api/v1/component-categories/delete"),
            PathRule.of("DELETE", "/api/v1/manufacturers/delete"),
            PathRule.of("DELETE", "/api/v1/model-specs/delete"),
            PathRule.of("DELETE", "/api/v1/batch-numbers/delete"),
            PathRule.of("DELETE", "/api/v1/reports/*"),
            PathRule.of("PATCH", "/api/v1/reports/*/status")
    );

}
