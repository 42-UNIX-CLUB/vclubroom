import { PageHeader } from "@/shared/ui/PageHeader";
import { OpsCard } from "./OpsCard";

/** /admin/health (E34-S06): the platform's health report (E15-S04), out of the approvals page. */
export function HealthPage() {
  return (
    <>
      <PageHeader title="Health" description="Background jobs, emails and the ticket tracker." />
      <OpsCard />
    </>
  );
}
