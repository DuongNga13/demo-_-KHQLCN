package com.example.final_web.common;

public final class MessageConstants {
    private MessageConstants() {
        // Prevent instantiation
    }

    public static String withId(String template, Object id) {
        return template.replace("{id}", String.valueOf(id));
    }

    // ==================== NHÓM THÀNH CÔNG (MSG_*) ====================
    public static final String SUCCESS = "SUCCESS";
    public static final String MSG_SUCCESS_DEFAULT = "Thao tác thành công.";
    public static final String MSG_CREATED = "Tạo mới bản ghi thành công.";
    public static final String MSG_UPDATED = "Cập nhật bản ghi thành công.";
    public static final String MSG_DELETED = "Xóa bản ghi thành công.";
    public static final String MSG_LOGIN_SUCCESS = "Đăng nhập thành công.";
    public static final String MSG_OTP_SENT = "Mã OTP xác thực đã được gửi.";
    public static final String MSG_OTP_VERIFIED = "Xác thực mã OTP thành công.";
    public static final String MSG_PASSWORD_RESET = "Mật khẩu được đặt lại thành công.";
    public static final String MSG_PROFILE_UPDATED = "Cập nhật thông tin cá nhân thành công.";
    public static final String MSG_PERMISSION_UPDATED = "Cập nhật phân quyền tài khoản thành công.";
    public static final String MSG_NOTIF_READ_ALL = "Đã đánh dấu tất cả thông báo là đã đọc.";
    public static final String MSG_USER_APPROVED = "Đã xét duyệt tài khoản giảng viên thành công.";
    public static final String MSG_USER_REJECTED = "Đã từ chối yêu cầu đăng ký tài khoản giảng viên.";

    // ==================== NHÓM VALIDATION DTO (VAL_*) ====================
    public static final String VAL_USERNAME_REQUIRED = "Tên đăng nhập không được để trống.";
    public static final String VAL_USERNAME_SIZE = "Tên đăng nhập phải từ 3 đến 50 ký tự.";
    public static final String VAL_ACCOUNT_REQUIRED = "Tên tài khoản không được để trống.";
    public static final String VAL_PASSWORD_REQUIRED = "Mật khẩu không được để trống.";
    public static final String VAL_OLD_PASSWORD_REQUIRED = "Mật khẩu hiện tại không được để trống.";
    public static final String VAL_NEW_PASSWORD_REQUIRED = "Mật khẩu mới không được để trống.";
    public static final String VAL_NEW_PASSWORD_MIN = "Mật khẩu phải từ 6 ký tự trở lên.";
    public static final String VAL_NEW_PASSWORD_SIZE = "Mật khẩu mới phải có từ 6 đến 100 ký tự.";
    public static final String VAL_CONFIRM_PASSWORD_REQUIRED = "Xác nhận mật khẩu không được để trống.";
    public static final String VAL_OTP_REQUIRED = "Mã xác thực OTP không được để trống.";
    public static final String VAL_OTP_SIZE = "Mã OTP phải có 5 hoặc 6 chữ số.";
    public static final String VAL_EMAIL_REQUIRED = "Email không được để trống.";
    public static final String VAL_EMAIL_INVALID = "Email không đúng định dạng.";
    public static final String VAL_EMAIL_MAX = "Email tối đa 100 ký tự.";
    public static final String VAL_FULLNAME_REQUIRED = "Họ và tên không được để trống.";
    public static final String VAL_FULLNAME_MAX = "Họ và tên tối đa 100 ký tự.";
    public static final String VAL_ROLE_REQUIRED = "Vai trò không được để trống.";
    public static final String VAL_ROLE_MAX = "Vai trò tối đa 20 ký tự.";
    public static final String VAL_PHONE_INVALID = "Số điện thoại không đúng định dạng.";
    public static final String VAL_DEPARTMENT_MAX = "Đơn vị công tác tối đa 100 ký tự.";
    public static final String VAL_PERMISSIONS_REQUIRED = "Danh sách phân quyền phân hệ không được để trống.";

