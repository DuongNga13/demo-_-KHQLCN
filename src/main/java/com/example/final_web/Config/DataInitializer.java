package com.example.final_web.config;

import com.example.final_web.dao.UserCrudDao;
import com.example.final_web.entity.*;
import com.example.final_web.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserDAO userRepository;
    private final UserCrudDao userCrudDao;
    private final StudentDAO studentRepository;
    private final CourseDAO courseRepository;
    private final UpcomingTaskDAO taskRepository;
    private final ScientificPublicationDAO publicationRepository;
    private final ResearchProjectDAO projectRepository;
    private final GuidanceAssignmentDAO guidanceRepository;
    private final DoctoralCandidateDAO candidateRepository;
    private final LecturerProfileDAO lecturerProfileRepository;
    private final PedagogicalCertificateDAO certificateRepository;
    private final InternationalConferenceDAO conferenceRepository;
    private final NotificationDAO notificationRepository;

    public DataInitializer(
            UserDAO userRepository,
            UserCrudDao userCrudDao,
            StudentDAO studentRepository,
            CourseDAO courseRepository,
            UpcomingTaskDAO taskRepository,
            ScientificPublicationDAO publicationRepository,
            ResearchProjectDAO projectRepository,
            GuidanceAssignmentDAO guidanceRepository,
            DoctoralCandidateDAO candidateRepository,
            LecturerProfileDAO lecturerProfileRepository,
            PedagogicalCertificateDAO certificateRepository,
            InternationalConferenceDAO conferenceRepository,
            NotificationDAO notificationRepository) {
        this.userRepository = userRepository;
        this.userCrudDao = userCrudDao;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.taskRepository = taskRepository;
        this.publicationRepository = publicationRepository;
        this.projectRepository = projectRepository;
        this.guidanceRepository = guidanceRepository;
        this.candidateRepository = candidateRepository;
        this.lecturerProfileRepository = lecturerProfileRepository;
        this.certificateRepository = certificateRepository;
        this.conferenceRepository = conferenceRepository;
        this.notificationRepository = notificationRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        User admin = seedUserIfNotExists("admin", "password123", "admin@vju.edu.vn", "TS. Nguyễn Hoàng Nam", "Admin", "AD-001", "Ban Giám hiệu - Phòng Quản lý KH&CN", "0912345678");
        User studentUser = seedUserIfNotExists("student", "password123", "nam.lv@vju.edu.vn", "Lê Văn Nam", "Student", "21020001", "Chương trình Kỹ thuật Máy tính - Khóa K68", "0987654321");
        User teacher = seedUserIfNotExists("teacher", "password123", "huong.tt@vju.edu.vn", "PGS. TS. Trần Thu Hương", "Lecturer", "GV0012", "Khoa Công nghệ Thông tin & Truyền thông", "0901234567");

        seedUserIfNotExists("admin_sys", "123456", "admin.sys@vju.ac.vn", "Nguyễn Văn Quản Trị", "Admin", "AD-002", "Ban Giám hiệu", "0912345670");
        User lecturerHung = seedUserIfNotExists("lecturer_hung", "123456", "hung.pv@vju.ac.vn", "PGS.TS. Phạm Văn Hùng", "Lecturer", "GV0010", "Khoa CNTT", "0901234560");
        seedUserIfNotExists("student_anh", "123456", "anh.nv21@vju.ac.vn", "Nguyễn Văn Anh", "Student", "21020002", "Khoa CNTT", "0987654322");

        Student defaultStudent = seedStudentsIfEmpty(studentUser);
        seedCoursesIfEmpty();
        seedTasksIfEmpty(admin);
        seedPublicationsIfEmpty();
        seedProjectsIfEmpty(teacher);
        seedGuidanceIfEmpty(teacher, defaultStudent);
        seedCandidatesIfEmpty(teacher);
        seedLecturerProfilesIfEmpty(teacher, lecturerHung);
        seedCertificatesIfEmpty(teacher, lecturerHung);
        seedConferencesIfEmpty();
        seedNotificationsIfEmpty();
    }

    private User seedUserIfNotExists(String username, String password, String email, String fullName, String role, String code, String dept, String phone) {
        return userRepository.findByUsername(username).orElseGet(() -> {
            User user = User.builder()
                    .username(username)
                    .passwordHash(password)
                    .email(email)
                    .fullName(fullName)
                    .role(role)
                    .identifierCode(code)
                    .department(dept)
                    .phoneNumber(phone)
                    .status("Hoạt động")
                    .isDeleted(false)
                    .build();
            return userCrudDao.save(user);
        });
    }

    private Student seedStudentsIfEmpty(User studentUser) {
        if (studentRepository.count() > 0) {
            return studentRepository.findAll().stream().findFirst().orElse(null);
        }
        Student s1 = studentRepository.save(Student.builder()
                .studentCode("21020001")
                .user(studentUser)
                .className("BJS / K2022")
                .cohort("2022")
                .major("Nhật Bản học")
                .isDeleted(false)
                .build());
        studentRepository.save(Student.builder()
                .studentCode("21020002")
                .user(studentUser)
                .className("MEE / K2023")
                .cohort("2023")
                .major("Kỹ thuật môi trường")
                .isDeleted(false)
                .build());
        return s1;
    }

    private void seedCoursesIfEmpty() {
        if (courseRepository.count() > 0) return;
        courseRepository.save(Course.builder().courseCode("RES1001").courseName("Phương pháp luận nghiên cứu khoa học").educationLevel("Thạc sĩ").academicYear("2025-2026").evaluationNotes("Khoa học máy tính").isDeleted(false).build());
        courseRepository.save(Course.builder().courseCode("DSA2002").courseName("Khoa học dữ liệu và trí tuệ nhân tạo").educationLevel("Thạc sĩ").academicYear("2025-2026").evaluationNotes("Khoa học máy tính").isDeleted(false).build());
        courseRepository.save(Course.builder().courseCode("ENV3003").courseName("Công nghệ môi trường bền vững").educationLevel("Thạc sĩ").academicYear("2025-2026").evaluationNotes("Kỹ thuật môi trường").isDeleted(false).build());
        courseRepository.save(Course.builder().courseCode("NAN5005").courseName("Công nghệ nano và vật liệu tiên tiến").educationLevel("Đại học").academicYear("2025-2026").evaluationNotes("Công nghệ nano").isDeleted(false).build());
    }

    private void seedTasksIfEmpty(User admin) {
        if (taskRepository.count() > 0) return;
        taskRepository.save(UpcomingTask.builder().taskName("Hoàn thiện minh chứng công bố quốc tế").managementModule("Công bố khoa học").assignedTo(admin).assignedPersonName("Nguyễn Minh Anh").dueDate(LocalDate.of(2025, 10, 12)).status("Cần bổ sung").isDeleted(false).build());
        taskRepository.save(UpcomingTask.builder().taskName("Nộp báo cáo chuyên đề nghiên cứu sinh đợt 2").managementModule("Nghiên cứu sinh").assignedTo(admin).assignedPersonName("PGS. TS. Lê Thu Hà").dueDate(LocalDate.of(2025, 10, 20)).status("Đang xử lý").isDeleted(false).build());
        taskRepository.save(UpcomingTask.builder().taskName("Rà soát hồ sơ chứng chỉ giảng viên cơ hữu").managementModule("Chứng chỉ sư phạm").assignedTo(admin).assignedPersonName("Trần Quốc Huy").dueDate(LocalDate.of(2025, 10, 25)).status("Đúng hạn").isDeleted(false).build());
        taskRepository.save(UpcomingTask.builder().taskName("Gửi bài tham luận Diễn đàn quốc tế Tokyo").managementModule("Hội thảo khoa học").assignedTo(admin).assignedPersonName("GS. TS. Vũ Đình Lãm").dueDate(LocalDate.of(2025, 10, 30)).status("Đã hoàn thành").isDeleted(false).build());
    }

    private void seedPublicationsIfEmpty() {
        if (publicationRepository.count() > 0) return;
        publicationRepository.save(ScientificPublication.builder()
                .title("Vật liệu xanh cho phát triển đô thị bền vững")
                .authorCount(2)
                .authorNames("Trần Quốc Huy, Lê Thu Hà")
                .journalConferenceType("Tạp chí quốc tế")
                .journalName("Journal of Sustainable Materials")
                .publicationDate(LocalDate.of(2025, 9, 15))
                .semesterYear("Học kỳ 1 / 2025-2026")
                .evidenceFileUrl("Đề tài hoàn chỉnh.pdf (2.4 MB)")
                .internationalStandardCode("0000-0000")
                .volumeIssue("Tập 12 / Số 3 / 145-158")
                .fundingSupport(new BigDecimal("35000000"))
                .academicDiscipline("Kỹ thuật môi trường")
                .linkDoi("https://example.org/xep-tai-lieu-xanh")
                .language("Tiếng Anh")
                .researchGroup("Vật liệu & Phát triển bền vững")
                .status("Đã cập nhật")
                .isDeleted(false)
                .build());
        publicationRepository.save(ScientificPublication.builder()
                .title("Chuyển đổi số trong quản trị đại học")
                .authorCount(1)
                .authorNames("Nguyễn Minh Anh")
                .journalConferenceType("Hội thảo quốc tế")
                .journalName("IEEE Conference on Digital University")
                .publicationDate(LocalDate.of(2025, 8, 10))
                .semesterYear("Học kỳ 1 / 2025-2026")
                .evidenceFileUrl("Ban-thao-chuyen-doi-so.pdf (1.8 MB)")
                .internationalStandardCode("2145-8902")
                .volumeIssue("Tập 4 / pp. 88-96")
                .fundingSupport(new BigDecimal("20000000"))
                .academicDiscipline("Khoa học dữ liệu")
                .linkDoi("https://example.org/digital-vju")
                .language("Tiếng Anh")
                .researchGroup("Nhóm Khoa học dữ liệu")
                .status("Cần bổ sung")
                .isDeleted(false)
                .build());
    }

    private void seedProjectsIfEmpty(User teacher) {
        if (projectRepository.count() > 0) return;
        projectRepository.save(ResearchProject.builder()
                .projectCode("VJU-SV-2025-01")
                .projectTitle("Hành vi phân loại rác của sinh viên tại Hà Nội")
                .researchField("Kỹ thuật môi trường")
                .leadResearcher(teacher)
                .memberList("Nguyễn Bảo Ngọc, Lê Minh Khang")
                .projectType("Sinh viên")
                .projectProgram("Cấp trường")
                .hostingUnit("BJS-K2022")
                .status("Đang thực hiện / Chưa xếp loại")
                .startDate(LocalDate.of(2025, 1, 1))
                .endDate(LocalDate.of(2025, 12, 18))
                .expectedReportDate(LocalDate.of(2025, 12, 18))
                .language("Tiếng Việt")
                .notes("Đã hoàn thành khảo sát, đang tổng hợp và phân tích dữ liệu.")
                .isDeleted(false)
                .build());
        projectRepository.save(ResearchProject.builder()
                .projectCode("VJU-SV-2025-02")
                .projectTitle("Trợ lý học tiếng Nhật ứng dụng Trí tuệ nhân tạo")
                .researchField("Khoa học máy tính")
                .leadResearcher(teacher)
                .memberList("Trần Gia Hân, Cù Bảo Anh")
                .projectType("Sinh viên")
                .projectProgram("Cấp trường")
                .hostingUnit("BCS-K2022")
                .status("Chờ báo cáo")
                .startDate(LocalDate.of(2025, 3, 1))
                .endDate(LocalDate.of(2025, 11, 5))
                .expectedReportDate(LocalDate.of(2025, 11, 5))
                .language("Tiếng Việt")
                .notes("Đang kiểm thử mô hình NLP trên tập dữ liệu ngữ cảnh VJU.")
                .isDeleted(false)
                .build());
        projectRepository.save(ResearchProject.builder()
                .projectCode("VJU-NH-2025-01")
                .projectTitle("Vật liệu xanh cho đô thị bền vững")
                .researchField("Đề tài nghiên cứu cấp cơ sở")
                .leadResearcher(teacher)
                .memberList("Lê Thu Hà, Vũ Đức Long, Nguyễn Hà My")
                .projectType("Giảng viên")
                .projectProgram("Nghiên cứu phát triển bền vững 2025-2030")
                .hostingUnit("Nhóm Kỹ thuật môi trường")
                .awardForm("Chưa có")
                .status("Chưa xếp loại - Đang thực hiện")
                .startDate(LocalDate.of(2025, 1, 1))
                .endDate(LocalDate.of(2026, 12, 31))
                .acceptanceDate(LocalDate.of(2026, 12, 15))
                .attachmentUrls("* Thuyết minh đề tài.pdf - 1.8 megabyte")
                .isDeleted(false)
                .build());
    }

    private void seedGuidanceIfEmpty(User teacher, Student student) {
        if (guidanceRepository.count() > 0 || student == null) return;
        guidanceRepository.save(GuidanceAssignment.builder()
                .advisor(teacher)
                .student(student)
                .guidanceType("Thạc sĩ")
                .topicTitle("Đánh giá chất lượng nước tại lưu vực sông Hồng")
                .assignmentDate(LocalDate.of(2025, 2, 10))
                .defenseDate(LocalDate.of(2025, 12, 20))
                .status("Đang thực hiện")
                .language("Tiếng Anh")
                .evaluationNotes("Đang hoàn thiện phân tích mẫu nước và chuẩn bị bản thảo luận văn.")
                .isDeleted(false)
                .build());
        guidanceRepository.save(GuidanceAssignment.builder()
                .advisor(teacher)
                .student(student)
                .guidanceType("Đại học")
                .topicTitle("Xây dựng nền tảng học tập tiếng Nhật trực tuyến")
                .assignmentDate(LocalDate.of(2025, 9, 5))
                .advisorAssignDate(LocalDate.of(2025, 9, 8))
                .defenseDate(LocalDate.of(2026, 1, 18))
                .progress(60)
                .status("Đang thực hiện")
                .language("Tiếng Việt")
                .evaluationNotes("Đã hoàn thành thiết kế giao diện; đang phát triển nội dung bài học.")
                .isDeleted(false)
                .build());
    }

    private void seedCandidatesIfEmpty(User teacher) {
        if (candidateRepository.count() > 0) return;
        candidateRepository.save(DoctoralCandidate.builder()
                .candidateName("Nguyễn Thành Trung")
                .dissertationTitle("Vật liệu hấp phụ cho xử lý nước thải công nghiệp")
                .academicYearCohort("2023 - 2026")
                .degreeLevel("Tiến sĩ")
                .researchStatus("Đang nghiên cứu")
                .department("Nhóm Kỹ thuật môi trường")
                .trainingInstitution("Trường Đại học Việt Nhật")
                .primaryAdvisor(teacher)
                .advisorNames("Phó giáo sư Lê Thu Hà; Tiến sĩ Trần Quốc Huy")
                .notes("Đã báo cáo chuyên đề 1, dự kiến báo cáo tiến độ vào tháng 12/2025.")
                .isDeleted(false)
                .build());
        candidateRepository.save(DoctoralCandidate.builder()
                .candidateName("Lê Hoài Phương")
                .dissertationTitle("Mô hình quản trị đổi mới sáng tạo trong đại học")
                .academicYearCohort("2022 - 2025")
                .degreeLevel("Tiến sĩ")
                .researchStatus("Chờ bảo vệ")
                .department("Kinh tế và Quản trị")
                .trainingInstitution("Trường Đại học Việt Nhật")
                .primaryAdvisor(teacher)
                .advisorNames("Tiến sĩ Nguyễn Minh Anh")
                .notes("Đã công bố 2 bài báo ISI Q2, đang hoàn thiện hồ sơ bảo vệ cấp cơ sở.")
                .isDeleted(false)
                .build());
    }

    private void seedLecturerProfilesIfEmpty(User teacher, User lecturerHung) {
        if (lecturerProfileRepository.count() > 0) return;
        lecturerProfileRepository.save(LecturerProfile.builder()
                .user(teacher)
                .academicTitle("Phó giáo sư")
                .englishCertificate("IELTS 7.5 - Cấp ngày 15/04/2025")
                .itCertificate("Ứng dụng công nghệ thông tin nâng cao - Cấp ngày 20/06/2024")
                .mainAuthorBookCount(2)
                .coAuthorBookCount(3)
                .phdGuidanceCount(2)
                .bscGuidanceCount(4)
                .leadProjectCount(3)
                .joinProjectCount(2)
                .passportType("Hộ chiếu phổ thông")
                .passportReturnPlace("Phòng Hành chính tổng hợp")
                .passportDate(LocalDate.of(2025, 7, 13))
                .isDeleted(false)
                .build());
        lecturerProfileRepository.save(LecturerProfile.builder()
                .user(lecturerHung)
                .academicTitle("Tiến sĩ")
                .englishCertificate("IELTS 7.0 - Cấp ngày 10/11/2024")
                .itCertificate("Ứng dụng công nghệ thông tin nâng cao - Cấp ngày 15/05/2024")
                .mainAuthorBookCount(1)
                .coAuthorBookCount(4)
                .phdGuidanceCount(1)
                .bscGuidanceCount(5)
                .leadProjectCount(2)
                .joinProjectCount(3)
                .passportType("Hộ chiếu công vụ")
                .passportDate(LocalDate.of(2027, 9, 5))
                .isDeleted(false)
                .build());
    }

    private void seedCertificatesIfEmpty(User teacher, User lecturerHung) {
        if (certificateRepository.count() > 0) return;
        certificateRepository.save(PedagogicalCertificate.builder()
                .user(teacher)
                .lecturerName("Lê Thu Hà")
                .birthDate(LocalDate.of(1980, 5, 12))
                .homeTown("Hà Nội")
                .gender("Nữ")
                .qualification("Tiến sĩ")
                .major("Kỹ thuật môi trường")
                .careerStartYear(2006)
                .pedagogicalCertStatus("Đã có - Cấp ngày 18/08/2007")
                .pedagogicalCertDate(LocalDate.of(2007, 8, 18))
                .eduManagementCertStatus("Đã có - Cấp ngày 12/06/2021")
                .basicItCertStatus("Đã có - Cấp ngày 20/06/2024")
                .advancedItCertStatus("Đã có - Cấp ngày 20/06/2024")
                .isDeleted(false)
                .build());
        certificateRepository.save(PedagogicalCertificate.builder()
                .user(lecturerHung)
                .lecturerName("Trần Quốc Huy")
                .birthDate(LocalDate.of(1983, 9, 18))
                .homeTown("Hải Phòng")
                .gender("Nam")
                .qualification("Tiến sĩ")
                .major("Khoa học vật liệu")
                .careerStartYear(2010)
                .pedagogicalCertStatus("Đã có - Cấp ngày 10/10/2011")
                .pedagogicalCertDate(LocalDate.of(2011, 10, 10))
                .eduManagementCertStatus("Chưa có")
                .basicItCertStatus("Đã có")
                .advancedItCertStatus("Đã có - Cấp ngày 15/05/2024")
                .isDeleted(false)
                .build());
    }

    private void seedConferencesIfEmpty() {
        if (conferenceRepository.count() > 0) return;
        conferenceRepository.save(InternationalConference.builder()
                .conferenceName("Diễn đàn quốc tế về Phát triển bền vững 2025")
                .submissionDeadline(LocalDate.of(2025, 10, 30))
                .startDate(LocalDate.of(2025, 12, 15))
                .endDate(LocalDate.of(2025, 12, 17))
                .location("Tokyo, Nhật Bản")
                .field("Môi trường")
                .resolutionStatus("Đang giải quyết")
                .academicYear("2025-2026")
                .notes("Đã gửi 3 bài tham luận từ nhóm nghiên cứu VJU.")
                .isDeleted(false)
                .build());
        conferenceRepository.save(InternationalConference.builder()
                .conferenceName("Hội thảo Châu Á - Thái Bình Dương về AI & Dữ liệu")
                .submissionDeadline(LocalDate.of(2025, 11, 15))
                .startDate(LocalDate.of(2026, 1, 20))
                .endDate(LocalDate.of(2026, 1, 22))
                .location("Seoul, Hàn Quốc")
                .field("Khoa học dữ liệu")
                .resolutionStatus("Đã duyệt")
                .academicYear("2025-2026")
                .notes("Đoàn công tác gồm 2 giảng viên Khoa CNTT.")
                .isDeleted(false)
                .build());
    }

    private void seedNotificationsIfEmpty() {
        if (notificationRepository.count() > 0) return;
        notificationRepository.save(Notification.builder()
                .title("Phê duyệt đề tài NCKH sinh viên VJU-2025")
                .content("Đề tài 'Hành vi phân loại rác của sinh viên tại Hà Nội' đã được Hội đồng Khoa học thông qua với điểm số 92/100.")
                .category("NCKH")
                .isRead(false)
                .isDeleted(false)
                .build());
        notificationRepository.save(Notification.builder()
                .title("Hạn nộp báo cáo tiến độ học kỳ 1 (2025-2026)")
                .content("Đề nghị các nhóm nghiên cứu hoàn thành biểu mẫu minh chứng xuất bản trước ngày 15/10/2025.")
                .category("Báo cáo")
                .isRead(false)
                .isDeleted(false)
                .build());
    }
}
