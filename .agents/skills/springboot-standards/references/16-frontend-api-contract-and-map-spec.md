# 16. Cẩm Nang Đặc Tả API & Chuẩn Map API Dành Riêng Cho Frontend (Frontend API Contract & Map Spec)

Tài liệu này cung cấp quy chuẩn tạo tài liệu giao tiếp API giữa Backend và Frontend, giải thích chi tiết cấu trúc **Map API**, hướng dẫn tích hợp qua Swagger UI, TypeScript interfaces, và code mẫu gọi API bằng Axios/Fetch.

---

## 1. Tổng Quan Về Chuẩn Map API Dành Cho Frontend

Trong kiến trúc hệ thống hiện đại theo chuẩn của Giảng viên và Enterprise:
- Các thao tác **Xóa (Delete)**, **Cập nhật linh hoạt (Update)** và **Thống kê (Count)** được chuẩn hóa dưới dạng JSON Map thay vì gửi raw parameter.
- **Tại sao Frontend cần dùng Map API?**
  1. **Bảo mật**: Xóa qua `POST /delete` với Body JSON `{"id": 1}` giúp ẩn ID tài nguyên khỏi URL truy cập, không bị ghi lại trong Browser History hay nhật ký Proxy/WAF.
  2. **Tránh lỗi kiểu dữ liệu**: API `/count` trả về JSON `{"status": "SUCCESS", "count": 25}` thay vì trả về số nguyên thô (`25`), giúp Frontend luôn nhận được object JSON nhất quán, tránh lỗi parse JSON của Axios/Fetch.
  3. **Tương thích ngược (Dual Endpoints)**: Backend luôn hỗ trợ song song cả endpoint cũ (`DELETE /{id}`, `PUT /{id}`) và endpoint Map mới (`POST /delete`, `POST /update`), Frontend có thể linh hoạt chuyển đổi mà không sợ gián đoạn.

---

## 2. Bảng Tra Cứu Hợp Đồng Map API (Map API Contract Table)

| Thao tác | HTTP Method | Endpoint | Request Body mẫu | Response Body thành công (200 OK) | Ý nghĩa / Ghi chú cho Frontend |
| :--- | :---: | :--- | :--- | :--- | :--- |
| **Xóa bản ghi (Map)** | `POST` | `/api/v1/{resource}/delete` | `{"id": "1"}` | `{"status": "SUCCESS", "message": "Xóa thành công"}` | Gửi ID dưới dạng JSON body. Ẩn ID khỏi URL. |
| **Xóa bản ghi (Legacy)** | `DELETE`| `/api/v1/{resource}/{id}` | *(Không có)* | `{"status": "SUCCESS", "message": "Xóa thành công"}` | Giữ để tương thích với Web UI cũ. |
| **Cập nhật linh hoạt** | `POST` | `/api/v1/{resource}/update` | `{"id": 1, "title": "New Title"}` | `{"status": "SUCCESS", "message": "Cập nhật thành công"}` | Chỉ cần gửi `id` và các trường cần sửa. |
| **Đếm số lượng** | `GET` | `/api/v1/{resource}/count` | *(Không có)* | `{"status": "SUCCESS", "count": 42}` | Frontend trích xuất giá trị `res.data.count`. |
| **Khôi phục (Restore)** | `POST` | `/api/v1/{resource}/restore`| `{"id": "1"}` | `{"status": "SUCCESS", "message": "Khôi phục thành công"}` | Dùng khi kích hoạt lại bản ghi xóa mềm. |

---

## 3. Khai Báo TypeScript Interfaces Chuẩn Cho Frontend

Khi Frontend (React, Vue, Angular, Next.js) làm việc với Backend, hãy sử dụng các Interface định kiểu sau:

```typescript
// --- Định nghĩa Response chung cho Map API ---
export interface ApiMapResponse {
  status: 'SUCCESS' | 'FAILED';
  message?: string;
}

// --- Response cho API Đếm số lượng ---
export interface ApiCountResponse extends ApiMapResponse {
  count: number;
}

// --- Request Body cho API Xóa / Khôi phục ---
export interface DeleteMapRequest {
  id: string | number;
}

// --- Request Body cho API Cập nhật linh hoạt ---
export interface UpdateMapRequest {
  id: string | number;
  [key: string]: any; // Các trường tùy chọn cần cập nhật
}

// --- Cấu trúc Phản hồi Lỗi chuẩn khi gặp sự cố (HTTP 400, 401, 403, 404, 500) ---
export interface ApiErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  validationErrors?: Record<string, string>; // Lỗi theo từng trường: { email: "Email không hợp lệ" }
}
```

---

## 4. Code Mẫu Frontend Gọi API (Axios & Fetch Snippets)

