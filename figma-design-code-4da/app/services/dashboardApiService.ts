/**
 * Service kết nối toàn bộ các phân hệ Dashboard & CRUD với Spring Boot REST API (/api/v1/*)
 */

import { apiRequest, extractPageContent } from "./apiClient";
import type { BackendPageResponse } from "./apiClient";
import type { ApiCrudRecord, CrudApiAdapter } from "@/hooks/useApiCrud";
import type {
  CourseRow,
  OverviewTask,
  PublicationRecord,
  MasterThesisRecord,
  BachelorThesisRecord,
  StudentResearchRecord,
  FacultyTopicRecord,
  PhdCandidateRecord,
  FacultyProfileRecord,
  CertificateRecord,
  AccountRecord,
  ConferenceRecord,
  NotificationItem,
} from "@/components/dashboard/dashboard-data";

export type RemoteCourseRow = CourseRow & ApiCrudRecord;
export type RemoteOverviewTask = OverviewTask & ApiCrudRecord;
export type RemotePublicationRecord = PublicationRecord & ApiCrudRecord;
export type RemoteMasterThesisRecord = MasterThesisRecord & ApiCrudRecord;
export type RemoteBachelorThesisRecord = BachelorThesisRecord & ApiCrudRecord;
export type RemoteStudentResearchRecord = StudentResearchRecord & ApiCrudRecord;
export type RemoteFacultyTopicRecord = FacultyTopicRecord & ApiCrudRecord;
export type RemotePhdCandidateRecord = PhdCandidateRecord & ApiCrudRecord;
export type RemoteFacultyProfileRecord = FacultyProfileRecord & ApiCrudRecord;
export type RemoteCertificateRecord = CertificateRecord & ApiCrudRecord;
export type RemoteAccountRecord = AccountRecord & ApiCrudRecord;
export type RemoteConferenceRecord = ConferenceRecord & ApiCrudRecord;

export interface DashboardOverviewData {
  totalResearchProjects: number;
  totalScientificPublications: number;
  totalInternationalPublications: number;
  totalGuidanceActivities: number;
  totalInternationalConferences: number;
  upcomingConferencesCount: number;
}

const formatStt = (idx: number) => String(idx + 1).padStart(2, "0");

function toIsoDate(input?: string): string | null {
  if (!input) return null;
  const isoMatch = input.match(/(\d{4})-(\d{2})-(\d{2})/);
  if (isoMatch) return `${isoMatch[1]}-${isoMatch[2]}-${isoMatch[3]}`;
  const vnMatch = input.match(/(\d{1,2})\/(\d{1,2})\/(\d{4})/);
  if (vnMatch) {
    const d = vnMatch[1]!.padStart(2, "0");
    const m = vnMatch[2]!.padStart(2, "0");
    const y = vnMatch[3]!;
    return `${y}-${m}-${d}`;
  }
  return null;
}

function fromIsoDate(input?: string | null, fallback = ""): string {
  if (!input) return fallback;
  const m = String(input).match(/^(\d{4})-(\d{2})-(\d{2})/);
  if (m) return `${m[3]}/${m[2]}/${m[1]}`;
  return String(input);
}

// ============================================================================
// 1. TỔNG QUAN (OVERVIEW KPIs & UPCOMING TASKS)
// ============================================================================
export const dashboardOverviewApi = {
  getOverview: () => apiRequest<DashboardOverviewData>("/dashboard/overview"),
};

function mapTaskStatusFromServer(status?: string): OverviewTask["status"] {
  const s = (status || "").toLowerCase();
  if (s.includes("bổ sung") || s.includes("supplement")) return "need_supplement";
  if (s.includes("hoàn thành") || s.includes("done")) return "done";
  if (s.includes("đúng hạn") || s.includes("on_time")) return "on_time";
  return "processing";
}

function mapTaskStatusToServer(status?: OverviewTask["status"]): string {
  switch (status) {
    case "need_supplement":
      return "Cần bổ sung";
    case "done":
      return "Đã hoàn thành";
    case "on_time":
      return "Đúng hạn";
    default:
      return "Đang xử lý";
  }
}

export const overviewTasksApi: CrudApiAdapter<RemoteOverviewTask> = {
  list: async () => {
    const res = await apiRequest<BackendPageResponse<any>>("/dashboard/tasks?size=100");
    return extractPageContent(res).map((dto, idx) => {
      const record: RemoteOverviewTask = {
        stt: formatStt(idx),
        _remoteId: String(dto.taskId),
        title: dto.taskName || "",
        department: dto.managementModule || "",
        assignee: dto.assignedPersonName || "",
        deadline: fromIsoDate(dto.dueDate),
        status: mapTaskStatusFromServer(dto.status),
        statusText: dto.status || mapTaskStatusToServer(mapTaskStatusFromServer(dto.status)),
      };
      if (dto.notes) record.notes = dto.notes;
      return record;
    });
  },
  create: async (item) => {
    const dto = await apiRequest<any>("/dashboard/tasks", {
      method: "POST",
      body: JSON.stringify({
        taskName: item.title,
        managementModule: item.department,
        assignedPersonName: item.assignee,
        dueDate: toIsoDate(item.deadline),
        status: item.statusText || mapTaskStatusToServer(item.status),
        notes: item.notes || "",
      }),
    });
    return { ...item, _remoteId: String(dto.taskId) };
  },
  update: async (remoteId, item) => {
    await apiRequest<any>(`/dashboard/tasks/${remoteId}`, {
      method: "PUT",
      body: JSON.stringify({
        taskName: item.title,
        managementModule: item.department,
        assignedPersonName: item.assignee,
        dueDate: toIsoDate(item.deadline),
        status: item.statusText || mapTaskStatusToServer(item.status),
        notes: item.notes || "",
      }),
    });
    return { ...item, _remoteId: remoteId };
  },
  remove: async (remoteId) => {
    await apiRequest<void>(`/dashboard/tasks/${remoteId}`, { method: "DELETE" });
  },
};

