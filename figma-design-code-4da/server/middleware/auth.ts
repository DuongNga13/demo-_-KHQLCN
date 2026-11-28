import { runAuthGuard } from "@agent-native/core/server";
import { defineEventHandler, getRequestURL } from "h3";

export default defineEventHandler(async (event) => {
  const url = getRequestURL(event);
  if (url.pathname.startsWith("/api/v1") || url.pathname.startsWith("/api/auth")) {
    return;
  }
  return runAuthGuard(event);
});
