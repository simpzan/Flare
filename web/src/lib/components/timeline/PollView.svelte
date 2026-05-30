<script lang="ts">
	let {
		poll
	}: {
		poll: any;
	} = $props();

	const maxPercentage = $derived(
		Math.max(1, ...(poll?.options ?? []).map((option: any) => Number(option.percentage ?? 0)))
	);
</script>

{#if poll?.options?.length}
	<div class="poll" aria-label="Poll">
		{#each poll.options as option, index}
			<div class="option" class:voted={poll.ownVotes?.includes(index)}>
				<div
					class="bar"
					style={`width: ${Math.max(2, (Number(option.percentage ?? 0) / maxPercentage) * 100)}%;`}
				></div>
				<span>{option.title}</span>
				<strong>{option.humanizedPercentage ?? `${Math.round(Number(option.percentage ?? 0))}%`}</strong>
			</div>
		{/each}
		<div class="meta">
			<span>{poll.multiple ? 'Multiple choice' : 'Single choice'}</span>
			{#if poll.expiredAt?.relative}
				<span>{poll.expired ? 'Closed' : 'Closes'} {poll.expiredAt.relative}</span>
			{/if}
		</div>
	</div>
{/if}

<style>
	.poll {
		display: grid;
		gap: 7px;
	}

	.option {
		position: relative;
		display: grid;
		grid-template-columns: minmax(0, 1fr) auto;
		align-items: center;
		min-height: 36px;
		overflow: hidden;
		border: 1px solid var(--border);
		border-radius: 8px;
		background: var(--surface-subtle);
		color: var(--text);
		padding: 0 10px;
	}

	.option.voted {
		border-color: color-mix(in srgb, var(--accent) 52%, var(--border));
	}

	.bar {
		position: absolute;
		inset: 0 auto 0 0;
		background: color-mix(in srgb, var(--accent) 14%, transparent);
	}

	.option span,
	.option strong {
		position: relative;
		z-index: 1;
		min-width: 0;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.option strong {
		color: var(--muted-strong);
		font-size: 0.84rem;
	}

	.meta {
		display: flex;
		flex-wrap: wrap;
		gap: 10px;
		color: var(--muted);
		font-size: 0.82rem;
	}
</style>
