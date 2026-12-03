import {
  defineEventHandler,
  getMethod,
  getQuery,
  readBody,
  setResponseStatus,
} from "h3";
import { ApiException, withProblemHandler } from "../../../../../common/api-error";
import { requireAuthenticatedRequest } from "../../../../../security/request-guard";
import {
  createModuleRecord,
  listModuleRecords,
} from "../../../../../services/module-crud.service";

export default defineEventHandler((event) =>
  withProblemHandler(event, async () => {
    const actor = await requireAuthenticatedRequest(event);
    const method = getMethod(event).toUpperCase();

    if (method === "GET") {
      return listModuleRecords(actor, "lecturer-info", getQuery(event));
    }

    if (method === "POST") {
      const body = ((await readBody(event).catch(() => ({}))) || {}) as Record<string, any>;
      const item = await createModuleRecord(actor, "lecturer-info", body);
      setResponseStatus(event, 201);
      return { item };
    }

    throw new ApiException(405, "METHOD_NOT_ALLOWED", `Method ${method} is not supported.`);
  }),
);
