import {
  defineEventHandler,
  getMethod,
  getQuery,
  readBody,
  setResponseStatus,
} from "h3";
import { ApiException, withProblemHandler } from "../../../../common/api-error";
import { parseOffsetLimit, toPageEnvelope } from "../../../../common/pagination";
import { requireAuthenticatedRequest } from "../../../../security/request-guard";
import {
  createAccount,
  listAccounts,
} from "../../../../services/account.service";

export default defineEventHandler((event) =>
  withProblemHandler(event, async () => {
    const actor = await requireAuthenticatedRequest(event);
    const method = getMethod(event).toUpperCase();
    const query = getQuery(event);

    if (method === "GET") {
      const search = String(query.search || "").trim().toLowerCase();
      const filter = String(query.filter || "all").trim();

      let items = await listAccounts(actor);
      if (filter && filter !== "all") {
        items = items.filter((a) => a.status === filter);
      }
      if (search) {
        items = items.filter(
          (a) =>
            a.unit.toLowerCase().includes(search) ||
            a.code.toLowerCase().includes(search) ||
            a.email.toLowerCase().includes(search) ||
            a.fullName.toLowerCase().includes(search),
        );
      }
      return toPageEnvelope(items, parseOffsetLimit(query, 100, 500));
    }

    if (method === "POST") {
      const body = ((await readBody(event).catch(() => ({}))) || {}) as Record<string, any>;
      const item = await createAccount(actor, {
        unit: String(body.unit ?? ""),
        code: String(body.code ?? ""),
        email: String(body.email ?? ""),
        fullName: body.fullName ? String(body.fullName) : undefined,
        role: String(body.role ?? "Sinh viên"),
        status: body.status ? String(body.status) : undefined,
      });
      setResponseStatus(event, 201);
      return { item };
    }

    throw new ApiException(405, "METHOD_NOT_ALLOWED", `Method ${method} is not supported.`);
  }),
);
