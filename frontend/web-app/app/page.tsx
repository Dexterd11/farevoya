'use client';

import { FormEvent, useEffect, useState } from 'react';

type TripType = 'round-trip' | 'one-way';
type CabinClass = 'ECONOMY' | 'PREMIUM_ECONOMY' | 'BUSINESS' | 'FIRST';

type FlightSegment = {
  departure: { iataCode: string; name?: string | null };
  arrival: { iataCode: string; name?: string | null };
  departureAt: string;
  arrivalAt: string;
  marketingAirline: { iataCode: string; name?: string | null };
  operatingAirline?: { iataCode: string; name?: string | null } | null;
  flightNumber: string;
  duration: string;
  aircraft?: string | null;
};

type FlightOffer = {
  id: string;
  price: { amount: number; currency: string };
  itineraries: { segments: FlightSegment[]; duration: string }[];
  source: string;
  provider?: string;
  cached?: boolean;
};

type AffiliateProvider = 'KIWI' | 'AVIASALES';

type SearchResponse = {
  offers: FlightOffer[];
};

type SearchErrorResponse = {
  code?: string;
  message?: string;
};

type AirportSuggestion = {
  iataCode: string;
  name: string;
  municipality?: string | null;
  countryCode?: string | null;
};

const defaultSearch = {
  origin: 'SFO',
  originDisplay: 'SFO',
  destination: 'JFK',
  destinationDisplay: 'JFK',
  departureDate: '2027-01-07',
  returnDate: '2027-01-14',
  adults: 1,
  cabinClass: 'ECONOMY' as CabinClass,
  directOnly: false
};

function formatTime(value: string) {
  return new Intl.DateTimeFormat('en', { hour: 'numeric', minute: '2-digit' }).format(new Date(value));
}

function formatDuration(value: string) {
  const match = value.match(/PT(?:(\d+)H)?(?:(\d+)M)?/);
  if (!match) return value;
  const hours = match[1] ? `${match[1]}h` : '';
  const minutes = match[2] ? ` ${match[2]}m` : '';
  return `${hours}${minutes}`.trim();
}

function formatDateTime(value: string) {
  return new Intl.DateTimeFormat('en', { weekday: 'short', month: 'short', day: 'numeric', hour: 'numeric', minute: '2-digit' }).format(new Date(value));
}

