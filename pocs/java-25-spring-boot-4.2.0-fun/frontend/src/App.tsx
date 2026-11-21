import { useEffect, useState } from "react";
import { fetchReservations } from "./api.ts";
import { BookingPanel } from "./components/BookingPanel.tsx";
import { Fleet } from "./components/Fleet.tsx";
import { Header, type Tab } from "./components/Header.tsx";
import { Trips } from "./components/Trips.tsx";
import { addDays, localIso } from "./format.ts";
import type { Car, Trip } from "./types.ts";

export function App() {
  const today = localIso(new Date());
  const [tab, setTab] = useState<Tab>("fleet");
  const [trip, setTrip] = useState<Trip>({ pickupDate: addDays(today, 2), returnDate: addDays(today, 5) });
  const [selected, setSelected] = useState<Car | null>(null);
  const [refreshKey, setRefreshKey] = useState(0);
  const [tripCount, setTripCount] = useState(0);

  useEffect(() => {
    fetchReservations().then((all) => setTripCount(all.filter((r) => r.status === "CONFIRMED").length), () => setTripCount(0));
  }, [refreshKey]);

  const refresh = () => setRefreshKey((k) => k + 1);

  return (
    <div className="app">
      <Header tab={tab} tripCount={tripCount} onTab={setTab} />
      <main>
        {tab === "fleet" ? (
          <Fleet trip={trip} today={today} refreshKey={refreshKey} onTrip={setTrip} onSelect={setSelected} />
        ) : (
          <Trips refreshKey={refreshKey} onChanged={refresh} />
        )}
      </main>
      <footer className="footer">Roadway Rentals &middot; Java 25 &middot; Spring Boot 4 on Netty &middot; SQLite</footer>
      {selected && <BookingPanel car={selected} trip={trip} onClose={() => setSelected(null)} onBooked={refresh} />}
    </div>
  );
}
