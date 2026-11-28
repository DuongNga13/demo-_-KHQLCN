package com.company.project.common;

/**
 * Universal Centralized API & Routing Constants.
 * Centralizes all REST endpoints, URL paths, route prefixes, query parameters,
 * and technical regex patterns. Eliminates hardcoded URL strings across Controllers.
 */
public final class ApiConstants {

    private ApiConstants() {
        // Prevent instantiation
    }

    // =========================================================================
    // 1. API Version & Base Prefixes
    // =========================================================================
    public static final String API_PREFIX = "/api";
    public static final String API_V1_PREFIX = "/api/v1";

    // =========================================================================
    // 2. Resource Base Paths
    // =========================================================================
    public static final String BASE_AUTH_URL = "/api/auth";
    public static final String BASE_USER_URL = "/api/users";
    public static final String BASE_COURSE_URL = "/api/courses";
    public static final String BASE_STUDENT_URL = "/api/students";
    public static final String BASE_DOCUMENT_URL = "/api/documents";
    public static final String BASE_SECURITY_URL = "/api/security";

    // =========================================================================
    // 3. Sub-route Paths & Actions
    // =========================================================================
    public static final String PATH_CREATE = "/create";
    public static final String PATH_UPDATE = "/update";
    public static final String PATH_DELETE = "/delete";
    public static final String PATH_RESTORE = "/restore";
    public static final String PATH_COUNT = "/count";
    public static final String PATH_LIST = "/list";
    public static final String PATH_SEARCH = "/search";
    public static final String PATH_BATCH = "/batch";
    public static final String PATH_DOWNLOAD = "/download";
    public static final String PATH_UPLOAD = "/upload";

    // =========================================================================
    // 4. Common Query & Path Parameter Names
    // =========================================================================
    public static final String PARAM_ID = "id";
    public static final String PARAM_APP_ID = "appId";
    public static final String PARAM_QUERY = "query";
    public static final String PARAM_KEYWORD = "keyword";
    public static final String PARAM_PAGE = "page";
    public static final String PARAM_SIZE = "size";
    public static final String PARAM_SORT_BY = "sortBy";
    public static final String PARAM_DIRECTION = "direction";
    public static final String PARAM_LOWER_LIMIT = "lowerLimit";
    public static final String PARAM_UPPER_LIMIT = "upperLimit";
    public static final String PARAM_ORDER_BY = "orderBy";
    public static final String PARAM_ORDER_TYPE = "orderType";

    // =========================================================================
    // 5. Default Pagination & Sorting Values
    // =========================================================================
    public static final String DEFAULT_PAGE_NUMBER = "0";
    public static final String DEFAULT_PAGE_SIZE = "10";
    public static final String DEFAULT_SORT_BY = "id";
    public static final String DEFAULT_SORT_DIRECTION = "asc";
    public static final String DEFAULT_ORDER_TYPE = "asc";

    // =========================================================================
    // 6. Security Role Constants (for @PreAuthorize / @Secured)
    // =========================================================================
    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    public static final String ROLE_LECTURER = "ROLE_LECTURER";
    public static final String ROLE_STUDENT = "ROLE_STUDENT";
    public static final String ROLE_USER = "ROLE_USER";

    public static final String AUTH_HAS_ROLE_ADMIN = "hasRole('ADMIN')";
    public static final String AUTH_ADMIN_OR_LECTURER = "hasRole('ADMIN') or hasRole('LECTURER')";
    public static final String AUTH_AUTHENTICATED = "isAuthenticated()";

    // =========================================================================
    // 7. Technical Regex & Validation Patterns
    // =========================================================================
    public static final String REGEX_SAFE_IDENTIFIER = "^[a-zA-Z0-9_]+$";
    public static final String REGEX_VIETNAMESE_PHONE = "^(0|\\+84)(\\d{9})$";
    public static final String REGEX_EMAIL = "^[A-Za-z0-9+_.-]+@(.+)$";
}