export default function HomePage() {
  const [tripType, setTripType] = useState<TripType>('round-trip');
  const [search, setSearch] = useState(defaultSearch);
  const [offers, setOffers] = useState<FlightOffer[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [searched, setSearched] = useState(false);

  async function submitSearch(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setLoading(true);
    setError(null);
    setSearched(false);

    const body = {
      origin: search.origin.trim().toUpperCase(),
      destination: search.destination.trim().toUpperCase(),
      departureDate: search.departureDate,
      ...(tripType === 'round-trip' ? { returnDate: search.returnDate } : {}),
      adults: search.adults,
      cabinClass: search.cabinClass,
      directOnly: search.directOnly
    };

    try {
      const response = await fetch('/api/search/v1/searches', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body)
      });
      if (!response.ok) {
        const payload = (await response.json().catch(() => null)) as SearchErrorResponse | null;
        throw new Error(formatSearchError(response.status, payload));
      }
      const data = (await response.json()) as SearchResponse;
      setOffers(data.offers ?? []);
      setSearched(true);
    } catch (requestError) {
      setError(requestError instanceof Error ? requestError.message : 'Unable to search flights.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="page-shell">
      <nav className="topbar">
        <a className="brand" href="/">
          <span className="brand-mark">F</span>
          <span>farevoya <small>travel notes</small></span>
        </a>
        <div className="topbar-meta"><span className="issue-label">Issue 01 / 2027</span><span className="status-pill"><span /> live search</span></div>
      </nav>

      <section className="hero">
        <div className="hero-copy">
          <p className="eyebrow">A considered way to go</p>
          <h1>Find the fare<br /><em>worth taking.</em></h1>
          <p className="lede">A quieter way to search. Compare verified flight options, follow the details, and leave the noise behind.</p>
        </div>
        <div className="hero-note"><span>Field note / 01</span><strong>Good journeys<br />begin with<br /><em>good timing.</em></strong><small>Live fares from trusted providers.</small></div>
        <div className="route-art" aria-hidden="true"><span>DEPARTURE</span><i /><b>ARRIVAL</b><em>✦</em></div>
      </section>

      <section className="search-panel" aria-label="Flight search">
        <div className="search-panel-heading"><div><p className="eyebrow">Plan a journey</p><h2>Search the open sky</h2></div><span className="panel-note">Prices checked live<br />when you search</span></div>
        <div className="trip-tabs" role="tablist" aria-label="Trip type">
          {(['round-trip', 'one-way'] as TripType[]).map((type) => (
            <button
              key={type}
              className={tripType === type ? 'active' : ''}
              onClick={() => setTripType(type)}
              role="tab"
              aria-selected={tripType === type}
              type="button"
            >
              {type === 'round-trip' ? 'Round trip' : 'One way'}
            </button>
          ))}
        </div>
        <form onSubmit={submitSearch}>
          <div className="route-fields">
            <AirportField label="From" displayValue={search.originDisplay} onTextChange={(originDisplay) => setSearch({ ...search, origin: '', originDisplay })} onSelect={(origin, originDisplay) => setSearch({ ...search, origin, originDisplay })} />
            <div className="swap-icon" aria-hidden="true">⇄</div>
            <AirportField label="To" displayValue={search.destinationDisplay} onTextChange={(destinationDisplay) => setSearch({ ...search, destination: '', destinationDisplay })} onSelect={(destination, destinationDisplay) => setSearch({ ...search, destination, destinationDisplay })} />
          </div>
          <div className="form-row">
            <label><span>Departure</span><input type="date" value={search.departureDate} onChange={(event) => setSearch({ ...search, departureDate: event.target.value })} required /></label>
            {tripType === 'round-trip' && <label><span>Return</span><input type="date" value={search.returnDate} onChange={(event) => setSearch({ ...search, returnDate: event.target.value })} required /></label>}
            <label><span>Travellers</span><input type="number" min="1" max="9" value={search.adults} onChange={(event) => setSearch({ ...search, adults: Number(event.target.value) })} required /></label>
            <label><span>Cabin</span><select value={search.cabinClass} onChange={(event) => setSearch({ ...search, cabinClass: event.target.value as CabinClass })}><option value="ECONOMY">Economy</option><option value="PREMIUM_ECONOMY">Premium economy</option><option value="BUSINESS">Business</option><option value="FIRST">First</option></select></label>
          </div>
          <div className="form-actions">
            <label className="check-label"><input type="checkbox" checked={search.directOnly} onChange={(event) => setSearch({ ...search, directOnly: event.target.checked })} /><span>Nonstop only</span></label>
            <button className="search-button" disabled={loading}>{loading ? 'Searching...' : 'Search flights'} <span>↗</span></button>
          </div>
        </form>
      </section>

      {error && <div className="message error">{error}</div>}
      {searched && !error && offers.length === 0 && <div className="message empty"><strong>No offers found.</strong><span>Try different dates or remove the nonstop filter.</span></div>}
      {offers.length > 0 && <section className="results"><div className="results-heading"><div><p className="eyebrow">Your short list</p><h2>{offers.length} options found</h2></div><span className="results-note">Sorted by price / EUR</span></div><div className="offer-list">{offers.map((offer) => <OfferCard key={offer.id} offer={offer} search={search} tripType={tripType} />)}</div></section>}

      <footer><span>Farevoya / Flight notes</span><span>Live prices. Clear choices.</span><span>© 2027</span></footer>
    </main>
  );
}

function formatSearchError(status: number, payload: SearchErrorResponse | null) {
  switch (payload?.code) {
    case 'INVALID_SEARCH_REQUEST':
    case 'INVALID_REQUEST_BODY':
      return payload.message ?? 'Check the search details and try again.';
    case 'PROVIDER_UNAVAILABLE':
      return 'Flight search is temporarily unavailable. Please try again shortly.';
    case 'PROVIDER_ERROR':
      return 'The flight provider could not process this search. Try different airports or dates.';
    case 'DATABASE_UNAVAILABLE':
      return 'Search data is temporarily unavailable. Please try again shortly.';
    default:
      return payload?.message ?? `Search failed (${status}). Please try again.`;
  }
}

function AirportField({ label, displayValue, onTextChange, onSelect }: { label: string; displayValue: string; onTextChange: (value: string) => void; onSelect: (code: string, displayValue: string) => void }) {
  const [suggestions, setSuggestions] = useState<AirportSuggestion[]>([]);
  const [open, setOpen] = useState(false);
  const [activeQuery, setActiveQuery] = useState('');

  useEffect(() => {
    const query = activeQuery.trim();
    if (query.length < 2) {
      setSuggestions([]);
      return;
    }

    const controller = new AbortController();
    const timer = window.setTimeout(async () => {
      try {
        const response = await fetch(`/api/search/v1/airports?query=${encodeURIComponent(query)}&limit=6`, { signal: controller.signal });
        if (!response.ok) return;
        setSuggestions((await response.json()) as AirportSuggestion[]);
        setOpen(true);
      } catch (error) {
        if (error instanceof DOMException && error.name === 'AbortError') return;
        setSuggestions([]);
      }
    }, 180);

    return () => {
      window.clearTimeout(timer);
      controller.abort();
    };
  }, [activeQuery]);

  function selectAirport(airport: AirportSuggestion) {
    setActiveQuery('');
    onSelect(airport.iataCode, airport.name);
    setOpen(false);
  }

  return (
    <label className="airport-field">
      <span>{label}</span>
      <input value={displayValue} onChange={(event) => { const query = event.target.value; setActiveQuery(query); onTextChange(query); setOpen(true); }} onFocus={() => suggestions.length > 0 && setOpen(true)} maxLength={60} autoComplete="off" required />
      <small>Search airport or city</small>
      {open && suggestions.length > 0 && <div className="suggestions" role="listbox">{suggestions.map((airport) => <button key={`${airport.iataCode}-${airport.name}`} type="button" role="option" onMouseDown={(event) => event.preventDefault()} onClick={() => selectAirport(airport)}><strong>{airport.iataCode}</strong><span>{airport.name}</span><small>{[airport.municipality, airport.countryCode].filter(Boolean).join(', ')}</small></button>)}</div>}
    </label>
  );
}

function OfferCard({ offer, search, tripType }: { offer: FlightOffer; search: typeof defaultSearch; tripType: TripType }) {
  return (
    <article className="offer-card">
       <div className="offer-main">
        <div className="offer-route">
          {offer.itineraries.map((itinerary, index) => {
            const first = itinerary.segments[0];
            const last = itinerary.segments[itinerary.segments.length - 1];
            return <div className="leg" key={`${offer.id}-${index}`}><span className="leg-label">{index === 0 ? 'Outbound' : 'Return'}</span><strong>{first?.departure.iataCode} <em>→</em> {last?.arrival.iataCode}</strong><span>{first && formatTime(first.departureAt)} – {last && formatTime(last.arrivalAt)} · {formatDuration(itinerary.duration)}</span></div>;
          })}
        </div>
        <div className="airline">{offer.itineraries[0]?.segments[0]?.marketingAirline.name ?? offer.itineraries[0]?.segments[0]?.marketingAirline.iataCode ?? 'Airline'}<small>Provider: {offer.provider ?? offer.source}{offer.cached ? ' · cached' : ''}</small></div>
      </div>
      <div className="offer-price"><span>from</span><strong>{new Intl.NumberFormat('en', { style: 'currency', currency: offer.price.currency }).format(offer.price.amount)}</strong><BookingOptions search={search} tripType={tripType} /></div>
      <details className="offer-details">
        <summary>View itinerary details <span>＋</span></summary>
        <div className="segment-list">
          {offer.itineraries.map((itinerary, itineraryIndex) => (
            <div className="itinerary-detail" key={`${offer.id}-details-${itineraryIndex}`}>
              <div className="detail-heading"><strong>{itineraryIndex === 0 ? 'Outbound' : 'Return'}</strong><span>{formatDuration(itinerary.duration)} total</span></div>
              {itinerary.segments.map((segment, segmentIndex) => (
                <div className="segment" key={`${offer.id}-${itineraryIndex}-${segmentIndex}`}>
                  <div className="segment-time"><strong>{formatTime(segment.departureAt)}</strong><span>{segment.departure.iataCode}{segment.departure.name ? ` (${segment.departure.name})` : ''}</span><small>{formatDateTime(segment.departureAt)}</small></div>
                  <div className="segment-line"><i /><span>{formatDuration(segment.duration)}</span><i /></div>
                  <div className="segment-time arrival"><strong>{formatTime(segment.arrivalAt)}</strong><span>{segment.arrival.iataCode}{segment.arrival.name ? ` (${segment.arrival.name})` : ''}</span><small>{formatDateTime(segment.arrivalAt)}</small></div>
                  <div className="segment-meta"><span>{segment.marketingAirline.name ?? segment.marketingAirline.iataCode} · {segment.flightNumber}</span><small>{segment.aircraft ?? 'Aircraft details unavailable'}{segment.operatingAirline?.name ? ` · operated by ${segment.operatingAirline.name}` : ''}</small></div>
                </div>
              ))}
            </div>
          ))}
        </div>
      </details>
    </article>
  );
}

function BookingOptions({ search, tripType }: { search: typeof defaultSearch; tripType: TripType }) {
  function openAffiliate(provider: AffiliateProvider) {
    const params = new URLSearchParams({
      provider,
      origin: search.origin.trim().toUpperCase(),
      destination: search.destination.trim().toUpperCase(),
      departureDate: search.departureDate,
      adults: String(search.adults),
      currency: 'EUR',
      cabinClass: search.cabinClass
    });
    if (tripType === 'round-trip' && search.returnDate) params.set('returnDate', search.returnDate);
    window.open(`/api/affiliate-link?${params.toString()}`, '_blank', 'noopener,noreferrer');
  }

  return (
    <div className="booking-options">
      <span>Book with</span>
      <button type="button" onClick={() => openAffiliate('KIWI')}>
        Kiwi <span>↗</span>
      </button>
      <button type="button" onClick={() => openAffiliate('AVIASALES')}>
        Aviasales <span>↗</span>
      </button>
    </div>
  );
}
