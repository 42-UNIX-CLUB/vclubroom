import { PageHeader } from "@/shared/ui/PageHeader";
import { useAdminReports } from "./api";
import { ReportQueue } from "./ReportQueue";

/** Admin › Reports (E25-S02): reports about people. */
export function AdminReportsPage() {
  const { data, isPending } = useAdminReports();
  return (
    <>
      <PageHeader title="Reports" description="Reports about people. Reports about content in a club go to its moderators." />
      <ReportQueue reports={data} isPending={isPending} />
    </>
  );
}
