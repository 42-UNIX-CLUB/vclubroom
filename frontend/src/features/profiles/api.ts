import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api } from "@/shared/api/client";
import type { components } from "@/shared/api/schema";

export type Profile = components["schemas"]["Profile"];

const profileKeys = { byLogin: (login: string) => ["profile", login.toLowerCase()] as const };

/** Someone's profile (E24-S01): who they are, and the clubs I share with them or that they own. */
export function useProfile(login: string) {
  return useQuery({
    queryKey: profileKeys.byLogin(login),
    queryFn: async () => (await api.GET("/api/users/by-login/{login}/profile", { params: { path: { login } } })).data as Profile,
    enabled: !!login,
    retry: false,
  });
}

export function useChangeBio(login: string) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: async (bio: string) => {
      await api.PUT("/api/me/profile", { body: { bio } });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: profileKeys.byLogin(login) }),
  });
}

export type BlockedPerson = components["schemas"]["BlockedPerson"];
const blockKeys = { mine: ["me", "blocks"] as const };

/** The people I blocked (E25-S01): their content is collapsed for me, and they can't reach me directly. */
export function useBlocks(enabled = true) {
  return useQuery({
    queryKey: blockKeys.mine,
    queryFn: async () => (await api.GET("/api/me/blocks")).data ?? [],
    enabled,
    staleTime: 5 * 60_000,
  });
}

/** The ids of the people I blocked, for collapsing what they wrote. */
export function useBlockedIds(): Set<string> {
  const { data } = useBlocks();
  const list = Array.isArray(data) ? data : [];              // anything else (a failed or odd answer): no one
  return new Set(list.map((b) => b.person?.id ?? "").filter(Boolean));
}

export function useBlock() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: async ({ userId, block }: { userId: string; block: boolean }) => {
      if (block) await api.PUT("/api/me/blocks/{userId}", { params: { path: { userId } } });
      else await api.DELETE("/api/me/blocks/{userId}", { params: { path: { userId } } });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: blockKeys.mine }),
  });
}
