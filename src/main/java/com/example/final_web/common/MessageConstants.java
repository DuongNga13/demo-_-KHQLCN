package com.example.final_web.common;

public final class MessageConstants {
    private MessageConstants() {
        // Prevent instantiation
    }

    // Nhóm thành công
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

    // Nhóm lỗi hệ thống chung (ERR_SYS_xxx)
    public static final String ERR_SYS_001 = "ERR_SYS_001: Lỗi kết nối cơ sở dữ liệu.";
    public static final String ERR_SYS_002 = "ERR_SYS_002: Dữ liệu đầu vào không hợp lệ.";
    public static final String ERR_SYS_003 = "ERR_SYS_003: Không có quyền thực hiện thao tác này.";
    public static final String ERR_SYS_004 = "ERR_SYS_004: Tài nguyên yêu cầu không tồn tại.";

    // Nhóm lỗi Người dùng & Xác thực (ERR_AUTH_xxx)
    public static final String ERR_AUTH_001 = "ERR_AUTH_001: Tên đăng nhập hoặc mật khẩu không chính xác.";
    public static final String ERR_AUTH_002 = "ERR_AUTH_002: Tài khoản đã bị khóa hoặc chưa kích hoạt.";
    public static final String ERR_AUTH_003 = "ERR_AUTH_003: Tên đăng nhập đã tồn tại trong hệ thống.";
    public static final String ERR_AUTH_004 = "ERR_AUTH_004: Email đã được sử dụng bởi tài khoản khác.";
    public static final String ERR_AUTH_005 = "ERR_AUTH_005: Mã OTP không chính xác hoặc đã hết hạn.";
    public static final String ERR_AUTH_006 = "ERR_AUTH_006: Mật khẩu xác nhận không khớp.";
    public static final String ERR_AUTH_007 = "ERR_AUTH_007: Mật khẩu hiện tại không chính xác.";

    // Nhóm lỗi Quản lý Đề tài/Môn học (ERR_DT_xxx)
    public static final String ERR_DT_001 = "ERR_DT_001: Không tìm thấy đề tài trong hệ thống.";
    public static final String ERR_DT_002 = "ERR_DT_002: Mã đề tài đã tồn tại, vui lòng chọn mã khác.";
    public static final String ERR_DT_003 = "ERR_DT_003: Đề tài đang trong quá trình thực hiện, không thể xóa.";
    public static final String ERR_DT_004 = "ERR_DT_004: Trạng thái đề tài không cho phép nộp báo cáo.";
    public static final String ERR_DT_005 = "ER_DT_005: Mã đề tài không được để trống.";
    public static final String ERR_DT_006 = "ER_DT_006: Mã môn học không được để trống.";
    public static final String ERR_DT_007 = "ER_DT_007: Môn học đã bị xóa, không thể cập nhật";

    // Nhóm lỗi Sinh viên & Giảng viên (ERR_EDU_xxx)
    public static final String ERR_EDU_001 = "ERR_EDU_001: Không tìm thấy thông tin sinh viên.";
    public static final String ERR_EDU_002 = "ERR_EDU_002: Mã sinh viên đã tồn tại.";
    public static final String ERR_EDU_003 = "ERR_EDU_003: Không tìm thấy thông tin môn học.";
    public static final String ERR_EDU_004 = "ERR_EDU_004: Mã môn học đã tồn tại.";
    public static final String ERR_EDU_005 = "ERR_EDU_005: Không tìm thấy phân công hướng dẫn.";

    // Nhóm lỗi Kinh phí (ERR_KP_xxx)
    public static final String ERR_KP_001 = "ERR_KP_001: Kinh phí đề tài vượt quá hạn mức phê duyệt.";
    public static final String ERR_KP_002 = "ERR_KP_002: Số tiền giải ngân không được lớn hơn số tiền còn lại của đề tài.";

    // Nhóm lỗi Hội đồng khoa học & Công bố (ERR_PUB_xxx)
    public static final String ERR_PUB_001 = "ERR_PUB_001: Không tìm thấy công bố khoa học / bài báo.";
    public static final String ERR_CONF_001 = "ERR_CONF_001: Không tìm thấy thông tin hội thảo quốc tế.";
    public static final String ERR_NOTIF_001 = "ERR_NOTIF_001: Không tìm thấy thông báo.";
    public static final String ERR_PERM_001 = "ERR_PERM_001: Mã phân hệ phân quyền không hợp lệ.";
}
