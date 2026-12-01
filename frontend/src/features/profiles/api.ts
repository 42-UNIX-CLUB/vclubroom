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
