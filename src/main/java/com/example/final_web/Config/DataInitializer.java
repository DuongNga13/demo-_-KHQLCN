package com.example.final_web.config;

import com.example.final_web.entity.*;
import com.example.final_web.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Khởi tạo dữ liệu hệ thống và dữ liệu mẫu khi ứng dụng khởi động.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    public static final String ADMIN_USERNAME = "admin";
    public static final String ADMIN_DEFAULT_PASSWORD = "admin123";
    public static final String ADMIN_EMAIL = "admin@vju.ac.vn";

    private final UserDAO userRepository;
    private final StudentDAO studentRepository;
    private final CourseDAO courseRepository;
    private final ResearchProjectDAO projectRepository;
    private final GuidanceAssignmentDAO guidanceRepository;
    private final ScientificPublicationDAO publicationRepository;
    private final DoctoralCandidateDAO candidateRepository;
    private final InternationalConferenceDAO conferenceRepository;
    private final LecturerProfileDAO lecturerProfileRepository;
    private final UpcomingTaskDAO taskRepository;
    private final NotificationDAO notificationRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserDAO userRepository,
                           StudentDAO studentRepository,
                           CourseDAO courseRepository,
                           ResearchProjectDAO projectRepository,
                           GuidanceAssignmentDAO guidanceRepository,
                           ScientificPublicationDAO publicationRepository,
                           DoctoralCandidateDAO candidateRepository,
                           InternationalConferenceDAO conferenceRepository,
                           LecturerProfileDAO lecturerProfileRepository,
                           UpcomingTaskDAO taskRepository,
                           NotificationDAO notificationRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.projectRepository = projectRepository;
        this.guidanceRepository = guidanceRepository;
        this.publicationRepository = publicationRepository;
        this.candidateRepository = candidateRepository;
        this.conferenceRepository = conferenceRepository;
        this.lecturerProfileRepository = lecturerProfileRepository;
        this.taskRepository = taskRepository;
        this.notificationRepository = notificationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        User admin = ensureUser(ADMIN_USERNAME, ADMIN_DEFAULT_PASSWORD, ADMIN_EMAIL,
                "Quản trị viên Hệ thống (VJU)", "Admin", "AD-001",
                "Ban Giám hiệu - Phòng Quản lý KH&CN", "Hoạt động");

        List<User> lecturers = List.of(
                ensureUser("teacher", "123456", "teacher@vju.ac.vn", "PGS.TS. Nguyễn Văn Hùng", "Lecturer", "GV-001", "Khoa Công nghệ Tiên tiến & Kỹ thuật", "Hoạt động"),
                ensureUser("lecturer_lan", "123456", "lan.nt@vju.ac.vn", "TS. Nguyễn Thị Lan", "Lecturer", "GV-002", "Khoa Kỹ thuật Môi trường", "Hoạt động"),
                ensureUser("lecturer_minh", "123456", "minh.lt@vju.ac.vn", "TS. Lê Tuấn Minh", "Lecturer", "GV-003", "Khoa Khoa học Máy tính", "Hoạt động"),
                ensureUser("lecturer_hai", "123456", "hai.pv@vju.ac.vn", "PGS.TS. Phạm Văn Hải", "Lecturer", "GV-004", "Khoa Công nghệ Tiên tiến & Kỹ thuật", "Hoạt động"),
                ensureUser("lecturer_thao", "123456", "thao.dt@vju.ac.vn", "TS. Đỗ Thị Thảo", "Lecturer", "GV-005", "Khoa Kinh tế & Quản lý", "Hoạt động"),
                ensureUser("lecturer_tuan", "123456", "tuan.nq@vju.ac.vn", "TS. Nguyễn Quốc Tuấn", "Lecturer", "GV-006", "Khoa Khoa học Máy tính", "Hoạt động"),
                ensureUser("lecturer_huong", "123456", "huong.lt@vju.ac.vn", "ThS. Lê Thu Hương", "Lecturer", "GV-007", "Khoa Nhật Bản học", "Chờ duyệt"),
                ensureUser("lecturer_nam", "123456", "nam.vh@vju.ac.vn", "TS. Vũ Hoàng Nam", "Lecturer", "GV-008", "Khoa Kỹ thuật Môi trường", "Hoạt động"),
                ensureUser("lecturer_chi", "123456", "chi.nk@vju.ac.vn", "TS. Nguyễn Kim Chi", "Lecturer", "GV-009", "Khoa Kinh tế & Quản lý", "Tạm khóa"),
                ensureUser("lecturer_duc", "123456", "duc.tm@vju.ac.vn", "PGS.TS. Trần Minh Đức", "Lecturer", "GV-010", "Khoa Công nghệ Tiên tiến & Kỹ thuật", "Hoạt động")
        );

        List<User> studentUsers = List.of(
                ensureUser("student", "123456", "student@st.vju.ac.vn", "Nguyễn Văn Anh", "Student", "21020001", "Khoa Công nghệ Tiên tiến & Kỹ thuật", "Hoạt động"),
                ensureUser("student_mai", "123456", "mai.pt22@st.vju.ac.vn", "Phan Thị Mai", "Student", "22020055", "Khoa Khoa học Máy tính", "Hoạt động"),
                ensureUser("student_dung", "123456", "dung.le20@st.vju.ac.vn", "Lê Quốc Dũng", "Student", "20021102", "Khoa Kỹ thuật Môi trường", "Hoạt động"),
                ensureUser("student_linh", "123456", "linh.nt22@st.vju.ac.vn", "Nguyễn Thùy Linh", "Student", "22020108", "Khoa Khoa học Máy tính", "Hoạt động"),
                ensureUser("student_hoang", "123456", "hoang.tv23@st.vju.ac.vn", "Trần Việt Hoàng", "Student", "23020042", "Khoa Công nghệ Tiên tiến & Kỹ thuật", "Hoạt động"),
                ensureUser("student_trang", "123456", "trang.bh23@st.vju.ac.vn", "Bùi Huyền Trang", "Student", "23020119", "Khoa Kinh tế & Quản lý", "Hoạt động"),
                ensureUser("student_khanh", "123456", "khanh.pq21@st.vju.ac.vn", "Phạm Quốc Khánh", "Student", "21020215", "Khoa Kỹ thuật Môi trường", "Tạm khóa"),
                ensureUser("student_ngoc", "123456", "ngoc.dm24@st.vju.ac.vn", "Đặng Minh Ngọc", "Student", "24020033", "Khoa Nhật Bản học", "Hoạt động"),
                ensureUser("student_son", "123456", "son.nh24@st.vju.ac.vn", "Nguyễn Hồng Sơn", "Student", "24020077", "Khoa Khoa học Máy tính", "Hoạt động"),
                ensureUser("student_vy", "123456", "vy.lt23@st.vju.ac.vn", "Lê Thảo Vy", "Student", "23020188", "Khoa Kinh tế & Quản lý", "Chờ duyệt")
        );

        seedCourses();
        List<Student> students = seedStudents(studentUsers);
        List<ResearchProject> projects = seedResearchProjects(lecturers, studentUsers);
        seedGuidanceAssignments(lecturers, students, projects);
        seedScientificPublications(projects);
        seedDoctoralCandidates(lecturers);
        seedInternationalConferences();
        seedLecturerProfiles(lecturers);
        seedUpcomingTasks(admin, lecturers, studentUsers);
        seedNotifications(admin, lecturers.get(0), studentUsers.get(0));
    }

    private User ensureUser(String username, String rawPassword, String email, String fullName,
                            String role, String identifierCode, String department, String status) {
        return userRepository.findByUsername(username).orElseGet(() -> userRepository.save(User.builder()
                .username(username)
                .passwordHash(passwordEncoder.encode(rawPassword))
                .email(email)
                .fullName(fullName)
                .role(role)
                .identifierCode(identifierCode)
                .department(department)
                .status(status)
                .isDeleted(Boolean.FALSE)
                .build()));
    }

    private void seedCourses() {
        List<Course> samples = List.of(
                Course.builder().courseCode("CS301").courseName("Trí tuệ nhân tạo ứng dụng").educationLevel("Đại học").academicYear("2025–2026").evaluationNotes("Học phần cốt lõi ngành KHMT").isDeleted(Boolean.FALSE).build(),
                Course.builder().courseCode("ENV402").courseName("Công nghệ xử lý nước thải tiên tiến").educationLevel("Thạc sĩ").academicYear("2025–2026").evaluationNotes("Chuyên đề cao học môi trường").isDeleted(Boolean.FALSE).build(),
                Course.builder().courseCode("SE305").courseName("Kiến trúc phần mềm hiện đại").educationLevel("Đại học").academicYear("2025–2026").evaluationNotes("Thực hành dự án nhóm").isDeleted(Boolean.FALSE).build(),
                Course.builder().courseCode("DS501").courseName("Phân tích dữ liệu lớn").educationLevel("Thạc sĩ").academicYear("2025–2026").evaluationNotes("Học phần liên ngành").isDeleted(Boolean.FALSE).build(),
                Course.builder().courseCode("AI601").courseName("Học sâu và Thị giác máy tính nâng cao").educationLevel("Tiến sĩ").academicYear("2025–2026").evaluationNotes("Chuyên đề nghiên cứu sinh").isDeleted(Boolean.FALSE).build(),
                Course.builder().courseCode("EC204").courseName("Kinh tế tuần hoàn và Phát triển bền vững").educationLevel("Đại học").academicYear("2025–2026").evaluationNotes("Môn học bắt buộc khối kinh tế").isDeleted(Boolean.FALSE).build(),
                Course.builder().courseCode("JP302").courseName("Phương pháp nghiên cứu khoa học theo chuẩn Nhật Bản").educationLevel("Đại học").academicYear("2025–2026").evaluationNotes("Giảng dạy song ngữ Việt - Nhật").isDeleted(Boolean.FALSE).build(),
                Course.builder().courseCode("IOT410").courseName("Hệ thống nhúng và Internet vạn vật công nghiệp").educationLevel("Đại học").academicYear("2025–2026").evaluationNotes("Thực hành lab IoT").isDeleted(Boolean.FALSE).build(),
                Course.builder().courseCode("ENV508").courseName("Mô hình hóa biến đổi khí hậu khu vực").educationLevel("Thạc sĩ").academicYear("2025–2026").evaluationNotes("Phối hợp Đại học Tokyo").isDeleted(Boolean.FALSE).build(),
                Course.builder().courseCode("CS702").courseName("Hệ thống phân tán bảo toàn quyền riêng tư").educationLevel("Tiến sĩ").academicYear("2025–2026").evaluationNotes("Seminar học thuật định kỳ").isDeleted(Boolean.FALSE).build()
        );
        for (Course c : samples) {
            if (!courseRepository.existsById(c.getCourseCode())) {
                courseRepository.save(c);
            }
        }
    }

    private List<Student> seedStudents(List<User> studentUsers) {
        String[][] specs = {
                {"21020001", "K15-BCSE", "Khóa 2021-2025", "Khoa học và Kỹ thuật Máy tính", "Thứ 2: Phòng 402 (08h-11h)", "3.65", "Đã đạt"},
                {"22020055", "K16-KHMT", "Khóa 2022-2026", "Khoa học Máy tính", "Thứ 3: Phòng 101 (09h-12h)", "3.45", "Đang chờ duyệt"},
                {"20021102", "CH2024-ENV", "Khóa Cao học 2024-2026", "Kỹ thuật Môi trường", "Thứ 7: Phòng 305 (08h-17h)", "3.85", "Đã đạt"},
                {"22020108", "K16-KHMT", "Khóa 2022-2026", "Khoa học Máy tính", "Thứ 4: Phòng 202 (13h-16h)", "3.72", "Đã đạt"},
                {"23020042", "K17-BCSE", "Khóa 2023-2027", "Khoa học và Kỹ thuật Máy tính", "Thứ 5: Phòng 405 (08h-11h)", "3.31", "Đang chờ duyệt"},
                {"23020119", "K17-EM", "Khóa 2023-2027", "Quản trị Kinh doanh", "Thứ 2: Phòng 105 (14h-17h)", "3.54", "Đã đạt"},
                {"21020215", "K15-ENV", "Khóa 2021-2025", "Kỹ thuật Môi trường", "Thứ 6: Phòng 301 (08h-11h)", "2.89", "Chưa đạt"},
                {"24020033", "K18-JS", "Khóa 2024-2028", "Nhật Bản học", "Thứ 3: Phòng 204 (13h-16h)", "3.60", "Đang chờ duyệt"},
                {"24020077", "K18-KHMT", "Khóa 2024-2028", "Khoa học Máy tính", "Thứ 4: Phòng 401 (08h-11h)", "3.91", "Đã đạt"},
                {"23020188", "K17-EM", "Khóa 2023-2027", "Kinh tế Quốc tế", "Thứ 6: Phòng 108 (13h-16h)", "3.12", "Chưa đạt"}
        };
        for (int i = 0; i < specs.length && i < studentUsers.size(); i++) {
            String code = specs[i][0];
            if (!studentRepository.existsById(code)) {
                studentRepository.save(Student.builder()
                        .studentCode(code)
                        .user(studentUsers.get(i))
                        .className(specs[i][1])
                        .cohort(specs[i][2])
                        .major(specs[i][3])
                        .scheduleInfo(specs[i][4])
                        .gpa(new BigDecimal(specs[i][5]))
                        .graduationRequirements(specs[i][6])
                        .isDeleted(Boolean.FALSE)
                        .build());
            }
        }
        return studentRepository.findAll();
    }

    private List<ResearchProject> seedResearchProjects(List<User> lecturers, List<User> studentUsers) {
        List<ResearchProject> samples = new ArrayList<>();
        // 10 đề tài Giảng viên với đủ trạng thái
        String[][] teacherSpecs = {
                {"VJU-CS-2025-01", "Ứng dụng học sâu trong chẩn đoán hình ảnh y tế", "Khoa học dữ liệu và Trí tuệ nhân tạo", "Đề tài cấp Trường", "Đang thực hiện", "Tiếng Anh", "Chưa xếp loại"},
                {"VJU-ENV-2025-02", "Hệ thống quan trắc chất lượng nước thông minh IoT", "Khoa học môi trường", "Đề tài cấp Trường/Bộ", "Đã nghiệm thu", "Tiếng Việt", "Xuất sắc"},
                {"VJU-CS-2025-04", "Tối ưu hóa mô hình ngôn ngữ nhỏ cho thiết bị biên", "Khoa học dữ liệu và Trí tuệ nhân tạo", "Đề tài cấp cơ sở", "Đã nộp", "Tiếng Anh", "Tốt"},
                {"VJU-EM-2025-05", "Phân tích chuỗi cung ứng xanh cho doanh nghiệp vừa và nhỏ", "Kinh tế và Quản lý", "Đề tài cấp Trường", "Chờ phê duyệt", "Tiếng Việt", "Chưa xếp loại"},
                {"VJU-AI-2025-06", "Nhận dạng bất thường giao thông đô thị bằng camera AI", "Khoa học dữ liệu và Trí tuệ nhân tạo", "Đề tài cấp Trường/Bộ", "Đã phê duyệt", "Tiếng Anh", "Tốt"},
                {"VJU-ENV-2025-07", "Đánh giá vi nhựa trong trầm tích cửa sông Bắc Bộ", "Khoa học môi trường", "Đề tài cấp cơ sở", "Cần bổ sung", "Tiếng Anh", "Chưa xếp loại"},
                {"VJU-SE-2025-08", "Nền tảng quản trị dữ liệu nghiên cứu khoa học liên trường", "Kỹ thuật và công nghệ", "Đề tài cấp Trường", "Đang thực hiện", "Tiếng Việt", "Khá"},
                {"VJU-JS-2025-09", "Mô hình hợp tác đại học - doanh nghiệp Nhật Bản tại Việt Nam", "Khoa học xã hội", "Đề tài cấp cơ sở", "Đã nghiệm thu", "Tiếng Nhật", "Xuất sắc"},
                {"VJU-IOT-2025-10", "Cảm biến thông minh cảnh báo sạt lở đất miền núi", "Kỹ thuật và công nghệ", "Đề tài cấp Trường/Bộ", "Đã phê duyệt", "Tiếng Việt", "Tốt"},
                {"VJU-EC-2025-11", "Tác động tín chỉ carbon tới xuất khẩu nông sản Việt Nam", "Kinh tế và Quản lý", "Đề tài cấp Trường", "Chờ phê duyệt", "Tiếng Anh", "Chưa xếp loại"}
        };
        for (int i = 0; i < teacherSpecs.length; i++) {
            String[] s = teacherSpecs[i];
            User lead = lecturers.get(i % lecturers.size());
            samples.add(ResearchProject.builder()
                    .projectCode(s[0])
                    .projectTitle(s[1])
                    .researchField(s[2])
                    .leadResearcher(lead)
                    .memberList(lead.getFullName() + "; " + studentUsers.get(i % studentUsers.size()).getFullName())
                    .projectType(s[3])
                    .status(s[4])
                    .startDate(LocalDate.of(2025, 1 + (i % 6), 10))
                    .endDate(LocalDate.of(2026, 6 + (i % 6), 28))
                    .expectedReportDate(LocalDate.of(2026, 5, 15))
                    .language(s[5])
                    .hostingUnit(lead.getDepartment())
                    .projectProgram("Chương trình KHCN VJU 2025–2026")
                    .ranking(s[6])
                    .notes("Đề tài trọng điểm năm học 2025–2026")
                    .isDeleted(Boolean.FALSE)
                    .build());
        }

        // 10 đề tài NCKH Sinh viên với đủ trạng thái
        String[][] studentSpecs = {
                {"VJU-SV-2025-03", "Xây dựng trợ lý ảo hỗ trợ tra cứu học vụ sinh viên VJU", "Kỹ thuật và công nghệ", "Đang thực hiện", "Tiếng Việt", "Tốt"},
                {"VJU-SV-2025-12", "Ứng dụng AI phân loại rác thải tại khuôn viên đại học", "Khoa học môi trường", "Đã phê duyệt", "Tiếng Việt", "Xuất sắc"},
                {"VJU-SV-2025-13", "Hệ thống gợi ý lộ trình học tập cá nhân hóa", "Khoa học dữ liệu và Trí tuệ nhân tạo", "Chờ phê duyệt", "Tiếng Anh", "Chưa xếp loại"},
                {"VJU-SV-2025-14", "Chatbot hỗ trợ luyện thi JLPT N3-N2 dùng RAG", "Khoa học dữ liệu và Trí tuệ nhân tạo", "Đã nộp", "Tiếng Nhật", "Tốt"},
                {"VJU-SV-2025-15", "Phân tích cảm xúc phản hồi môn học bằng NLP tiếng Việt", "Kỹ thuật và công nghệ", "Cần bổ sung", "Tiếng Việt", "Chưa xếp loại"},
                {"VJU-SV-2025-16", "Thiết kế mô hình lọc nước mưa tuần hoàn cho ký túc xá", "Khoa học môi trường", "Đã nghiệm thu", "Tiếng Việt", "Xuất sắc"},
                {"VJU-SV-2025-17", "Nghiên cứu hành vi tiêu dùng xanh của sinh viên Hà Nội", "Kinh tế và Quản lý", "Đang thực hiện", "Tiếng Anh", "Khá"},
                {"VJU-SV-2025-18", "Ứng dụng thị giác máy tính đếm lưu lượng xe bus trường học", "Khoa học dữ liệu và Trí tuệ nhân tạo", "Đã phê duyệt", "Tiếng Anh", "Tốt"},
                {"VJU-SV-2025-19", "Hệ thống điểm danh khuôn mặt chống giả mạo Liveness", "Kỹ thuật và công nghệ", "Chờ phê duyệt", "Tiếng Việt", "Chưa xếp loại"},
                {"VJU-SV-2025-20", "Đánh giá hiệu quả pin mặt trời áp mái tại Hòa Lạc", "Kỹ thuật và công nghệ", "Đã nghiệm thu", "Tiếng Anh", "Tốt"}
        };
        for (int i = 0; i < studentSpecs.length; i++) {
            String[] s = studentSpecs[i];
            User lead = studentUsers.get(i % studentUsers.size());
            samples.add(ResearchProject.builder()
                    .projectCode(s[0])
                    .projectTitle(s[1])
                    .researchField(s[2])
                    .leadResearcher(lead)
                    .memberList(lead.getFullName() + "; " + lecturers.get(i % lecturers.size()).getFullName())
                    .projectType("NCKH Sinh viên")
                    .status(s[3])
                    .startDate(LocalDate.of(2025, 9, 1))
                    .endDate(LocalDate.of(2026, 5, 30))
                    .language(s[4])
                    .hostingUnit(lead.getDepartment())
                    .ranking(s[5])
                    .notes("Đề tài NCKH sinh viên cấp Trường")
                    .isDeleted(Boolean.FALSE)
                    .build());
        }

        for (ResearchProject p : samples) {
            if (!projectRepository.existsByProjectCode(p.getProjectCode())) {
                projectRepository.save(p);
            }
        }
        return projectRepository.findAll();
    }

    private void seedGuidanceAssignments(List<User> lecturers, List<Student> students, List<ResearchProject> projects) {
        if (guidanceRepository.count() >= 20 || students.isEmpty()) return;
        Course cs301 = courseRepository.findById("CS301").orElse(null);
        Course env402 = courseRepository.findById("ENV402").orElse(null);
        String[] statuses = {"Đang thực hiện", "Chờ bảo vệ", "Đã bảo vệ", "Đã phê duyệt", "Cần bổ sung"};
        String[] languages = {"Tiếng Anh", "Tiếng Việt", "Tiếng Nhật"};

        List<GuidanceAssignment> samples = new ArrayList<>();
        // 10 Hướng dẫn Đại học
        String[] bscTopics = {
                "Phát hiện bất thường trên ảnh CT bằng Vision Transformer",
                "Lượng tử hóa mô hình LLM cho thiết bị di động",
                "Xây dựng cổng thông tin quản lý minh chứng khoa học",
                "Nhận diện biển số xe trong điều kiện thiếu sáng",
                "Hệ thống cảnh báo sớm chất lượng không khí IoT",
                "Phân tích dữ liệu hành vi người dùng trên LMS",
                "Tối ưu hóa thuật toán định tuyến giao thông thông minh",
                "Ứng dụng Blockchain truy xuất nguồn gốc nông sản",
                "Xây dựng công cụ kiểm tra đạo văn tài liệu học thuật",
                "Phân loại ảnh vệ tinh theo dõi diện tích rừng"
        };
        for (int i = 0; i < bscTopics.length; i++) {
            Student st = students.get(i % students.size());
            if (!guidanceRepository.existsByStudentCodeAndTopicTitle(st.getStudentCode(), bscTopics[i])) {
                samples.add(GuidanceAssignment.builder()
                        .advisor(lecturers.get(i % lecturers.size()))
                        .student(st)
                        .project(projects.isEmpty() ? null : projects.get(i % projects.size()))
                        .course(cs301)
                        .guidanceType("Hướng dẫn Đại học")
                        .topicTitle(bscTopics[i])
                        .deadline(LocalDate.of(2026, 5, 10 + i))
                        .assignmentDate(LocalDate.of(2025, 10, 1 + i))
                        .status(statuses[i % statuses.length])
                        .language(languages[i % languages.length])
                        .academicYear("2025–2026")
                        .progress(50 + (i * 5))
                        .score(i % 2 == 0 ? new BigDecimal("8.75") : new BigDecimal("9.10"))
                        .evaluationNotes("Theo dõi tiến độ định kỳ hàng tuần")
                        .isDeleted(Boolean.FALSE)
                        .build());
            }
        }

        // 10 Hướng dẫn Cao học
        String[] mscTopics = {
                "Mô hình hóa chất lượng nước lưu vực sông Nhuệ",
                "Ứng dụng học máy dự báo phụ tải điện lưới thông minh",
                "Đánh giá hiệu quả xử lý amoni bằng vật liệu nano sinh học",
                "Kiến trúc Microservices chịu lỗi cho hệ thống tài chính",
                "Nghiên cứu kinh tế tuần hoàn trong chuỗi sản xuất dệt may",
                "Tổng hợp tiếng nói tiếng Việt đa vùng miền bằng Diffusion",
                "Phân tích rủi ro lũ lụt đô thị bằng dữ liệu viễn thám",
                "Tối ưu hóa mô hình dự báo nhu cầu nhân lực ngành CNTT",
                "Bảo mật dữ liệu y tế trên nền tảng điện toán đám mây",
                "Giải pháp chuyển đổi số quản trị đại học theo chuẩn ISO"
        };
        for (int i = 0; i < mscTopics.length; i++) {
            Student st = students.get((i + 2) % students.size());
            if (!guidanceRepository.existsByStudentCodeAndTopicTitle(st.getStudentCode(), mscTopics[i])) {
                samples.add(GuidanceAssignment.builder()
                        .advisor(lecturers.get((i + 1) % lecturers.size()))
                        .student(st)
                        .project(projects.isEmpty() ? null : projects.get((i + 1) % projects.size()))
                        .course(env402)
                        .guidanceType("Hướng dẫn Cao học")
                        .topicTitle(mscTopics[i])
                        .deadline(LocalDate.of(2026, 7, 5 + i))
                        .assignmentDate(LocalDate.of(2025, 9, 5 + i))
                        .status(statuses[(i + 1) % statuses.length])
                        .language(languages[(i + 1) % languages.length])
                        .academicYear("2025–2026")
                        .progress(55 + (i * 4))
                        .score(new BigDecimal("9.20"))
                        .evaluationNotes("Học viên cao học đáp ứng tốt yêu cầu chuyên môn")
                        .isDeleted(Boolean.FALSE)
                        .build());
            }
        }
        if (!samples.isEmpty()) {
            guidanceRepository.saveAll(samples);
        }
    }

    private void seedScientificPublications(List<ResearchProject> projects) {
        ResearchProject p0 = projects.isEmpty() ? null : projects.get(0);
        ResearchProject p1 = projects.size() > 1 ? projects.get(1) : p0;
        String[][] specs = {
                {"Deep Learning Approaches for Early Midline Shift Detection in Brain CT", "3", "Nguyen Van Hung, Nguyen Van Anh, Le Tuan Minh", "Tạp chí quốc tế", "IEEE Access", "", "ISSN 2169-3536", "Khoa học dữ liệu", "Tiếng Anh", "Đã phê duyệt", "12"},
                {"Smart IoT Water Quality Monitoring in Red River Delta", "2", "Nguyen Thi Lan, Le Quoc Dung", "Hội thảo quốc tế", "", "VJU International Sustainability Conference 2025", "ISBN 978-604-999-001", "Khoa học môi trường", "Tiếng Anh", "Đã cập nhật", "5"},
                {"Giải pháp tối ưu truy vấn dữ liệu học thuật tại Việt Nam", "2", "Le Tuan Minh, Phan Thi Mai", "Tạp chí trong nước", "Tạp chí Khoa học ĐHQGHN", "", "ISSN 2588-1086", "Kỹ thuật và công nghệ", "Tiếng Việt", "Cần bổ sung", "3"},
                {"Explainable Vision Transformers for Chest X-Ray Screening", "4", "Pham Van Hai, Nguyen Van Hung, Tran Viet Hoang, Le Tuan Minh", "Tạp chí quốc tế", "Computers in Biology and Medicine", "", "ISSN 0010-4825", "Khoa học dữ liệu", "Tiếng Anh", "Đã phê duyệt", "18"},
                {"Microplastics Distribution in Coastal Estuaries of Northern Vietnam", "3", "Nguyen Thi Lan, Vu Hoang Nam, Pham Quoc Khanh", "Tạp chí quốc tế", "Marine Pollution Bulletin", "", "ISSN 0025-326X", "Khoa học môi trường", "Tiếng Anh", "Đã cập nhật", "9"},
                {"Edge Quantization Benchmarks for Small Vietnamese Language Models", "2", "Le Tuan Minh, Nguyen Thuy Linh", "Hội thảo quốc tế", "", "RIVF International Conference 2025", "ISBN 978-1-6654-8891", "Khoa học dữ liệu", "Tiếng Anh", "Đã phê duyệt", "7"},
                {"Mô hình chuỗi cung ứng xanh cho doanh nghiệp vừa và nhỏ tại Hà Nội", "3", "Do Thi Thao, Nguyen Kim Chi, Bui Huyen Trang", "Tạp chí trong nước", "Tạp chí Kinh tế & Phát triển", "", "ISSN 1859-0012", "Kinh tế và Quản lý", "Tiếng Việt", "Cần bổ sung", "4"},
                {"Ứng dụng cảm biến LoRaWAN trong cảnh báo sạt lở đất miền núi phía Bắc", "3", "Tran Minh Duc, Nguyen Quoc Tuan, Nguyen Hong Son", "Hội thảo trong nước", "", "Hội thảo Quốc gia CNTT & Truyền thông FAIR 2025", "ISBN 978-604-357-112", "Kỹ thuật và công nghệ", "Tiếng Việt", "Đã cập nhật", "2"},
                {"Federated Learning with Differential Privacy for Healthcare Analytics", "3", "Nguyen Quoc Tuan, Tran Minh Duc, Le Tuan Minh", "Tạp chí quốc tế", "Future Generation Computer Systems", "", "ISSN 0167-739X", "Khoa học dữ liệu", "Tiếng Anh", "Đã phê duyệt", "15"},
                {"Circular Economy Policy Instruments in Japan and Lessons for Vietnam", "2", "Le Thu Huong, Do Thi Thao", "Hội thảo quốc tế", "", "VJU-UTokyo Joint Symposium 2025", "ISBN 978-4-990123-45", "Khoa học xã hội", "Tiếng Anh", "Đã cập nhật", "6"},
                {"Đánh giá hiệu quả hệ thống lọc sinh học ngập nước trong xử lý nước thải đô thị", "2", "Vu Hoang Nam, Nguyen Thi Lan", "Tạp chí trong nước", "Tạp chí Môi trường", "", "ISSN 2615-9597", "Khoa học môi trường", "Tiếng Việt", "Cần bổ sung", "1"},
                {"Automated Rubric-Based Grading for Programming Assignments Using LLMs", "3", "Nguyen Van Hung, Nguyen Quoc Tuan, Phan Thi Mai", "Hội thảo trong nước", "", "Hội nghị Khoa học Trẻ ĐHQGHN 2026", "ISBN 978-604-412-088", "Kỹ thuật và công nghệ", "Tiếng Anh", "Đã phê duyệt", "4"}
        };
        for (int i = 0; i < specs.length; i++) {
            String[] s = specs[i];
            if (!publicationRepository.existsByTitle(s[0])) {
                publicationRepository.save(ScientificPublication.builder()
                        .title(s[0])
                        .authorCount(Integer.parseInt(s[1]))
                        .authorNames(s[2])
                        .journalConferenceType(s[3])
                        .journalName(s[4].isEmpty() ? null : s[4])
                        .conferenceName(s[5].isEmpty() ? null : s[5])
                        .publicationDate(LocalDate.of(2025, 1 + (i % 12), 10 + (i % 15)))
                        .publicationMonthYear(String.format("%02d/2025", 1 + (i % 12)))
                        .semesterYear(i % 2 == 0 ? "Học kỳ 1 · 25-26" : "Học kỳ 2 · 25-26")
                        .internationalStandardCode(s[6])
                        .volumeIssue("Vol. " + (10 + i))
                        .articlePages((100 + i * 12) + "-" + (114 + i * 12))
                        .maxScore(new BigDecimal("1.50"))
                        .fundingSupport(new BigDecimal("15000000"))
                        .academicDiscipline(s[7])
                        .language(s[8])
                        .researchProject(i % 2 == 0 ? p0 : p1)
                        .citationCount(Integer.parseInt(s[10]))
                        .status(s[9])
                        .evidenceFileUrl("Đã cập nhật".equals(s[9]) || "Đã phê duyệt".equals(s[9]) ? "https://vju.ac.vn/files/pub-" + (i + 1) + ".pdf" : null)
                        .isDeleted(Boolean.FALSE)
                        .build());
            }
        }
    }

    private void seedDoctoralCandidates(List<User> lecturers) {
        if (candidateRepository.count() >= 10) return;
        String[][] specs = {
                {"NCS. Trần Minh Quang", "Nghiên cứu mô hình học máy giải thích được trong y tế", "Khóa 2024–2027", "Đang nghiên cứu"},
                {"NCS. Phạm Thu Hà", "Đánh giá tác động biến đổi khí hậu tới tài nguyên nước ven biển", "Khóa 2023–2026", "Chờ bảo vệ"},
                {"NCS. Hoàng Đức Thắng", "Phát triển hệ thống AI phân tán bảo toàn quyền riêng tư", "Khóa 2025–2028", "Đang nghiên cứu"},
                {"NCS. Nguyễn Bảo Ngọc", "Tối ưu hóa lưới điện thông minh tích hợp năng lượng tái tạo", "Khóa 2022–2025", "Đã bảo vệ"},
                {"NCS. Lê Hải Đăng", "Ứng dụng vật liệu hấp phụ sinh học xử lý kim loại nặng", "Khóa 2023–2026", "Đã phê duyệt"},
                {"NCS. Vũ Thị Minh Châu", "Phát triển mô hình kinh tế tuần hoàn trong đô thị thông minh", "Khóa 2024–2027", "Cần bổ sung"},
                {"NCS. Đỗ Quang Huy", "Thuật toán nén mạng nơ-ron sâu cho thiết bị IoT công suất thấp", "Khóa 2023–2026", "Chờ bảo vệ"},
                {"NCS. Trương Mỹ Linh", "Phân tích diễn ngôn chính sách chuyển đổi xanh Việt - Nhật", "Khóa 2022–2025", "Đã bảo vệ"},
                {"NCS. Nguyễn Thành Trung", "Hệ thống định vị tự hành trong môi trường không có GPS", "Khóa 2024–2027", "Đã phê duyệt"},
                {"NCS. Bùi Anh Khoa", "Dự báo xâm nhập mặn đồng bằng sông Cửu Long bằng AI", "Khóa 2025–2028", "Cần bổ sung"}
        };
        List<DoctoralCandidate> existing = candidateRepository.findAll();
        for (int i = 0; i < specs.length; i++) {
            String name = specs[i][0];
            boolean exists = existing.stream().anyMatch(c -> name.equalsIgnoreCase(c.getCandidateName()));
            if (!exists) {
                User advisor = lecturers.get(i % lecturers.size());
                candidateRepository.save(DoctoralCandidate.builder()
                        .candidateName(name)
                        .dissertationTitle(specs[i][1])
                        .academicYearCohort(specs[i][2])
                        .degreeLevel("Tiến sĩ")
                        .researchStatus(specs[i][3])
                        .department(advisor.getDepartment())
                        .trainingInstitution("Trường Đại học Việt Nhật")
                        .primaryAdvisor(advisor)
                        .advisorNames(advisor.getFullName())
                        .notes("NCS theo dõi tiến độ định kỳ tại hội đồng khoa")
                        .isDeleted(Boolean.FALSE)
                        .build());
            }
        }
    }

    private void seedInternationalConferences() {
        if (conferenceRepository.count() >= 10) return;
        String[][] specs = {
                {"VJU-UTokyo Joint Symposium on AI & Sustainability 2026", "Tokyo, Nhật Bản", "Khoa học dữ liệu", "Chờ giải quyết"},
                {"Asia-Pacific Conference on Environmental Engineering (APCEE 2026)", "Seoul, Hàn Quốc", "Môi trường", "Đang giải quyết"},
                {"International Conference on Software & Knowledge Engineering", "Hà Nội, Việt Nam", "Công nghệ thông tin", "Đã giải quyết"},
                {"IEEE International Conference on Smart Cities & IoT 2026", "Singapore", "Kỹ thuật điện tử", "Chờ giải quyết"},
                {"ASEAN-Japan Forum on Circular Economy & Green Growth", "Osaka, Nhật Bản", "Kinh tế bền vững", "Đang giải quyết"},
                {"International Symposium on Biomedical AI & Imaging", "Bangkok, Thái Lan", "Trí tuệ nhân tạo", "Đã giải quyết"},
                {"Pacific Rim Conference on Climate Resilience & Water", "Kyoto, Nhật Bản", "Môi trường", "Chờ giải quyết"},
                {"Global Workshop on Edge Computing & TinyML", "Đài Bắc, Đài Loan", "Khoa học máy tính", "Đang giải quyết"},
                {"International Conference on Digital Transformation in Higher Ed", "Đà Nẵng, Việt Nam", "Quản trị đại học", "Đã giải quyết"},
                {"Vietnam-Japan Workshop on Robotics & Automation 2026", "Hà Nội, Việt Nam", "Tự động hóa", "Chờ giải quyết"}
        };
        List<InternationalConference> existing = conferenceRepository.findAll();
        for (int i = 0; i < specs.length; i++) {
            String confName = specs[i][0];
            boolean exists = existing.stream().anyMatch(c -> confName.equalsIgnoreCase(c.getConferenceName()));
            if (!exists) {
                conferenceRepository.save(InternationalConference.builder()
                        .conferenceName(confName)
                        .submissionDeadline(LocalDate.now().plusDays(12 + i * 5L))
                        .startDate(LocalDate.now().plusDays(40 + i * 7L))
                        .endDate(LocalDate.now().plusDays(42 + i * 7L))
                        .location(specs[i][1])
                        .field(specs[i][2])
                        .resolutionStatus(specs[i][3])
                        .academicYear("2025–2026")
                        .notes("Hội thảo khoa học quốc tế năm học 2025–2026")
                        .isDeleted(Boolean.FALSE)
                        .build());
            }
        }
    }

    private void seedLecturerProfiles(List<User> lecturers) {
        String[] titles = {"Phó giáo sư, Tiến sĩ", "Tiến sĩ", "Tiến sĩ", "Phó giáo sư, Tiến sĩ", "Tiến sĩ", "Tiến sĩ", "Thạc sĩ", "Tiến sĩ", "Tiến sĩ", "Phó giáo sư, Tiến sĩ"};
        String[] positions = {"Trưởng bộ môn AI", "Phó trưởng khoa", "Giảng viên", "Trưởng phòng thí nghiệm", "Trưởng bộ môn", "Giảng viên chính", "Giảng viên", "Phó bộ môn", "Giảng viên", "Chủ nhiệm chương trình"};
        String[] ranks = {"Giảng viên cao cấp", "Giảng viên chính", "Giảng viên", "Giảng viên cao cấp", "Giảng viên chính", "Giảng viên chính", "Giảng viên", "Giảng viên", "Giảng viên", "Giảng viên cao cấp"};
        String[] specs = {
                "Trí tuệ nhân tạo và Thị giác máy tính",
                "Kỹ thuật xử lý nước và Môi trường bền vững",
                "Học máy và Hệ thống phân tán",
                "Thị giác máy tính và Y sinh",
                "Kinh tế tuần hoàn và Quản trị chuỗi cung ứng",
                "An toàn thông tin và Điện toán đám mây",
                "Ngôn ngữ và Văn hóa Nhật Bản",
                "Công nghệ môi trường và Biến đổi khí hậu",
                "Tài chính xanh và Kinh tế phát triển",
                "Robot tự hành và Hệ thống nhúng"
        };
        List<LecturerProfile> existing = lecturerProfileRepository.findAll();
        for (int i = 0; i < lecturers.size(); i++) {
            User lec = lecturers.get(i);
            boolean exists = existing.stream().anyMatch(lp -> lp.getUser() != null && lp.getUser().getUserId().equals(lec.getUserId()));
            if (!exists) {
                lecturerProfileRepository.save(LecturerProfile.builder()
                        .user(lec)
                        .academicTitle(titles[i % titles.length])
                        .position(positions[i % positions.length])
                        .workUnit(lec.getDepartment())
                        .specialization(specs[i % specs.length])
                        .lecturerRank(ranks[i % ranks.length])
                        .englishCertificate(i % 2 == 0 ? "IELTS 7.5" : "TOEFL iBT 95")
                        .englishCertDate(LocalDate.of(2024, 1 + (i % 11), 10))
                        .itCertificate("Ứng dụng CNTT nâng cao")
                        .itCertDate(LocalDate.of(2023, 2 + (i % 10), 15))
                        .mainAuthorBookCount(1 + (i % 4))
                        .coAuthorBookCount(2 + (i % 3))
                        .phdGuidanceCount(1 + (i % 3))
                        .bscGuidanceCount(6 + i * 2)
                        .leadProjectCount(2 + (i % 4))
                        .joinProjectCount(3 + (i % 5))
                        .isDeleted(Boolean.FALSE)
                        .build());
            }
        }
    }

    private void seedUpcomingTasks(User admin, List<User> lecturers, List<User> studentUsers) {
        if (taskRepository.count() >= 10) return;
        User teacher = lecturers.get(0);
        User studentUser = studentUsers.get(0);
        String[][] specs = {
                {"Nộp báo cáo tiến độ đề tài VJU-CS-2025-01", "Quản lý đề tài", "Đang thực hiện", "7", "Gửi báo cáo định kỳ quý II"},
                {"Hoàn thiện bản thảo khóa luận tốt nghiệp", "Hướng dẫn sinh viên", "Cần bổ sung", "14", "Cập nhật phần đánh giá thực nghiệm"},
                {"Duyệt danh sách đăng ký hội thảo Tokyo 2026", "Hội thảo quốc tế", "Đang thực hiện", "5", "Tổng hợp hồ sơ giảng viên tham dự"},
                {"Cập nhật minh chứng công bố khoa học học kỳ 2", "Công bố khoa học", "Hoàn thành", "21", "Đã đính kèm DOI"},
                {"Rà soát hồ sơ xét duyệt nghiên cứu sinh khóa 2025", "Nghiên cứu sinh", "Đúng hạn", "10", "Chuẩn bị họp hội đồng chuyên môn"},
                {"Nộp đề cương chi tiết đề tài NCKH sinh viên VJU-SV-2025-15", "NCKH Sinh viên", "Cần bổ sung", "3", "Bổ sung bảng dự toán kinh phí"},
                {"Nghiệm thu đề tài cấp cơ sở VJU-JS-2025-09", "Đề tài giảng viên", "Hoàn thành", "25", "Đã ký biên bản nghiệm thu"},
                {"Cập nhật chứng chỉ ngoại ngữ hồ sơ giảng viên", "Thông tin giảng viên", "Đúng hạn", "12", "Nộp bản scan IELTS/TOEFL"},
                {"Kiểm tra tiến độ luận văn cao học đợt 1/2026", "Hướng dẫn Cao học", "Đang thực hiện", "9", "Nhắc học viên nộp chương 3"},
                {"Tổng hợp thống kê bài báo quốc tế Q1/Q2 năm 2026", "Công bố khoa học", "Hoàn thành", "30", "Xuất báo cáo gửi Ban Giám hiệu"}
        };
        List<UpcomingTask> existing = taskRepository.findAll();
        for (int i = 0; i < specs.length; i++) {
            String[] s = specs[i];
            boolean exists = existing.stream().anyMatch(t -> s[0].equalsIgnoreCase(t.getTaskName()));
            if (!exists) {
                User assignee = i % 3 == 0 ? teacher : (i % 3 == 1 ? studentUser : admin);
                taskRepository.save(UpcomingTask.builder()
                        .taskName(s[0])
                        .managementModule(s[1])
                        .assignedTo(assignee)
                        .assignedPersonName(assignee.getFullName())
                        .dueDate(LocalDate.now().plusDays(Long.parseLong(s[3])))
                        .status(s[2])
                        .notes(s[4])
                        .isDeleted(Boolean.FALSE)
                        .build());
            }
        }
    }

    private void seedNotifications(User admin, User teacher, User studentUser) {
        String[][] specs = {
                {"Nhắc hạn nộp báo cáo đề tài", "Đề tài VJU-CS-2025-01 sắp đến hạn nộp báo cáo tiến độ.", "Đề tài", "false", "teacher"},
                {"Lịch duyệt đề cương khóa luận", "Giảng viên hướng dẫn đã cập nhật nhận xét cho đề cương của bạn.", "Hướng dẫn", "false", "student"},
                {"Hệ thống đã sẵn sàng", "Dữ liệu mẫu QLKHCN VJU đã được khởi tạo thành công.", "Hệ thống", "true", "admin"},
                {"Yêu cầu bổ sung minh chứng công bố", "Bài báo khoa học số 3 cần bổ sung file PDF minh chứng.", "Công bố", "false", "teacher"},
                {"Mở đăng ký hội thảo VJU-UTokyo 2026", "Hạn chót nộp tóm tắt bài báo còn 20 ngày.", "Hội thảo", "false", "student"},
                {"Phê duyệt đề tài NCKH Sinh viên", "Đề tài VJU-SV-2025-12 đã được Hội đồng phê duyệt.", "Đề tài", "true", "admin"},
                {"Thông báo bảo vệ luận án Tiến sĩ", "NCS. Phạm Thu Hà được xếp lịch bảo vệ cấp cơ sở.", "Nghiên cứu sinh", "false", "teacher"},
                {"Cập nhật phân quyền tài khoản", "Quản trị viên đã rà soát quyền truy cập các phân hệ.", "Hệ thống", "true", "admin"},
                {"Nhắc nhở rà soát hồ sơ giảng viên", "Vui lòng cập nhật thông tin lý lịch khoa học kỳ mới.", "Giảng viên", "false", "teacher"},
                {"Tổng hợp kết quả nghiệm thu quý I", "Báo cáo tổng hợp các đề tài đã nghiệm thu đã sẵn sàng.", "Báo cáo", "true", "admin"},
                {"Có 2 tài khoản mới đang chờ xét duyệt", "Tài khoản giảng viên GV-007 và sinh viên 23020188 đang chờ Admin phê duyệt.", "Hệ thống", "false", "admin"},
                {"Đề tài VJU-EM-2025-05 cần phê duyệt", "Đề tài cấp Trường của Khoa Kinh tế & Quản lý vừa được gửi lên chờ duyệt.", "Đề tài", "false", "admin"},
                {"Cảnh báo công bố thiếu minh chứng", "Có 3 bài báo khoa học đang ở trạng thái Cần bổ sung hồ sơ minh chứng.", "Công bố", "false", "admin"},
                {"Hội thảo quốc tế sắp hết hạn nộp bài", "Hội thảo VJU-UTokyo Joint Symposium 2026 còn 12 ngày trước hạn chót.", "Hội thảo", "false", "admin"},
                {"Báo cáo KPI nghiên cứu khoa học học kỳ 2", "Số liệu thống kê công bố và đề tài học kỳ 2 năm 2025–2026 đã được đồng bộ.", "Báo cáo", "true", "admin"}
        };
        List<Notification> existing = notificationRepository.findAll();
        for (String[] s : specs) {
            boolean exists = existing.stream().anyMatch(n -> s[0].equalsIgnoreCase(n.getTitle()));
            if (!exists) {
                Integer uid = switch (s[4]) {
                    case "teacher" -> teacher.getUserId();
                    case "student" -> studentUser.getUserId();
                    default -> admin.getUserId();
                };
                notificationRepository.save(Notification.builder()
                        .userId(uid)
                        .title(s[0])
                        .content(s[1])
                        .category(s[2])
                        .isRead(Boolean.parseBoolean(s[3]))
                        .isDeleted(Boolean.FALSE)
                        .build());
            }
        }
    }
}
