import {
  defineEventHandler,
  getMethod,
  getRouterParam,
  readBody,
  setResponseStatus,
} from "h3";
import {
  ApiException,
  throwResourceNotFound,
  withProblemHandler,
} from "../../../../../common/api-error";
import { requireAuthenticatedRequest } from "../../../../../security/request-guard";
import {
  deleteOrAnonymizeAccount,
  listAccounts,
  updateAccount,
} from "../../../../../services/account.service";

export default defineEventHandler((event) =>
  withProblemHandler(event, async () => {
    const actor = await requireAuthenticatedRequest(event);
    const id = getRouterParam(event, "id") || "";
    const method = getMethod(event).toUpperCase();

    if (method === "GET") {
      const accounts = await listAccounts(actor);
      const item = accounts.find((a) => a.id === id || a.stt === id);
      if (!item) throwResourceNotFound(actor.role, "Account");
      return { item };
    }

    if (method === "PUT" || method === "PATCH") {
      const body = ((await readBody(event).catch(() => ({}))) || {}) as Record<string, any>;
      return { item: await updateAccount(actor, id, body) };
    }

    if (method === "DELETE") {
      await deleteOrAnonymizeAccount(actor, id);
      setResponseStatus(event, 204);
      return null;
    }

    throw new ApiException(405, "METHOD_NOT_ALLOWED", `Method ${method} is not supported.`);
  }),
);
