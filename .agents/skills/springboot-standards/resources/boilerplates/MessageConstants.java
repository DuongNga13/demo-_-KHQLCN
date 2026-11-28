package com.company.project.common;

/**
 * Universal Centralized Message Constants.
 * All status keys, exception messages, success messages, and validation strings
 * MUST be declared here. Never use hardcoded strings in Controllers, Services, or DAOs.
 */
public final class MessageConstants {

    private MessageConstants() {
        // Prevent instantiation
    }

    // =========================================================================
    // 1. Standard Response Keys & Status Values
    // =========================================================================
    public static final String STATUS = "status";
    public static final String SUCCESS = "SUCCESS";
    public static final String MESSAGE = "message";
    public static final String COUNT = "count";
    public static final String TOTAL_INSERTED = "totalInserted";
    public static final String REJECTED = "REJECTED";
    public static final String ACTIVE = "ACTIVE";
    public static final String INACTIVE = "INACTIVE";
    public static final String APP_ID = "appId";
    public static final String USER_APP_ID = "userAppId";

    // =========================================================================
    // 2. Generic Validation & Not Found Messages
    // =========================================================================
    public static final String ENTITY_CANNOT_BE_NULL = "Cannot process a null entity.";
    public static final String ID_FIELD_CANNOT_BE_EMPTY = "ID field cannot be empty.";
    public static final String NO_RECORD_WITH_SUCH_ID = "No record found with ID: %s";
    public static final String PARAM_TYPE_MISMATCH = "Tham số '%s' có giá trị '%s' không đúng kiểu dữ liệu yêu cầu";
    public static final String MALFORMED_JSON_REQUEST = "Dữ liệu gửi lên không đúng định dạng JSON.";

    // =========================================================================
    // 3. Generic Success Messages
    // =========================================================================
    public static final String OPERATION_SUCCESS = "Thao tác thành công";
    public static final String DELETED_SUCCESS = "Deleted successfully";
    public static final String UPDATED_SUCCESS = "Updated successfully";
    public static final String CREATED_SUCCESS = "Created successfully";
    public static final String RESTORED_SUCCESS = "Restored successfully: %s";
    public static final String BATCH_CREATED_SUCCESS = "Batch created successfully";

    // =========================================================================
    // 4. Security & HTTP Errors
    // =========================================================================
    public static final String ACCESS_DENIED = "Truy cập bị từ chối. Bạn không có quyền thực hiện thao tác này.";
    public static final String AUTHENTICATION_REQUIRED = "Yêu cầu xác thực tài khoản để truy cập.";
    public static final String INTERNAL_SERVER_ERROR = "Đã xảy ra lỗi hệ thống, vui lòng thử lại sau.";
    public static final String BAD_REQUEST = "Yêu cầu không hợp lệ.";
}
