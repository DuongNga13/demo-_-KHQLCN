import { LECTURER_INFO_CONFIG } from "@/forms/faculty-cert-conf.config";
import type { FacultyProfileRecord, User } from "@/types";

const ADMIN: User = {
  id: "usr_admin_01",
  username: "admin",
  fullName: "TS. Nguyễn Hoàng Nam",
  role: "admin",
  roleTitle: "Quản trị viên",
  email: "admin@vju.edu.vn",
  phone: "",
  code: "AD-001",
  department: "Phòng KHCN",
};

const TEACHER: User = {
  id: "usr_teacher_01",
  username: "huong",
  fullName: "PGS. TS. Trần Thu Hương",
  role: "teacher",
  roleTitle: "Giảng viên",
  email: "huong.tt@vju.edu.vn",
  phone: "",
  code: "GV-001",
  department: "Khoa CNTT",
};

const OWN_PROFILE: FacultyProfileRecord = {
  stt: "01",
  userId: "usr_teacher_01",
  fullName: "PGS. TS. Trần Thu Hương",
  title: "Phó giáo sư",
  email: "huong.tt@vju.edu.vn",
  englishCert: "IELTS 7.5",
  itCert: "CNTT nâng cao",
  leadBooks: 2,
  coBooks: 3,
  phdAdvisees: 2,
  bachelorAdvisees: 4,
  projectsLed: 3,
  passport: "",
};

const OTHER_PROFILE: FacultyProfileRecord = {
  ...OWN_PROFILE,
  stt: "02",
  userId: "usr_teacher_99",
  fullName: "Tiến sĩ Trần Quốc Huy",
  email: "huy.tq@vju.edu.vn",
};

export const FACULTY_INFO_GUARD_TEST = {
  adminCanEditOther: () => Boolean(LECTURER_INFO_CONFIG.canEditRow?.(OTHER_PROFILE, ADMIN)),
  teacherCanEditOwn: () => Boolean(LECTURER_INFO_CONFIG.canEditRow?.(OWN_PROFILE, TEACHER)),
  teacherCannotEditOther: () => Boolean(LECTURER_INFO_CONFIG.canEditRow?.(OTHER_PROFILE, TEACHER)),
};
