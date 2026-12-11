'use client';

import { FormEvent, useEffect, useState } from 'react';

type TripType = 'round-trip' | 'one-way';
type CabinClass = 'ECONOMY' | 'PREMIUM_ECONOMY' | 'BUSINESS' | 'FIRST';
type AffiliateProvider = 'KIWI' | 'AVIASALES';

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

type AirportSuggestion = {
  iataCode: string;
  name: string;
  municipality?: string | null;
  countryCode?: string | null;
};

type SearchErrorResponse = { code?: string; message?: string };
type SearchResponse = { offers: FlightOffer[] };

const defaultSearch = {
  origin: 'SFO',
  originDisplay: 'San Francisco',
  destination: 'JFK',
  destinationDisplay: 'New York',
  departureDate: '2027-01-07',
  returnDate: '2027-01-14',
  adults: 1,
  cabinClass: 'ECONOMY' as CabinClass,
  directOnly: false
};

function formatTime(value: string) {
  return new Intl.DateTimeFormat('en', { hour: 'numeric', minute: '2-digit' }).format(new Date(value));
}

function formatDateTime(value: string) {
  return new Intl.DateTimeFormat('en', { weekday: 'short', month: 'short', day: 'numeric', hour: 'numeric', minute: '2-digit' }).format(new Date(value));
}

function formatDuration(value: string) {
  const match = value.match(/PT(?:(\d+)H)?(?:(\d+)M)?/);
  if (!match) return value;
  return [match[1] && `${match[1]}h`, match[2] && `${match[2]}m`].filter(Boolean).join(' ');
}

function formatCabin(value: CabinClass) {
  return { ECONOMY: 'Economy', PREMIUM_ECONOMY: 'Premium economy', BUSINESS: 'Business', FIRST: 'First' }[value];
}

