import { useMemo } from "react";
import { createColumnHelper, tableFeatures, useTable } from "@tanstack/react-table";
import { SkeletonRows } from "../../../components/Skeleton";
import { useRules } from "../hooks";
import type { RuleInfo } from "../types";

const features = tableFeatures({});
const helper = createColumnHelper<typeof features, RuleInfo>();
const columns = helper.columns([
  helper.accessor("stage", {
    header: "Stage",
    cell: (info) => <span className={`stage stage-${info.getValue()}`}>{info.getValue()}.drl</span>,
  }),
  helper.accessor("name", { header: "Rule" }),
  helper.accessor("description", { header: "When it fires" }),
]);
const NO_RULES: RuleInfo[] = [];

type RulesTableProps = { readonly selected: string | undefined; readonly onSelect: (name: string) => void };

export function RulesTable({ selected, onSelect }: RulesTableProps) {
  const { data, isPending, error } = useRules();
  const rows = useMemo(() => (data ? [...data] : NO_RULES), [data]);
  const table = useTable({ features, columns, data: rows });

  return (
    <>
      <p className="muted">
        {data ? `${data.length} rules loaded into the Drools KieBase at startup.` : "Loading rules from the KieBase..."}
      </p>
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
          <SkeletonRows rows={8} columns={columns.length} />
        ) : (
          <tbody>
            {error && (
              <tr>
                <td colSpan={columns.length} className="error">
                  Could not load the rules: {error.message}
                </td>
              </tr>
            )}
            {table.getRowModel().rows.map((row) => (
              <tr
                key={row.id}
                className={row.original.name === selected ? "clickable selected" : "clickable"}
                tabIndex={0}
                aria-selected={row.original.name === selected}
                onClick={() => onSelect(row.original.name)}
                onKeyDown={(e) => {
                  if (e.key === "Enter") onSelect(row.original.name);
                }}
              >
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
    </>
  );
}
