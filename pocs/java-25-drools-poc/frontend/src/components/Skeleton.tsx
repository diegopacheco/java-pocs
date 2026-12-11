type SkeletonRowsProps = { readonly rows: number; readonly columns: number };

export function SkeletonRows({ rows, columns }: SkeletonRowsProps) {
  return (
    <tbody aria-busy="true">
      {Array.from({ length: rows }, (_, r) => (
        <tr key={r}>
          {Array.from({ length: columns }, (_, c) => (
            <td key={c}>
              <span className="skeleton" />
            </td>
          ))}
        </tr>
      ))}
    </tbody>
  );
}
