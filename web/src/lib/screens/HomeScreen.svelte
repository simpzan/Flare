<script lang="ts">
	import FaIcon from '$lib/components/FaIcon.svelte';
	import TimelineView from '$lib/components/TimelineView.svelte';
	import { useAppearance } from '$lib/appearance.svelte';
	import { navigate } from '$lib/router.svelte';
	import {
		createHomeTimelineWithTabsPresenter,
		type IconType,
		type TimelineTabItemV2,
		type UiText
	} from '@flare/web-presenters/homeTimelineWithTabs.svelte';

	let { handleUrl }: { handleUrl?: (url: string) => void } = $props();

	const home = createHomeTimelineWithTabsPresenter();
	const appearance = useAppearance();
	let selectedTabId = $state<string | null>(null);

	const tabs = $derived(
		home.tabState.type === 'Success'
			? home.tabState.data.filter((tab) => tab.enabled && isSupportedTab(tab))
			: []
	);
	const selectedTab = $derived(tabs.find((tab) => tab.id === selectedTabId) ?? tabs[0] ?? null);

	$effect(() => {
		if (tabs.length === 0) {
			selectedTabId = null;
			return;
		}
		if (!tabs.some((tab) => tab.id === selectedTabId)) selectedTabId = tabs[0].id;
	});

	const localizedText: Partial<Record<string, string>> = {
		Home: 'Home',
		Notifications: 'Notifications',
		Discover: 'Discover',
		Me: 'Me',
		Settings: 'Settings',
		MastodonLocal: 'Local',
		MastodonPublic: 'Federated',
		Featured: 'Featured',
		Bookmark: 'Bookmarks',
		Favourite: 'Favourites',
		List: 'Lists',
		Feeds: 'Feeds',
		Rss: 'RSS',
		AllRssFeeds: 'All feeds',
		Posts: 'Posts'
	};

	function textLabel(text: UiText): string {
		return text.type === 'Raw' ? text.string : (localizedText[text.string] ?? text.string);
	}

	function iconName(icon: IconType): string {
		switch (icon.type) {
			case 'Material':
			case 'Mixed':
				return icon.icon;
			case 'FavIcon':
				return 'Rss';
			case 'Avatar':
				return 'Profile';
			case 'Url':
				return 'World';
		}
	}

	function tabLabel(tab: TimelineTabItemV2): string {
		return textLabel(tab.title);
	}

	function isSupportedTab(tab: TimelineTabItemV2): boolean {
		const label = tabLabel(tab);
		const icon = iconName(tab.icon);
		return !['Bluesky', 'Misskey', 'Twitter', 'X', 'Weibo', 'Nostr'].includes(icon) && label !== 'Antenna';
	}
</script>

<div class="screen">
	<header class="tabbar" aria-label="Timeline tabs">
		{#if home.tabState.type === 'Success'}
			{#each tabs as tab (tab.id)}
				<button
					class:active={selectedTab?.id === tab.id}
					class="tab-chip"
					type="button"
					title={tabLabel(tab)}
					onclick={() => (selectedTabId = tab.id)}
				>
					<FaIcon name={iconName(tab.icon)} size={15} />
					<span>{tabLabel(tab)}</span>
				</button>
			{/each}
		{:else if home.tabState.type === 'Error'}
			<div class="topbar-state">{home.tabState.message ?? 'Failed to load tabs'}</div>
		{:else}
			<div class="topbar-state">Loading</div>
		{/if}
	</header>

	<div class="timeline-frame">
		{#if appearance?.showComposeInHomeTimeline}
			<button class="compose-entry" type="button" onclick={() => navigate('/compose')}>
				<span>What's happening?</span>
				<strong>Compose</strong>
			</button>
		{/if}
		{#if selectedTab}
			{#key selectedTab.id}
				<TimelineView tab={selectedTab} {handleUrl} />
			{/key}
		{:else if home.tabState.type === 'Success'}
			<div class="empty-state">No supported Mastodon or RSS timelines</div>
		{:else if home.tabState.type === 'Error'}
			<div class="empty-state">{home.tabState.message ?? 'Failed to load home'}</div>
		{:else}
			<div class="empty-state">Loading</div>
		{/if}
	</div>
</div>

<style>
	.screen {
		min-width: 0;
		display: grid;
		grid-template-rows: auto minmax(0, 1fr);
	}

	.tabbar {
		position: sticky;
		top: 0;
		z-index: 5;
		display: flex;
		gap: 8px;
		min-height: 64px;
		align-items: center;
		overflow-x: auto;
		border-bottom: 1px solid var(--border);
		background: var(--mica);
		backdrop-filter: blur(12px);
		padding: 10px 18px;
		scrollbar-width: none;
	}

	.tabbar::-webkit-scrollbar {
		display: none;
	}

	.tab-chip {
		display: inline-flex;
		flex: 0 0 auto;
		height: 38px;
		max-width: 220px;
		align-items: center;
		justify-content: center;
		gap: 8px;
		border: 0;
		border-radius: 999px;
		background: var(--surface-hover);
		color: var(--muted-strong);
		padding: 0 14px;
		cursor: pointer;
	}

	.tab-chip.active {
		background: var(--accent);
		color: var(--button-text);
	}

	.tab-chip span {
		min-width: 0;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		font-size: 0.92rem;
		font-weight: 650;
	}

	.topbar-state,
	.empty-state {
		color: var(--muted);
		font-size: 0.92rem;
	}

	.empty-state {
		display: grid;
		min-height: 220px;
		place-items: center;
		background: var(--surface);
	}

	.timeline-frame {
		width: min(100%, var(--timeline-width));
		min-width: 0;
		border-right: 1px solid var(--border);
		background: var(--surface);
	}

	.compose-entry {
		display: grid;
		grid-template-columns: minmax(0, 1fr) auto;
		gap: 12px;
		align-items: center;
		width: 100%;
		min-height: 58px;
		border: 0;
		border-bottom: 1px solid var(--border);
		background: var(--surface);
		color: var(--muted);
		padding: 0 18px;
		text-align: left;
		cursor: pointer;
	}

	.compose-entry:hover {
		background: var(--surface-subtle);
	}

	.compose-entry span {
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.compose-entry strong {
		border-radius: 999px;
		background: var(--accent);
		color: var(--button-text);
		padding: 8px 12px;
		font-size: 0.86rem;
	}

	@media (min-width: 1180px) {
		.timeline-frame {
			margin-left: calc((100vw - var(--rail-width) - var(--timeline-width)) / 2);
			border-left: 1px solid var(--border);
		}
	}
</style>
