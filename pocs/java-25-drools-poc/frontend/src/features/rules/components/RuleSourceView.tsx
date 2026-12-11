import { tokenizeLine } from "../highlight";
import type { RuleInfo } from "../types";

type RuleSourceViewProps = { readonly rule: RuleInfo | undefined };

export function RuleSourceView({ rule }: RuleSourceViewProps) {
  if (!rule) {
    return (
      <aside className="panel code-panel empty">
        <p className="muted">Click a rule to see its DRL source.</p>
      </aside>
    );
  }
  const lines = rule.source.split("\n");
  return (
    <aside className="panel code-panel">
      <div className="code-head">
        <strong>{rule.name}</strong>
        <span className="muted">
          {rule.file} lines {rule.startLine} to {rule.startLine + lines.length - 1}
        </span>
      </div>
      <pre className="code">
        <code>
          {lines.map((line, i) => (
            <span key={i} className="code-line">
              <span className="ln">{rule.startLine + i}</span>
              <span>
                {tokenizeLine(line).map((t, j) => (
                  <span key={j} className={`tk-${t.kind}`}>
                    {t.text}
                  </span>
                ))}
              </span>
            </span>
          ))}
        </code>
      </pre>
    </aside>
  );
}
