import { throwResourceNotFound } from "../common/api-error";
import type { ModuleKey } from "../common/api-paths";
import type { Actor } from "../security/session";
import { listModuleRecords } from "./module-crud.service";

export type AliasModuleKey = Exclude<ModuleKey, "accounts">;

const RECORD_LOOKUP_LIMIT = 500;

/** `projects` gộp 2 tab FE: NCKH Sinh viên và Đề tài Giảng viên. */
export function projectModuleKey(raw: unknown): AliasModuleKey {
  const value = String(raw ?? "").toLowerCase();
  if (
    value.includes("sinh viên") ||
    value.includes("sinh vien") ||
    value.includes("sinh") ||
    value.includes("student")
  ) {
    return "student-research";
  }
  return "lecturer-topics";
}

/** `guidance` gộp 2 tab FE: Hướng dẫn Đại học và Hướng dẫn Cao học. */
export function guidanceModuleKey(raw: unknown): AliasModuleKey {
  const value = String(raw ?? "").toLowerCase();
  if (
    value.includes("đại học") ||
    value.includes("dai hoc") ||
    value.includes("đại") ||
    value.includes("bachelor")
  ) {
    return "bachelor-guide";
  }
  return "master-guide";
}

export function queryString(
  query: Record<string, unknown>,
  key: string,
): string {
  const raw = query[key];
  return Array.isArray(raw) ? String(raw[0] ?? "") : String(raw ?? "");
}

export async function findRecord(
  actor: Actor,
  moduleKey: AliasModuleKey,
  id: string,
  matcher?: (row: Record<string, any>) => boolean,
): Promise<Record<string, any>> {
  const page = await listModuleRecords(actor, moduleKey, {
    limit: RECORD_LOOKUP_LIMIT,
  });
  const found = page.items.find(
    (row) => (matcher ? matcher(row) : false) || row.id === id || row.stt === id,
  );
  if (!found) {
    throwResourceNotFound(actor.role, "Record");
  }
  return found;
}

export async function resolveProjectRecord(
  actor: Actor,
  id: string,
  typeRaw: unknown,
): Promise<{ moduleKey: AliasModuleKey; record: Record<string, any> }> {
  const preferred = projectModuleKey(typeRaw);
  const fallback: AliasModuleKey =
    preferred === "student-research" ? "lecturer-topics" : "student-research";

  for (const moduleKey of [preferred, fallback]) {
    const page = await listModuleRecords(actor, moduleKey, {
      limit: RECORD_LOOKUP_LIMIT,
    });
    const record = page.items.find((row) => row.id === id || row.stt === id);
    if (record) return { moduleKey, record };
  }
  throwResourceNotFound(actor.role, "Record");
}

export async function resolveGuidanceRecord(
  actor: Actor,
  id: string,
  typeRaw: unknown,
): Promise<{ moduleKey: AliasModuleKey; record: Record<string, any> }> {
  const preferred = guidanceModuleKey(typeRaw);
  const fallback: AliasModuleKey =
    preferred === "bachelor-guide" ? "master-guide" : "bachelor-guide";

  for (const moduleKey of [preferred, fallback]) {
    const page = await listModuleRecords(actor, moduleKey, {
      limit: RECORD_LOOKUP_LIMIT,
    });
    const record = page.items.find((row) => row.id === id || row.stt === id);
    if (record) return { moduleKey, record };
  }
  throwResourceNotFound(actor.role, "Record");
}
