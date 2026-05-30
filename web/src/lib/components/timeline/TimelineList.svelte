<script lang="ts">
	import { createWindowVirtualizer } from '@tanstack/svelte-virtual';
	import { get } from 'svelte/store';
	import { timelineMode, useAppearance } from '$lib/appearance.svelte';
	import StateView from '../StateView.svelte';
	import FeedCard from './FeedCard.svelte';
	import PostCard from './PostCard.svelte';
	import UserCard from './UserCard.svelte';
	import FaIcon from '../FaIcon.svelte';

	type PagingState =
		| { type: 'Loading' }
		| { type: 'Error'; message?: string | null }
		| { type: 'Empty' }
		| {
				type: 'Success';
				itemCount: number;
				isRefreshing?: boolean;
				peek(index: number): any | null;
				get(index: number): void;
		  };

	let {
		listState,
		handleUrl
	}: {
		listState: PagingState;
		handleUrl?: (url: string) => void;
	} = $props();

	const appearance = useAppearance();
	const mode = $derived(timelineMode(appearance));
	const itemCount = $derived(listState.type === 'Success' ? listState.itemCount : 0);
	const rowVirtualizer = createWindowVirtualizer<HTMLElement>({
		count: 0,
		estimateSize: () => 220,
		getItemKey: (index) => itemKey(index),
		overscan: 6
	});

	$effect(() => {
		get(rowVirtualizer).setOptions({ count: itemCount });
	});

	function visibleItem(index: number): any | null {
		if (listState.type !== 'Success') return null;
		return listState.peek(index);
	}

	function itemKey(index: number): string {
		const item = visibleItem(index);
		return `${item?.type ?? 'placeholder'}-${item?.itemKey ?? item?.statusKey?.id ?? index}`;
	}

	function measureVirtualItem(node: HTMLElement) {
		get(rowVirtualizer).measureElement(node);
		return {
			destroy() {
				get(rowVirtualizer).measureElement(null);
			}
		};
	}

	function loadWhenVisible(node: HTMLElement, index: number) {
		let currentIndex = index;
		let loaded = false;
		const load = () => {
			if (loaded || listState.type !== 'Success') return;
			loaded = true;
			listState.get(currentIndex);
		};

		if (typeof IntersectionObserver === 'undefined') {
			load();
			return {
				update(nextIndex: number) {
					currentIndex = nextIndex;
				}
			};
		}

		const observer = new IntersectionObserver(
			(entries) => {
				if (entries.some((entry) => entry.isIntersecting)) load();
			},
			{ rootMargin: '640px 0px' }
		);
		observer.observe(node);

		return {
			update(nextIndex: number) {
				currentIndex = nextIndex;
				loaded = false;
			},
			destroy() {
				observer.disconnect();
			}
		};
	}
</script>

<section class:plain={mode === 'Plain'} class="timeline" aria-label="Timeline">
	{#if listState.type === 'Loading'}
		<StateView state="loading" />
	{:else if listState.type === 'Error'}
		<StateView state="error" message={listState.message ?? 'Failed to load timeline'} />
	{:else if listState.type === 'Empty'}
		<StateView state="empty" message="No posts" />
	{:else}
		<div class="virtual-canvas" style:height={`${$rowVirtualizer.getTotalSize()}px`}>
			{#each $rowVirtualizer.getVirtualItems() as virtualRow (virtualRow.key)}
				{@const item = visibleItem(virtualRow.index)}
				<div
					class="virtual-row"
					data-index={virtualRow.index}
					style:transform={`translateY(${virtualRow.start}px)`}
					use:measureVirtualItem
					use:loadWhenVisible={virtualRow.index}
				>
					{#if item === null}
						<article class="placeholder">
							<div class="skeleton avatar"></div>
							<div class="placeholder-body">
								<div class="skeleton line short"></div>
								<div class="skeleton line"></div>
								<div class="skeleton line medium"></div>
							</div>
						</article>
					{:else if item.type === 'Post'}
						<PostCard post={item} {handleUrl} />
					{:else if item.type === 'Feed'}
						<FeedCard feed={item} {handleUrl} />
					{:else if item.type === 'User'}
						<UserCard user={item.value} />
					{:else if item.type === 'UserList'}
						<article class="compact">
							<div class="icon"><FaIcon name="List" size={18} /></div>
							<div>
								<strong>User list</strong>
								<span>{item.users?.length ?? 0} profiles</span>
							</div>
						</article>
					{:else}
						<article class="compact">
							<div class="icon"><FaIcon name={item.icon ?? 'Info'} size={18} /></div>
							<div>
								<strong>{item.type}</strong>
								<span>{item.createdAt?.relative ?? item.itemKey ?? ''}</span>
							</div>
						</article>
					{/if}
				</div>
			{/each}
		</div>
	{/if}
</section>

<style>
	.timeline {
		display: grid;
		min-width: 0;
	}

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

	.placeholder,
	.compact {
		display: grid;
		grid-template-columns: 46px minmax(0, 1fr);
		gap: 12px;
		padding: 16px 18px;
		border-bottom: 1px solid var(--border);
		background: var(--surface);
		box-sizing: border-box;
	}

	.placeholder {
		min-height: 112px;
	}

	.placeholder-body {
		display: grid;
		align-content: start;
		gap: 10px;
	}

	.skeleton {
		border-radius: 8px;
		background: linear-gradient(
			90deg,
			var(--surface-hover) 0%,
			var(--surface-subtle) 48%,
			var(--surface-hover) 100%
		);
		background-size: 180% 100%;
		animation: skeleton-pulse 1.2s ease-in-out infinite;
	}

	.skeleton.avatar,
	.icon {
		width: 46px;
		height: 46px;
		border-radius: 50%;
	}

	.icon {
		display: grid;
		place-items: center;
		background: var(--surface-hover);
		color: var(--muted-strong);
	}

	.skeleton.line {
		height: 12px;
		width: 100%;
	}

	.skeleton.line.short {
		width: 34%;
	}

	.skeleton.line.medium {
		width: 68%;
	}

	.compact div:last-child {
		min-width: 0;
		display: grid;
		align-content: center;
		gap: 3px;
	}

	.compact strong,
	.compact span {
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.compact span {
		color: var(--muted);
		font-size: 0.86rem;
	}

	@keyframes skeleton-pulse {
		from {
			background-position: 100% 0;
		}
		to {
			background-position: -100% 0;
		}
	}
</style>
