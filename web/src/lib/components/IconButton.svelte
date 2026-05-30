<script lang="ts">
	import FaIcon from './FaIcon.svelte';

	let {
		icon,
		label,
		active = false,
		disabled = false,
		onclick,
		size = 18
	}: {
		icon: string | null | undefined;
		label: string;
		active?: boolean;
		disabled?: boolean;
		onclick?: () => void;
		size?: number;
	} = $props();
</script>

<button
	class:active
	class="icon-button"
	type="button"
	title={label}
	aria-label={label}
	{disabled}
	{onclick}
>
	<FaIcon name={icon} {size} />
</button>

<style>
	.icon-button {
		display: inline-grid;
		width: 40px;
		height: 40px;
		place-items: center;
		border: 0;
		border-radius: 8px;
		background: transparent;
		color: var(--muted-strong, #536172);
		cursor: pointer;
	}

	.icon-button:hover:not(:disabled),
	.icon-button.active {
		background: var(--surface-hover, #edf2f7);
		color: var(--text-strong, #17202c);
	}

	.icon-button:disabled {
		cursor: default;
		opacity: 0.45;
	}
</style>