// ============================================================================
// 2. HỌC PHẦN GIẢNG DẠY (COURSES)
// ============================================================================
export const coursesApi: CrudApiAdapter<RemoteCourseRow> = {
  list: async () => {
    const res = await apiRequest<BackendPageResponse<any>>("/courses?size=100");
    return extractPageContent(res).map((dto, idx) => {
      const record: RemoteCourseRow = {
        stt: formatStt(idx),
        _remoteId: dto.courseCode,
        code: dto.courseCode || "",
        name: dto.courseName || "",
        level: dto.educationLevel || "Thạc sĩ",
        academicYear: dto.academicYear || "2025-2026",
        status: "Đang diễn ra",
      };
      if (dto.evaluationNotes) record.notes = dto.evaluationNotes;
      return record;
    });
  },
  create: async (item) => {
    const code = (item.code && item.code.trim()) || `CRS-${Date.now().toString().slice(-5)}`;
    const dto = await apiRequest<any>("/courses", {
      method: "POST",
      body: JSON.stringify({
        courseCode: code,
        courseName: item.name,
        educationLevel: item.level || "Thạc sĩ",
        academicYear: item.academicYear || "2025-2026",
        evaluationNotes: item.notes || "",
      }),
    });
    return { ...item, code: dto.courseCode || code, _remoteId: dto.courseCode || code };
  },
  update: async (remoteId, item) => {
    await apiRequest<any>(`/courses/${encodeURIComponent(remoteId)}`, {
      method: "PUT",
      body: JSON.stringify({
        courseCode: item.code || remoteId,
        courseName: item.name,
        educationLevel: item.level || "Thạc sĩ",
        academicYear: item.academicYear || "2025-2026",
        evaluationNotes: item.notes || "",
      }),
    });
    return { ...item, _remoteId: remoteId };
  },
  remove: async (remoteId) => {
    await apiRequest<void>(`/courses/${encodeURIComponent(remoteId)}`, { method: "DELETE" });
  },
};

// ============================================================================
// 3. CÔNG BỐ KHOA HỌC (PUBLICATIONS)
// ============================================================================
export const publicationsApi: CrudApiAdapter<RemotePublicationRecord> = {
  list: async () => {
    const res = await apiRequest<BackendPageResponse<any>>("/publications?size=100");
    return extractPageContent(res).map((dto, idx) => {
      const updated = (dto.status || "").toLowerCase().includes("cập nhật") || Boolean(dto.evidenceFileUrl);
      const record: RemotePublicationRecord = {
        stt: formatStt(idx),
        _remoteId: String(dto.publicationId),
        title: dto.title || "",
        authorsCount: dto.authorCount || 1,
        authors: dto.authorNames || "",
        journalType: dto.journalConferenceType || "Tạp chí quốc tế",
        journalName: dto.journalName || dto.conferenceName || "",
        publishDate: fromIsoDate(dto.publicationDate, dto.publicationMonthYear || ""),
        semesterYear: dto.semesterYear || "",
        evidenceCode: updated ? "updated" : "need_supplement",
        evidenceCodeText: dto.status || (updated ? "Đã cập nhật" : "Cần bổ sung"),
        issn: dto.internationalStandardCode || "",
        volumeIssuePage: dto.volumeIssue || "",
        budget: dto.fundingSupport ? `${dto.fundingSupport} VNĐ` : "",
        category: dto.academicDiscipline || "",
        link: dto.linkDoi || "",
        language: dto.language || "Tiếng Anh",
        topic: dto.projectTitle || "",
        researchGroup: dto.researchGroup || "",
        proofFile: dto.evidenceFileUrl || "",
      };
      if (dto.articlePages) record.pages = dto.articlePages;
      return record;
    });
  },
  create: async (item) => {
    const numericBudget = Number(String(item.budget || "").replace(/[^\d]/g, "")) || 0;
    const dto = await apiRequest<any>("/publications", {
      method: "POST",
      body: JSON.stringify({
        title: item.title,
        authorCount: Number(item.authorsCount) || 1,
        authorNames: item.authors,
        journalConferenceType: item.journalType,
        journalName: item.journalName,
        publicationDate: toIsoDate(item.publishDate),
        publicationMonthYear: item.publishDate,
        semesterYear: item.semesterYear,
        evidenceFileUrl: item.proofFile,
        internationalStandardCode: item.issn,
        volumeIssue: item.volumeIssuePage,
        articlePages: item.pages || "",
        fundingSupport: numericBudget,
        academicDiscipline: item.category,
        linkDoi: item.link,
        language: item.language,
        researchGroup: item.researchGroup,
        status: item.evidenceCodeText || (item.evidenceCode === "updated" ? "Đã cập nhật" : "Cần bổ sung"),
      }),
    });
    return { ...item, _remoteId: String(dto.publicationId) };
  },
  update: async (remoteId, item) => {
    const numericBudget = Number(String(item.budget || "").replace(/[^\d]/g, "")) || 0;
    await apiRequest<any>(`/publications/${remoteId}`, {
      method: "PUT",
      body: JSON.stringify({
        title: item.title,
        authorCount: Number(item.authorsCount) || 1,
        authorNames: item.authors,
        journalConferenceType: item.journalType,
        journalName: item.journalName,
        publicationDate: toIsoDate(item.publishDate),
        publicationMonthYear: item.publishDate,
        semesterYear: item.semesterYear,
        evidenceFileUrl: item.proofFile,
        internationalStandardCode: item.issn,
        volumeIssue: item.volumeIssuePage,
        articlePages: item.pages || "",
        fundingSupport: numericBudget,
        academicDiscipline: item.category,
        linkDoi: item.link,
        language: item.language,
        researchGroup: item.researchGroup,
        status: item.evidenceCodeText || (item.evidenceCode === "updated" ? "Đã cập nhật" : "Cần bổ sung"),
      }),
    });
    return { ...item, _remoteId: remoteId };
  },
  remove: async (remoteId) => {
    await apiRequest<void>(`/publications/${remoteId}`, { method: "DELETE" });
  },
};

