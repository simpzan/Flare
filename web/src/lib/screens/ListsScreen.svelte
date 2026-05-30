<script lang="ts">
	import TopBar from '$lib/components/shell/TopBar.svelte';
	import StateView from '$lib/components/StateView.svelte';
	import TimelineList from '$lib/components/timeline/TimelineList.svelte';
	import { accountTypeFromRoute, key, type AccountType } from '$lib/presenter';
	import { navigate, type AppRoute } from '$lib/router.svelte';
	import { createAllListPresenter } from '@flare/web-presenters/allList.svelte';
	import { createListTimelinePresenter } from '@flare/web-presenters/listTimeline.svelte';
	import { createWebListManagerPresenter } from '@flare/web-presenters/webListManager.svelte';

	let {
		route,
		handleUrl
	}: {
		route: AppRoute;
		handleUrl?: (url: string) => void;
	} = $props();

	const accountKey = key(route.params.accountHost, route.params.accountId);
	const accountType: AccountType | null = accountKey ? { type: 'Specific', accountKey } : null;
	const allLists = accountType && route.name === 'lists' ? createAllListPresenter(accountType) : null;
	const manager = accountKey ? createWebListManagerPresenter(accountKey.host, accountKey.id) : null;
	const listTimeline =
		accountType && route.name === 'listTimeline' && route.params.listId
			? createListTimelinePresenter(accountType, route.params.listId)
			: null;
	let createTitle = $state('');
	let createDescription = $state('');
	let editingId = $state<string | null>(null);
	let editTitle = $state('');
	let editDescription = $state('');

	function startEdit(list: any) {
		editingId = list.id;
		editTitle = list.title ?? '';
		editDescription = list.description ?? '';
		manager?.clearResult();
	}
</script>

<div class="screen">
	<TopBar title="Lists" subtitle={accountKey ? `${accountKey.id}@${accountKey.host}` : 'Mastodon account required'} />
	<div class="content">
		{#if listTimeline}
			<TimelineList listState={listTimeline.listState} {handleUrl} />
		{:else if allLists}
			<form
				class="create-list"
				onsubmit={(event) => {
					event.preventDefault();
					manager?.createList(createTitle, createDescription);
					createTitle = '';
					createDescription = '';
				}}
			>
				<input bind:value={createTitle} placeholder="New list title" />
				<input bind:value={createDescription} placeholder="Description" />
				<button type="submit" disabled={manager?.busy || !createTitle.trim()}>Create</button>
			</form>
			{#if manager?.error}
				<p class="feedback error">{manager.error}</p>
			{:else if manager?.completed}
				<p class="feedback">List change submitted</p>
			{/if}
			{#if allLists.items.type === 'Loading'}
				<StateView state="loading" />
			{:else if allLists.items.type === 'Error'}
				<StateView state="error" message={allLists.items.message ?? 'Failed to load lists'} />
			{:else if allLists.items.type === 'Empty'}
				<StateView state="empty" message="No lists" />
			{:else}
				{#each Array.from({ length: allLists.items.itemCount }) as _, index}
					{@const list = allLists.items.peek(index)}
					{@const _load = allLists.items.get(index)}
					{#if list}
						<div class="list-row">
							{#if editingId === list.id}
								<form
									class="edit-list"
									onsubmit={(event) => {
										event.preventDefault();
										manager?.updateList(list.id, editTitle, editDescription);
										editingId = null;
									}}
								>
									<input bind:value={editTitle} placeholder="List title" />
									<input bind:value={editDescription} placeholder="Description" />
									<div class="list-actions">
										<button type="submit" disabled={manager?.busy || !editTitle.trim()}>Save</button>
										<button type="button" onclick={() => (editingId = null)}>Cancel</button>
									</div>
								</form>
							{:else}
								<button
									class="list-main"
									type="button"
									onclick={() => navigate(`/list/${accountKey?.host}/${accountKey?.id}/${list.id}`)}
								>
									<strong>{list.title}</strong>
									<span>{list.description ?? 'Mastodon list'}</span>
								</button>
								<div class="list-actions">
									<button type="button" onclick={() => startEdit(list)}>Edit</button>
									<button type="button" onclick={() => manager?.deleteList(list.id)} disabled={manager?.busy}>
										Delete
									</button>
								</div>
							{/if}
						</div>
					{/if}
				{/each}
			{/if}
		{:else}
			<StateView state="empty" message="Import Mastodon data to use lists in the web MVP" />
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

	.create-list {
		display: grid;
		grid-template-columns: minmax(0, 1fr) minmax(0, 1fr) auto;
		gap: 10px;
		border-bottom: 1px solid var(--border);
		padding: 14px 18px;
	}

	.create-list input,
	.edit-list input {
		min-width: 0;
		height: 38px;
		border: 1px solid var(--border-strong);
		border-radius: 8px;
		background: var(--surface);
		color: var(--text);
		padding: 0 10px;
	}

	.feedback {
		margin: 0;
		border-bottom: 1px solid var(--border);
		color: var(--muted);
		padding: 10px 18px;
	}

	.feedback.error {
		color: var(--danger);
	}

	.list-row {
		display: grid;
		grid-template-columns: minmax(0, 1fr) auto;
		gap: 10px;
		align-items: center;
		width: 100%;
		border: 0;
		border-bottom: 1px solid var(--border);
		background: var(--surface);
		color: inherit;
		padding: 12px 18px;
	}

	.list-row:hover,
	.list-main:hover {
		background: var(--surface-hover);
	}

	.list-main,
	.edit-list {
		display: grid;
		min-width: 0;
		gap: 4px;
		border: 0;
		background: transparent;
		color: inherit;
		padding: 0;
		text-align: left;
		cursor: pointer;
	}

	.edit-list {
		grid-column: 1 / -1;
		grid-template-columns: minmax(0, 1fr) minmax(0, 1fr) auto;
		gap: 10px;
		cursor: default;
	}

	.list-main strong,
	.list-main span {
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.list-main span {
		color: var(--muted);
	}

	.list-actions {
		display: flex;
		gap: 8px;
	}

	.list-actions button,
	.create-list button {
		height: 36px;
		border: 1px solid var(--border);
		border-radius: 8px;
		background: var(--surface-raised);
		color: var(--text);
		padding: 0 12px;
		cursor: pointer;
	}

	.create-list button {
		background: var(--accent);
		color: var(--button-text);
	}

	button:disabled {
		cursor: default;
		opacity: 0.55;
	}

	@media (max-width: 760px) {
		.create-list,
		.edit-list,
		.list-row {
			grid-template-columns: minmax(0, 1fr);
		}
	}
</style>
