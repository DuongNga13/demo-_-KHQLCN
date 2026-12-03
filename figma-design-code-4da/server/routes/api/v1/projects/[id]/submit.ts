import {
  defineEventHandler,
  getMethod,
  getQuery,
  getRouterParam,
  readBody,
  setResponseStatus,
} from "h3";
import { ApiException, withProblemHandler } from "../../../../../common/api-error";
import { requireAuthenticatedRequest } from "../../../../../security/request-guard";
import { updateModuleRecord } from "../../../../../services/module-crud.service";
import {
  queryString,
  resolveProjectRecord,
} from "../../../../../services/resource-alias.service";

export default defineEventHandler((event) =>
  withProblemHandler(event, async () => {
    const actor = await requireAuthenticatedRequest(event);
    if (getMethod(event).toUpperCase() !== "POST") {
      throw new ApiException(405, "METHOD_NOT_ALLOWED", "Only POST is supported.");
    }

    const id = getRouterParam(event, "id") || "";
    const body = ((await readBody(event).catch(() => ({}))) || {}) as Record<string, any>;
    const resolved = await resolveProjectRecord(
      actor,
      id,
      body.projectType ?? queryString(getQuery(event), "projectType"),
    );

    const item = await updateModuleRecord(actor, resolved.moduleKey, id, {
      approvalStatus: "pending",
      statusText: "Đã nộp",
    });
    setResponseStatus(event, 200);
    return { item };
  }),
);