    public static final String VAL_COURSE_CODE_REQUIRED = "Mã môn học không được để trống.";
    public static final String VAL_COURSE_NAME_REQUIRED = "Tên môn học không được để trống.";
    public static final String VAL_ADVISOR_REQUIRED = "Giảng viên hướng dẫn không được để trống.";
    public static final String VAL_STUDENT_CODE_REQUIRED = "Mã sinh viên không được để trống.";
    public static final String VAL_GUIDANCE_TYPE_REQUIRED = "Loại hướng dẫn không được để trống.";
    public static final String VAL_CONFERENCE_NAME_REQUIRED = "Tên hội nghị không được để trống.";
    public static final String VAL_NOTIF_TITLE_REQUIRED = "Tiêu đề thông báo không được để trống.";
    public static final String VAL_NOTIF_TITLE_MAX = "Tiêu đề tối đa 255 ký tự.";
    public static final String VAL_NOTIF_CONTENT_REQUIRED = "Nội dung thông báo không được để trống.";
    public static final String VAL_NOTIF_CATEGORY_REQUIRED = "Danh mục thông báo không được để trống.";
    public static final String VAL_NOTIF_CATEGORY_INVALID = "Danh mục phải thuộc: NCKH, Báo cáo, Hội thảo, Đào tạo.";
    public static final String VAL_PROJECT_TITLE_REQUIRED = "Tên đề tài không được để trống.";
    public static final String VAL_PROJECT_FIELD_REQUIRED = "Lĩnh vực nghiên cứu không được để trống.";
    public static final String VAL_PROJECT_TYPE_REQUIRED = "Cấp / Loại đề tài không được để trống.";
    public static final String VAL_START_DATE_REQUIRED = "Ngày bắt đầu không được để trống.";
    public static final String VAL_END_DATE_REQUIRED = "Ngày kết thúc không được để trống.";
    public static final String VAL_PUB_TITLE_REQUIRED = "Tên bài báo / công bố không được để trống.";
    public static final String VAL_USER_ID_REQUIRED = "User ID liên kết không được để trống.";
    public static final String VAL_CLASS_NAME_REQUIRED = "Lớp không được để trống.";
    public static final String VAL_COHORT_REQUIRED = "Khóa học không được để trống.";
    public static final String VAL_MAJOR_REQUIRED = "Chuyên ngành không được để trống.";
    public static final String VAL_GPA_MIN = "GPA tối thiểu 0.00.";
    public static final String VAL_GPA_MAX = "GPA tối đa 4.00.";
    public static final String VAL_TASK_NAME_REQUIRED = "Tên công việc không được để trống.";

    // ==================== NHÓM LỖI HỆ THỐNG CHUNG (ERR_SYS_*) ====================
    public static final String ERR_SYS_001 = "ERR_SYS_001: Lỗi kết nối cơ sở dữ liệu hoặc toàn vẹn dữ liệu.";
    public static final String ERR_SYS_002 = "ERR_SYS_002: Dữ liệu đầu vào không hợp lệ.";
    public static final String ERR_SYS_003 = "ERR_SYS_003: Không có quyền thực hiện thao tác này.";
    public static final String ERR_SYS_004 = "ERR_SYS_004: Tài nguyên yêu cầu không tồn tại.";
    public static final String ERR_SYS_005 = "ERR_SYS_005: Lỗi máy chủ nội bộ.";

    // ==================== NHÓM LỖI DÙNG CHUNG CHO CRUD (ERR_COMMON_*) ====================
    public static final String ERR_COMMON_ID_REQUIRED = "ERR_COMMON_001: Mã định danh (ID) không được để trống.";
    public static final String ERR_COMMON_NOT_FOUND = "ERR_COMMON_002: Không tìm thấy bản ghi yêu cầu với ID: {id}.";
    public static final String ERR_COMMON_ALREADY_DELETED = "ERR_COMMON_003: Bản ghi với ID {id} đã bị xóa khỏi hệ thống.";
    public static final String ERR_COMMON_DUPLICATE = "ERR_COMMON_004: Bản ghi đã tồn tại trong hệ thống.";

