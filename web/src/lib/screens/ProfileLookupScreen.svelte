<script lang="ts">
	import UserCard from '$lib/components/timeline/UserCard.svelte';
	import TopBar from '$lib/components/shell/TopBar.svelte';
	import StateView from '$lib/components/StateView.svelte';
	import { accountTypeFromRoute } from '$lib/presenter';
	import type { AppRoute } from '$lib/router.svelte';
	import { createProfileWithUserNameAndHostPresenter } from '@flare/web-presenters/profileWithUserNameAndHost.svelte';

	let { route }: { route: AppRoute } = $props();

	const userName = route.params.userName ?? '';
	const host = route.params.host ?? '';
	const accountType = accountTypeFromRoute(route, host || undefined);
	const presenter =
		userName && host ? createProfileWithUserNameAndHostPresenter(userName, host, accountType) : null;
</script>

<div class="screen">
	<TopBar title="Profile" subtitle={userName && host ? `${userName}@${host}` : 'Lookup'} />
	<div class="content">
		{#if !presenter}
			<StateView state="empty" message="Invalid profile lookup route" />
		{:else if presenter.user.type === 'Loading'}
			<StateView state="loading" />
		{:else if presenter.user.type === 'Error'}
			<StateView state="error" message={presenter.user.message ?? 'Failed to load profile'} />
		{:else}
			<UserCard user={presenter.user.data} />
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
