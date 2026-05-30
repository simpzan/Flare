<script lang="ts">
	import TopBar from '$lib/components/shell/TopBar.svelte';
	import TimelineList from '$lib/components/timeline/TimelineList.svelte';
	import StateView from '$lib/components/StateView.svelte';
	import { createAllNotificationPresenter } from '@flare/web-presenters/allNotification.svelte';

	let { handleUrl }: { handleUrl?: (url: string) => void } = $props();

	const presenter = createAllNotificationPresenter();
</script>

<div class="screen">
	<TopBar title="Notifications" subtitle="Available after importing a Mastodon account" />
	<div class="content">
		{#if presenter.notifications.length === 0 && presenter.timeline.type === 'Empty'}
			<StateView state="empty" message="No Mastodon account notifications available" />
		{:else}
			<TimelineList listState={presenter.timeline} {handleUrl} />
		{/if}
	</div>
</div>

<style>
	.screen {
		display: grid;
		grid-template-rows: auto minmax(0, 1fr);
	}

	.content {
		width: min(100%, var(--timeline-width));
		border-right: 1px solid var(--border);
		background: var(--surface);
	}
</style>