### 4.1. Gọi API Xóa qua Map Body (`POST /delete`)
```typescript
import axios from 'axios';

export const deleteCourse = async (courseId: number): Promise<boolean> => {
  try {
    const response = await axios.post<ApiMapResponse>(
      '/api/v1/courses/delete',
      { id: String(courseId) },
      {
        headers: {
          'Content-Type': 'application/json',
          'Authorization': 'Basic ' + btoa('admin:admin123') // Hoặc Bearer <Token>
        }
      }
    );
    return response.data.status === 'SUCCESS';
  } catch (error: any) {
    // Trích xuất thông báo lỗi từ Backend để hiển thị Toast
    const errorMsg = error.response?.data?.message || 'Có lỗi xảy ra khi xóa';
    toast.error(errorMsg);
    throw error;
  }
};
```

### 4.2. Gọi API Đếm Số Lượng (`GET /count`)
```typescript
export const getCourseCount = async (): Promise<number> => {
  const response = await axios.get<ApiCountResponse>('/api/v1/courses/count', {
    headers: { 'Authorization': 'Basic ' + btoa('admin:admin123') }
  });
  return response.data.count; // Trả về số lượng: ví dụ 25
};
```

### 4.3. Gọi API Cập nhật linh hoạt (`POST /update`)
```typescript
export const updateCourseFields = async (id: number, partialData: Record<string, any>) => {
  const payload: UpdateMapRequest = { id, ...partialData };
  const response = await axios.post<ApiMapResponse>('/api/v1/courses/update', payload);
  return response.data;
};
```

---

## 5. Hướng Dẫn Frontend Tự Test & Đọc Swagger UI Trực Quan

Backend đã tích hợp sẵn công cụ OpenAPI 3.0. Frontend Developer không cần cài đặt Postman vẫn có thể xem tài liệu chi tiết và chạy thử trực tiếp trên trình duyệt:

1. **Địa chỉ truy cập Swagger UI**:
   - `http://localhost:8080/swagger-ui/index.html` hoặc `http://localhost:8080/swagger-ui.html`
2. **Xem OpenAPI JSON Schema gốc**:
   - `http://localhost:8080/v3/api-docs`
3. **Cách xác thực trên giao diện Swagger**:
   - Nhấn nút **Authorize (ổ khóa xanh)** ở góc trên bên phải giao diện Swagger.
   - Nhập tài khoản kiểm thử:
     - **Admin**: Username: `admin` / Password: `admin123` (Toàn quyền)
     - **Lecturer**: Username: `lecturer` / Password: `lecturer123` (Xem, thêm, sửa khóa học & tài liệu)
     - **Student**: Username: `student` / Password: `student123` (Chỉ xem)
   - Chọn bất kỳ endpoint nào ➔ Nhấn **Try it out** ➔ Điền tham số ➔ Nhấn **Execute** để xem kết quả JSON trả về thực tế.

---

## 6. Quy Chuẩn Xử Lý Lỗi Dành Cho Frontend (Error Handling Protocol)

Khi Backend trả về HTTP Status code khác 200/201:

| Mã HTTP | Tên lỗi | Nguyên nhân từ Backend | Xử lý khuyến nghị phía Frontend |
| :---: | :--- | :--- | :--- |
| **400** | `BAD REQUEST` | Thiếu ID, vi phạm dữ liệu hợp lệ (`ValidationException`), trùng lặp. | Đọc `response.data.message` và hiển thị Toast đỏ cảnh báo người dùng. Nếu có `validationErrors`, map lỗi vào từng input form. |
| **401** | `UNAUTHORIZED` | Chưa đăng nhập hoặc token hết hạn. | Chuyển hướng người dùng về màn hình Login (`/login`). |
| **403** | `FORBIDDEN` | Tài khoản không đủ quyền (ví dụ: Student cố gọi API xóa của Admin). | Hiển thị thông báo: *"Bạn không có quyền thực hiện thao tác này"*. |
| **404** | `NOT FOUND` | Bản ghi với ID tương ứng không tồn tại trong CSDL. | Hiển thị màn hình 404 hoặc thông báo: *"Không tìm thấy dữ liệu"*. |
| **500** | `INTERNAL ERROR` | Lỗi máy chủ ngoài dự kiến (CSDL ngắt kết nối, lỗi hệ thống). | Hiển thị thông báo: *"Hệ thống đang bận, vui lòng thử lại sau"*. |

---

## 7. Mẫu Hướng Dẫn Coding Agent Tạo Tài Liệu API Tự Động

Khi người dùng yêu cầu Agent: *"Hãy tạo tài liệu API cho Frontend"*, Agent **bắt buộc tuân theo cấu trúc sau**:
1. **Thông tin chung**: Base URL, Authentication header (Basic/Bearer), Content-Type.
2. **Mục lục theo từng Module**: Course, Student, Document, Security.
3. **Chi tiết mỗi Endpoint**:
   - Tên hành động, Method, Path.
   - Bảng tham số (Path variable, Query param, Header, Request Body).
   - Ví dụ JSON Request & JSON Response thật.
   - Bảng mã lỗi có thể xảy ra và ý nghĩa.
