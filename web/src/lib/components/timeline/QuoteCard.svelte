<script lang="ts">
	import RichText from '../RichText.svelte';

	let { post }: { post: any } = $props();
</script>

<div class="quote">
	<strong>{post.user?.name?.innerText || post.user?.handleWithoutAt || 'Unknown'}</strong>
	<RichText text={post.content} className="quote-text" />
</div>

<style>
	.quote {
		display: grid;
		gap: 4px;
		border: 1px solid var(--border);
		border-radius: 8px;
		padding: 10px 12px;
		color: var(--muted-strong);
	}

	.quote strong {
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		font-size: 0.88rem;
	}

	.quote :global(.quote-text) {
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		color: var(--muted);
		font-size: 0.9rem;
	}
</style>
