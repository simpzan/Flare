<script lang="ts">
	import TopBar from '$lib/components/shell/TopBar.svelte';
	import StateView from '$lib/components/StateView.svelte';
	import TimelineList from '$lib/components/timeline/TimelineList.svelte';
	import { navigate, type AppRoute } from '$lib/router.svelte';
	import { createRssDetailPresenter } from '@flare/web-presenters/rssDetail.svelte';
	import { createRssSourcesPresenter } from '@flare/web-presenters/rssSources.svelte';
	import { createRssTimelinePresenter } from '@flare/web-presenters/rssTimeline.svelte';

	let {
		route,
		handleUrl
	}: {
		route: AppRoute;
		handleUrl?: (url: string) => void;
	} = $props();

	let newUrl = $state('');
	const url = route.params.url ?? route.query.get('url') ?? '';
	const sources = route.name === 'rss' ? createRssSourcesPresenter() : null;
	const timeline = route.name === 'rssTimeline' && url ? createRssTimelinePresenter(url) : null;
	const detail =
		route.name === 'rssDetail' && url
			? createRssDetailPresenter(
					url,
					route.query.get('descriptionHtml'),
					route.query.get('title')
				)
			: null;

	function textDir(value: string | null): 'ltr' | 'rtl' | 'auto' {
		return value === 'ltr' || value === 'rtl' ? value : 'auto';
	}
</script>

<div class="screen">
	<TopBar title="RSS" subtitle={url || 'Sources'} />
	<div class="content">
		{#if timeline}
			<TimelineList listState={timeline.listState} {handleUrl} />
		{:else if detail}
			{#if detail.data.type === 'Loading'}
				<StateView state="loading" />
			{:else if detail.data.type === 'Error'}
				<StateView state="error" message={detail.data.message ?? 'Failed to load article'} />
			{:else}
				<article class="rss-detail" dir={textDir(detail.data.data.dir)}>
					<h1>{detail.data.data.title}</h1>
					{#if detail.data.data.byline}
						<p class="byline">{detail.data.data.byline}</p>
					{/if}
					<div class="article">{@html detail.data.data.content}</div>
				</article>
			{/if}
		{:else if sources}
			<form
				class="rss-form"
				onsubmit={(event) => {
					event.preventDefault();
					if (newUrl.trim()) {
						sources.add(newUrl.trim(), newUrl.trim(), null);
						newUrl = '';
					}
				}}
			>
				<input bind:value={newUrl} placeholder="RSS feed URL" />
				<button type="submit">Add</button>
			</form>
			{#if sources.sources.length === 0}
				<StateView state="empty" message="No RSS sources yet" />
			{:else}
				{#each sources.sources.filter((source) => source.type === 'RSS') as source}
					<div class="source-row">
						<button type="button" onclick={() => navigate(`/rss/timeline?url=${encodeURIComponent(source.url)}`)}>
							<strong>{source.title ?? source.url}</strong>
							<span>{source.host}</span>
						</button>
						<button type="button" class="delete" onclick={() => sources.delete(source.id)}>Delete</button>
					</div>
				{/each}
			{/if}
		{:else}
			<StateView state="empty" message="Invalid RSS route" />
		{/if}
	</div>
</div>

<style>
	.screen {
		display: grid;
		grid-template-rows: auto minmax(0, 1fr);
	}

	.content {
		width: min(100%, 820px);
		border-right: 1px solid var(--border);
		background: var(--surface);
	}

	.rss-form {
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

	.rss-form button,
	.delete {
		height: 40px;
		border: 0;
		border-radius: 8px;
		background: var(--accent);
		color: var(--button-text);
		padding: 0 14px;
		cursor: pointer;
	}

	.source-row {
		display: grid;
		grid-template-columns: minmax(0, 1fr) auto;
		gap: 10px;
		align-items: center;
		border-bottom: 1px solid var(--border);
		padding: 12px 18px;
	}

	.source-row button:first-child {
		display: grid;
		min-width: 0;
		border: 0;
		background: transparent;
		color: inherit;
		text-align: left;
		cursor: pointer;
	}

	.source-row strong,
	.source-row span {
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.source-row span,
	.byline {
		color: var(--muted);
	}

	.delete {
		background: var(--surface-hover);
		color: var(--muted-strong);
	}

	.rss-detail {
		max-width: 760px;
		padding: 24px 28px 56px;
	}

	.rss-detail h1 {
		margin: 0 0 8px;
		font-size: clamp(1.5rem, 3vw, 2.25rem);
		line-height: 1.15;
	}

	.article {
		color: var(--text);
		line-height: 1.65;
	}

	.article :global(img) {
		max-width: 100%;
		border-radius: 8px;
	}
</style>
