import { api, API_ROUTES, cleanParams } from "@/lib/api";
import type { OverviewStatistics } from "@/types";

export interface OverviewFilterParams {
  academicYear?: string;
  unit?: string;
}

export const statisticsApi = {
  overview: (filters: OverviewFilterParams = {}) => {
    const qs = cleanParams({
      academicYear: filters.academicYear,
      unit: filters.unit && filters.unit !== "all" ? filters.unit : undefined,
    });
    return api<OverviewStatistics>(
      `${API_ROUTES.dashboard.overview}${qs ? `?${qs}` : ""}`,
    );
  },
};