// ============================================================================
// 4. HƯỚNG DẪN CAO HỌC & ĐẠI HỌC (GUIDANCE ASSIGNMENTS)
// ============================================================================
function mapGuidanceStatusFromServer(status?: string): "doing" | "pending_defense" | "defended" {
  const s = (status || "").toLowerCase();
  if (s.includes("đã bảo vệ") || s.includes("defended")) return "defended";
  if (s.includes("chờ") || s.includes("pending")) return "pending_defense";
  return "doing";
}

export const masterGuidanceApi: CrudApiAdapter<RemoteMasterThesisRecord> = {
  list: async () => {
    const res = await apiRequest<BackendPageResponse<any>>(
      `/guidance?guidanceType=${encodeURIComponent("Thạc sĩ")}&size=100`
    );
    return extractPageContent(res).map((dto, idx) => {
      const record: RemoteMasterThesisRecord = {
        stt: formatStt(idx),
        _remoteId: String(dto.assignmentId),
        studentName: dto.studentName || "",
        thesisName: dto.topicTitle || "",
        classCohort: dto.studentClass || "",
        degree: dto.guidanceType || "Thạc sĩ",
        program: dto.courseName || "",
        status: mapGuidanceStatusFromServer(dto.status),
        statusText: dto.status || "Đang thực hiện",
        defenseDate: fromIsoDate(dto.defenseDate || dto.deadline),
        supervisor: dto.advisorName || "",
        coSupervisor: "Chưa có đồng hướng dẫn",
        language: dto.language || "Tiếng Anh",
        startDate: fromIsoDate(dto.assignmentDate),
        notes: dto.evaluationNotes || "",
      };
      if (dto.studentCode) record.studentCode = dto.studentCode;
      return record;
    });
  },
  create: async (item) => {
    const dto = await apiRequest<any>("/guidance", {
      method: "POST",
      body: JSON.stringify({
        studentCode: item.studentCode || "HV-NEW",
        studentName: item.studentName,
        studentClass: item.classCohort,
        advisorName: item.supervisor,
        courseName: item.program,
        guidanceType: "Thạc sĩ",
        topicTitle: item.thesisName,
        defenseDate: toIsoDate(item.defenseDate),
        assignmentDate: toIsoDate(item.startDate),
        status: item.statusText || "Đang thực hiện",
        language: item.language || "Tiếng Anh",
        evaluationNotes: item.notes || "",
      }),
    });
    return { ...item, _remoteId: String(dto.assignmentId) };
  },
  update: async (remoteId, item) => {
    await apiRequest<any>(`/guidance/${remoteId}`, {
      method: "PUT",
      body: JSON.stringify({
        studentCode: item.studentCode || "HV-NEW",
        studentName: item.studentName,
        studentClass: item.classCohort,
        advisorName: item.supervisor,
        courseName: item.program,
        guidanceType: "Thạc sĩ",
        topicTitle: item.thesisName,
        defenseDate: toIsoDate(item.defenseDate),
        assignmentDate: toIsoDate(item.startDate),
        status: item.statusText || "Đang thực hiện",
        language: item.language || "Tiếng Anh",
        evaluationNotes: item.notes || "",
      }),
    });
    return { ...item, _remoteId: remoteId };
  },
  remove: async (remoteId) => {
    await apiRequest<void>(`/guidance/${remoteId}`, { method: "DELETE" });
  },
};

