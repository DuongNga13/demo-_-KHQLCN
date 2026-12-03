import {
  defineEventHandler,
  getMethod,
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
import { findRecord } from "../../../../../services/resource-alias.service";

export default defineEventHandler((event) =>
  withProblemHandler(event, async () => {
    const actor = await requireAuthenticatedRequest(event);
    const code = getRouterParam(event, "code") || "";
    const method = getMethod(event).toUpperCase();

    if (method === "GET") {
      return {
        item: await findRecord(actor, "courses", code, (row) => row.code === code),
      };
    }

    if (method === "PUT" || method === "PATCH") {
      const body = ((await readBody(event).catch(() => ({}))) || {}) as Record<string, any>;
      return { item: await updateModuleRecord(actor, "courses", code, body) };
    }

    if (method === "DELETE") {
      await deleteModuleRecord(actor, "courses", code);
      setResponseStatus(event, 204);
      return null;
    }

    throw new ApiException(405, "METHOD_NOT_ALLOWED", `Method ${method} is not supported.`);
  }),
);
