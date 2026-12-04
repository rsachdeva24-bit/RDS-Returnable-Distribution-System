import { useEffect, useMemo, useState } from 'react';
import {
  ArrowDownAZ, ArrowLeft, ArrowRight, CalendarDays, ChevronDown, CircleGauge,
  Cylinder, Droplets, FlaskConical, PackageMinus, PackagePlus, RotateCcw, X,
} from 'lucide-react';
import { api } from './api';
import './movement-workspace.css';

type MovementRow = {
  id: number;
  movementType: string;
  quantity: number;
  relatedReference?: string | null;
  reason?: string | null;
  timestamp?: string | null;
};

type Filter = 'all' | 'dispatches' | 'returns' | 'adjustments';
type Range = 'all' | '7' | '30' | '90';
type Sort = 'newest' | 'oldest';

const pageSize = 8;
const returnTypes = new Set(['USABLE_RETURN', 'DAMAGED_RETURN']);
const adjustmentTypes = new Set(['INITIAL_STOCK', 'STOCK_ADDITION', 'STOCK_REMOVAL', 'WRITE_OFF']);

const label = (value?: string | null) => value
  ? value.toLowerCase().replace(/_/g, ' ').replace(/\b\w/g, letter => letter.toUpperCase())
  : '—';
const units = (value: number) => new Intl.NumberFormat('en-IN').format(value || 0);
const timestamp = (value?: string | null) => {
  if (!value) return '—';
  const parsed = new Date(value);
  return Number.isNaN(parsed.getTime()) ? value : parsed.toLocaleString('en-IN', {
    day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit',
  });
};

function belongsTo(row: MovementRow, filter: Filter) {
  if (filter === 'all') return true;
  if (filter === 'dispatches') return row.movementType === 'DISPATCH';
  if (filter === 'returns') return returnTypes.has(row.movementType);
  return adjustmentTypes.has(row.movementType);
}

function MovementBadge({ type }: { type: string }) {
  const Icon = type === 'DISPATCH' ? PackageMinus
    : type === 'USABLE_RETURN' || type === 'DAMAGED_RETURN' ? RotateCcw
      : type === 'WRITE_OFF' ? CircleGauge
        : type === 'STOCK_REMOVAL' ? PackageMinus : PackagePlus;
  const tone = type === 'DAMAGED_RETURN' ? 'damage' : type === 'WRITE_OFF' ? 'writeoff'
    : type === 'DISPATCH' ? 'dispatch' : type.includes('RETURN') ? 'return' : 'stock';
  return <span className={`movement-badge ${tone}`}><Icon size={14} aria-hidden="true" />{label(type)}</span>;
}

