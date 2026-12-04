import { useQuery } from "@tanstack/react-query";
import { statisticsApi, type OverviewFilterParams } from "@/api/statistics.api";
import { queryKeys } from "@/lib/api";

export function useOverviewStats(enabled = true, filters: OverviewFilterParams = {}) {
  return useQuery({
    queryKey: [...queryKeys.overviewStats, filters.academicYear ?? "", filters.unit ?? "all"],
    queryFn: () => statisticsApi.overview(filters),
    enabled,
    staleTime: 30_000,
  });
}
