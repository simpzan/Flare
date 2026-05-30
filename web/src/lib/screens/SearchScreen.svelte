<script lang="ts">
	import TopBar from '$lib/components/shell/TopBar.svelte';
	import TimelineList from '$lib/components/timeline/TimelineList.svelte';
	import UserCard from '$lib/components/timeline/UserCard.svelte';
	import StateView from '$lib/components/StateView.svelte';
	import { accountTypeFromRoute } from '$lib/presenter';
	import type { AppRoute } from '$lib/router.svelte';
	import { createSearchPresenter } from '@flare/web-presenters/search.svelte';

	let {
		route,
		handleUrl
	}: {
		route: AppRoute;
		handleUrl?: (url: string) => void;
	} = $props();

	let query = $state(route.query.get('q') ?? '');
	let tab = $state<'posts' | 'users'>('posts');
	const presenter = createSearchPresenter(accountTypeFromRoute(route), query);

	function submit() {
		presenter.search(query);
	}
</script>

<div class="screen">
	<TopBar title="Search" subtitle="Mastodon public search" />
	<div class="content">
		<form class="search-form" onsubmit={(event) => { event.preventDefault(); submit(); }}>
			<input bind:value={query} placeholder="Search Mastodon" />
			<button type="submit">Search</button>
		</form>
		<div class="segmented">
			<button class:active={tab === 'posts'} type="button" onclick={() => (tab = 'posts')}>Posts</button>
			<button class:active={tab === 'users'} type="button" onclick={() => (tab = 'users')}>Users</button>
		</div>
		{#if tab === 'posts'}
			<TimelineList listState={presenter.status} {handleUrl} />
		{:else if presenter.users.type === 'Loading'}
			<StateView state="loading" />
		{:else if presenter.users.type === 'Error'}
			<StateView state="error" message={presenter.users.message ?? 'Failed to search users'} />
		{:else if presenter.users.type === 'Empty'}
			<StateView state="empty" message="No users" />
		{:else}
			{#each Array.from({ length: presenter.users.itemCount }) as _, index}
				{@const user = presenter.users.peek(index)}
				{@const _load = presenter.users.get(index)}
				{#if user}
					<UserCard {user} />
				{/if}
			{/each}
		{/if}
	</div>
</div>

<style>
	.screen {
		display: grid;
		grid-template-rows: auto minmax(0, 1fr);
	}

	.content {
		width: min(100%, var(--timeline-width));
		border-right: 1px solid var(--border);
		background: var(--surface);
	}

	.search-form {
		display: grid;
		grid-template-columns: minmax(0, 1fr) auto;
		gap: 10px;
		border-bottom: 1px solid var(--border);
		padding: 14px 18px;
	}

	input {
		min-width: 0;
		height: 40px;
		border: 1px solid var(--border-strong);
		border-radius: 8px;
		background: var(--surface);
		color: var(--text);
		padding: 0 12px;
	}

	.search-form button,
	.segmented button {
		height: 40px;
		border: 0;
		border-radius: 8px;
		background: var(--accent);
		color: var(--button-text);
		padding: 0 14px;
		cursor: pointer;
	}

	.segmented {
		display: flex;
		gap: 8px;
		border-bottom: 1px solid var(--border);
		padding: 10px 18px;
	}

	.segmented button {
		background: var(--surface-hover);
		color: var(--muted-strong);
	}

	.segmented button.active {
		background: var(--accent);
		color: var(--button-text);
	}
</style>
