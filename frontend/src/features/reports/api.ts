import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api } from "@/shared/api/client";
import type { components } from "@/shared/api/schema";

export type Report = components["schemas"]["ReportView"];
export type ReportTarget = "POST" | "COMMENT" | "MESSAGE" | "USER" | "DIRECT_MESSAGE";
export type ReportReason = "SPAM" | "HARASSMENT" | "INAPPROPRIATE" | "OTHER";

const keys = { club: (clubId: string) => ["reports", "club", clubId] as const, admin: ["reports", "admin"] as const };

/** E25-S02: anyone signed in reports a post, comment, chat message or person. */
export function useFileReport() {
  return useMutation({
    mutationFn: async (body: { targetType: ReportTarget; targetId: string; reason: ReportReason; details?: string }) =>
      (await api.POST("/api/reports", { body })).data,
  });
}

export function useClubReports(clubId: string) {
  return useQuery({
    queryKey: keys.club(clubId),
    queryFn: async () => (await api.GET("/api/clubs/{clubId}/reports", { params: { path: { clubId } } })).data ?? [],
    enabled: !!clubId,
  });
}

export function useAdminReports() {
  return useQuery({ queryKey: keys.admin, queryFn: async () => (await api.GET("/api/admin/reports")).data ?? [] });
}

/** Dismiss (nothing to do) or mark handled; the reporter is told it was handled, never how. */
export function useDecideReport() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: async ({ reportId, handled }: { reportId: string; handled: boolean }) => {
      if (handled) await api.POST("/api/reports/{reportId}/handled", { params: { path: { reportId } } });
      else await api.POST("/api/reports/{reportId}/dismiss", { params: { path: { reportId } } });
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ["reports"] }),
  });
}
