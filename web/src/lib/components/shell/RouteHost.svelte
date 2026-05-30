<script lang="ts">
	import type { AppRoute } from '$lib/router.svelte';
	import ComposeScreen from '$lib/screens/ComposeScreen.svelte';
	import DiscoverScreen from '$lib/screens/DiscoverScreen.svelte';
	import DraftBoxScreen from '$lib/screens/DraftBoxScreen.svelte';
	import HomeScreen from '$lib/screens/HomeScreen.svelte';
	import ListsScreen from '$lib/screens/ListsScreen.svelte';
	import NotificationsScreen from '$lib/screens/NotificationsScreen.svelte';
	import ProfileLookupScreen from '$lib/screens/ProfileLookupScreen.svelte';
	import ProfileScreen from '$lib/screens/ProfileScreen.svelte';
	import RssScreen from '$lib/screens/RssScreen.svelte';
	import SearchScreen from '$lib/screens/SearchScreen.svelte';
	import SettingsScreen from '$lib/screens/SettingsScreen.svelte';
	import StatusScreen from '$lib/screens/StatusScreen.svelte';
	import StateView from '../StateView.svelte';

	let {
		route,
		handleUrl
	}: {
		route: AppRoute;
		handleUrl: (url: string) => void;
	} = $props();
</script>

{#key route.path}
	{#if route.name === 'home'}
		<HomeScreen {handleUrl} />
	{:else if route.name === 'status'}
		<StatusScreen {route} {handleUrl} />
	{:else if route.name === 'profile'}
		<ProfileScreen {route} {handleUrl} />
	{:else if route.name === 'profileLookup'}
		<ProfileLookupScreen {route} />
	{:else if route.name === 'search'}
		<SearchScreen {route} {handleUrl} />
	{:else if route.name === 'discover'}
		<DiscoverScreen {handleUrl} />
	{:else if route.name === 'notifications'}
		<NotificationsScreen {handleUrl} />
	{:else if route.name === 'lists' || route.name === 'listTimeline'}
		<ListsScreen {route} {handleUrl} />
	{:else if route.name === 'compose'}
		<ComposeScreen {route} />
	{:else if route.name === 'drafts'}
		<DraftBoxScreen />
	{:else if route.name === 'rss' || route.name === 'rssTimeline' || route.name === 'rssDetail'}
		<RssScreen {route} {handleUrl} />
	{:else if route.name === 'settings'}
		<SettingsScreen {route} />
	{:else if route.name === 'media'}
		<div class="media-screen">
			{#if route.params.url}
				<img src={route.params.url} alt="" />
			{:else}
				<StateView state="empty" message="No media URL" />
			{/if}
		</div>
	{:else}
		<StateView state="empty" message="Unsupported web route" />
	{/if}
{/key}

<style>
	.media-screen {
		display: grid;
		min-height: 100vh;
		place-items: center;
		background: #0b1018;
	}

	.media-screen img {
		max-width: 100%;
		max-height: 100vh;
		object-fit: contain;
	}
</style>
