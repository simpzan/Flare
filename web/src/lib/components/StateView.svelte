<script lang="ts">
	let {
		state = 'empty',
		message,
		children
	}: {
		state?: 'loading' | 'empty' | 'error';
		message?: string | null;
		children?: import('svelte').Snippet;
	} = $props();
</script>

<div class={`state-view ${state}`}>
	{#if children}
		{@render children()}
	{:else}
		<span>{message ?? (state === 'loading' ? 'Loading' : state === 'error' ? 'Failed to load' : 'No data')}</span>
	{/if}
</div>

<style>
	.state-view {
		display: grid;
		min-height: 180px;
		place-items: center;
		border-bottom: 1px solid var(--border);
		color: var(--muted);
		text-align: center;
		font-size: 0.94rem;
	}

	.state-view.error {
		color: var(--danger);
	}
</style>