export const bachelorGuidanceApi: CrudApiAdapter<RemoteBachelorThesisRecord> = {
  list: async () => {
    const res = await apiRequest<BackendPageResponse<any>>(
      `/guidance?guidanceType=${encodeURIComponent("Đại học")}&size=100`
    );
    return extractPageContent(res).map((dto, idx) => {
      const defended = (dto.status || "").toLowerCase().includes("đã bảo vệ");
      const record: RemoteBachelorThesisRecord = {
        stt: formatStt(idx),
        _remoteId: String(dto.assignmentId),
        studentName: dto.studentName || "",
        capstoneName: dto.topicTitle || "",
        status: defended ? "defended" : "doing",
        statusText: dto.status || (defended ? "Đã bảo vệ" : "Đang thực hiện"),
        classCohort: dto.studentClass || "",
        program: dto.courseName || "",
        assignDate: fromIsoDate(dto.assignmentDate),
        supervisorDate: fromIsoDate(dto.advisorAssignDate || dto.assignmentDate),
        expectedEndDate: fromIsoDate(dto.defenseDate || dto.deadline),
        progressPercent: typeof dto.progress === "number" ? dto.progress : defended ? 100 : 50,
        supervisor: dto.advisorName || "",
        language: dto.language || "Tiếng Việt",
        notes: dto.evaluationNotes || "",
      };
      if (dto.studentCode) record.studentCode = dto.studentCode;
      return record;
    });
  },
  create: async (item) => {
    const dto = await apiRequest<any>("/guidance", {
      method: "POST",
      body: JSON.stringify({
        studentCode: item.studentCode || "SV-NEW",
        studentName: item.studentName,
        studentClass: item.classCohort,
        advisorName: item.supervisor,
        courseName: item.program,
        guidanceType: "Đại học",
        topicTitle: item.capstoneName,
        assignmentDate: toIsoDate(item.assignDate),
        advisorAssignDate: toIsoDate(item.supervisorDate),
        defenseDate: toIsoDate(item.expectedEndDate),
        progress: Number(item.progressPercent) || 0,
        status: item.statusText || "Đang thực hiện",
        language: item.language || "Tiếng Việt",
        evaluationNotes: item.notes || "",
      }),
    });
    return { ...item, _remoteId: String(dto.assignmentId) };
  },
  update: async (remoteId, item) => {
    await apiRequest<any>(`/guidance/${remoteId}`, {
      method: "PUT",
      body: JSON.stringify({
        studentCode: item.studentCode || "SV-NEW",
        studentName: item.studentName,
        studentClass: item.classCohort,
        advisorName: item.supervisor,
        courseName: item.program,
        guidanceType: "Đại học",
        topicTitle: item.capstoneName,
        assignmentDate: toIsoDate(item.assignDate),
        advisorAssignDate: toIsoDate(item.supervisorDate),
        defenseDate: toIsoDate(item.expectedEndDate),
        progress: Number(item.progressPercent) || 0,
        status: item.statusText || "Đang thực hiện",
        language: item.language || "Tiếng Việt",
        evaluationNotes: item.notes || "",
      }),
    });
    return { ...item, _remoteId: remoteId };
  },
  remove: async (remoteId) => {
    await apiRequest<void>(`/guidance/${remoteId}`, { method: "DELETE" });
  },
};

