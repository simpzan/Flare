import type { AppRoute } from './router.svelte';

export type MicroBlogKey = {
	host: string;
	id: string;
};

export type AccountType =
	| { type: 'Guest' }
	| { type: 'GuestHost'; host: string }
	| { type: 'Specific'; accountKey: MicroBlogKey };

export const DEFAULT_MASTODON_HOST = 'mastodon.social';

export function key(host: string | null | undefined, id: string | null | undefined): MicroBlogKey | null {
	if (!host || !id) return null;
	return { host, id };
}

export function accountTypeFromRoute(route: AppRoute, fallbackHost = DEFAULT_MASTODON_HOST): AccountType {
	const accountHost = route.query.get('accountHost');
	const accountId = route.query.get('accountId');
	if (accountHost && accountId) return { type: 'Specific', accountKey: { host: accountHost, id: accountId } };
	return { type: 'GuestHost', host: accountHost || fallbackHost };
}

export function accountPath(accountKey: MicroBlogKey): string {
	return `${encodeURIComponent(accountKey.host)}/${encodeURIComponent(accountKey.id)}`;
}

export function profilePath(userKey: MicroBlogKey, accountType?: AccountType): string {
	return `/profile/${accountPath(userKey)}${accountQuery(accountType)}`;
}

export function statusPath(statusKey: MicroBlogKey, accountType?: AccountType): string {
	return `/status/${accountPath(statusKey)}${accountQuery(accountType)}`;
}

export function accountQuery(accountType?: AccountType): string {
	if (accountType?.type !== 'Specific') return '';
	const params = new URLSearchParams();
	params.set('accountHost', accountType.accountKey.host);
	params.set('accountId', accountType.accountKey.id);
	return `?${params.toString()}`;
}

export function isMastodonAccount(item: { platformType?: string } | null | undefined): boolean {
	return item?.platformType === 'Mastodon';
}
