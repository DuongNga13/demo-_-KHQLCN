import { trData } from "@/i18n/translations";
import type { ConferenceRecord, FacultyProfileRecord } from "@/types";
import { validateNonNegative } from "./module-validation";
import type { AcademicModuleDescriptor } from "./module-schema.types";

export const LECTURER_INFO_CONFIG: AcademicModuleDescriptor<FacultyProfileRecord> = {
  breadcrumbLabel: ({ t }) => t.nav.lecturerInfo,
  title: ({ t }) => t.lecturerInfo.listTitle,
  searchPlaceholder: ({ t }) => t.lecturerInfo.searchPlaceholder,
  searchPredicate: (f, q) =>
    f.fullName.toLowerCase().includes(q) ||
    f.title.toLowerCase().includes(q) ||
    f.englishCert.toLowerCase().includes(q),
  filterOptions: ({ t, lang }) => [
    { value: "all", label: `${t.lecturerInfo.colTitle}: ${t.crud.all}` },
    { value: "Phó giáo sư", label: trData("Phó giáo sư", lang) },
    { value: "Tiến sĩ", label: trData("Tiến sĩ", lang) },
  ],
  filterPredicate: (f, val) => f.title === val,
  columns: ({ t, lang }) => [
    { key: "stt", header: t.crud.stt, className: "table-col-stt", render: (f) => f.stt },
    { key: "fullName", header: t.lecturerInfo.colName, render: (f, sel) => <strong className={sel ? "vju-text-crimson" : undefined}>{trData(f.fullName, lang)}</strong> },
    { key: "email", header: t.lecturerInfo.colEmail, render: (f) => f.email || "—" },
    { key: "position", header: t.lecturerInfo.colPosition, render: (f) => trData(f.position, lang) || "—" },
    { key: "expertise", header: t.lecturerInfo.colExpertise, render: (f) => trData(f.expertise, lang) || "—" },
    { key: "englishCert", header: t.lecturerInfo.colEnglishCert, render: (f) => trData(f.englishCert, lang) },
    { key: "itCert", header: t.lecturerInfo.colItCert, render: (f) => trData(f.itCert, lang) },
    { key: "leadBooks", header: t.lecturerInfo.colLeadBooks, render: (f) => f.leadBooks },
    { key: "coBooks", header: t.lecturerInfo.colCoBooks, render: (f) => f.coBooks },
  ],
  detailTitle: (f, { t, lang }) => `${trData(f.fullName, lang)} - ${t.lecturerInfo.detailSuffix}`,
  detailFields: ({ t, lang }) => [
    { label: t.lecturerInfo.colName, value: (f) => trData(f.fullName, lang) },
    { label: t.lecturerInfo.colTitle, value: (f) => trData(f.title, lang) },
    { label: t.lecturerInfo.colEmail, value: (f) => f.email || "—" },
    { label: t.lecturerInfo.colPosition, value: (f) => trData(f.position, lang) || "—" },
    { label: t.lecturerInfo.colExpertise, value: (f) => trData(f.expertise, lang) || "—" },
    { label: t.lecturerInfo.colPhdAdvisees, value: (f) => f.phdAdvisees },
    { label: t.lecturerInfo.colBachelorAdvisees, value: (f) => f.bachelorAdvisees },
    { label: t.lecturerInfo.colProjectsLed, value: (f) => f.projectsLed },
    { label: t.lecturerInfo.colPassport, value: (f) => trData(f.passport, lang) },
  ],
  recordLabel: (f) => f.fullName,
  recordId: (f) => f.userId || f.lecturerCode || f.id || f.stt,
  modalTitleAdd: ({ t }) => `${t.crud.addTitlePrefix} ${t.lecturerInfo.modalTitle}`,
  modalTitleEdit: ({ t }) => `${t.crud.editTitlePrefix} ${t.lecturerInfo.modalTitle}`,
  modalTabs: ({ t }) => [
    { id: "t1", label: t.modalTabs.lecturerInfo[0] },
    { id: "t2", label: t.modalTabs.lecturerInfo[1] },
    { id: "t3", label: t.modalTabs.lecturerInfo[2] },
  ],
  initialAddValues: { title: "Tiến sĩ", leadBooks: 0, coBooks: 0, phdAdvisees: 0, bachelorAdvisees: 0, projectsLed: 0 },
  addFields: ({ t }) => [
    { name: "fullName", label: t.lecturerInfo.colName, tab: "t1", required: true },
    { name: "title", label: t.lecturerInfo.colTitle, tab: "t1", required: true },
    { name: "unit", label: t.lecturerInfo.colUnit, tab: "t1" },
    { name: "email", label: t.lecturerInfo.colEmail, tab: "t1" },
    { name: "position", label: t.lecturerInfo.colPosition, tab: "t1" },
    { name: "expertise", label: t.lecturerInfo.colExpertise, tab: "t1" },
    { name: "englishCert", label: t.lecturerInfo.colEnglishCert, tab: "t2" },
    { name: "itCert", label: t.lecturerInfo.colItCert, tab: "t2" },
    { name: "leadBooks", label: t.lecturerInfo.colLeadBooks, tab: "t2", type: "number" },
    { name: "coBooks", label: t.lecturerInfo.colCoBooks, tab: "t2", type: "number" },
    { name: "phdAdvisees", label: t.lecturerInfo.colPhdAdvisees, tab: "t3", type: "number" },
    { name: "bachelorAdvisees", label: t.lecturerInfo.colBachelorAdvisees, tab: "t3", type: "number" },
    { name: "projectsLed", label: t.lecturerInfo.colProjectsLed, tab: "t3", type: "number" },
    { name: "passport", label: t.lecturerInfo.colPassport, tab: "t3" },
  ],
  editFields: (ctx) => LECTURER_INFO_CONFIG.addFields(ctx),
  normalizePayload: (vals) => vals,
  validate: (vals, { t }) =>
    validateNonNegative(vals.leadBooks, t.validation.nonNegative) ||
    validateNonNegative(vals.coBooks, t.validation.nonNegative) ||
    validateNonNegative(vals.phdAdvisees, t.validation.nonNegative) ||
    validateNonNegative(vals.bachelorAdvisees, t.validation.nonNegative) ||
    validateNonNegative(vals.projectsLed, t.validation.nonNegative),
};

