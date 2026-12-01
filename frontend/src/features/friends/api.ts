import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api } from "@/shared/api/client";
import type { components } from "@/shared/api/schema";

export type Friendship = components["schemas"]["FriendshipView"];
export type FriendRequests = components["schemas"]["FriendRequestsView"];
export type Friend = components["schemas"]["FriendView"];

const friendKeys = {
  all: ["friends"] as const,
  list: ["friends", "list"] as const,
  requests: ["friends", "requests"] as const,
  with: (userId: string) => ["friends", "with", userId] as const,
};

/** Where I stand with someone (E26-S01): NONE, REQUESTED, RECEIVED or FRIENDS. */
export function useFriendship(userId: string | undefined, enabled = true) {
  return useQuery({
    queryKey: friendKeys.with(userId ?? ""),
    queryFn: async () => (await api.GET("/api/users/{userId}/friendship", { params: { path: { userId: userId ?? "" } } })).data as Friendship,
    enabled: enabled && !!userId,
  });
}

export function useFriends() {
  return useQuery({
    queryKey: friendKeys.list,
    queryFn: async () => (await api.GET("/api/me/friends")).data ?? [],
  });
}

export function useFriendRequests() {
  return useQuery({
    queryKey: friendKeys.requests,
    queryFn: async () => (await api.GET("/api/me/friend-requests")).data as FriendRequests,
  });
}

type Action =
  | { kind: "send"; userId: string }
  | { kind: "accept" | "decline" | "cancel"; requestId: string }
  | { kind: "unfriend"; userId: string };

/** Every friend action; afterwards each list and friendship is fetched again. */
export function useFriendAction() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: async (action: Action) => {
      switch (action.kind) {
        case "send":
          await api.POST("/api/me/friend-requests", { body: { userId: action.userId } });
          break;
        case "accept":
          await api.POST("/api/me/friend-requests/{requestId}/accept", { params: { path: { requestId: action.requestId } } });
          break;
        case "decline":
          await api.POST("/api/me/friend-requests/{requestId}/decline", { params: { path: { requestId: action.requestId } } });
          break;
        case "cancel":
          await api.DELETE("/api/me/friend-requests/{requestId}", { params: { path: { requestId: action.requestId } } });
          break;
        case "unfriend":
          await api.DELETE("/api/me/friends/{userId}", { params: { path: { userId: action.userId } } });
          break;
      }
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: friendKeys.all }),
  });
}
