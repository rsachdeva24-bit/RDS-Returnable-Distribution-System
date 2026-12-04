/** Canonical RDS data-visualisation palette. Keep operational states stable across charts. */
export const chartPalette = {
  primary: '#C5A3EB',
  secondary: '#EDB4CD',
  cherry: '#E44D67',
  neutral: '#F0EDF2',
  track: '#1D1920',
  grid: '#302D37',
  axis: '#AAA3AF',
  label: '#EEEAF0',
} as const;

export const chartSemantic = {
  available: chartPalette.primary,
  outstanding: chartPalette.secondary,
  damaged: chartPalette.cherry,
  writtenOff: chartPalette.neutral,
  usableReturned: chartPalette.primary,
  active: chartPalette.primary,
  overdue: chartPalette.secondary,
  resolved: chartPalette.neutral,
  dispatches: chartPalette.primary,
  returns: chartPalette.cherry,
} as const;

const normalized = (label: string) => label.replace(/[^a-z]/gi, '').toLowerCase();

/** Maps API/domain labels to the matching RDS semantic chart colour. */
export function chartColorFor(label: string, index = 0) {
  const key = normalized(label);
  if (key.includes('manualreview')) return chartPalette.primary;
  if (key.includes('escalation')) return chartPalette.cherry;
  if (key.includes('available')) return chartSemantic.available;
  if (key.includes('outstanding') || key.includes('pending') || key.includes('overdue')) return chartSemantic.outstanding;
  if (key.includes('damaged') || key.includes('critical')) return chartSemantic.damaged;
  if (key.includes('writtenoff') || key.includes('resolved') || key.includes('terminal')) return chartSemantic.writtenOff;
  if (key.includes('usable') || key.includes('active') || key.includes('dispatch')) return chartPalette.primary;
  if (key.includes('return')) return chartSemantic.returns;
  return [chartPalette.primary, chartPalette.secondary, chartPalette.cherry, chartPalette.neutral][index % 4];
}
