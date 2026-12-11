import { useMemo } from "react";
import { createColumnHelper, tableFeatures, useTable } from "@tanstack/react-table";
import { PriorityBadge } from "../../../components/PriorityBadge";
import { SkeletonRows } from "../../../components/Skeleton";
import { useHistory } from "../hooks";
import { label, millisLabel, toQueue, waitLabel } from "../queue";
import type { TriageDecision } from "../types";

const features = tableFeatures({});
const helper = createColumnHelper<typeof features, TriageDecision>();
const columns = helper.columns([
  helper.accessor("priority", {
    header: "Priority",
    cell: (info) => <PriorityBadge priority={info.getValue()} text={info.row.original.priorityLabel} />,
  }),
  helper.accessor("patientName", { header: "Patient" }),
  helper.accessor("age", { header: "Age" }),
  helper.accessor("complaint", { header: "Complaint", cell: (info) => label(info.getValue()) }),
  helper.accessor("careArea", { header: "Care area", cell: (info) => label(info.getValue()) }),
  helper.accessor("maxWaitMinutes", { header: "Max wait", cell: (info) => waitLabel(info.getValue()) }),
  helper.accessor("alerts", {
    header: "Alerts",
    cell: (info) => info.getValue().map((a) => <span key={a} className="alert-chip">{label(a)}</span>),
  }),
  helper.accessor("engineMillis", { header: "Drools time", cell: (info) => millisLabel(info.getValue()) }),
  helper.accessor("createdAt", {
    header: "Arrived",
    cell: (info) => new Date(info.getValue()).toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" }),
  }),
]);
const NO_ROWS: TriageDecision[] = [];

export function QueueTable() {
  const { data, isPending, error } = useHistory();
  const rows = useMemo(() => (data ? [...toQueue(data)] : NO_ROWS), [data]);
  const table = useTable({ features, columns, data: rows });

  return (
    <table className="table">
      <thead>
        {table.getHeaderGroups().map((group) => (
          <tr key={group.id}>
            {group.headers.map((header) => (
              <th key={header.id}>{header.isPlaceholder ? null : <table.FlexRender header={header} />}</th>
            ))}
          </tr>
        ))}
      </thead>
      {isPending ? (
        <SkeletonRows rows={5} columns={columns.length} />
      ) : (
        <tbody>
          {error && (
            <tr>
              <td colSpan={columns.length} className="error">
                Could not load the queue: {error.message}
              </td>
            </tr>
          )}
          {!error && rows.length === 0 && (
            <tr>
              <td colSpan={columns.length} className="muted">
                No patients triaged yet.
              </td>
            </tr>
          )}
          {table.getRowModel().rows.map((row) => (
            <tr key={row.id}>
              {row.getAllCells().map((cell) => (
                <td key={cell.id}>
                  <table.FlexRender cell={cell} />
                </td>
              ))}
            </tr>
          ))}
        </tbody>
      )}
    </table>
  );
}
