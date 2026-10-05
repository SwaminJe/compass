import { EntityFilters } from '../components/filter-drawer/filter-drawer';

export const EMPTY_FILTERS: EntityFilters = { types: [], domains: [], cities: [], ratings: {} };

// Format: comma-separated entries, e.g. "type:School,domain:Digital,city:Paris,ratingAvg:3-5".
// Values are percent-encoded so commas/colons inside a name can't break the format.
const LIST_PREFIXES = { type: 'types', domain: 'domains', city: 'cities' } as const;

export function serializeFilters(filters: EntityFilters): string | null {
  const parts: string[] = [];
  for (const prefix of Object.keys(LIST_PREFIXES) as (keyof typeof LIST_PREFIXES)[]) {
    for (const value of filters[LIST_PREFIXES[prefix]]) {
      parts.push(`${prefix}:${encodeURIComponent(value)}`);
    }
  }
  for (const [field, range] of Object.entries(filters.ratings)) {
    parts.push(`${field}:${range.min}-${range.max}`);
  }
  return parts.length ? parts.join(',') : null;
}

export function parseFilters(raw: string | null): EntityFilters {
  if (!raw) {
    return EMPTY_FILTERS;
  }
  const result: EntityFilters = { types: [], domains: [], cities: [], ratings: {} };
  for (const entry of raw.split(',')) {
    const sep = entry.indexOf(':');
    if (sep <= 0) {
      continue;
    }
    const name = entry.slice(0, sep);
    const value = entry.slice(sep + 1);
    if (name in LIST_PREFIXES) {
      try {
        const key = LIST_PREFIXES[name as keyof typeof LIST_PREFIXES];
        result[key].push(decodeURIComponent(value));
      } catch {
        // malformed percent-encoding: skip entry
      }
      continue;
    }
    const match = /^(\d+(?:\.\d+)?)-(\d+(?:\.\d+)?)$/.exec(value);
    if (match) {
      result.ratings[name] = { min: Number(match[1]), max: Number(match[2]) };
    }
  }
  return result;
}
