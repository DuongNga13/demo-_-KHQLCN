import { defineEventHandler, proxyRequest, getRequestURL } from "h3";

export default defineEventHandler(async (event) => {
  const url = getRequestURL(event);
  const target = `http://localhost:8080${url.pathname}${url.search}`;
  return proxyRequest(event, target);
});
