import {
  defineEventHandler,
  getMethod,
  getRouterParam,
  readBody,
} from "h3";
import { getDb, schema } from "../../../../../db";
import {
  ApiException,
  throwResourceNotFound,
  withProblemHandler,
} from "../../../../../common/api-error";
import type { RoleKey } from "../../../../../common/api-paths";
import {
  getEffectivePermissions,
  requirePermission,
  type EffectivePermissionMap,
} from "../../../../../security/rbac";
import { requireAuthenticatedRequest } from "../../../../../security/request-guard";
import { saveUserPermissions } from "../../../../../services/account.service";

export default defineEventHandler((event) =>
  withProblemHandler(event, async () => {
    const actor = await requireAuthenticatedRequest(event);
    await requirePermission(actor, "accounts", "edit");
    const id = getRouterParam(event, "id") || "";
    const method = getMethod(event).toUpperCase();

    if (method === "GET") {
      const db = getDb();
      const all = await db.select().from(schema.users);
      const target = all.find((u) => u.id === id || u.stt === id);
      if (!target) throwResourceNotFound(actor.role, "Account");
      return getEffectivePermissions(target.id, target.role as RoleKey);
    }

    if (method === "PUT") {
      const body = ((await readBody(event).catch(() => ({}))) || {}) as {
        role: RoleKey;
        modules: EffectivePermissionMap;
      };
      return saveUserPermissions(actor, id, body);
    }

    throw new ApiException(405, "METHOD_NOT_ALLOWED", `Method ${method} is not supported.`);
  }),
);
