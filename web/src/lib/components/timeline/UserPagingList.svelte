<script lang="ts">
	import { createWindowVirtualizer } from '@tanstack/svelte-virtual';
	import { get } from 'svelte/store';
	import StateView from '../StateView.svelte';
	import UserCard from './UserCard.svelte';

	type PagingState =
		| { type: 'Loading' }
		| { type: 'Error'; message?: string | null }
		| { type: 'Empty' }
		| { type: 'Success'; itemCount: number; peek(index: number): any | null; get(index: number): void };

	let { listState }: { listState: PagingState } = $props();

	const itemCount = $derived(listState.type === 'Success' ? listState.itemCount : 0);
	const rowVirtualizer = createWindowVirtualizer<HTMLElement>({
		count: 0,
		estimateSize: () => 96,
		getItemKey: (index) => listState.type === 'Success' ? (listState.peek(index)?.key?.id ?? index) : index,
		overscan: 8
	});

	$effect(() => {
		get(rowVirtualizer).setOptions({ count: itemCount });
	});

	function load(node: HTMLElement, index: number) {
		if (listState.type === 'Success') listState.get(index);
		return {};
	}
</script>

{#if listState.type === 'Loading'}
	<StateView state="loading" />
{:else if listState.type === 'Error'}
	<StateView state="error" message={listState.message ?? 'Failed to load users'} />
{:else if listState.type === 'Empty'}
	<StateView state="empty" message="No users" />
{:else}
	<div class="virtual-canvas" style:height={`${$rowVirtualizer.getTotalSize()}px`}>
		{#each $rowVirtualizer.getVirtualItems() as virtualRow (virtualRow.key)}
			{@const user = listState.peek(virtualRow.index)}
			<div
				class="virtual-row"
				style:transform={`translateY(${virtualRow.start}px)`}
				use:load={virtualRow.index}
			>
				{#if user}
					<UserCard {user} />
				{:else}
					<div class="placeholder"></div>
				{/if}
			</div>
		{/each}
	</div>
{/if}

<style>
	.virtual-canvas {
		position: relative;
		width: 100%;
	}

	.virtual-row {
		position: absolute;
		top: 0;
		left: 0;
		width: 100%;
	}

	.placeholder {
		height: 92px;
		border-bottom: 1px solid var(--border);
		background: var(--surface);
	}
</style>