export default function HomePage() {
  const [tripType, setTripType] = useState<TripType>('round-trip');
  const [search, setSearch] = useState(defaultSearch);
  const [offers, setOffers] = useState<FlightOffer[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [searched, setSearched] = useState(false);

  function updateSearch(changes: Partial<typeof defaultSearch>) {
    setSearch((current) => ({ ...current, ...changes }));
  }

  function swapAirports() {
    updateSearch({
      origin: search.destination,
      originDisplay: search.destinationDisplay,
      destination: search.origin,
      destinationDisplay: search.originDisplay
    });
  }

  async function submitSearch(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!search.origin || !search.destination) {
      setError('Choose an airport for both your departure and arrival.');
      return;
    }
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
      setError(requestError instanceof Error ? requestError.message : 'We could not search those dates.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="site-shell">
      <header className="topbar">
        <a className="brand" href="/" aria-label="Farevoya home"><span className="brand-mark">F</span><span>farevoya</span></a>
        <nav className="topnav" aria-label="Main navigation"><a href="#search">Find a flight</a><a href="#how-it-works">How it works</a></nav>
        <span className="live-status"><span /> live prices</span>
      </header>

      <section className="welcome" id="how-it-works">
        <div className="welcome-copy">
          <p className="eyebrow">A better way to start a journey</p>
          <h1>Where would you like to go?</h1>
          <p className="welcome-text">Tell us the basics. We will bring back the options worth your time, with the details laid out simply.</p>
          <div className="welcome-points"><span><b>01</b> Search live fares</span><span><b>02</b> Compare the details</span><span><b>03</b> Choose what feels right</span></div>
        </div>
        <div className="welcome-stamp" aria-hidden="true"><span>GOOD<br />JOURNEYS</span><strong>✦</strong><small>begin here</small></div>
      </section>

      <section className="search-card" id="search" aria-label="Flight search">
        <div className="search-card-intro"><div><p className="eyebrow">Let&apos;s get you there</p><h2>Start with your route</h2></div><p>It only takes a moment.<br />You can refine the details later.</p></div>
        <div className="trip-tabs" role="tablist" aria-label="Trip type">
          {(['round-trip', 'one-way'] as TripType[]).map((type) => <button key={type} className={tripType === type ? 'active' : ''} onClick={() => setTripType(type)} role="tab" aria-selected={tripType === type} type="button">{type === 'round-trip' ? 'Round trip' : 'One way'}</button>)}
        </div>
        <form onSubmit={submitSearch}>
          <div className="route-fields">
            <AirportField id="origin" label="Leaving from" displayValue={search.originDisplay} placeholder="City or airport" onTextChange={(originDisplay) => updateSearch({ origin: '', originDisplay })} onSelect={(origin, originDisplay) => updateSearch({ origin, originDisplay })} />
            <button className="swap-button" type="button" onClick={swapAirports} aria-label="Swap departure and arrival airports">⇄</button>
            <AirportField id="destination" label="Going to" displayValue={search.destinationDisplay} placeholder="City or airport" onTextChange={(destinationDisplay) => updateSearch({ destination: '', destinationDisplay })} onSelect={(destination, destinationDisplay) => updateSearch({ destination, destinationDisplay })} />
          </div>
          <div className="search-details">
            <label htmlFor="departure"><span>Leaving</span><input id="departure" type="date" value={search.departureDate} onChange={(event) => updateSearch({ departureDate: event.target.value })} required /></label>
            {tripType === 'round-trip' && <label htmlFor="return"><span>Coming back</span><input id="return" type="date" value={search.returnDate} onChange={(event) => updateSearch({ returnDate: event.target.value })} required /></label>}
            <label htmlFor="travellers"><span>Travellers</span><input id="travellers" type="number" min="1" max="9" value={search.adults} onChange={(event) => updateSearch({ adults: Number(event.target.value) })} required /></label>
            <label htmlFor="cabin"><span>Cabin</span><select id="cabin" value={search.cabinClass} onChange={(event) => updateSearch({ cabinClass: event.target.value as CabinClass })}><option value="ECONOMY">Economy</option><option value="PREMIUM_ECONOMY">Premium economy</option><option value="BUSINESS">Business</option><option value="FIRST">First</option></select></label>
          </div>
          <div className="search-footer"><label className="checkbox-label"><input type="checkbox" checked={search.directOnly} onChange={(event) => updateSearch({ directOnly: event.target.checked })} /><span>Show nonstop flights only</span></label><button className="primary-button" disabled={loading}>{loading ? 'Looking for fares...' : 'Find my flights'} <span>→</span></button></div>
        </form>
      </section>

      {error && <div className="message error" role="alert"><strong>Something needs checking</strong><span>{error}</span></div>}
      {searched && !error && offers.length === 0 && <div className="message empty"><strong>Nothing matched those details.</strong><span>Try a nearby airport, different dates, or turn off nonstop flights.</span></div>}
      {offers.length > 0 && <section className="results" aria-live="polite"><div className="results-heading"><div><p className="eyebrow">Your options</p><h2>Here are the best matches</h2><p>{offers.length} flight choices for {search.origin} to {search.destination}.</p></div><span className="results-note">Sorted by price</span></div><div className="offer-list">{offers.map((offer, index) => <OfferCard key={offer.id} index={index} offer={offer} search={search} tripType={tripType} />)}</div></section>}

      <footer><span className="footer-brand">farevoya</span><span>Clear choices for good journeys.</span><span>© 2027</span></footer>
    </main>
  );
}

function formatSearchError(status: number, payload: SearchErrorResponse | null) {
  switch (payload?.code) {
    case 'INVALID_SEARCH_REQUEST':
    case 'INVALID_REQUEST_BODY': return payload.message ?? 'Please check the search details and try again.';
    case 'PROVIDER_UNAVAILABLE': return 'Our flight provider is taking a moment. Please try again shortly.';
    case 'PROVIDER_ERROR': return 'The provider could not process those details. Try another date or airport.';
    case 'DATABASE_UNAVAILABLE': return 'Our airport data is taking a moment. Please try again shortly.';
    default: return payload?.message ?? `We could not complete the search (${status}).`;
  }
}

function AirportField({ id, label, displayValue, placeholder, onTextChange, onSelect }: { id: string; label: string; displayValue: string; placeholder: string; onTextChange: (value: string) => void; onSelect: (code: string, displayValue: string) => void }) {
  const [suggestions, setSuggestions] = useState<AirportSuggestion[]>([]);
  const [open, setOpen] = useState(false);
  const [activeQuery, setActiveQuery] = useState('');

  useEffect(() => {
    const query = activeQuery.trim();
    if (query.length < 2) { setSuggestions([]); return; }
    const controller = new AbortController();
    const timer = window.setTimeout(async () => {
      try {
        const response = await fetch(`/api/search/v1/airports?query=${encodeURIComponent(query)}&limit=6`, { signal: controller.signal });
        if (!response.ok) return;
        setSuggestions((await response.json()) as AirportSuggestion[]);
        setOpen(true);
      } catch (requestError) {
        if (requestError instanceof DOMException && requestError.name === 'AbortError') return;
        setSuggestions([]);
      }
    }, 180);
    return () => { window.clearTimeout(timer); controller.abort(); };
  }, [activeQuery]);

  function selectAirport(airport: AirportSuggestion) {
    setActiveQuery('');
    onSelect(airport.iataCode, airport.name);
    setOpen(false);
  }

  return <div className="airport-field"><label htmlFor={id}><span>{label}</span><input id={id} value={displayValue} placeholder={placeholder} onChange={(event) => { const query = event.target.value; setActiveQuery(query); onTextChange(query); setOpen(true); }} onFocus={() => suggestions.length > 0 && setOpen(true)} onBlur={() => window.setTimeout(() => setOpen(false), 120)} maxLength={60} autoComplete="off" required /></label>{open && suggestions.length > 0 && <div className="suggestions" role="listbox">{suggestions.map((airport) => <button key={`${airport.iataCode}-${airport.name}`} type="button" role="option" onMouseDown={(event) => event.preventDefault()} onClick={() => selectAirport(airport)}><strong>{airport.iataCode}</strong><span>{airport.name}</span><small>{[airport.municipality, airport.countryCode].filter(Boolean).join(', ')}</small></button>)}</div>}</div>;
}

function OfferCard({ index, offer, search, tripType }: { index: number; offer: FlightOffer; search: typeof defaultSearch; tripType: TripType }) {
  return <article className="offer-card"><div className="offer-number">{String(index + 1).padStart(2, '0')}</div><div className="offer-main"><div className="offer-route">{offer.itineraries.map((itinerary, itineraryIndex) => { const first = itinerary.segments[0]; const last = itinerary.segments[itinerary.segments.length - 1]; return <div className="leg" key={`${offer.id}-${itineraryIndex}`}><span className="leg-label">{itineraryIndex === 0 ? 'Outbound' : 'Return'}</span><strong>{first?.departure.iataCode} <em>→</em> {last?.arrival.iataCode}</strong><span>{first && formatTime(first.departureAt)} – {last && formatTime(last.arrivalAt)} · {formatDuration(itinerary.duration)}</span></div>; })}</div><div className="airline"><span>{offer.itineraries[0]?.segments[0]?.marketingAirline.name ?? offer.itineraries[0]?.segments[0]?.marketingAirline.iataCode ?? 'Airline'}</span><small>{offer.cached ? 'Recently checked · ' : ''}{offer.provider ?? offer.source}</small></div></div><div className="offer-price"><span>From</span><strong>{new Intl.NumberFormat('en', { style: 'currency', currency: offer.price.currency }).format(offer.price.amount)}</strong><BookingOptions search={search} tripType={tripType} /></div><details className="offer-details"><summary>See the full itinerary <span>＋</span></summary><div className="segment-list">{offer.itineraries.map((itinerary, itineraryIndex) => <div className="itinerary-detail" key={`${offer.id}-details-${itineraryIndex}`}><div className="detail-heading"><strong>{itineraryIndex === 0 ? 'Outbound' : 'Return'}</strong><span>{formatDuration(itinerary.duration)} total</span></div>{itinerary.segments.map((segment, segmentIndex) => <div className="segment" key={`${offer.id}-${itineraryIndex}-${segmentIndex}`}><div className="segment-time"><strong>{formatTime(segment.departureAt)}</strong><span>{segment.departure.iataCode}{segment.departure.name ? ` · ${segment.departure.name}` : ''}</span><small>{formatDateTime(segment.departureAt)}</small></div><div className="segment-line"><i /><span>{formatDuration(segment.duration)}</span><i /></div><div className="segment-time arrival"><strong>{formatTime(segment.arrivalAt)}</strong><span>{segment.arrival.iataCode}{segment.arrival.name ? ` · ${segment.arrival.name}` : ''}</span><small>{formatDateTime(segment.arrivalAt)}</small></div><div className="segment-meta"><span>{segment.marketingAirline.name ?? segment.marketingAirline.iataCode} · {segment.flightNumber}</span><small>{segment.aircraft ?? 'Aircraft details unavailable'}{segment.operatingAirline?.name ? ` · operated by ${segment.operatingAirline.name}` : ''}</small></div></div>)}</div>)}</div></details></article>;
}

function BookingOptions({ search, tripType }: { search: typeof defaultSearch; tripType: TripType }) {
  function openAffiliate(provider: AffiliateProvider) {
    const params = new URLSearchParams({ provider, origin: search.origin.trim().toUpperCase(), destination: search.destination.trim().toUpperCase(), departureDate: search.departureDate, adults: String(search.adults), currency: 'EUR', cabinClass: search.cabinClass });
    if (tripType === 'round-trip' && search.returnDate) params.set('returnDate', search.returnDate);
    window.open(`/api/affiliate-link?${params.toString()}`, '_blank', 'noopener,noreferrer');
  }

  return <div className="booking-options"><span>Check current price</span><div><button type="button" onClick={() => openAffiliate('KIWI')}>Kiwi <span>↗</span></button><button type="button" onClick={() => openAffiliate('AVIASALES')}>Aviasales <span>↗</span></button></div></div>;
}
