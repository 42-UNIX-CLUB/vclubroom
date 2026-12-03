import { useQuery } from "@tanstack/react-query";
import { api } from "@/shared/api/client";
import type { components } from "@/shared/api/schema";

export type MyClub = components["schemas"]["MyClubMembership"];

/** Clubs I belong to (active ones only), for the member Home. */
export function useMyClubs() {
  return useQuery({
    queryKey: ["me", "memberships"],
    queryFn: async () => ((await api.GET("/api/me/memberships")).data ?? []) as MyClub[],
    select: (clubs) => clubs.filter((club) => club.status === "ACTIVE"),
  });
}
