<script lang="ts">
	import IconButton from '../IconButton.svelte';

	let {
		title = 'Flare',
		subtitle,
		actions
	}: {
		title?: string;
		subtitle?: string | null;
		actions?: import('svelte').Snippet;
	} = $props();
</script>

<header class="topbar">
	<div class="title">
		<strong>{title}</strong>
		{#if subtitle}
			<span>{subtitle}</span>
		{/if}
	</div>
	<div class="actions">
		{#if actions}
			{@render actions()}
		{:else}
			<IconButton icon="Sliders" label="Options" disabled />
		{/if}
	</div>
</header>

<style>
	.topbar {
		position: sticky;
		top: 0;
		z-index: 5;
		display: grid;
		grid-template-columns: minmax(0, 1fr) auto;
		align-items: center;
		min-height: 64px;
		border-bottom: 1px solid var(--border);
		background: var(--mica);
		backdrop-filter: blur(12px);
		padding: 10px 18px;
		box-sizing: border-box;
	}

	.title {
		min-width: 0;
		display: grid;
		gap: 2px;
	}

	.title strong,
	.title span {
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.title strong {
		color: var(--text-strong);
		font-size: 1rem;
	}

	.title span {
		color: var(--muted);
		font-size: 0.85rem;
	}

	.actions {
		display: flex;
		align-items: center;
		gap: 8px;
	}
</style>
