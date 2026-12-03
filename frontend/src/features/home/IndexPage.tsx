import { useMe } from "@/features/auth";
import { LandingPage } from "@/features/discovery";
import { FullPageSpinner } from "@/shared/ui/FullPageSpinner";
import { HomePage } from "./HomePage";

/** `/`: members get their Home (U-07), visitors the landing page. */
export function IndexPage() {
  const { data: me, isPending } = useMe();
  if (isPending) return <FullPageSpinner />;
  return me ? <HomePage /> : <LandingPage />;
}
