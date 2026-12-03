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
import {
  deleteModuleRecord,
  updateModuleRecord,
} from "../../../../../services/module-crud.service";
import {
  queryString,
  resolveGuidanceRecord,
} from "../../../../../services/resource-alias.service";

export default defineEventHandler((event) =>
  withProblemHandler(event, async () => {
    const actor = await requireAuthenticatedRequest(event);
    const id = getRouterParam(event, "id") || "";
    const method = getMethod(event).toUpperCase();
    const query = getQuery(event);

    if (method === "GET") {
      const resolved = await resolveGuidanceRecord(
        actor,
        id,
        queryString(query, "guidanceType"),
      );
      return { item: resolved.record };
    }

    if (method === "PUT" || method === "PATCH") {
      const body = ((await readBody(event).catch(() => ({}))) || {}) as Record<string, any>;
      const resolved = await resolveGuidanceRecord(
        actor,
        id,
        body.guidanceType ?? queryString(query, "guidanceType"),
      );
      return {
        item: await updateModuleRecord(actor, resolved.moduleKey, id, body),
      };
    }

    if (method === "DELETE") {
      const resolved = await resolveGuidanceRecord(
        actor,
        id,
        queryString(query, "guidanceType"),
      );
      await deleteModuleRecord(actor, resolved.moduleKey, id);
      setResponseStatus(event, 204);
      return null;
    }

    throw new ApiException(405, "METHOD_NOT_ALLOWED", `Method ${method} is not supported.`);
  }),
);
