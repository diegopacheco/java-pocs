import { Link, Outlet, createRootRoute } from "@tanstack/react-router";

export const Route = createRootRoute({
  component: RootLayout,
  errorComponent: ({ error }) => (
    <main className="page">
      <div className="panel error">Something went wrong: {error instanceof Error ? error.message : "unknown error"}</div>
    </main>
  ),
});

function RootLayout() {
  return (
    <>
      <header className="topbar">
        <div className="brand">
          <span className="brand-mark">+</span>
          <div>
            <strong>Triage Desk</strong>
            <span>Emergency room decisions with Drools</span>
          </div>
        </div>
        <nav>
          <Link to="/" activeProps={{ className: "active" }} activeOptions={{ exact: true }}>
            Triage a patient
          </Link>
          <Link to="/queue" activeProps={{ className: "active" }}>
            Waiting queue
          </Link>
          <Link to="/rules" activeProps={{ className: "active" }}>
            Rule catalog
          </Link>
        </nav>
      </header>
      <main className="page">
        <Outlet />
      </main>
    </>
  );
}
