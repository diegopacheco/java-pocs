export type Tab = "fleet" | "trips";

interface HeaderProps {
  readonly tab: Tab;
  readonly tripCount: number;
  readonly onTab: (tab: Tab) => void;
}

export function Header({ tab, tripCount, onTab }: HeaderProps) {
  return (
    <header className="header">
      <div className="brand">
        <span className="brand-mark" aria-hidden="true">R</span>
        <span className="brand-name">Roadway</span>
        <span className="brand-sub">rentals</span>
      </div>
      <nav className="tabs" aria-label="Sections">
        <button className={tab === "fleet" ? "tab active" : "tab"} onClick={() => onTab("fleet")}>
          Fleet
        </button>
        <button className={tab === "trips" ? "tab active" : "tab"} onClick={() => onTab("trips")}>
          My trips {tripCount > 0 && <span className="badge">{tripCount}</span>}
        </button>
      </nav>
    </header>
  );
}
