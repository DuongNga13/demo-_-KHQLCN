import { defineEventHandler, getMethod, readBody } from "h3";
import { withProblemHandler } from "../../../../common/api-error";
import { requireAuthenticatedRequest } from "../../../../security/request-guard";
import {
  updateOwnProfile,
  type ProfilePatchInput,
} from "../../../../services/profile.service";

export default defineEventHandler((event) =>
  withProblemHandler(event, async () => {
    const actor = await requireAuthenticatedRequest(event);
    const method = getMethod(event).toUpperCase();
    if (method !== "PUT" && method !== "PATCH") {
      return { statusCode: 405 };
    }
    const body = ((await readBody(event).catch(() => ({}))) || {}) as ProfilePatchInput;
    return updateOwnProfile(actor, body);
  }),
);
