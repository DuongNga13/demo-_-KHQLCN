import {
  defineEventHandler,
  getMethod,
  getQuery,
  readBody,
  setResponseStatus,
} from "h3";
import { toPageEnvelope, parseOffsetLimit } from "../../../../common/pagination";
import { ApiException, withProblemHandler } from "../../../../common/api-error";
import { requireAuthenticatedRequest } from "../../../../security/request-guard";
import {
  createModuleRecord,
  listModuleRecords,
} from "../../../../services/module-crud.service";
import {
  projectModuleKey,
  queryString,
} from "../../../../services/resource-alias.service";

export default defineEventHandler((event) =>
  withProblemHandler(event, async () => {
    const actor = await requireAuthenticatedRequest(event);
    const method = getMethod(event).toUpperCase();
    const query = getQuery(event);

    if (method === "GET") {
      const typeRaw = queryString(query, "projectType");
      if (typeRaw) {
        return listModuleRecords(actor, projectModuleKey(typeRaw), query);
      }

      const [student, lecturer] = await Promise.all([
        listModuleRecords(actor, "student-research", { ...query, limit: 500 }),
        listModuleRecords(actor, "lecturer-topics", { ...query, limit: 500 }),
      ]);
      return toPageEnvelope(
        [...student.items, ...lecturer.items],
        parseOffsetLimit(query, 100, 500),
      );
    }

    if (method === "POST") {
      const body = ((await readBody(event).catch(() => ({}))) || {}) as Record<string, any>;
      const item = await createModuleRecord(actor, projectModuleKey(body.projectType), body);
      setResponseStatus(event, 201);
      return { item };
    }

    throw new ApiException(405, "METHOD_NOT_ALLOWED", `Method ${method} is not supported.`);
  }),
);
