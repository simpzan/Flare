<script lang="ts">
	import TopBar from '$lib/components/shell/TopBar.svelte';
	import StateView from '$lib/components/StateView.svelte';
	import TimelineList from '$lib/components/timeline/TimelineList.svelte';
	import { accountTypeFromRoute, key } from '$lib/presenter';
	import type { AppRoute } from '$lib/router.svelte';
	import { createStatusContextPresenter } from '@flare/web-presenters/statusContext.svelte';

	let {
		route,
		handleUrl
	}: {
		route: AppRoute;
		handleUrl?: (url: string) => void;
	} = $props();

	const statusKey = key(route.params.host, route.params.id);
	const accountType = accountTypeFromRoute(route, route.params.host ?? undefined);
	const presenter = statusKey ? createStatusContextPresenter(accountType, statusKey) : null;
</script>

<div class="screen">
	<TopBar title="Status" subtitle={statusKey ? `${statusKey.id}@${statusKey.host}` : 'Invalid status'} />
	<div class="content">
		{#if presenter}
			{#if presenter.current.type === 'Error'}
				<StateView state="error" message={presenter.current.message ?? 'Failed to load status'} />
			{/if}
			<TimelineList listState={presenter.listState} {handleUrl} />
		{:else}
			<StateView state="empty" message="Invalid status route" />
		{/if}
	</div>
</div>

<style>
	.screen {
		min-width: 0;
		display: grid;
		grid-template-rows: auto minmax(0, 1fr);
	}

	.content {
		width: min(100%, var(--timeline-width));
		min-width: 0;
		border-right: 1px solid var(--border);
		background: var(--surface);
	}

	@media (min-width: 1180px) {
		.content {
			margin-left: calc((100vw - var(--rail-width) - var(--timeline-width)) / 2);
			border-left: 1px solid var(--border);
		}
	}
</style>
