import type { AcademicModuleKey } from "./modules.api";
import {
  backendConferenceStatus,
  backendGuidanceStatus,
  backendProjectStatus,
  isoDate,
  num,
  type JsonRecord,
} from "./module-adapter-utils";

/** Bổ sung tên trường DTO của Backend bên cạnh tên trường FE. */
export function toModulePayload(
  moduleKey: AcademicModuleKey,
  values: JsonRecord,
): JsonRecord {
  const payload: JsonRecord = { ...values };
  const set = (key: string, value: unknown) => {
    if (value !== undefined && value !== null && value !== "") payload[key] = value;
  };

  if (moduleKey === "overview") {
    set("taskName", values.title);
    set("module", values.department);
    set("deadline", isoDate(values.deadline));
    return payload;
  }

  if (moduleKey === "courses") {
    set("courseCode", values.code);
    set("courseName", values.name);
    set("educationLevel", values.level);
    set("evaluationNotes", values.notes);
    return payload;
  }

  if (moduleKey === "publications") {
    set("authorCount", num(values.authorsCount));
    set("journalConferenceType", values.journalType);
    set("internationalStandardCode", values.issn);
    set("linkDoi", values.link);
    set("maxScore", num(values.maxScore));
    set("fundingSupport", values.fundingSupport);
    set("projectId", values.projectId);
    set("publishDate", isoDate(values.publishDate));
    return payload;
  }

  if (moduleKey === "student-research" || moduleKey === "lecturer-topics") {
    set("projectCode", values.code ?? values.topicCode);
    set("projectTitle", values.title ?? values.topicName);
    set("leadResearcherName", values.leader ?? values.supervisor);
    set("hostingUnit", values.unit);
    set("researchField", values.field);
    set("startDate", isoDate(values.startDate));
    set("endDate", isoDate(values.endDate));
    set("memberCount", num(values.membersCount));
    set("ranking", values.evaluation);
    set("projectStatus", backendProjectStatus(values.status));
    return payload;
  }

  if (moduleKey === "master-guide" || moduleKey === "bachelor-guide") {
    set("topicTitle", values.thesisName ?? values.capstoneName ?? values.topicTitle);
    set("progress", num(values.progressPercent ?? values.progress));
    set("deadline", isoDate(values.deadline ?? values.expectedEndDate));
    set("defenseDate", isoDate(values.defenseDate));
    set("startDate", isoDate(values.assignDate ?? values.startDate));
    set("score", num(values.score));
    set("evaluationNotes", values.evaluationNotes);
    set("advisorName", values.supervisor);
    set("researchStatus", backendGuidanceStatus(values.status));
    return payload;
  }

  if (moduleKey === "phd") {
    set("dissertationTitle", values.thesis);
    set("academicYearCohort", values.cohort);
    set("department", values.unit);
    set("trainingInstitution", values.institution);
    set("primaryAdvisor", values.supervisor);
    set("researchStatus", backendGuidanceStatus(values.status));
    return payload;
  }

  if (moduleKey === "conference") {
    set("conferenceName", values.conference);
    set("submissionDeadline", isoDate(values.deadline));
    set("startDate", isoDate(values.startDate));
    set("endDate", isoDate(values.endDate));
    set("researchField", values.field);
    set("conferenceStatus", backendConferenceStatus(values.status));
    return payload;
  }

  if (moduleKey === "lecturer-info") {
    set("academicTitle", values.title);
    set("lecturerRank", values.position);
    set("department", values.unit);
    set("researchField", values.expertise);
    set("englishCertificate", values.englishCert);
    set("itCertificate", values.itCert);
    set("leadBookCount", num(values.leadBooks));
    set("coBookCount", num(values.coBooks));
    set("phdAdviseeCount", num(values.phdAdvisees));
    set("bachelorAdviseeCount", num(values.bachelorAdvisees));
    set("leadProjectCount", num(values.projectsLed));
    return payload;
  }

  return payload;
}
