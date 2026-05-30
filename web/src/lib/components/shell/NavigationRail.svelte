<script lang="ts">
	import { navigate } from '$lib/router.svelte';
	import FaIcon from '../FaIcon.svelte';

	let {
		active = 'home',
		showLabels = false
	}: {
		active?: string;
		showLabels?: boolean;
	} = $props();

	const items = [
		{ id: 'home', icon: 'Home', label: 'Home', path: '/' },
		{ id: 'notifications', icon: 'Notification', label: 'Notifications', path: '/notifications' },
		{ id: 'search', icon: 'Search', label: 'Search', path: '/search' },
		{ id: 'discover', icon: 'Featured', label: 'Discover', path: '/discover' },
		{ id: 'lists', icon: 'List', label: 'Lists', path: '/lists' },
		{ id: 'rss', icon: 'Rss', label: 'RSS', path: '/rss' },
		{ id: 'drafts', icon: 'Bookmark', label: 'Drafts', path: '/drafts' },
		{ id: 'compose', icon: 'Edit', label: 'Compose', path: '/compose' },
		{ id: 'settings', icon: 'Settings', label: 'Settings', path: '/settings', bottom: true }
	];
</script>

<aside class:with-labels={showLabels} class="rail" aria-label="Primary navigation">
	<div class="brand" aria-label="Flare">F</div>
	<nav class="rail-nav">
		{#each items.filter((item) => !item.bottom) as item}
			<button
				class:active={active === item.id}
				class="rail-button"
				type="button"
				title={item.label}
				aria-label={item.label}
				onclick={() => navigate(item.path)}
			>
				<span class="indicator"></span>
				<FaIcon name={item.icon} size={18} />
				{#if showLabels}
					<span class="label">{item.label}</span>
				{/if}
			</button>
		{/each}
	</nav>
	<div class="rail-bottom">
		{#each items.filter((item) => item.bottom) as item}
			<button
				class:active={active === item.id}
				class="rail-button"
				type="button"
				title={item.label}
				aria-label={item.label}
				onclick={() => navigate(item.path)}
			>
				<span class="indicator"></span>
				<FaIcon name={item.icon} size={18} />
				{#if showLabels}
					<span class="label">{item.label}</span>
				{/if}
			</button>
		{/each}
	</div>
</aside>

<style>
	.rail {
		position: sticky;
		top: 0;
		display: grid;
		grid-template-rows: 52px minmax(0, 1fr) auto;
		gap: 10px;
		width: var(--rail-width);
		height: 100vh;
		justify-items: center;
		border-right: 1px solid var(--border);
		background: var(--mica);
		backdrop-filter: blur(26px) saturate(120%);
		padding: 12px 0 14px;
		box-sizing: border-box;
	}

	.brand {
		display: grid;
		width: 34px;
		height: 34px;
		place-items: center;
		align-self: center;
		border-radius: 10px;
		background: var(--accent);
		color: var(--button-text);
		font-weight: 800;
		box-shadow: 0 8px 22px color-mix(in srgb, var(--accent) 24%, transparent);
	}

	.rail-nav,
	.rail-bottom {
		display: grid;
		gap: 6px;
		justify-items: center;
	}

	.rail-nav {
		align-content: start;
	}

	.rail-button {
		position: relative;
		display: grid;
		width: 48px;
		min-height: 44px;
		place-items: center;
		gap: 2px;
		border: 0;
		border-radius: 9px;
		background: transparent;
		color: var(--muted-strong);
		cursor: pointer;
	}

	.rail-button:hover,
	.rail-button.active {
		background: var(--surface-hover);
		color: var(--text-strong);
	}

	.rail-button.active .indicator {
		position: absolute;
		left: -9px;
		width: 3px;
		height: 20px;
		border-radius: 999px;
		background: var(--accent);
	}

	.label {
		max-width: 54px;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		font-size: 0.66rem;
		font-weight: 650;
		line-height: 1.1;
	}

	@media (max-width: 760px) {
		.rail.with-labels .label {
			display: none;
		}

		.rail-button {
			width: 44px;
		}
	}
</style>
