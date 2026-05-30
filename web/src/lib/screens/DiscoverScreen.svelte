<script lang="ts">
	import TopBar from '$lib/components/shell/TopBar.svelte';
	import TimelineList from '$lib/components/timeline/TimelineList.svelte';
	import UserCard from '$lib/components/timeline/UserCard.svelte';
	import StateView from '$lib/components/StateView.svelte';
	import { createDiscoverPresenter } from '@flare/web-presenters/discover.svelte';

	let { handleUrl }: { handleUrl?: (url: string) => void } = $props();

	const presenter = createDiscoverPresenter();
	let tab = $state<'posts' | 'users' | 'hashtags'>('posts');
</script>

<div class="screen">
	<TopBar title="Discover" subtitle="Mastodon trends and public discovery" />
	<div class="content">
		<div class="segmented">
			<button class:active={tab === 'posts'} type="button" onclick={() => (tab = 'posts')}>Posts</button>
			<button class:active={tab === 'users'} type="button" onclick={() => (tab = 'users')}>Users</button>
			<button class:active={tab === 'hashtags'} type="button" onclick={() => (tab = 'hashtags')}>Tags</button>
		</div>
		{#if tab === 'posts'}
			<TimelineList listState={presenter.status} {handleUrl} />
		{:else if tab === 'users'}
			{#if presenter.users.type === 'Loading'}
				<StateView state="loading" />
			{:else if presenter.users.type === 'Error'}
				<StateView state="error" message={presenter.users.message ?? 'Failed to load users'} />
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
		{:else}
			{#if presenter.hashtags.type === 'Loading'}
				<StateView state="loading" />
			{:else if presenter.hashtags.type === 'Error'}
				<StateView state="error" message={presenter.hashtags.message ?? 'Failed to load tags'} />
			{:else if presenter.hashtags.type === 'Empty'}
				<StateView state="empty" message="No tags" />
			{:else}
				<div class="tags">
					{#each Array.from({ length: presenter.hashtags.itemCount }) as _, index}
						{@const tag = presenter.hashtags.peek(index)}
						{@const _load = presenter.hashtags.get(index)}
						{#if tag}
							<a href={`/search?q=${encodeURIComponent(`#${tag.hashtag}`)}`}>#{tag.hashtag}</a>
						{/if}
					{/each}
				</div>
			{/if}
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

	.segmented {
		display: flex;
		gap: 8px;
		border-bottom: 1px solid var(--border);
		padding: 10px 18px;
	}

	.segmented button {
		height: 38px;
		border: 0;
		border-radius: 8px;
		background: var(--surface-hover);
		color: var(--muted-strong);
		padding: 0 14px;
		cursor: pointer;
	}

	.segmented button.active {
		background: var(--accent);
		color: var(--button-text);
	}

	.tags {
		display: flex;
		flex-wrap: wrap;
		gap: 10px;
		padding: 18px;
	}

	.tags a {
		border-radius: 8px;
		background: var(--surface-hover);
		color: var(--text-strong);
		padding: 8px 10px;
		text-decoration: none;
	}
</style>
