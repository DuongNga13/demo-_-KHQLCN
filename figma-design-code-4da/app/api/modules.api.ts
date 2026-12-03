import { api, API_ROUTES, cleanParams } from "@/lib/api";
import type { PageEnvelope, PermissionModuleKey } from "@/types";

export type AcademicModuleKey = Exclude<PermissionModuleKey, "accounts">;

type HttpMethod = "PUT" | "PATCH";

interface ResourceSpec {
  /** Đường dẫn collection SRS (`/courses`, `/publications`, ...). */
  collection: string;
  /** Đường dẫn item SRS. */
  item: (id: string) => string;
  /** SRS dùng PUT cho cập nhật; các module cũ dùng PATCH. */
  updateMethod: HttpMethod;
  /** Một số endpoint SRS gộp 2 tab qua query/body type. */
  typeParam?: { key: string; value: string };
}

/**
 * Ánh xạ moduleKey của FE sang endpoint REST thật trong SRS V3.0.
 * Các module chưa có endpoint riêng (vd. `phd`) giữ đường dẫn `/modules/:moduleKey`.
 */
const RESOURCE_SPECS: Partial<Record<AcademicModuleKey, ResourceSpec>> = {
  overview: {
    collection: API_ROUTES.dashboard.tasks,
    item: API_ROUTES.dashboard.task,
    updateMethod: "PUT",
  },
  courses: {
    collection: API_ROUTES.resources.courses,
    item: API_ROUTES.resources.course,
    updateMethod: "PUT",
  },
  publications: {
    collection: API_ROUTES.resources.publications,
    item: API_ROUTES.resources.publication,
    updateMethod: "PUT",
  },
  conference: {
    collection: API_ROUTES.resources.conferences,
    item: API_ROUTES.resources.conference,
    updateMethod: "PUT",
  },
  "lecturer-info": {
    collection: API_ROUTES.resources.lecturerProfiles,
    item: API_ROUTES.resources.lecturerProfile,
    updateMethod: "PUT",
  },
  "student-research": {
    collection: API_ROUTES.resources.projects,
    item: API_ROUTES.resources.project,
    updateMethod: "PUT",
    typeParam: { key: "projectType", value: "NCKH Sinh viên" },
  },
  "lecturer-topics": {
    collection: API_ROUTES.resources.projects,
    item: API_ROUTES.resources.project,
    updateMethod: "PUT",
    typeParam: { key: "projectType", value: "Đề tài cấp Trường/Cơ sở" },
  },
  "master-guide": {
    collection: API_ROUTES.resources.guidance,
    item: API_ROUTES.resources.guidanceItem,
    updateMethod: "PUT",
    typeParam: { key: "guidanceType", value: "Hướng dẫn Cao học" },
  },
  "bachelor-guide": {
    collection: API_ROUTES.resources.guidance,
    item: API_ROUTES.resources.guidanceItem,
    updateMethod: "PUT",
    typeParam: { key: "guidanceType", value: "Hướng dẫn Đại học" },
  },
};

function specFor(moduleKey: AcademicModuleKey): ResourceSpec | undefined {
  return RESOURCE_SPECS[moduleKey];
}

function withTypeQuery(
  spec: ResourceSpec,
  params: { search?: string; filter?: string; offset?: number; limit?: number },
): string {
  const qs = cleanParams({
    ...params,
    ...(spec.typeParam ? { [spec.typeParam.key]: spec.typeParam.value } : {}),
  });
  return qs ? `${spec.collection}?${qs}` : spec.collection;
}

export const modulesApi = {
  list: <T>(
    moduleKey: AcademicModuleKey,
    params: { search?: string; filter?: string; offset?: number; limit?: number } = {},
  ) => {
    const spec = specFor(moduleKey);
    if (spec) {
      return api<PageEnvelope<T>>(withTypeQuery(spec, params));
    }
    const qs = cleanParams(params);
    const path = `${API_ROUTES.modules.collection(moduleKey)}${qs ? `?${qs}` : ""}`;
    return api<PageEnvelope<T>>(path);
  },
  create: <T>(moduleKey: AcademicModuleKey, payload: Record<string, unknown>) => {
    const spec = specFor(moduleKey);
    if (spec) {
      const body = spec.typeParam
        ? { ...payload, [spec.typeParam.key]: spec.typeParam.value }
        : payload;
      return api<{ item: T }>(spec.collection, {
        method: "POST",
        body: JSON.stringify(body),
      });
    }
    return api<{ item: T }>(API_ROUTES.modules.collection(moduleKey), {
      method: "POST",
      body: JSON.stringify(payload),
    });
  },
  update: <T>(
    moduleKey: AcademicModuleKey,
    id: string,
    patch: Record<string, unknown>,
  ) => {
    const spec = specFor(moduleKey);
    if (spec) {
      return api<{ item: T }>(spec.item(id), {
        method: spec.updateMethod,
        body: JSON.stringify(patch),
      });
    }
    return api<{ item: T }>(API_ROUTES.modules.item(moduleKey, id), {
      method: "PATCH",
      body: JSON.stringify(patch),
    });
  },
  remove: (moduleKey: AcademicModuleKey, id: string) => {
    const spec = specFor(moduleKey);
    if (spec) {
      return api<void>(spec.item(id), { method: "DELETE" });
    }
    return api<void>(API_ROUTES.modules.item(moduleKey, id), { method: "DELETE" });
  },
  approve: <T>(moduleKey: AcademicModuleKey, id: string) =>
    api<{ item: T }>(API_ROUTES.modules.approve(moduleKey, id), { method: "POST" }),
  requestSupplement: <T>(
    moduleKey: AcademicModuleKey,
    id: string,
    note: string,
  ) =>
    api<{ item: T }>(API_ROUTES.modules.supplement(moduleKey, id), {
      method: "POST",
      body: JSON.stringify({ note }),
    }),
};
