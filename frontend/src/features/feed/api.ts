import { useInfiniteQuery, useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api } from "@/shared/api/client";
import type { components } from "@/shared/api/schema";

export type FeedItem = components["schemas"]["FeedItem"];
export type FeedPage = components["schemas"]["FeedPage"];
export type ActivitySharing = components["schemas"]["ActivitySharing"];

const feedKeys = {
  feed: ["feed"] as const,
  sharing: ["feed", "sharing"] as const,
};

/** My feed (E30-S02), newest first, 30 at a time; each page asks for what came before the last. */
export function useFeed() {
  return useInfiniteQuery({
    queryKey: feedKeys.feed,
    initialPageParam: undefined as string | undefined,
    queryFn: async ({ pageParam }) =>
      (await api.GET("/api/me/feed", { params: { query: pageParam ? { before: pageParam } : {} } })).data as FeedPage,
    getNextPageParam: (last) => last?.nextBefore ?? undefined,
  });
}

/** "Share my activity with friends" (E30-S01), on unless I turn it off. */
export function useActivitySharing() {
  return useQuery({
    queryKey: feedKeys.sharing,
    queryFn: async () => (await api.GET("/api/me/activity-sharing")).data as ActivitySharing,
  });
}

export function useSaveActivitySharing() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: async (shareWithFriends: boolean) =>
      (await api.PUT("/api/me/activity-sharing", { body: { shareWithFriends } })).data as ActivitySharing,
    onSuccess: (data) => queryClient.setQueryData(feedKeys.sharing, data),
  });
}