    // ==================== NHÓM LỖI NGƯỜI DÙNG & XÁC THỰC (ERR_AUTH_*) ====================
    public static final String ERR_AUTH_001 = "ERR_AUTH_001: Tên đăng nhập hoặc mật khẩu không chính xác.";
    public static final String ERR_AUTH_002 = "ERR_AUTH_002: Tài khoản đã bị khóa hoặc chưa kích hoạt.";
    public static final String ERR_AUTH_003 = "ERR_AUTH_003: Tên đăng nhập đã tồn tại trong hệ thống.";
    public static final String ERR_AUTH_004 = "ERR_AUTH_004: Email đã được sử dụng bởi tài khoản khác.";
    public static final String ERR_AUTH_005 = "ERR_AUTH_005: Mã OTP không chính xác hoặc đã hết hạn.";
    public static final String ERR_AUTH_006 = "ERR_AUTH_006: Mật khẩu xác nhận không khớp.";
    public static final String ERR_AUTH_007 = "ERR_AUTH_007: Mật khẩu hiện tại không chính xác.";
    public static final String ERR_AUTH_008 = "ERR_AUTH_008: Bạn đã nhập sai mã OTP quá 5 lần. Vui lòng yêu cầu mã mới.";
    public static final String ERR_AUTH_009 = "ERR_AUTH_009: Mật khẩu mới phải có độ dài tối thiểu 6 ký tự.";
    public static final String ERR_AUTH_010 = "ERR_AUTH_010: Tài khoản giảng viên đăng nhập bằng email cá nhân đang chờ Admin xét duyệt.";
    public static final String ERR_AUTH_011 = "ERR_AUTH_011: Tài khoản sinh viên bắt buộc phải sử dụng email đuôi @st.vju.ac.vn.";
    public static final String ERR_AUTH_012 = "ERR_AUTH_012: Chỉ có thể xét duyệt hoặc từ chối tài khoản đang ở trạng thái Chờ duyệt.";
    public static final String ERR_AUTH_013 = "ERR_AUTH_013: Hệ thống chỉ cho phép duy nhất 1 tài khoản Quản trị viên (admin).";
    public static final String ERR_AUTH_014 = "ERR_AUTH_014: Không được phép khóa hoặc xóa tài khoản Quản trị viên duy nhất.";
    public static final String ERR_AUTH_015 = "ERR_AUTH_015: Vui lòng cung cấp email hợp lệ để đăng nhập.";
    public static final String ERR_AUTH_016 = "ERR_AUTH_016: Yêu cầu đăng ký tài khoản đã bị từ chối hoặc vô hiệu hóa.";
    public static final String ERR_USER_NOT_FOUND_ID = "ERR_USER_001: Không tìm thấy người dùng với ID: {id}.";
    public static final String ERR_USER_DELETED_ID = "ERR_USER_002: Người dùng với ID {id} đã bị xóa khỏi hệ thống.";

    // ==================== NHÓM LỖI QUẢN LÝ ĐỀ TÀI / MÔN HỌC (ERR_DT_*) ====================
    public static final String ERR_DT_001 = "ERR_DT_001: Không tìm thấy đề tài với ID: {id}.";
    public static final String ERR_DT_002 = "ERR_DT_002: Mã đề tài đã tồn tại, vui lòng chọn mã khác ({id}).";
    public static final String ERR_DT_003 = "ERR_DT_003: Đề tài đang trong quá trình thực hiện, không thể xóa.";
    public static final String ERR_DT_004 = "ERR_DT_004: Trạng thái đề tài không cho phép nộp báo cáo.";
    public static final String ERR_DT_005 = "ERR_DT_005: Mã đề tài không được để trống.";
    public static final String ERR_DT_006 = "ERR_DT_006: Mã môn học không được để trống.";
    public static final String ERR_DT_007 = "ERR_DT_007: Môn học với mã {id} đã bị xóa khỏi hệ thống.";
    public static final String ERR_DT_008 = "ERR_DT_008: Ngày kết thúc dự kiến phải sau ngày bắt đầu thực hiện đề tài.";
    public static final String ERR_DT_009 = "ERR_DT_009: Ngày báo cáo dự kiến không được trước ngày bắt đầu đề tài.";
    public static final String ERR_DT_010 = "ERR_DT_010: Ngày nghiệm thu không được trước ngày bắt đầu đề tài.";
    public static final String ERR_DT_DELETED_ID = "ERR_DT_011: Đề tài với ID {id} đã bị xóa khỏi hệ thống.";
    public static final String ERR_DT_RANKING_INVALID = "ERR_DT_012: Xếp loại đề tài chỉ được nhập sau khi đề tài đã được nghiệm thu hoặc hoàn thành.";

