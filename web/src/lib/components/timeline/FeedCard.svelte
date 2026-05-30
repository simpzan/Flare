<script lang="ts">
	import { useAppearance } from '$lib/appearance.svelte';
	import FaIcon from '../FaIcon.svelte';
	import MediaGrid from './MediaGrid.svelte';

	let {
		feed,
		handleUrl
	}: {
		feed: any;
		handleUrl?: (url: string) => void;
	} = $props();

	const appearance = useAppearance();
</script>

<article class="feed">
	<button class="feed-icon" type="button" title="Open feed item" onclick={() => handleUrl?.(feed.url)}>
		<FaIcon name="Rss" size={18} />
	</button>
	<div class="body">
		<header>
			<div class="identity">
				<strong>{feed.title ?? feed.source?.name ?? 'RSS item'}</strong>
				<span>{feed.source?.name ?? feed.url}</span>
			</div>
			<time title={feed.createdAt?.full}>{feed.createdAt?.relative}</time>
		</header>
		{#if feed.description}
			<p>{feed.description}</p>
		{/if}
		{#if (appearance?.showMedia ?? true) && feed.media}
			<MediaGrid media={[feed.media]} expanded={appearance?.expandMediaSize ?? true} />
		{/if}
	</div>
</article>

<style>
	.feed {
		display: grid;
		grid-template-columns: 46px minmax(0, 1fr);
		gap: 12px;
		padding: 16px 18px;
		border-bottom: 1px solid var(--border);
		background: var(--surface);
	}

	.feed-icon {
		display: grid;
		width: 46px;
		height: 46px;
		place-items: center;
		border: 0;
		border-radius: 50%;
		background: var(--surface-hover);
		color: var(--muted-strong);
		cursor: pointer;
	}

	.body {
		min-width: 0;
		display: grid;
		gap: 8px;
	}

	header {
		display: flex;
		min-width: 0;
		align-items: baseline;
		justify-content: space-between;
		gap: 12px;
	}

	.identity {
		min-width: 0;
		display: grid;
	}

	.identity strong,
	.identity span {
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.identity strong {
		font-size: 0.95rem;
	}

	.identity span,
	time {
		color: var(--muted);
		font-size: 0.86rem;
	}

	p {
		margin: 0;
		color: var(--text);
		line-height: 1.45;
	}
</style>