// ============================================================================
// 5. ĐỀ TÀI NCKH SINH VIÊN & ĐỀ TÀI GIẢNG VIÊN (RESEARCH PROJECTS)
// ============================================================================
export const studentResearchApi: CrudApiAdapter<RemoteStudentResearchRecord> = {
  list: async () => {
    const res = await apiRequest<BackendPageResponse<any>>(
      `/projects?projectType=${encodeURIComponent("Sinh viên")}&size=100`
    );
    return extractPageContent(res).map((dto, idx) => {
      const s = (dto.status || "").toLowerCase();
      const status: StudentResearchRecord["status"] = s.includes("hoàn thành")
        ? "done"
        : s.includes("báo cáo")
        ? "pending_report"
        : "doing";
      const record: RemoteStudentResearchRecord = {
        stt: formatStt(idx),
        _remoteId: String(dto.projectId),
        topicName: dto.projectTitle || "",
        level: dto.projectProgram || "Cấp trường",
        status,
        statusText: dto.status || "Đang thực hiện",
        students: dto.memberList || "",
        classCohort: dto.hostingUnit || "",
        supervisor: dto.leadResearcherName || "",
        reportDate: fromIsoDate(dto.expectedReportDate || dto.endDate),
        startDate: fromIsoDate(dto.startDate),
        language: dto.language || "Tiếng Việt",
        notes: dto.notes || dto.description || "",
      };
      if (dto.projectCode) record.topicCode = dto.projectCode;
      if (dto.researchField) record.field = dto.researchField;
      return record;
    });
  },
  create: async (item) => {
    const todayIso = new Date().toISOString().slice(0, 10);
    const nextYearIso = `${new Date().getFullYear() + 1}-${todayIso.slice(5)}`;
    const startIso = toIsoDate(item.startDate) || todayIso;
    const endIso = toIsoDate(item.reportDate) || nextYearIso;
    const dto = await apiRequest<any>("/projects", {
      method: "POST",
      body: JSON.stringify({
        projectCode: item.topicCode || `VJU-SV-${Date.now().toString().slice(-4)}`,
        projectTitle: item.topicName,
        researchField: item.field || "Khoa học máy tính",
        leadResearcherName: item.supervisor,
        memberList: item.students,
        hostingUnit: item.classCohort,
        projectProgram: item.level || "Cấp trường",
        projectType: "Sinh viên",
        status: item.statusText || "Đang thực hiện",
        startDate: startIso,
        endDate: endIso,
        expectedReportDate: endIso,
        language: item.language || "Tiếng Việt",
        notes: item.notes || "",
      }),
    });
    return { ...item, _remoteId: String(dto.projectId) };
  },
  update: async (remoteId, item) => {
    const todayIso = new Date().toISOString().slice(0, 10);
    const nextYearIso = `${new Date().getFullYear() + 1}-${todayIso.slice(5)}`;
    const startIso = toIsoDate(item.startDate) || todayIso;
    const endIso = toIsoDate(item.reportDate) || nextYearIso;
    await apiRequest<any>(`/projects/${remoteId}`, {
      method: "PUT",
      body: JSON.stringify({
        projectCode: item.topicCode || `VJU-SV-${remoteId}`,
        projectTitle: item.topicName,
        researchField: item.field || "Khoa học máy tính",
        leadResearcherName: item.supervisor,
        memberList: item.students,
        hostingUnit: item.classCohort,
        projectProgram: item.level || "Cấp trường",
        projectType: "Sinh viên",
        status: item.statusText || "Đang thực hiện",
        startDate: startIso,
        endDate: endIso,
        expectedReportDate: endIso,
        language: item.language || "Tiếng Việt",
        notes: item.notes || "",
      }),
    });
    return { ...item, _remoteId: remoteId };
  },
  remove: async (remoteId) => {
    await apiRequest<void>(`/projects/${remoteId}`, { method: "DELETE" });
  },
};

export const facultyTopicsApi: CrudApiAdapter<RemoteFacultyTopicRecord> = {
  list: async () => {
    const res = await apiRequest<BackendPageResponse<any>>(
      `/projects?projectType=${encodeURIComponent("Giảng viên")}&size=100`
    );
    return extractPageContent(res).map((dto, idx) => {
      const membersStr = dto.memberList || "";
      const membersCount = membersStr
        ? membersStr.split(",").filter((x: string) => x.trim()).length
        : 1;
      return {
        stt: formatStt(idx),
        _remoteId: String(dto.projectId),
        code: dto.projectCode || "",
        title: dto.projectTitle || "",
        leader: dto.leadResearcherName || "",
        unit: dto.hostingUnit || "",
        duration: [fromIsoDate(dto.startDate), fromIsoDate(dto.endDate)].filter(Boolean).join(" - "),
        evaluation: dto.status || "Đang thực hiện",
        membersCount,
        members: membersStr,
        topicType: dto.researchField || "Đề tài nghiên cứu cấp cơ sở",
        reward: dto.awardForm || "Chưa có",
        acceptanceDate: fromIsoDate(dto.acceptanceDate),
        projectProgram: dto.projectProgram || "",
        proofFile: dto.attachmentUrls || "",
      };
    });
  },
  create: async (item) => {
    const todayIso = new Date().toISOString().slice(0, 10);
    const nextYearIso = `${new Date().getFullYear() + 1}-${todayIso.slice(5)}`;
    const parts = (item.duration || "").split("-").map((s) => s.trim());
    const dto = await apiRequest<any>("/projects", {
      method: "POST",
      body: JSON.stringify({
        projectCode: item.code || `VJU-GV-${Date.now().toString().slice(-4)}`,
        projectTitle: item.title,
        researchField: item.topicType || "Đề tài nghiên cứu cấp cơ sở",
        leadResearcherName: item.leader,
        memberList: item.members,
        projectType: "Giảng viên",
        projectProgram: item.projectProgram,
        hostingUnit: item.unit,
        awardForm: item.reward,
        status: item.evaluation || "Đang thực hiện",
        startDate: toIsoDate(parts[0]) || todayIso,
        endDate: toIsoDate(parts[1]) || nextYearIso,
        acceptanceDate: toIsoDate(item.acceptanceDate),
        attachmentUrls: item.proofFile,
      }),
    });
    return { ...item, _remoteId: String(dto.projectId) };
  },
  update: async (remoteId, item) => {
    const todayIso = new Date().toISOString().slice(0, 10);
    const nextYearIso = `${new Date().getFullYear() + 1}-${todayIso.slice(5)}`;
    const parts = (item.duration || "").split("-").map((s) => s.trim());
    await apiRequest<any>(`/projects/${remoteId}`, {
      method: "PUT",
      body: JSON.stringify({
        projectCode: item.code || `VJU-GV-${remoteId}`,
        projectTitle: item.title,
        researchField: item.topicType || "Đề tài nghiên cứu cấp cơ sở",
        leadResearcherName: item.leader,
        memberList: item.members,
        projectType: "Giảng viên",
        projectProgram: item.projectProgram,
        hostingUnit: item.unit,
        awardForm: item.reward,
        status: item.evaluation || "Đang thực hiện",
        startDate: toIsoDate(parts[0]) || todayIso,
        endDate: toIsoDate(parts[1]) || nextYearIso,
        acceptanceDate: toIsoDate(item.acceptanceDate),
        attachmentUrls: item.proofFile,
      }),
    });
    return { ...item, _remoteId: remoteId };
  },
  remove: async (remoteId) => {
    await apiRequest<void>(`/projects/${remoteId}`, { method: "DELETE" });
  },
};

