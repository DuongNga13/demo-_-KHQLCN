package com.example.final_web.config;

import com.example.final_web.entity.*;
import com.example.final_web.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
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
        User admin = ensureUser(
                ADMIN_USERNAME,
                ADMIN_DEFAULT_PASSWORD,
                ADMIN_EMAIL,
                "Quản trị viên Hệ thống (VJU)",
                "Admin",
                "AD-001",
                "Ban Giám hiệu - Phòng Quản lý KH&CN"
        );

        User teacher = ensureUser(
                "teacher",
                "123456",
                "teacher@vju.ac.vn",
                "PGS.TS. Nguyễn Văn Hùng",
                "Lecturer",
                "GV-001",
                "Khoa Công nghệ Tiên tiến & Kỹ thuật"
        );

        User teacher2 = ensureUser(
                "lecturer_lan",
                "123456",
                "lan.nt@vju.ac.vn",
                "TS. Nguyễn Thị Lan",
                "Lecturer",
                "GV-002",
                "Khoa Kỹ thuật Môi trường"
        );

        User teacher3 = ensureUser(
                "lecturer_minh",
                "123456",
                "minh.lt@vju.ac.vn",
                "TS. Lê Tuấn Minh",
                "Lecturer",
                "GV-003",
                "Khoa Khoa học Máy tính"
        );

        User studentUser = ensureUser(
                "student",
                "123456",
                "student@st.vju.ac.vn",
                "Nguyễn Văn Anh",
                "Student",
                "21020001",
                "Khoa Công nghệ Tiên tiến & Kỹ thuật"
        );

        User studentUser2 = ensureUser(
                "student_mai",
                "123456",
                "mai.pt22@st.vju.ac.vn",
                "Phan Thị Mai",
                "Student",
                "22020055",
                "Khoa Khoa học Máy tính"
        );

        User studentUser3 = ensureUser(
                "student_dung",
                "123456",
                "dung.le20@st.vju.ac.vn",
                "Lê Quốc Dũng",
                "Student",
                "20021102",
                "Khoa Kỹ thuật Môi trường"
        );

        seedCourses();
        List<Student> students = seedStudents(studentUser, studentUser2, studentUser3);
        List<ResearchProject> projects = seedResearchProjects(teacher, teacher2, teacher3, studentUser);
        seedGuidanceAssignments(teacher, teacher2, teacher3, students, projects);
        seedScientificPublications(projects);
        seedDoctoralCandidates(teacher, teacher2, teacher3);
        seedInternationalConferences();
        seedLecturerProfiles(teacher, teacher2, teacher3);
        seedUpcomingTasks(admin, teacher, studentUser);
        seedNotifications(admin, teacher, studentUser);
    }

    private User ensureUser(String username, String rawPassword, String email, String fullName,
                            String role, String identifierCode, String department) {
        return userRepository.findByUsername(username).orElseGet(() -> {
            User user = User.builder()
                    .username(username)
                    .passwordHash(passwordEncoder.encode(rawPassword))
                    .email(email)
                    .fullName(fullName)
                    .role(role)
                    .identifierCode(identifierCode)
                    .department(department)
                    .status("Hoạt động")
                    .isDeleted(Boolean.FALSE)
                    .build();
            return userRepository.save(user);
        });
    }

    private void seedCourses() {
        if (courseRepository.count() > 0) return;
        courseRepository.saveAll(List.of(
                Course.builder()
                        .courseCode("CS301")
                        .courseName("Trí tuệ nhân tạo ứng dụng")
                        .educationLevel("Đại học")
                        .academicYear("2025–2026")
                        .evaluationNotes("Học phần cốt lõi ngành KHMT")
                        .isDeleted(Boolean.FALSE)
                        .build(),
                Course.builder()
                        .courseCode("ENV402")
                        .courseName("Công nghệ xử lý nước thải tiên tiến")
                        .educationLevel("Thạc sĩ")
                        .academicYear("2025–2026")
                        .evaluationNotes("Chuyên đề cao học môi trường")
                        .isDeleted(Boolean.FALSE)
                        .build(),
                Course.builder()
                        .courseCode("SE305")
                        .courseName("Kiến trúc phần mềm hiện đại")
                        .educationLevel("Đại học")
                        .academicYear("2025–2026")
                        .evaluationNotes("Thực hành dự án nhóm")
                        .isDeleted(Boolean.FALSE)
                        .build(),
                Course.builder()
                        .courseCode("DS501")
                        .courseName("Phân tích dữ liệu lớn")
                        .educationLevel("Thạc sĩ")
                        .academicYear("2025–2026")
                        .evaluationNotes("Học phần liên ngành")
                        .isDeleted(Boolean.FALSE)
                        .build()
        ));
    }

    private List<Student> seedStudents(User s1, User s2, User s3) {
        if (studentRepository.count() > 0) {
            return studentRepository.findAll();
        }
        return studentRepository.saveAll(List.of(
                Student.builder()
                        .studentCode("21020001")
                        .user(s1)
                        .className("K15-BCSE")
                        .cohort("Khóa 2021-2025")
                        .major("Khoa học và Kỹ thuật Máy tính")
                        .scheduleInfo("Thứ 2: Phòng 402 (08h-11h)")
                        .gpa(new BigDecimal("3.65"))
                        .graduationRequirements("Đã đạt")
                        .isDeleted(Boolean.FALSE)
                        .build(),
                Student.builder()
                        .studentCode("22020055")
                        .user(s2)
                        .className("K16-KHMT")
                        .cohort("Khóa 2022-2026")
                        .major("Khoa học Máy tính")
                        .scheduleInfo("Thứ 3: Phòng 101 (09h-12h)")
                        .gpa(new BigDecimal("3.45"))
                        .graduationRequirements("Đang chờ duyệt")
                        .isDeleted(Boolean.FALSE)
                        .build(),
                Student.builder()
                        .studentCode("20021102")
                        .user(s3)
                        .className("CH2024-ENV")
                        .cohort("Khóa Cao học 2024-2026")
                        .major("Kỹ thuật Môi trường")
                        .scheduleInfo("Thứ 7: Phòng 305 (08h-17h)")
                        .gpa(new BigDecimal("3.85"))
                        .graduationRequirements("Đã đạt")
                        .isDeleted(Boolean.FALSE)
                        .build()
        ));
    }

    private List<ResearchProject> seedResearchProjects(User teacher, User teacher2, User teacher3, User student) {
        if (projectRepository.count() > 0) {
            return projectRepository.findAll();
        }
        return projectRepository.saveAll(List.of(
                ResearchProject.builder()
                        .projectCode("VJU-CS-2025-01")
                        .projectTitle("Ứng dụng học sâu trong chẩn đoán hình ảnh y tế")
                        .researchField("Khoa học dữ liệu và Trí tuệ nhân tạo")
                        .leadResearcher(teacher)
                        .memberList("PGS.TS. Nguyễn Văn Hùng; Nguyễn Văn Anh")
                        .projectType("Đề tài cấp Trường")
                        .status("Đang thực hiện")
                        .startDate(LocalDate.of(2025, 1, 15))
                        .endDate(LocalDate.of(2026, 6, 30))
                        .expectedReportDate(LocalDate.of(2026, 5, 15))
                        .language("Tiếng Anh")
                        .hostingUnit("Khoa Công nghệ Tiên tiến & Kỹ thuật")
                        .projectProgram("Chuyển đổi số VJU 2025–2026")
                        .ranking("Chưa xếp loại")
                        .isDeleted(Boolean.FALSE)
                        .build(),
                ResearchProject.builder()
                        .projectCode("VJU-ENV-2025-02")
                        .projectTitle("Hệ thống quan trắc chất lượng nước thông minh IoT")
                        .researchField("Khoa học môi trường")
                        .leadResearcher(teacher2)
                        .memberList("TS. Nguyễn Thị Lan; Lê Quốc Dũng")
                        .projectType("Đề tài cấp Trường/Bộ")
                        .status("Đã nghiệm thu")
                        .startDate(LocalDate.of(2024, 3, 1))
                        .endDate(LocalDate.of(2025, 12, 31))
                        .acceptanceDate(LocalDate.of(2025, 12, 20))
                        .language("Tiếng Việt")
                        .hostingUnit("Khoa Kỹ thuật Môi trường")
                        .ranking("Xuất sắc")
                        .isDeleted(Boolean.FALSE)
                        .build(),
                ResearchProject.builder()
                        .projectCode("VJU-SV-2025-03")
                        .projectTitle("Xây dựng trợ lý ảo hỗ trợ tra cứu học vụ sinh viên VJU")
                        .researchField("Kỹ thuật và công nghệ")
                        .leadResearcher(student)
                        .memberList("Nguyễn Văn Anh; Phan Thị Mai")
                        .projectType("NCKH Sinh viên")
                        .status("Đang thực hiện")
                        .startDate(LocalDate.of(2025, 9, 1))
                        .endDate(LocalDate.of(2026, 5, 30))
                        .language("Tiếng Việt")
                        .hostingUnit("Khoa Công nghệ Tiên tiến & Kỹ thuật")
                        .ranking("Tốt")
                        .isDeleted(Boolean.FALSE)
                        .build(),
                ResearchProject.builder()
                        .projectCode("VJU-CS-2025-04")
                        .projectTitle("Tối ưu hóa mô hình ngôn ngữ nhỏ cho thiết bị biên")
                        .researchField("Khoa học dữ liệu và Trí tuệ nhân tạo")
                        .leadResearcher(teacher3)
                        .memberList("TS. Lê Tuấn Minh; Phan Thị Mai")
                        .projectType("Đề tài cấp cơ sở")
                        .status("Đã nộp")
                        .startDate(LocalDate.of(2025, 2, 1))
                        .endDate(LocalDate.of(2026, 4, 30))
                        .language("Tiếng Anh")
                        .hostingUnit("Khoa Khoa học Máy tính")
                        .ranking("Tốt")
                        .isDeleted(Boolean.FALSE)
                        .build()
        ));
    }

    private void seedGuidanceAssignments(User teacher, User teacher2, User teacher3,
                                         List<Student> students, List<ResearchProject> projects) {
        if (guidanceRepository.count() > 0 || students.isEmpty()) return;
        Course cs301 = courseRepository.findById("CS301").orElse(null);
        Course env402 = courseRepository.findById("ENV402").orElse(null);

        guidanceRepository.saveAll(List.of(
                GuidanceAssignment.builder()
                        .advisor(teacher)
                        .student(students.get(0))
                        .project(projects.isEmpty() ? null : projects.get(0))
                        .course(cs301)
                        .guidanceType("Hướng dẫn Đại học")
                        .topicTitle("Phát hiện bất thường trên ảnh CT bằng Vision Transformer")
                        .deadline(LocalDate.of(2026, 5, 20))
                        .assignmentDate(LocalDate.of(2025, 10, 1))
                        .status("Đang thực hiện")
                        .language("Tiếng Anh")
                        .academicYear("2025–2026")
                        .progress(70)
                        .evaluationNotes("Sinh viên hoàn thành đúng tiến độ giai đoạn 2")
                        .isDeleted(Boolean.FALSE)
                        .build(),
                GuidanceAssignment.builder()
                        .advisor(teacher3)
                        .student(students.size() > 1 ? students.get(1) : students.get(0))
                        .project(projects.size() > 3 ? projects.get(3) : null)
                        .course(cs301)
                        .guidanceType("Hướng dẫn Đại học")
                        .topicTitle("Lượng tử hóa mô hình LLM cho thiết bị di động")
                        .deadline(LocalDate.of(2026, 6, 1))
                        .assignmentDate(LocalDate.of(2025, 10, 15))
                        .status("Chờ bảo vệ")
                        .language("Tiếng Việt")
                        .academicYear("2025–2026")
                        .progress(90)
                        .score(new BigDecimal("9.00"))
                        .isDeleted(Boolean.FALSE)
                        .build(),
                GuidanceAssignment.builder()
                        .advisor(teacher2)
                        .student(students.size() > 2 ? students.get(2) : students.get(0))
                        .project(projects.size() > 1 ? projects.get(1) : null)
                        .course(env402)
                        .guidanceType("Hướng dẫn Cao học")
                        .topicTitle("Mô hình hóa chất lượng nước lưu vực sông Nhuệ")
                        .deadline(LocalDate.of(2026, 7, 15))
                        .assignmentDate(LocalDate.of(2025, 9, 10))
                        .status("Đã bảo vệ")
                        .language("Tiếng Việt")
                        .academicYear("2025–2026")
                        .progress(100)
                        .score(new BigDecimal("9.25"))
                        .isDeleted(Boolean.FALSE)
                        .build()
        ));
    }

    private void seedScientificPublications(List<ResearchProject> projects) {
        if (publicationRepository.count() > 0) return;
        ResearchProject p0 = projects.isEmpty() ? null : projects.get(0);
        ResearchProject p1 = projects.size() > 1 ? projects.get(1) : null;

        publicationRepository.saveAll(List.of(
                ScientificPublication.builder()
                        .title("Deep Learning Approaches for Early Midline Shift Detection in Brain CT")
                        .authorCount(3)
                        .authorNames("Nguyen Van Hung, Nguyen Van Anh, Le Tuan Minh")
                        .journalConferenceType("Tạp chí quốc tế")
                        .journalName("IEEE Access")
                        .publicationDate(LocalDate.of(2025, 11, 10))
                        .publicationMonthYear("11/2025")
                        .semesterYear("Học kỳ 1 · 25-26")
                        .internationalStandardCode("ISSN 2169-3536")
                        .volumeIssue("Vol. 13")
                        .articlePages("1024-1038")
                        .academicDiscipline("Khoa học dữ liệu")
                        .language("Tiếng Anh")
                        .researchProject(p0)
                        .citationCount(12)
                        .isDeleted(Boolean.FALSE)
                        .build(),
                ScientificPublication.builder()
                        .title("Smart IoT Water Quality Monitoring in Red River Delta")
                        .authorCount(2)
                        .authorNames("Nguyen Thi Lan, Le Quoc Dung")
                        .journalConferenceType("Hội thảo quốc tế")
                        .conferenceName("VJU International Sustainability Conference 2025")
                        .publicationDate(LocalDate.of(2025, 9, 20))
                        .publicationMonthYear("09/2025")
                        .semesterYear("Học kỳ 1 · 25-26")
                        .internationalStandardCode("ISBN 978-604-999-001")
                        .academicDiscipline("Khoa học môi trường")
                        .language("Tiếng Anh")
                        .researchProject(p1)
                        .citationCount(5)
                        .isDeleted(Boolean.FALSE)
                        .build(),
                ScientificPublication.builder()
                        .title("Giải pháp tối ưu truy vấn dữ liệu học thuật tại Việt Nam")
                        .authorCount(2)
                        .authorNames("Le Tuan Minh, Phan Thi Mai")
                        .journalConferenceType("Tạp chí trong nước")
                        .journalName("Tạp chí Khoa học ĐHQGHN")
                        .publicationDate(LocalDate.of(2026, 2, 15))
                        .publicationMonthYear("02/2026")
                        .semesterYear("Học kỳ 2 · 25-26")
                        .internationalStandardCode("ISSN 2588-1086")
                        .academicDiscipline("Kỹ thuật và công nghệ")
                        .language("Tiếng Việt")
                        .citationCount(3)
                        .isDeleted(Boolean.FALSE)
                        .build()
        ));
    }

    private void seedDoctoralCandidates(User teacher, User teacher2, User teacher3) {
        if (candidateRepository.count() > 0) return;
        candidateRepository.saveAll(List.of(
                DoctoralCandidate.builder()
                        .candidateName("NCS. Trần Minh Quang")
                        .dissertationTitle("Nghiên cứu mô hình học máy giải thích được trong y tế")
                        .academicYearCohort("Khóa 2024–2027")
                        .degreeLevel("Tiến sĩ")
                        .researchStatus("Đang nghiên cứu")
                        .department("Khoa Công nghệ Tiên tiến & Kỹ thuật")
                        .trainingInstitution("Trường Đại học Việt Nhật")
                        .primaryAdvisor(teacher)
                        .advisorNames("PGS.TS. Nguyễn Văn Hùng")
                        .isDeleted(Boolean.FALSE)
                        .build(),
                DoctoralCandidate.builder()
                        .candidateName("NCS. Phạm Thu Hà")
                        .dissertationTitle("Đánh giá tác động biến đổi khí hậu tới tài nguyên nước ven biển")
                        .academicYearCohort("Khóa 2023–2026")
                        .degreeLevel("Tiến sĩ")
                        .researchStatus("Chờ bảo vệ")
                        .department("Khoa Kỹ thuật Môi trường")
                        .trainingInstitution("Trường Đại học Việt Nhật")
                        .primaryAdvisor(teacher2)
                        .advisorNames("TS. Nguyễn Thị Lan")
                        .isDeleted(Boolean.FALSE)
                        .build(),
                DoctoralCandidate.builder()
                        .candidateName("NCS. Hoàng Đức Thắng")
                        .dissertationTitle("Phát triển hệ thống AI phân tán bảo toàn quyền riêng tư")
                        .academicYearCohort("Khóa 2025–2028")
                        .degreeLevel("Tiến sĩ")
                        .researchStatus("Đang nghiên cứu")
                        .department("Khoa Khoa học Máy tính")
                        .trainingInstitution("Trường Đại học Việt Nhật")
                        .primaryAdvisor(teacher3)
                        .advisorNames("TS. Lê Tuấn Minh")
                        .isDeleted(Boolean.FALSE)
                        .build()
        ));
    }

    private void seedInternationalConferences() {
        if (conferenceRepository.count() > 0) return;
        conferenceRepository.saveAll(List.of(
                InternationalConference.builder()
                        .conferenceName("VJU-UTokyo Joint Symposium on AI & Sustainability 2026")
                        .submissionDeadline(LocalDate.now().plusDays(20))
                        .startDate(LocalDate.now().plusDays(60))
                        .endDate(LocalDate.now().plusDays(62))
                        .location("Tokyo, Nhật Bản")
                        .field("Khoa học dữ liệu")
                        .resolutionStatus("Chờ giải quyết")
                        .academicYear("2025–2026")
                        .notes("Hội thảo thường niên hợp tác Việt - Nhật")
                        .isDeleted(Boolean.FALSE)
                        .build(),
                InternationalConference.builder()
                        .conferenceName("Asia-Pacific Conference on Environmental Engineering (APCEE 2026)")
                        .submissionDeadline(LocalDate.now().plusDays(35))
                        .startDate(LocalDate.now().plusDays(90))
                        .endDate(LocalDate.now().plusDays(93))
                        .location("Seoul, Hàn Quốc")
                        .field("Môi trường")
                        .resolutionStatus("Đang giải quyết")
                        .academicYear("2025–2026")
                        .notes("Ưu tiên bài báo về xử lý nước và kinh tế tuần hoàn")
                        .isDeleted(Boolean.FALSE)
                        .build(),
                InternationalConference.builder()
                        .conferenceName("International Conference on Software & Knowledge Engineering")
                        .submissionDeadline(LocalDate.now().plusDays(15))
                        .startDate(LocalDate.now().plusDays(45))
                        .endDate(LocalDate.now().plusDays(47))
                        .location("Hà Nội, Việt Nam")
                        .field("Công nghệ thông tin")
                        .resolutionStatus("Đã giải quyết")
                        .academicYear("2025–2026")
                        .notes("Đăng cai tại cơ sở Hòa Lạc")
                        .isDeleted(Boolean.FALSE)
                        .build()
        ));
    }

    private void seedLecturerProfiles(User teacher, User teacher2, User teacher3) {
        if (lecturerProfileRepository.count() > 0) return;
        lecturerProfileRepository.saveAll(List.of(
                LecturerProfile.builder()
                        .user(teacher)
                        .academicTitle("Phó giáo sư, Tiến sĩ")
                        .position("Trưởng bộ môn Trí tuệ nhân tạo")
                        .workUnit("Khoa Công nghệ Tiên tiến & Kỹ thuật")
                        .specialization("Trí tuệ nhân tạo và Thị giác máy tính")
                        .lecturerRank("Giảng viên cao cấp")
                        .englishCertificate("IELTS 7.5")
                        .englishCertDate(LocalDate.of(2024, 5, 10))
                        .itCertificate("Ứng dụng CNTT nâng cao")
                        .itCertDate(LocalDate.of(2023, 8, 15))
                        .mainAuthorBookCount(3)
                        .coAuthorBookCount(4)
                        .phdGuidanceCount(2)
                        .bscGuidanceCount(15)
                        .leadProjectCount(4)
                        .joinProjectCount(6)
                        .isDeleted(Boolean.FALSE)
                        .build(),
                LecturerProfile.builder()
                        .user(teacher2)
                        .academicTitle("Tiến sĩ")
                        .position("Phó trưởng khoa")
                        .workUnit("Khoa Kỹ thuật Môi trường")
                        .specialization("Kỹ thuật xử lý nước và Môi trường bền vững")
                        .lecturerRank("Giảng viên chính")
                        .englishCertificate("TOEFL iBT 95")
                        .englishCertDate(LocalDate.of(2024, 3, 20))
                        .itCertificate("Ứng dụng CNTT cơ bản")
                        .itCertDate(LocalDate.of(2023, 6, 1))
                        .mainAuthorBookCount(1)
                        .coAuthorBookCount(3)
                        .phdGuidanceCount(1)
                        .bscGuidanceCount(10)
                        .leadProjectCount(3)
                        .joinProjectCount(5)
                        .isDeleted(Boolean.FALSE)
                        .build(),
                LecturerProfile.builder()
                        .user(teacher3)
                        .academicTitle("Tiến sĩ")
                        .position("Giảng viên")
                        .workUnit("Khoa Khoa học Máy tính")
                        .specialization("Học máy và Hệ thống phân tán")
                        .lecturerRank("Giảng viên")
                        .englishCertificate("IELTS 7.0")
                        .englishCertDate(LocalDate.of(2024, 11, 5))
                        .mainAuthorBookCount(1)
                        .coAuthorBookCount(2)
                        .phdGuidanceCount(1)
                        .bscGuidanceCount(8)
                        .leadProjectCount(2)
                        .joinProjectCount(4)
                        .isDeleted(Boolean.FALSE)
                        .build()
        ));
    }

    private void seedUpcomingTasks(User admin, User teacher, User studentUser) {
        if (taskRepository.count() > 0) return;
        taskRepository.saveAll(List.of(
                UpcomingTask.builder()
                        .taskName("Nộp báo cáo tiến độ đề tài VJU-CS-2025-01")
                        .managementModule("Quản lý đề tài")
                        .assignedTo(teacher)
                        .assignedPersonName(teacher.getFullName())
                        .dueDate(LocalDate.now().plusDays(7))
                        .status("Đang thực hiện")
                        .notes("Gửi báo cáo định kỳ quý II")
                        .isDeleted(Boolean.FALSE)
                        .build(),
                UpcomingTask.builder()
                        .taskName("Hoàn thiện bản thảo khóa luận tốt nghiệp")
                        .managementModule("Hướng dẫn sinh viên")
                        .assignedTo(studentUser)
                        .assignedPersonName(studentUser.getFullName())
                        .dueDate(LocalDate.now().plusDays(14))
                        .status("Cần bổ sung")
                        .notes("Cập nhật phần đánh giá thực nghiệm")
                        .isDeleted(Boolean.FALSE)
                        .build(),
                UpcomingTask.builder()
                        .taskName("Duyệt danh sách đăng ký hội thảo Tokyo 2026")
                        .managementModule("Hội thảo quốc tế")
                        .assignedTo(admin)
                        .assignedPersonName(admin.getFullName())
                        .dueDate(LocalDate.now().plusDays(5))
                        .status("Đang thực hiện")
                        .notes("Tổng hợp hồ sơ giảng viên tham dự")
                        .isDeleted(Boolean.FALSE)
                        .build(),
                UpcomingTask.builder()
                        .taskName("Cập nhật minh chứng công bố khoa học học kỳ 2")
                        .managementModule("Công bố khoa học")
                        .assignedTo(teacher)
                        .assignedPersonName(teacher.getFullName())
                        .dueDate(LocalDate.now().plusDays(21))
                        .status("Hoàn thành")
                        .notes("Đã đính kèm DOI")
                        .isDeleted(Boolean.FALSE)
                        .build()
        ));
    }

    private void seedNotifications(User admin, User teacher, User studentUser) {
        if (notificationRepository.count() > 0) return;
        notificationRepository.saveAll(List.of(
                Notification.builder()
                        .userId(teacher.getUserId())
                        .title("Nhắc hạn nộp báo cáo đề tài")
                        .content("Đề tài VJU-CS-2025-01 sắp đến hạn nộp báo cáo tiến độ.")
                        .category("Đề tài")
                        .isRead(Boolean.FALSE)
                        .isDeleted(Boolean.FALSE)
                        .build(),
                Notification.builder()
                        .userId(studentUser.getUserId())
                        .title("Lịch duyệt đề cương khóa luận")
                        .content("Giảng viên hướng dẫn đã cập nhật nhận xét cho đề cương của bạn.")
                        .category("Hướng dẫn")
                        .isRead(Boolean.FALSE)
                        .isDeleted(Boolean.FALSE)
                        .build(),
                Notification.builder()
                        .userId(admin.getUserId())
                        .title("Hệ thống đã sẵn sàng")
                        .content("Dữ liệu mẫu QLKHCN VJU đã được khởi tạo thành công.")
                        .category("Hệ thống")
                        .isRead(Boolean.TRUE)
                        .isDeleted(Boolean.FALSE)
                        .build()
        ));
    }
}