export const CONFERENCE_CONFIG: AcademicModuleDescriptor<ConferenceRecord> = {
  breadcrumbLabel: ({ t }) => t.nav.conference,
  title: ({ t }) => t.conference.listTitle,
  searchPlaceholder: ({ t }) => t.conference.searchPlaceholder,
  searchPredicate: (conf, q, { lang }) =>
    conf.conference.toLowerCase().includes(q) ||
    trData(conf.conference, lang).toLowerCase().includes(q) ||
    conf.location.toLowerCase().includes(q) ||
    conf.field.toLowerCase().includes(q),
  filterOptions: ({ t }) => [
    { value: "all", label: `${t.conference.colStatus}: ${t.crud.all}` },
    { value: "open", label: t.statuses.open },
    { value: "upcoming", label: t.statuses.upcoming },
    { value: "ended", label: t.statuses.ended },
  ],
  filterPredicate: (conf, f) => conf.status === f,
  columns: ({ t, lang }) => [
    { key: "stt", header: t.crud.stt, className: "table-col-stt", render: (conf) => conf.stt },
    {
      key: "conference",
      header: t.conference.colConference,
      render: (conf, sel) => <strong className={sel ? "vju-text-crimson" : undefined}>{trData(conf.conference, lang)}</strong>,
      csvValue: (conf) => trData(conf.conference, lang),
    },
    { key: "deadline", header: t.conference.colDeadline, render: (conf) => conf.deadline },
    { key: "eventDates", header: t.conference.colEventDates, render: (conf) => conf.eventDates },
    { key: "location", header: t.conference.colLocation, render: (conf) => trData(conf.location, lang), csvValue: (conf) => trData(conf.location, lang) },
    { key: "field", header: t.conference.colField, render: (conf) => trData(conf.field, lang), csvValue: (conf) => trData(conf.field, lang) },
    {
      key: "status",
      header: t.conference.colStatus,
      render: (conf) => (
        <span className={`badge-tag-status ${conf.status === "ended" ? "badge-tag-status--success" : conf.status === "upcoming" ? "badge-tag-status--info" : "badge-tag-status--warning"}`}>
          {t.statuses[conf.status]}
        </span>
      ),
      csvValue: (conf) => t.statuses[conf.status],
    },
    {
      key: "registrationStatus",
      header: t.conference.colRegistration,
      render: (conf) => {
        const registration = conf.registrationStatus ?? "open";
        return (
          <span
            className={`badge-tag-status ${
              registration === "registered"
                ? "badge-tag-status--success"
                : registration === "declined"
                  ? "badge-tag-status--danger"
                  : "badge-tag-status--info"
            }`}
          >
            {t.statuses[registration]}
          </span>
        );
      },
      csvValue: (conf) => t.statuses[conf.registrationStatus ?? "open"],
    },
  ],
  detailTitle: (conf, { lang }) => trData(conf.conference, lang),
  detailFields: ({ t, lang }) => [
    { label: t.conference.colConference, value: (conf) => trData(conf.conference, lang) },
    { label: t.conference.colOrganizer, value: (conf) => conf.organizer || "—" },
    { label: t.conference.colDeadline, value: (conf) => conf.deadline },
    { label: t.conference.colEventDates, value: (conf) => conf.eventDates },
    { label: t.conference.colLocation, value: (conf) => trData(conf.location, lang) },
    { label: t.conference.colField, value: (conf) => trData(conf.field, lang) },
    { label: t.conference.colStatus, value: (conf) => t.statuses[conf.status], highlight: true },
    { label: t.conference.colRegistration, value: (conf) => t.statuses[conf.registrationStatus ?? "open"] },
  ],
  recordLabel: (conf) => conf.conference,
  modalTitleAdd: ({ t }) => `${t.crud.addTitlePrefix} ${t.conference.modalTitle}`,
  modalTitleEdit: ({ t }) => `${t.crud.editTitlePrefix} ${t.conference.modalTitle}`,
  modalTabs: ({ t }) => [
    { id: "t1", label: t.modalTabs.conference[0] },
    { id: "t2", label: t.modalTabs.conference[1] },
    { id: "t3", label: t.modalTabs.conference[2] },
  ],
  initialAddValues: { status: "open" },
  addFields: ({ t }) => [
    { name: "conference", label: t.conference.colConference, tab: "t1", required: true },
    { name: "organizer", label: t.conference.colOrganizer, tab: "t1" },
    { name: "field", label: t.conference.colField, tab: "t1", required: true },
    { name: "deadline", label: t.conference.colDeadline, tab: "t2", type: "date", required: true, placeholder: "20/11/2025" },
    { name: "eventDates", label: t.conference.colEventDates, tab: "t2", type: "date", required: true, placeholder: "15-17/12/2025" },
    { name: "location", label: t.conference.colLocation, tab: "t2", required: true, placeholder: "Tokyo, Nhật Bản" },
    {
      name: "status",
      label: t.conference.colStatus,
      tab: "t3",
      type: "select",
      options: [
        { value: "open", label: t.statuses.open },
        { value: "upcoming", label: t.statuses.upcoming },
        { value: "ended", label: t.statuses.ended },
      ],
    },
  ],
  editFields: (ctx) => CONFERENCE_CONFIG.addFields(ctx),
  normalizePayload: (vals, { t }) => {
    const status = (vals.status as ConferenceRecord["status"]) || "open";
    return { ...vals, status, statusText: t.statuses[status] };
  },
};
