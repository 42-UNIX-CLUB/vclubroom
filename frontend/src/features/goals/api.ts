import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api } from "@/shared/api/client";
import type { components } from "@/shared/api/schema";

export type Goal = components["schemas"]["GoalView"];
export type GoalItem = components["schemas"]["GoalItemView"];
export type NewGoal = components["schemas"]["NewGoal"];

const keys = {
  all: ["goals"] as const,
  club: (clubId: string, archived: boolean) => ["goals", "club", clubId, archived] as const,
  one: (goalId: string) => ["goals", "one", goalId] as const,
};

function problem(error: unknown, fallback: string): Error {
  return new Error((error as { detail?: string } | undefined)?.detail ?? fallback);
}

/** A club's goals (E36-S01), the featured one first; members only (others get nothing). */
export function useClubGoals(clubId: string, archived = false) {
  return useQuery({
    queryKey: keys.club(clubId, archived),
    queryFn: async () => {
      const { data, error } = await api.GET("/api/clubs/{clubId}/goals", { params: { path: { clubId }, query: { archived } } });
      if (error) throw problem(error, "Couldn't load the goals.");
      return data ?? [];
    },
    enabled: !!clubId,
    retry: false,
  });
}

export function useGoal(goalId: string) {
  return useQuery({
    queryKey: keys.one(goalId),
    queryFn: async () => {
      const { data, error } = await api.GET("/api/goals/{goalId}", { params: { path: { goalId } } });
      if (error) throw problem(error, "This goal doesn't exist any more.");
      return data as Goal;
    },
    retry: false,
  });
}

/** Every goal action answers the goal; afterwards lists and pages refresh. */
function useGoalAction<T>(run: (input: T) => Promise<{ data?: unknown; error?: unknown }>, fallback: string) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: async (input: T) => {
      const { data, error } = await run(input);
      if (error) throw problem(error, fallback);
      return data as Goal | undefined;
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: keys.all }),
  });
}

export function useCreateGoal(clubId: string) {
  return useGoalAction((goal: NewGoal) => api.POST("/api/clubs/{clubId}/goals", { params: { path: { clubId } }, body: goal }),
    "Couldn't create the goal.");
}

export function useChangeGoal(goalId: string) {
  return useGoalAction((change: components["schemas"]["GoalChange"]) =>
    api.PATCH("/api/goals/{goalId}", { params: { path: { goalId } }, body: change }), "Couldn't change the goal.");
}

export function useDeleteGoal(goalId: string) {
  return useGoalAction(() => api.DELETE("/api/goals/{goalId}", { params: { path: { goalId } } }), "Couldn't delete the goal.");
}

export function useJoinGoal(goalId: string) {
  return useGoalAction((join: boolean) => join
    ? api.PUT("/api/goals/{goalId}/join", { params: { path: { goalId } } })
    : api.DELETE("/api/goals/{goalId}/join", { params: { path: { goalId } } }), "Couldn't change that.");
}

export function useTickItem() {
  return useGoalAction(({ itemId, done }: { itemId: string; done: boolean }) => done
    ? api.PUT("/api/goal-items/{itemId}/done", { params: { path: { itemId } } })
    : api.DELETE("/api/goal-items/{itemId}/done", { params: { path: { itemId } } }), "Couldn't tick that.");
}

/** The first item I haven't finished: what a one-tap "I'm done" ticks. */
export function nextItem(goal?: Goal): GoalItem | undefined {
  return goal?.items?.find((item) => !item.doneByMe);
}
