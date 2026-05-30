import { pushState as kitPushState, replaceState as kitReplaceState } from '$app/navigation';

export type RouteName =
	| 'home'
	| 'status'
	| 'profile'
	| 'profileLookup'
	| 'search'
	| 'discover'
	| 'notifications'
	| 'lists'
	| 'listTimeline'
	| 'compose'
	| 'drafts'
	| 'rss'
	| 'rssTimeline'
	| 'rssDetail'
	| 'settings'
	| 'media'
	| 'unsupported';

export type AppRoute = {
	name: RouteName;
	path: string;
	params: Record<string, string | null>;
	query: URLSearchParams;
};

export const routeState = $state<{ current: AppRoute }>({
	current: parsePath('/')
});

let initialized = false;

export function initRouter() {
	if (initialized || typeof window === 'undefined') return;
	initialized = true;
	routeState.current = parseLocation();
	window.addEventListener('popstate', () => {
		routeState.current = parseLocation();
	});
}

export function parseLocation(): AppRoute {
	if (typeof window === 'undefined') return parsePath('/');
	return parsePath(`${window.location.pathname}${window.location.search}${window.location.hash}`);
}

export function navigate(path: string, options: { replace?: boolean } = {}) {
	if (typeof window === 'undefined') return;
	const normalized = normalizePath(path);
	if (options.replace) {
		kitReplaceState(normalized, {});
	} else if (normalized !== `${window.location.pathname}${window.location.search}${window.location.hash}`) {
		kitPushState(normalized, {});
	}
	routeState.current = parsePath(normalized);
}

export function openExternal(url: string) {
	if (typeof window === 'undefined') return;
	window.open(url, '_blank', 'noopener,noreferrer');
}

export function normalizePath(path: string): string {
	if (!path) return '/';
	if (path.startsWith('/')) return path;
	try {
		const url = new URL(path, typeof window === 'undefined' ? 'http://localhost' : window.location.origin);
		if (typeof window !== 'undefined' && url.origin !== window.location.origin) return path;
		return `${url.pathname}${url.search}${url.hash}`;
	} catch {
		return '/';
	}
}

export function parsePath(input: string): AppRoute {
	const base = 'http://flare.local';
	const url = new URL(normalizePath(input), base);
	const segments = url.pathname.split('/').filter(Boolean).map(decodeSegment);
	const query = url.searchParams;
	const path = `${url.pathname}${url.search}${url.hash}`;

	if (segments.length === 0) return route('home', path, {}, query);

	switch (segments[0]) {
		case 'discover':
			return route('discover', path, {}, query);
		case 'notifications':
			return route('notifications', path, {}, query);
		case 'search':
			return route('search', path, { q: query.get('q') ?? '' }, query);
		case 'compose':
			return route('compose', path, {}, query);
		case 'drafts':
			return route('drafts', path, {}, query);
		case 'status':
			return route('status', path, { host: segments[1] ?? null, id: segments[2] ?? null }, query);
		case 'profile':
			if (segments[1] === 'lookup') {
				return route(
					'profileLookup',
					path,
					{ userName: query.get('userName') ?? query.get('name'), host: query.get('host') },
					query
				);
			}
			return route('profile', path, { host: segments[1] ?? null, id: segments[2] ?? null }, query);
		case 'following':
			return route('profile', path, { host: segments[1] ?? null, id: segments[2] ?? null, tab: 'following' }, query);
		case 'fans':
			return route('profile', path, { host: segments[1] ?? null, id: segments[2] ?? null, tab: 'fans' }, query);
		case 'lists':
			return route('lists', path, { accountHost: segments[1] ?? null, accountId: segments[2] ?? null }, query);
		case 'list':
			return route(
				'listTimeline',
				path,
				{
					accountHost: segments[1] ?? null,
					accountId: segments[2] ?? null,
					listId: segments[3] ?? null
				},
				query
			);
		case 'rss':
			if (segments[1] === 'timeline') return route('rssTimeline', path, { url: query.get('url') }, query);
			if (segments[1] === 'detail') return route('rssDetail', path, { url: query.get('url') }, query);
			return route('rss', path, {}, query);
		case 'settings':
			return route('settings', path, { tab: segments[1] ?? query.get('tab') ?? 'main' }, query);
		case 'media':
			return route('media', path, { url: query.get('url') }, query);
		default:
			return route('unsupported', path, { section: segments[0] }, query);
	}
}

export function accountQuery(route: AppRoute): { accountHost: string | null; accountId: string | null } {
	return {
		accountHost: route.query.get('accountHost'),
		accountId: route.query.get('accountId')
	};
}

export function statusPath(host: string, id: string, route?: AppRoute): string {
	const query = route ? accountQueryString(route) : '';
	return `/status/${encodeURIComponent(host)}/${encodeURIComponent(id)}${query}`;
}

export function profilePath(host: string, id: string, route?: AppRoute): string {
	const query = route ? accountQueryString(route) : '';
	return `/profile/${encodeURIComponent(host)}/${encodeURIComponent(id)}${query}`;
}

export function accountQueryString(route: AppRoute): string {
	const accountHost = route.query.get('accountHost');
	const accountId = route.query.get('accountId');
	const query = new URLSearchParams();
	if (accountHost) query.set('accountHost', accountHost);
	if (accountId) query.set('accountId', accountId);
	const value = query.toString();
	return value ? `?${value}` : '';
}

export function sectionForRoute(route: AppRoute): string {
	switch (route.name) {
		case 'home':
		case 'status':
		case 'profile':
		case 'profileLookup':
			return 'home';
		case 'rss':
		case 'rssTimeline':
		case 'rssDetail':
			return 'rss';
		case 'settings':
			return 'settings';
		case 'discover':
		case 'notifications':
		case 'search':
		case 'lists':
		case 'listTimeline':
		case 'compose':
		case 'drafts':
			return route.name;
		default:
			return 'home';
	}
}

function route(
	name: RouteName,
	path: string,
	params: Record<string, string | null>,
	query: URLSearchParams
): AppRoute {
	return { name, path, params, query: new URLSearchParams(query) };
}

function decodeSegment(value: string): string {
	try {
		return decodeURIComponent(value);
	} catch {
		return value;
	}
}
