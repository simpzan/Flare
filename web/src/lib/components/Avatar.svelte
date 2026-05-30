<script lang="ts">
	let {
		src,
		name = '',
		size = 44
	}: {
		src: string | null | undefined;
		name?: string | null;
		size?: number;
	} = $props();

	const label = $derived(name?.trim() || 'Profile');
</script>

{#if src}
	<img
		class="avatar"
		style={`--avatar-size: ${size}px;`}
		{src}
		alt={label}
		loading="lazy"
	/>
{:else}
	<div class="avatar fallback" style={`--avatar-size: ${size}px;`} aria-label={label}>
		{label.slice(0, 1).toUpperCase()}
	</div>
{/if}

<style>
	.avatar {
		width: var(--avatar-size);
		height: var(--avatar-size);
		border-radius: var(--avatar-radius, 50%);
		background: var(--surface-hover, #e8edf3);
		color: var(--muted-strong, #526071);
		object-fit: cover;
		flex: 0 0 auto;
	}

	.fallback {
		display: grid;
		place-items: center;
		font-weight: 750;
	}
</style>
