<script lang="ts">
	import TopBar from '$lib/components/shell/TopBar.svelte';
	import StateView from '$lib/components/StateView.svelte';
	import Avatar from '$lib/components/Avatar.svelte';
	import { createDraftBoxPresenter } from '@flare/web-presenters/draftBox.svelte';

	const drafts = createDraftBoxPresenter();

	function draftText(item: any): string {
		return item.data?.content?.trim() || item.data?.text?.trim() || 'Draft';
	}

	function accountLabel(item: any): string {
		return item.accounts
			?.map((entry: any) => `${entry.account?.accountKey?.id ?? ''}@${entry.account?.accountKey?.host ?? ''}`)
			.filter(Boolean)
			.join(', ');
	}
</script>

<div class="screen">
	<TopBar title="Drafts" subtitle="Local compose drafts" />
	<section class="content">
		{#if drafts.items.length === 0}
			<StateView state="empty" message="No drafts" />
		{:else}
			<div class="list">
				{#each drafts.items as item (item.groupId)}
					<article class="draft">
						<div class="avatars">
							{#each item.accounts.slice(0, 3) as account}
								<Avatar src={account.avatar} name={accountLabel(item)} size={34} />
							{/each}
						</div>
						<div class="body">
							<header>
								<strong>{item.status}</strong>
								<span>{item.updatedAt?.relative ?? ''}</span>
							</header>
							<p>{draftText(item)}</p>
							<small>{accountLabel(item)}</small>
						</div>
						<div class="actions">
							<button type="button" onclick={() => drafts.send(item.groupId)}>Send</button>
							<button type="button" onclick={() => drafts.retry(item.groupId)}>Retry</button>
							<button class="danger" type="button" onclick={() => drafts.delete(item.groupId)}>Delete</button>
						</div>
					</article>
				{/each}
			</div>
		{/if}
	</section>
</div>

<style>
	.screen {
		display: grid;
		grid-template-rows: auto minmax(0, 1fr);
	}

	.content {
		width: min(100%, var(--timeline-width));
		min-width: 0;
		border-right: 1px solid var(--border);
		background: var(--surface);
	}

	.list {
		display: grid;
	}

	.draft {
		display: grid;
		grid-template-columns: 58px minmax(0, 1fr) auto;
		gap: 12px;
		align-items: start;
		border-bottom: 1px solid var(--border);
		padding: 16px 18px;
	}

	.avatars {
		display: flex;
		align-items: center;
	}

	.avatars :global(.avatar + .avatar) {
		margin-left: -16px;
		box-shadow: 0 0 0 2px var(--surface);
	}

	.body {
		min-width: 0;
		display: grid;
		gap: 5px;
	}

	header {
		display: flex;
		gap: 10px;
		align-items: baseline;
	}

	header strong,
	p,
	small {
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	header strong {
		color: var(--text-strong);
	}

	header span,
	small {
		color: var(--muted);
		font-size: 0.84rem;
	}

	p {
		margin: 0;
		color: var(--text);
	}

	.actions {
		display: flex;
		gap: 8px;
	}

	button {
		height: 34px;
		border: 1px solid var(--border);
		border-radius: 8px;
		background: var(--surface-raised);
		color: var(--text);
		padding: 0 12px;
		cursor: pointer;
	}

	button:hover {
		background: var(--surface-hover);
	}

	button.danger {
		color: var(--danger);
	}

	@media (max-width: 760px) {
		.draft {
			grid-template-columns: 42px minmax(0, 1fr);
		}

		.actions {
			grid-column: 2;
			flex-wrap: wrap;
		}
	}
</style>
