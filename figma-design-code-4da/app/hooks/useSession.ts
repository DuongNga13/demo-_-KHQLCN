import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { authApi } from "@/api/auth.api";
import { queryKeys } from "@/lib/api";
import type {
  EffectivePermissionsResponse,
  ModulePermission,
  PermissionModuleKey,
  Role,
  User,
} from "@/types";

const FALLBACK_PERM: ModulePermission = {
  create: false,
  edit: false,
  delete: false,
  approve: false,
};

export function useSession() {
  const qc = useQueryClient();

  const meQuery = useQuery({
    queryKey: queryKeys.session,
    queryFn: async () => {
      try {
        const res = await authApi.me();
        return res.user;
      } catch {
        return null;
      }
    },
    retry: false,
    staleTime: 60_000,
  });

  const user = meQuery.data ?? null;

  const permsQuery = useQuery({
    queryKey: queryKeys.myPermissions,
    queryFn: () => authApi.myEffectivePermissions(),
    enabled: Boolean(user),
    staleTime: 60_000,
  });

  const setSessionUser = async (nextUser: User | null) => {
    qc.setQueryData(queryKeys.session, nextUser);
    if (nextUser) {
      await qc.invalidateQueries({ queryKey: queryKeys.myPermissions });
    } else {
      qc.removeQueries({ queryKey: queryKeys.myPermissions });
    }
  };

  const logoutMutation = useMutation({
    mutationFn: () => authApi.logout(),
    onSettled: () => {
      qc.clear();
      qc.setQueryData(queryKeys.session, null);
    },
  });

  const updateProfileMutation = useMutation({
    mutationFn: (patch: Partial<Pick<User, "fullName" | "email" | "phone" | "department">>) =>
      authApi.updateMyProfile(patch),
    onSuccess: (res) => {
      qc.setQueryData(queryKeys.session, res.user);
      qc.invalidateQueries({ queryKey: ["accounts"] });
    },
  });

  const effectivePerms: EffectivePermissionsResponse | undefined = permsQuery.data;

  const perm = (moduleKey: PermissionModuleKey): ModulePermission => {
    if (user?.role === "admin") {
      return { create: true, edit: true, delete: true, approve: true, scope: "GLOBAL" };
    }
    // SRS: tài khoản & phân quyền chỉ dành cho Admin.
    if (moduleKey === "accounts") {
      return FALLBACK_PERM;
    }
    // SRS: Sinh viên chỉ được xem (read-only) các phân hệ đào tạo, công bố, hướng dẫn và đề tài giảng viên.
    if (
      user?.role === "student" &&
      (moduleKey === "overview" ||
        moduleKey === "courses" ||
        moduleKey === "publications" ||
        moduleKey === "master-guide" ||
        moduleKey === "bachelor-guide" ||
        moduleKey === "lecturer-topics" ||
        moduleKey === "conference")
    ) {
      return FALLBACK_PERM;
    }
    return effectivePerms?.modules?.[moduleKey] ?? FALLBACK_PERM;
  };

  const refreshSession = async () => {
    await qc.invalidateQueries({ queryKey: queryKeys.session });
    await qc.invalidateQueries({ queryKey: queryKeys.myPermissions });
  };

  return {
    user,
    isLoading: meQuery.isLoading,
    effectiveRole: (effectivePerms?.effectiveRole ?? user?.role ?? "student") as Role,
    perm,
    setSessionUser,
    refreshSession,
    logout: () => logoutMutation.mutateAsync(),
    updateProfile: (patch: Partial<Pick<User, "fullName" | "email" | "phone" | "department">>) =>
      updateProfileMutation.mutateAsync(patch),
  };
}