// ============================================================================
// 6. NGHIÊN CỨU SINH (DOCTORAL CANDIDATES)
// ============================================================================
export const phdCandidatesApi: CrudApiAdapter<RemotePhdCandidateRecord> = {
  list: async () => {
    const res = await apiRequest<BackendPageResponse<any>>("/candidates?size=100");
    return extractPageContent(res).map((dto, idx) => {
      const pending = (dto.researchStatus || "").toLowerCase().includes("chờ");
      return {
        stt: formatStt(idx),
        _remoteId: String(dto.candidateId),
        candidateName: dto.candidateName || "",
        thesis: dto.dissertationTitle || "",
        cohort: dto.academicYearCohort || "",
        degree: dto.degreeLevel || "Tiến sĩ",
        status: pending ? "pending_defense" : "doing",
        statusText: dto.researchStatus || "Đang nghiên cứu",
        unit: dto.department || "",
        institution: dto.trainingInstitution || "",
        supervisor: dto.advisorNames || dto.primaryAdvisorName || "",
        notes: dto.notes || "",
      };
    });
  },
  create: async (item) => {
    const dto = await apiRequest<any>("/candidates", {
      method: "POST",
      body: JSON.stringify({
        candidateName: item.candidateName,
        dissertationTitle: item.thesis,
        academicYearCohort: item.cohort,
        degreeLevel: item.degree || "Tiến sĩ",
        researchStatus: item.statusText || "Đang nghiên cứu",
        department: item.unit,
        trainingInstitution: item.institution,
        advisorNames: item.supervisor,
        notes: item.notes || "",
      }),
    });
    return { ...item, _remoteId: String(dto.candidateId) };
  },
  update: async (remoteId, item) => {
    await apiRequest<any>(`/candidates/${remoteId}`, {
      method: "PUT",
      body: JSON.stringify({
        candidateName: item.candidateName,
        dissertationTitle: item.thesis,
        academicYearCohort: item.cohort,
        degreeLevel: item.degree || "Tiến sĩ",
        researchStatus: item.statusText || "Đang nghiên cứu",
        department: item.unit,
        trainingInstitution: item.institution,
        advisorNames: item.supervisor,
        notes: item.notes || "",
      }),
    });
    return { ...item, _remoteId: remoteId };
  },
  remove: async (remoteId) => {
    await apiRequest<void>(`/candidates/${remoteId}`, { method: "DELETE" });
  },
};

// ============================================================================
// 7. LÝ LỊCH KHOA HỌC GIẢNG VIÊN (LECTURER PROFILES)
// ============================================================================
export const lecturerProfilesApi: CrudApiAdapter<RemoteFacultyProfileRecord> = {
  list: async () => {
    const res = await apiRequest<BackendPageResponse<any>>("/lecturers/profiles?size=100");
    return extractPageContent(res).map((dto, idx) => ({
      stt: formatStt(idx),
      _remoteId: String(dto.profileId || dto.userId),
      fullName: dto.fullName || "",
      title: dto.academicTitle || "",
      englishCert: dto.englishCertificate || "",
      itCert: dto.itCertificate || "",
      leadBooks: dto.mainAuthorBookCount || 0,
      coBooks: dto.coAuthorBookCount || 0,
      phdAdvisees: dto.phdGuidanceCount || 0,
      bachelorAdvisees: dto.bscGuidanceCount || 0,
      projectsLed: dto.leadProjectCount || 0,
      passport: [dto.passportType, dto.passportReturnPlace, fromIsoDate(dto.passportDate)]
        .filter(Boolean)
        .join(" - "),
    }));
  },
  create: async (item) => {
    const dto = await apiRequest<any>("/lecturers/profiles", {
      method: "POST",
      body: JSON.stringify({
        fullName: item.fullName,
        academicTitle: item.title,
        englishCertificate: item.englishCert,
        itCertificate: item.itCert,
        mainAuthorBookCount: Number(item.leadBooks) || 0,
        coAuthorBookCount: Number(item.coBooks) || 0,
        phdGuidanceCount: Number(item.phdAdvisees) || 0,
        bscGuidanceCount: Number(item.bachelorAdvisees) || 0,
        leadProjectCount: Number(item.projectsLed) || 0,
        passportType: item.passport,
      }),
    });
    return { ...item, _remoteId: String(dto.profileId || dto.userId) };
  },
  update: async (remoteId, item) => {
    await apiRequest<any>("/lecturers/profiles", {
      method: "POST",
      body: JSON.stringify({
        profileId: Number(remoteId) || undefined,
        fullName: item.fullName,
        academicTitle: item.title,
        englishCertificate: item.englishCert,
        itCertificate: item.itCert,
        mainAuthorBookCount: Number(item.leadBooks) || 0,
        coAuthorBookCount: Number(item.coBooks) || 0,
        phdGuidanceCount: Number(item.phdAdvisees) || 0,
        bscGuidanceCount: Number(item.bachelorAdvisees) || 0,
        leadProjectCount: Number(item.projectsLed) || 0,
        passportType: item.passport,
      }),
    });
    return { ...item, _remoteId: remoteId };
  },
  remove: async () => {
    // Endpoint hiện không có DELETE
  },
};

