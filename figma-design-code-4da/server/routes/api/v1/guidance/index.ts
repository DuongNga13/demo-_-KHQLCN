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
  guidanceModuleKey,
  queryString,
} from "../../../../services/resource-alias.service";

export default defineEventHandler((event) =>
  withProblemHandler(event, async () => {
    const actor = await requireAuthenticatedRequest(event);
    const method = getMethod(event).toUpperCase();
    const query = getQuery(event);

    if (method === "GET") {
      const typeRaw = queryString(query, "guidanceType");
      if (typeRaw) {
        return listModuleRecords(actor, guidanceModuleKey(typeRaw), query);
      }

      const [bachelor, master] = await Promise.all([
        listModuleRecords(actor, "bachelor-guide", { ...query, limit: 500 }),
        listModuleRecords(actor, "master-guide", { ...query, limit: 500 }),
      ]);
      return toPageEnvelope(
        [...bachelor.items, ...master.items],
        parseOffsetLimit(query, 100, 500),
      );
    }

    if (method === "POST") {
      const body = ((await readBody(event).catch(() => ({}))) || {}) as Record<string, any>;
      const item = await createModuleRecord(actor, guidanceModuleKey(body.guidanceType), body);
      setResponseStatus(event, 201);
      return { item };
    }

    throw new ApiException(405, "METHOD_NOT_ALLOWED", `Method ${method} is not supported.`);
  }),
);
