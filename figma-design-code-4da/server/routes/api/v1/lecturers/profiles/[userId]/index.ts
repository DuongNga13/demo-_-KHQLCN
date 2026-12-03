import {
  defineEventHandler,
  getMethod,
  getRouterParam,
  readBody,
  setResponseStatus,
} from "h3";
import { ApiException, withProblemHandler } from "../../../../../../common/api-error";
import { requireAuthenticatedRequest } from "../../../../../../security/request-guard";
import {
  deleteModuleRecord,
  updateModuleRecord,
} from "../../../../../../services/module-crud.service";
import { findRecord } from "../../../../../../services/resource-alias.service";

export default defineEventHandler((event) =>
  withProblemHandler(event, async () => {
    const actor = await requireAuthenticatedRequest(event);
    const userId = getRouterParam(event, "userId") || "";
    const method = getMethod(event).toUpperCase();

    if (method === "GET") {
      return {
        item: await findRecord(
          actor,
          "lecturer-info",
          userId,
          (row) => row.ownerUserId === userId,
        ),
      };
    }

    if (method === "PUT" || method === "PATCH") {
      const body = ((await readBody(event).catch(() => ({}))) || {}) as Record<string, any>;
      const record = await findRecord(
        actor,
        "lecturer-info",
        userId,
        (row) => row.ownerUserId === userId,
      );
      const item = await updateModuleRecord(
        actor,
        "lecturer-info",
        String(record.id ?? record.stt ?? userId),
        body,
      );
      return { item };
    }

    if (method === "DELETE") {
      const record = await findRecord(
        actor,
        "lecturer-info",
        userId,
        (row) => row.ownerUserId === userId,
      );
      await deleteModuleRecord(
        actor,
        "lecturer-info",
        String(record.id ?? record.stt ?? userId),
      );
      setResponseStatus(event, 204);
      return null;
    }

    throw new ApiException(405, "METHOD_NOT_ALLOWED", `Method ${method} is not supported.`);
  }),
);