    // ==================== NHÓM LỖI SINH VIÊN & GIẢNG VIÊN (ERR_EDU_*) ====================
    public static final String ERR_EDU_001 = "ERR_EDU_001: Không tìm thấy thông tin sinh viên với mã: {id}.";
    public static final String ERR_EDU_002 = "ERR_EDU_002: Mã sinh viên đã tồn tại ({id}).";
    public static final String ERR_EDU_003 = "ERR_EDU_003: Không tìm thấy thông tin môn học với mã: {id}.";
    public static final String ERR_EDU_004 = "ERR_EDU_004: Mã môn học đã tồn tại.";
    public static final String ERR_EDU_005 = "ERR_EDU_005: Không tìm thấy phân công hướng dẫn với ID: {id}.";
    public static final String ERR_EDU_006 = "ERR_EDU_006: Phân công hướng dẫn cho sinh viên với đề tài này đã tồn tại.";
    public static final String ERR_EDU_007 = "ERR_EDU_007: Không tìm thấy thông tin giảng viên với ID: {id}.";
    public static final String ERR_EDU_008 = "ERR_EDU_008: Tiến độ hướng dẫn phải nằm trong khoảng từ 0 đến 100.";
    public static final String ERR_EDU_009 = "ERR_EDU_009: Không tìm thấy hồ sơ giảng viên với ID: {id}.";
    public static final String ERR_EDU_010 = "ERR_EDU_010: Không tìm thấy chứng chỉ sư phạm với ID: {id}.";
    public static final String ERR_EDU_STUDENT_DELETED_CODE = "ERR_EDU_011: Sinh viên với mã {id} đã bị xóa khỏi hệ thống.";
    public static final String ERR_EDU_GUIDANCE_DELETED_ID = "ERR_EDU_012: Phân công hướng dẫn với ID {id} đã bị xóa khỏi hệ thống.";
    public static final String ERR_EDU_PROFILE_DELETED_ID = "ERR_EDU_013: Hồ sơ giảng viên với ID {id} đã bị xóa khỏi hệ thống.";
    public static final String ERR_EDU_CERT_DELETED_ID = "ERR_EDU_014: Chứng chỉ với ID {id} đã bị xóa khỏi hệ thống.";
    public static final String ERR_EDU_CERT_DUPLICATE = "ERR_EDU_015: Hồ sơ chứng chỉ cho giảng viên này đã tồn tại.";

    // ==================== NHÓM LỖI KINH PHÍ (ERR_KP_*) ====================
    public static final String ERR_KP_001 = "ERR_KP_001: Kinh phí đề tài vượt quá hạn mức phê duyệt.";
    public static final String ERR_KP_002 = "ERR_KP_002: Số tiền giải ngân không được lớn hơn số tiền còn lại của đề tài.";

    // ==================== NHÓM LỖI CÔNG BỐ, HỘI THẢO, NCS, CÔNG VIỆC, THÔNG BÁO ====================
    public static final String ERR_PUB_001 = "ERR_PUB_001: Không tìm thấy công bố khoa học với ID: {id}.";
    public static final String ERR_PUB_DELETED_ID = "ERR_PUB_002: Công bố khoa học với ID {id} đã bị xóa khỏi hệ thống.";
    public static final String ERR_PUB_DUPLICATE = "ERR_PUB_003: Công bố khoa học / bài báo với tiêu đề này đã tồn tại.";
    public static final String ERR_CONF_001 = "ERR_CONF_001: Không tìm thấy thông tin hội thảo quốc tế với ID: {id}.";
    public static final String ERR_CONF_DELETED_ID = "ERR_CONF_002: Hội thảo quốc tế với ID {id} đã bị xóa khỏi hệ thống.";
    public static final String ERR_CONF_DUPLICATE = "ERR_CONF_003: Hội thảo quốc tế với tên và ngày bắt đầu này đã tồn tại.";
    public static final String ERR_PHD_001 = "ERR_PHD_001: Không tìm thấy hồ sơ nghiên cứu sinh với ID: {id}.";
    public static final String ERR_PHD_DELETED_ID = "ERR_PHD_002: Nghiên cứu sinh với ID {id} đã bị xóa khỏi hệ thống.";
    public static final String ERR_PHD_DUPLICATE = "ERR_PHD_003: Nghiên cứu sinh với đề tài luận án này đã tồn tại.";
    public static final String ERR_TASK_001 = "ERR_TASK_001: Không tìm thấy công việc với ID: {id}.";
    public static final String ERR_TASK_DELETED_ID = "ERR_TASK_002: Công việc với ID {id} đã bị xóa khỏi hệ thống.";
    public static final String ERR_NOTIF_001 = "ERR_NOTIF_001: Không tìm thấy thông báo với ID: {id}.";
    public static final String ERR_PERM_001 = "ERR_PERM_001: Mã phân hệ phân quyền không hợp lệ ({id}).";
}