export function MovementHistoryWorkspace({ asset, onClose }: { asset: any; onClose: () => void }) {
  const [rows, setRows] = useState<MovementRow[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [filter, setFilter] = useState<Filter>('all');
  const [range, setRange] = useState<Range>('all');
  const [sort, setSort] = useState<Sort>('newest');
  const [page, setPage] = useState(1);

  useEffect(() => {
    if (!asset?.id) return;
    let active = true;
    setRows([]); setLoading(true); setError(''); setPage(1);
    api.request<MovementRow[]>('GET', `/assets/${asset.id}/movements`)
      .then(data => { if (active) setRows(data); })
      .catch(cause => { if (active) setError((cause as Error).message); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [asset?.id]);

  const counts = useMemo(() => ({
    all: rows.length,
    dispatches: rows.filter(row => belongsTo(row, 'dispatches')).length,
    returns: rows.filter(row => belongsTo(row, 'returns')).length,
    adjustments: rows.filter(row => belongsTo(row, 'adjustments')).length,
  }), [rows]);
  const filtered = useMemo(() => {
    const lowerBound = range === 'all' ? null : Date.now() - Number(range) * 86_400_000;
    return rows.filter(row => {
      if (!belongsTo(row, filter)) return false;
      if (!lowerBound) return true;
      const value = row.timestamp ? new Date(row.timestamp).getTime() : Number.NaN;
      return Number.isFinite(value) && value >= lowerBound;
    }).sort((a, b) => {
      const aTime = a.timestamp ? new Date(a.timestamp).getTime() : 0;
      const bTime = b.timestamp ? new Date(b.timestamp).getTime() : 0;
      const chronological = aTime === bTime ? a.id - b.id : aTime - bTime;
      return sort === 'newest' ? -chronological : chronological;
    });
  }, [rows, filter, range, sort]);
  const pageCount = Math.max(1, Math.ceil(filtered.length / pageSize));
  const currentPage = Math.min(page, pageCount);
  const visibleRows = filtered.slice((currentPage - 1) * pageSize, currentPage * pageSize);
  const rangeLabel: Record<Range, string> = { all: 'All time', '7': 'Last 7 days', '30': 'Last 30 days', '90': 'Last 90 days' };

  const updateFilter = (next: Filter) => { setFilter(next); setPage(1); };
  const updateRange = (next: Range) => { setRange(next); setPage(1); };

  return <div className="movement-workspace" aria-labelledby="movement-history-title">
    <header className="movement-header">
      <img className="movement-botanical" src="/botanical.png" alt="" aria-hidden="true" />
      <div className="movement-heading">
        <span className="movement-slash" aria-hidden="true">/</span>
        <div><p className="movement-eyebrow">Asset movements</p><h2 id="movement-history-title">Movement History</h2><p className="movement-asset-name">{asset?.name || 'Selected asset'}</p></div>
      </div>
      <button className="movement-close" type="button" onClick={onClose} aria-label="Close movement history"><X size={18} /></button>
    </header>

    <section className="movement-metadata" aria-label="Selected asset details">
      <Meta icon={Cylinder} label="Nominal capacity" value={asset?.nominalCapacity} />
      <Meta icon={Droplets} label="Gas type" value={asset?.gasType} />
      <Meta icon={FlaskConical} label="Specification" value={asset?.specification} />
      <div className="movement-meta movement-status"><span className={`status-dot ${asset?.active ? 'active' : 'inactive'}`} /><div><small>Status</small><strong>{asset?.active ? 'Active' : 'Inactive'}</strong></div></div>
    </section>

    <div className="movement-toolbar">
      <div className="movement-filters" role="group" aria-label="Movement type filters">
        {([['all', 'All movements'], ['dispatches', 'Dispatches'], ['returns', 'Returns'], ['adjustments', 'Adjustments']] as [Filter, string][]).map(([key, name]) => <button key={key} type="button" className={filter === key ? 'selected' : ''} onClick={() => updateFilter(key)}>{name}<b>{counts[key]}</b></button>)}
      </div>
      <div className="movement-controls">
        <label><CalendarDays size={15} aria-hidden="true" /><span className="sr-only">Date range</span><select value={range} onChange={event => updateRange(event.target.value as Range)} aria-label="Date range">{(Object.keys(rangeLabel) as Range[]).map(key => <option key={key} value={key}>{rangeLabel[key]}</option>)}</select><ChevronDown size={14} aria-hidden="true" /></label>
        <label><ArrowDownAZ size={15} aria-hidden="true" /><span className="sr-only">Movement order</span><select value={sort} onChange={event => { setSort(event.target.value as Sort); setPage(1); }} aria-label="Movement order"><option value="newest">Newest first</option><option value="oldest">Oldest first</option></select><ChevronDown size={14} aria-hidden="true" /></label>
      </div>
    </div>

    <section className="movement-ledger" aria-live="polite">
      {loading ? <p className="movement-state">Loading movement history…</p> : error ? <p className="movement-state error">Unable to load movement history: {error}</p> : <div className="movement-table-wrap"><table><thead><tr><th>Date &amp; time</th><th>Movement type</th><th className="movement-quantity">Quantity</th><th>Related reference</th><th>Reason</th></tr></thead><tbody>{visibleRows.map(row => <tr key={row.id}><td>{timestamp(row.timestamp)}</td><td><MovementBadge type={row.movementType} /></td><td className="movement-quantity">{units(row.quantity)}</td><td className="movement-reference">{row.relatedReference || '—'}</td><td className="movement-reason">{row.reason || '—'}</td></tr>)}</tbody></table>{!filtered.length && <p className="movement-state">{rows.length ? 'No movements match these filters.' : 'No movements have been recorded for this asset.'}</p>}</div>}
    </section>

    {!loading && !error && filtered.length > 0 && <footer className="movement-footer"><span>Showing {(currentPage - 1) * pageSize + 1}–{Math.min(currentPage * pageSize, filtered.length)} of {filtered.length} movements</span>{pageCount > 1 && <nav className="movement-pagination" aria-label="Movement history pages"><button type="button" onClick={() => setPage(value => Math.max(1, value - 1))} disabled={currentPage === 1} aria-label="Previous page"><ArrowLeft size={15} /></button>{Array.from({ length: pageCount }, (_, index) => index + 1).map(value => <button key={value} type="button" className={value === currentPage ? 'active' : ''} onClick={() => setPage(value)} aria-current={value === currentPage ? 'page' : undefined}>{value}</button>)}<button type="button" onClick={() => setPage(value => Math.min(pageCount, value + 1))} disabled={currentPage === pageCount} aria-label="Next page"><ArrowRight size={15} /></button></nav>}</footer>}
  </div>;
}

function Meta({ icon: Icon, label: name, value }: { icon: typeof Cylinder; label: string; value?: string | null }) {
  return <div className="movement-meta"><Icon size={18} aria-hidden="true" /><div><small>{name}</small><strong>{value || '—'}</strong></div></div>;
}
