<script lang="ts">
	import { useAppearance } from '$lib/appearance.svelte';
	import FaIcon from '../FaIcon.svelte';

	type ActionItem = {
		type?: 'Item';
		icon?: string | null;
		clickUrl?: string | null;
		count?: { humanized?: string | null } | null;
		text?: { type: 'Raw'; text: string } | { type: 'Localized'; action_type?: string; parameters?: string[] } | null;
	};

	type ActionMenu =
		| ActionItem
		| { type: 'Divider' }
		| { type: 'Group'; displayItem: ActionItem; actions: ActionMenu[] };

	let {
		actions = [],
		handleUrl
	}: {
		actions?: ActionMenu[];
		handleUrl?: (url: string) => void;
	} = $props();

	const appearance = useAppearance();
	const actionStyle = $derived(appearance?.postActionStyle ?? 'LeftAligned');
	const showNumbers = $derived(appearance?.showNumbers ?? true);

	function actionItems(items: ActionMenu[]): ActionItem[] {
		const result: ActionItem[] = [];
		for (const action of items) {
			if (action.type === 'Item') result.push(action);
			else if (action.type === 'Group') result.push(action.displayItem);
		}
		return result.slice(0, 6);
	}

	function actionLabel(action: ActionItem): string {
		if (action.text?.type === 'Raw') return action.text.text;
		if (action.text?.type === 'Localized') return action.text.action_type ?? 'Action';
		return action.icon ?? 'Action';
	}

	function run(action: ActionItem) {
		if (action.clickUrl) handleUrl?.(action.clickUrl);
	}
</script>

{#if actionStyle !== 'Hidden'}
	<div class={`actions style-${actionStyle.toLowerCase()}`} aria-label="Post actions">
		{#each actionItems(actions) as action}
			<button
				type="button"
				title={actionLabel(action)}
				aria-label={actionLabel(action)}
				disabled={!action.clickUrl}
				onclick={() => run(action)}
			>
				<FaIcon name={action.icon} size={15} />
				{#if showNumbers && action.count?.humanized}
					<span>{action.count.humanized}</span>
				{/if}
			</button>
		{/each}
	</div>
{/if}

<style>
	.actions {
		display: flex;
		align-items: center;
		justify-content: flex-start;
		gap: 8px;
		max-width: 390px;
		padding-top: 2px;
	}

	.actions.style-rightaligned {
		margin-left: auto;
		justify-content: flex-end;
	}

	.actions.style-stretch {
		max-width: none;
		justify-content: space-between;
	}

	.actions button {
		display: inline-flex;
		min-width: 34px;
		height: 32px;
		align-items: center;
		justify-content: center;
		gap: 6px;
		border: 0;
		border-radius: 8px;
		background: transparent;
		color: var(--muted);
		cursor: pointer;
	}

	.actions button:hover:not(:disabled) {
		background: var(--surface-hover);
		color: var(--muted-strong);
	}

	.actions button:disabled {
		cursor: default;
		opacity: 0.65;
	}

	.actions span {
		font-size: 0.82rem;
	}
</style>
