import {
  defineEventHandler,
  getMethod,
  getRouterParam,
  readBody,
} from "h3";
import { ApiException, withProblemHandler } from "../../../../../common/api-error";
import { requireAuthenticatedRequest } from "../../../../../security/request-guard";
import { updateAccount } from "../../../../../services/account.service";

export default defineEventHandler((event) =>
  withProblemHandler(event, async () => {
    const actor = await requireAuthenticatedRequest(event);
    if (getMethod(event).toUpperCase() !== "PATCH") {
      throw new ApiException(405, "METHOD_NOT_ALLOWED", "Only PATCH is supported.");
    }

    const id = getRouterParam(event, "id") || "";
    const body = ((await readBody(event).catch(() => ({}))) || {}) as {
      status?: string;
    };
    const status = body.status === "locked" ? "locked" : "active";
    return { item: await updateAccount(actor, id, { status }) };
  }),
);
