<script lang="ts">
	import TopBar from '$lib/components/shell/TopBar.svelte';
	import StateView from '$lib/components/StateView.svelte';
	import type { AppRoute } from '$lib/router.svelte';
	import { createWebComposePresenter } from '@flare/web-presenters/webCompose.svelte';

	let { route }: { route: AppRoute } = $props();

	const presenter = createWebComposePresenter(
		route.query.get('accountHost'),
		route.query.get('accountId'),
		route.query.get('replyHost'),
		route.query.get('replyId'),
		route.query.get('quoteHost'),
		route.query.get('quoteId')
	);
</script>

<div class="screen">
	<TopBar title="Compose" subtitle="Mastodon account required" />
	<div class="content">
		{#if presenter.accounts.type === 'Loading'}
			<StateView state="loading" />
		{:else if presenter.accounts.type === 'Error'}
			<StateView state="error" message={presenter.accounts.message ?? 'Failed to load accounts'} />
		{:else if presenter.accounts.data.length === 0}
			<StateView state="empty" message="Import a Mastodon account before composing" />
		{:else}
			<div class="compose">
				<select
					value={presenter.selectedAccount ? `${presenter.selectedAccount.accountKey.host}/${presenter.selectedAccount.accountKey.id}` : ''}
					onchange={(event) => {
						const value = event.currentTarget.value;
						const [host, id] = value.split('/');
						if (host && id) presenter.selectAccount(host, id);
					}}
				>
					{#each presenter.accounts.data as account}
						<option value={`${account.accountKey.host}/${account.accountKey.id}`}>
							{account.accountKey.id}@{account.accountKey.host}
						</option>
					{/each}
				</select>
				<textarea
					value={presenter.text}
					placeholder="What's happening?"
					oninput={(event) => presenter.setText(event.currentTarget.value)}
				></textarea>
				<div class="compose-actions">
					{#if presenter.error}
						<span class="error">{presenter.error}</span>
					{:else if presenter.sent}
						<span>Sent</span>
					{:else}
						<span></span>
					{/if}
					<button type="button" disabled={!presenter.canSend} onclick={() => presenter.send()}>
						{presenter.sending ? 'Sending' : 'Post'}
					</button>
				</div>
			</div>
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

	.compose {
		display: grid;
		gap: 12px;
		padding: 18px;
	}

	select,
	textarea {
		width: 100%;
		border: 1px solid var(--border-strong);
		border-radius: 8px;
		background: var(--surface);
		color: var(--text);
		padding: 10px 12px;
	}

	textarea {
		min-height: 220px;
		resize: vertical;
	}

	.compose-actions {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 12px;
	}

	.compose-actions span {
		color: var(--muted);
	}

	.compose-actions .error {
		color: var(--danger);
	}

	button {
		height: 40px;
		border: 0;
		border-radius: 8px;
		background: var(--accent);
		color: var(--button-text);
		padding: 0 16px;
		cursor: pointer;
	}

	button:disabled {
		background: var(--border-strong);
		cursor: default;
	}
</style>
