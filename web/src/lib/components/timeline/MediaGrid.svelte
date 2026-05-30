<script lang="ts">
	import FaIcon from '../FaIcon.svelte';

	type Media = {
		type?: string;
		url?: string;
		previewUrl?: string | null;
		thumbnailUrl?: string | null;
		description?: string | null;
	};

	let {
		media = [],
		expanded = true
	}: {
		media?: Media[];
		expanded?: boolean;
	} = $props();

	function mediaPreview(item: Media): string | null {
		if (item.type === 'Video') return item.thumbnailUrl ?? item.previewUrl ?? null;
		return item.previewUrl ?? item.url ?? null;
	}
</script>

{#if media.length > 0}
	<div class:single={media.length === 1} class:compact={!expanded} class="media-grid">
		{#each media.slice(0, 4) as item}
			{@const preview = mediaPreview(item)}
			{#if preview}
				<figure class="media-item">
					<img src={preview} alt={item.description ?? ''} loading="lazy" />
					{#if item.type === 'Video'}
						<span class="media-badge"><FaIcon name="Video" size={13} /></span>
					{/if}
				</figure>
			{/if}
		{/each}
	</div>
{/if}

<style>
	.media-grid {
		display: grid;
		grid-template-columns: repeat(2, minmax(0, 1fr));
		gap: 6px;
		overflow: hidden;
		border: 1px solid var(--border);
		border-radius: 8px;
		background: var(--surface-subtle);
	}

	.media-grid.single {
		grid-template-columns: minmax(0, 1fr);
	}

	.media-item {
		position: relative;
		min-width: 0;
		aspect-ratio: 16 / 10;
		margin: 0;
		background: var(--surface-hover);
	}

	.media-grid.compact .media-item {
		aspect-ratio: 16 / 7;
	}

	.media-item img {
		display: block;
		width: 100%;
		height: 100%;
		object-fit: cover;
	}

	.media-badge {
		position: absolute;
		right: 8px;
		bottom: 8px;
		display: grid;
		width: 26px;
		height: 26px;
		place-items: center;
		border-radius: 50%;
		background: rgb(17 24 39 / 80%);
		color: #fff;
	}
</style>
