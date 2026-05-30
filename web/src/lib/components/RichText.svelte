<script lang="ts">
	let {
		text,
		className = ''
	}: {
		text: { platformText?: string; isRtl?: boolean; innerText?: string } | null | undefined;
		className?: string;
	} = $props();
</script>

{#if text}
	<div class={`rich-text ${className}`} dir={text.isRtl ? 'rtl' : 'auto'}>
		{@html text.platformText ?? text.innerText ?? ''}
	</div>
{/if}

<style>
	.rich-text {
		white-space: pre-wrap;
		overflow-wrap: anywhere;
	}

	.rich-text :global(.rt-block) {
		margin: 0 0 0.72em;
	}

	.rich-text :global(.rt-block:last-child) {
		margin-bottom: 0;
	}

	.rich-text :global(a) {
		color: var(--accent);
		text-decoration: none;
	}

	.rich-text :global(a:hover) {
		text-decoration: underline;
	}

	.rich-text :global(code) {
		border-radius: 4px;
		background: var(--surface-hover);
		padding: 0 0.24em;
		font-family:
			ui-monospace,
			SFMono-Regular,
			Menlo,
			Monaco,
			Consolas,
			'Liberation Mono',
			monospace;
		font-size: 0.94em;
	}

	.rich-text :global(.rt-inline-image) {
		display: inline-block;
		width: 1.2em;
		height: 1.2em;
		object-fit: contain;
		vertical-align: -0.22em;
	}

	.rich-text :global(.rt-block-image) {
		overflow: hidden;
		margin: 8px 0 0;
		border: 1px solid var(--border);
		border-radius: 8px;
		background: var(--surface-subtle);
	}

	.rich-text :global(.rt-block-image img) {
		display: block;
		width: 100%;
		max-height: 420px;
		object-fit: cover;
	}

	.rich-text :global(.rt-blockquote) {
		border-left: 3px solid var(--border-strong);
		padding-left: 12px;
		color: var(--muted-strong);
	}

	.rich-text :global(.rt-align-center) {
		text-align: center;
	}
</style>
