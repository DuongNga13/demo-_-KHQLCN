import { defineEventHandler, getMethod, getRouterParam, setResponseStatus } from "h3";
import { ApiException, withProblemHandler } from "../../../../common/api-error";
import { requireAuthenticatedRequest } from "../../../../security/request-guard";
import { deleteNotification } from "../../../../services/notification.service";

export default defineEventHandler((event) =>
  withProblemHandler(event, async () => {
    const actor = await requireAuthenticatedRequest(event);
    if (getMethod(event).toUpperCase() !== "DELETE") {
      throw new ApiException(405, "METHOD_NOT_ALLOWED", "Only DELETE is supported.");
    }

    const id = getRouterParam(event, "id") || "";
    await deleteNotification(actor, id);
    setResponseStatus(event, 204);
    return null;
  }),
);