// ============================================================================
// 8. CHỨNG CHỈ SƯ PHẠM (PEDAGOGICAL CERTIFICATES)
// ============================================================================
export const certificatesApi: CrudApiAdapter<RemoteCertificateRecord> = {
  list: async () => {
    const res = await apiRequest<BackendPageResponse<any>>("/lecturers/certificates?size=100");
    return extractPageContent(res).map((dto, idx) => {
      const record: RemoteCertificateRecord = {
        stt: formatStt(idx),
        _remoteId: String(dto.certId),
        fullName: dto.lecturerName || "",
        dob: fromIsoDate(dto.birthDate),
        birthPlace: dto.homeTown || "",
        gender: dto.gender || "Nam",
        academicDegree: dto.qualification || "",
        major: dto.major || "",
        entryYear: dto.careerStartYear || 2020,
        certTypes: [
          dto.pedagogicalCertStatus,
          dto.eduManagementCertStatus,
          dto.basicItCertStatus,
          dto.advancedItCertStatus,
        ]
          .filter(Boolean)
          .join("; "),
        pedagogyCert: dto.pedagogicalCertStatus || "Chưa có",
        managerCert: dto.eduManagementCertStatus || "Chưa có",
        itBasicCert: dto.basicItCertStatus || "Chưa có",
        itAdvancedCert: dto.advancedItCertStatus || "Chưa có",
      };
      const issueDate = fromIsoDate(dto.pedagogicalCertDate);
      if (issueDate) record.issueDate = issueDate;
      return record;
    });
  },
  create: async (item) => {
    const dto = await apiRequest<any>("/lecturers/certificates", {
      method: "POST",
      body: JSON.stringify({
        lecturerName: item.fullName,
        birthDate: toIsoDate(item.dob),
        homeTown: item.birthPlace,
        gender: item.gender,
        qualification: item.academicDegree,
        major: item.major,
        careerStartYear: Number(item.entryYear) || 2020,
        pedagogicalCertStatus: item.pedagogyCert || "Đã có",
        pedagogicalCertDate: toIsoDate(item.issueDate),
        eduManagementCertStatus: item.managerCert || "Chưa có",
        basicItCertStatus: item.itBasicCert || "Chưa có",
        advancedItCertStatus: item.itAdvancedCert || "Chưa có",
      }),
    });
    return { ...item, _remoteId: String(dto.certId) };
  },
  update: async (remoteId, item) => {
    await apiRequest<any>(`/lecturers/certificates/${remoteId}`, {
      method: "PUT",
      body: JSON.stringify({
        lecturerName: item.fullName,
        birthDate: toIsoDate(item.dob),
        homeTown: item.birthPlace,
        gender: item.gender,
        qualification: item.academicDegree,
        major: item.major,
        careerStartYear: Number(item.entryYear) || 2020,
        pedagogicalCertStatus: item.pedagogyCert || "Đã có",
        pedagogicalCertDate: toIsoDate(item.issueDate),
        eduManagementCertStatus: item.managerCert || "Chưa có",
        basicItCertStatus: item.itBasicCert || "Chưa có",
        advancedItCertStatus: item.itAdvancedCert || "Chưa có",
      }),
    });
    return { ...item, _remoteId: remoteId };
  },
  remove: async (remoteId) => {
    await apiRequest<void>(`/lecturers/certificates/${remoteId}`, { method: "DELETE" });
  },
};

// ============================================================================
// 9. TÀI KHOẢN NGƯỜI DÙNG (ACCOUNTS)
// ============================================================================
export const accountsApi: CrudApiAdapter<RemoteAccountRecord> = {
  list: async () => {
    const res = await apiRequest<BackendPageResponse<any>>("/users?size=100");
    return extractPageContent(res).map((dto, idx) => {
      const locked =
        (dto.status || "").toLowerCase().includes("khóa") ||
        (dto.status || "").toLowerCase().includes("lock");
      const record: RemoteAccountRecord = {
        stt: formatStt(idx),
        _remoteId: String(dto.userId),
        unit: dto.department || "VJU",
        code: dto.identifierCode || dto.username || "",
        email: dto.email || "",
        role: dto.role || "Student",
        status: locked ? "locked" : "active",
        statusText: dto.status || (locked ? "Tạm khóa" : "Hoạt động"),
      };
      if (dto.fullName) record.fullName = dto.fullName;
      return record;
    });
  },
  create: async (item) => {
    const username = item.email ? item.email.split("@")[0] : item.code.toLowerCase();
    const dto = await apiRequest<any>("/users", {
      method: "POST",
      body: JSON.stringify({
        username,
        email: item.email,
        fullName: item.fullName || item.code,
        role: item.role || "Student",
        department: item.unit,
        identifierCode: item.code,
        status: item.status === "locked" ? "Tạm khóa" : "Hoạt động",
        password: "password123",
      }),
    });
    return { ...item, _remoteId: String(dto.userId) };
  },
  update: async (remoteId, item) => {
    const username = item.email ? item.email.split("@")[0] : item.code.toLowerCase();
    await apiRequest<any>(`/users/${remoteId}`, {
      method: "PUT",
      body: JSON.stringify({
        username,
        email: item.email,
        fullName: item.fullName || item.code,
        role: item.role || "Student",
        department: item.unit,
        identifierCode: item.code,
        status: item.status === "locked" ? "Tạm khóa" : "Hoạt động",
      }),
    });
    return { ...item, _remoteId: remoteId };
  },
  remove: async (remoteId) => {
    await apiRequest<void>(`/users/${remoteId}`, { method: "DELETE" });
  },
};

// ============================================================================
// 10. HỘI THẢO QUỐC TẾ (INTERNATIONAL CONFERENCES)
// ============================================================================
export const conferencesApi: CrudApiAdapter<RemoteConferenceRecord> = {
  list: async () => {
    const res = await apiRequest<BackendPageResponse<any>>("/conferences?size=100");
    return extractPageContent(res).map((dto, idx) => {
      const s = (dto.resolutionStatus || "").toLowerCase();
      const status: ConferenceRecord["status"] = s.includes("duyệt")
        ? "approved"
        : s.includes("đang")
        ? "processing"
        : "pending";
      const record: RemoteConferenceRecord = {
        stt: formatStt(idx),
        _remoteId: String(dto.conferenceId),
        conference: dto.conferenceName || "",
        deadline: fromIsoDate(dto.submissionDeadline),
        eventDates: [fromIsoDate(dto.startDate), fromIsoDate(dto.endDate)].filter(Boolean).join(" - "),
        location: dto.location || "",
        field: dto.field || "",
        status,
        statusText: dto.resolutionStatus || "Chờ giải quyết",
      };
      if (dto.notes) record.notes = dto.notes;
      return record;
    });
  },
  create: async (item) => {
    const parts = (item.eventDates || "").split("-").map((s) => s.trim());
    const dto = await apiRequest<any>("/conferences", {
      method: "POST",
      body: JSON.stringify({
        conferenceName: item.conference,
        submissionDeadline: toIsoDate(item.deadline),
        startDate: toIsoDate(parts[0]),
        endDate: toIsoDate(parts[1] || parts[0]),
        location: item.location,
        field: item.field,
        resolutionStatus: item.statusText || "Chờ giải quyết",
        notes: item.notes || "",
      }),
    });
    return { ...item, _remoteId: String(dto.conferenceId) };
  },
  update: async (remoteId, item) => {
    const parts = (item.eventDates || "").split("-").map((s) => s.trim());
    await apiRequest<any>(`/conferences/${remoteId}`, {
      method: "PUT",
      body: JSON.stringify({
        conferenceName: item.conference,
        submissionDeadline: toIsoDate(item.deadline),
        startDate: toIsoDate(parts[0]),
        endDate: toIsoDate(parts[1] || parts[0]),
        location: item.location,
        field: item.field,
        resolutionStatus: item.statusText || "Chờ giải quyết",
        notes: item.notes || "",
      }),
    });
    return { ...item, _remoteId: remoteId };
  },
  remove: async (remoteId) => {
    await apiRequest<void>(`/conferences/${remoteId}`, { method: "DELETE" });
  },
};

// ============================================================================
// 11. THÔNG BÁO (NOTIFICATIONS)
// ============================================================================
export const notificationsApi = {
  list: async (): Promise<NotificationItem[]> => {
    const res = await apiRequest<any>("/notifications?size=50");
    const rows = Array.isArray(res?.notifications)
      ? res.notifications
      : extractPageContent<any>(res);
    return rows.map((dto: any) => ({
      id: String(dto.id),
      title: dto.title || "",
      content: dto.content || "",
      time: dto.createdAt ? fromIsoDate(String(dto.createdAt)) : "Vừa xong",
      category: (["NCKH", "Báo cáo", "Hội thảo", "Đào tạo"].includes(dto.category)
        ? dto.category
        : "NCKH") as NotificationItem["category"],
      read: Boolean(dto.read),
    }));
  },
  markRead: (id: string) =>
    apiRequest<void>(`/notifications/${id}/read`, { method: "PATCH" }),
  markAllRead: () =>
    apiRequest<void>("/notifications/read-all", { method: "PATCH" }),
};

export const userPermissionsApi = {
  save: (userId: string, role: string, modules: Record<string, { create: boolean; edit: boolean; delete: boolean }>) =>
    apiRequest<any>(`/users/${userId}/permissions`, {
      method: "PUT",
      body: JSON.stringify({ role, modules }),
    }),
};
