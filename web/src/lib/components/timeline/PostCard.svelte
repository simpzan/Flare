<script lang="ts">
	import { navigate } from '$lib/router.svelte';
	import { timelineMode, useAppearance } from '$lib/appearance.svelte';
	import { profilePath, statusPath } from '$lib/presenter';
	import Avatar from '../Avatar.svelte';
	import FaIcon from '../FaIcon.svelte';
	import RichText from '../RichText.svelte';
	import MediaGrid from './MediaGrid.svelte';
	import PollView from './PollView.svelte';
	import PostActions from './PostActions.svelte';
	import QuoteCard from './QuoteCard.svelte';

	let {
		post,
		handleUrl
	}: {
		post: any;
		handleUrl?: (url: string) => void;
	} = $props();

	const appearance = useAppearance();
	let revealSensitive = $state(false);
	const mode = $derived(timelineMode(appearance));
	const showMedia = $derived(appearance?.showMedia ?? true);
	const showLinkPreview = $derived(appearance?.showLinkPreview ?? true);
	const expandMediaSize = $derived(appearance?.expandMediaSize ?? true);
	const mediaBlocked = $derived(
		((post.sensitive ?? false) || (post.images ?? []).some((item: any) => item.sensitive)) &&
			!(appearance?.showSensitiveContent || revealSensitive)
	);

	function authorName(value: any): string {
		return value.user?.name?.innerText || value.user?.handleWithoutAt || 'Unknown';
	}

	function handle(value: any): string {
		return value.user?.handle?.raw || value.user?.handle?.canonical || '';
	}

	function cardHost(url: string): string {
		try {
			return new URL(url).host;
		} catch {
			return url;
		}
	}

	function openProfile() {
		if (post.user?.key) navigate(profilePath(post.user.key, post.accountType));
	}

	function openStatus() {
		if (post.statusKey) navigate(statusPath(post.statusKey, post.accountType));
	}
</script>

<article class:plain={mode === 'Plain'} class="status">
	<button class="avatar-button" type="button" title="Open profile" onclick={openProfile}>
		<Avatar src={post.user?.avatar} name={authorName(post)} />
	</button>
	<div class="status-body">
		<header class="status-header">
			<button class="identity" type="button" onclick={openProfile}>
				<strong>{authorName(post)}</strong>
				<span>{handle(post)}</span>
				{#if appearance?.showPlatformLogo && post.platformType}
					<span class="platform" title={post.platformType}>
						<FaIcon name={post.platformType} size={12} />
					</span>
				{/if}
			</button>
			<button class="time-button" type="button" onclick={openStatus}>
				<time title={post.createdAt?.full}>
					{appearance?.absoluteTimestamp ? (post.createdAt?.full ?? post.createdAt?.relative) : post.createdAt?.relative}
				</time>
			</button>
		</header>

		{#if post.contentWarning && !post.contentWarning.isEmpty}
			<RichText text={post.contentWarning} className="content-warning" />
		{/if}

		{#if post.content && !post.content.isEmpty}
			<button class="content-button" type="button" onclick={openStatus}>
				<RichText text={post.content} className="post-text" />
			</button>
		{/if}

		{#if showMedia}
			{#if mediaBlocked}
				<button class="media-warning" type="button" onclick={() => (revealSensitive = true)}>
					Sensitive media hidden
				</button>
			{:else}
				<MediaGrid media={post.images ?? []} expanded={expandMediaSize} />
			{/if}
		{/if}

		{#if post.poll}
			<PollView poll={post.poll} />
		{/if}

		{#if showLinkPreview && post.card}
			<a class="link-card" href={post.card.url} target="_blank" rel="noreferrer">
				{#if post.card.media?.previewUrl || post.card.media?.url}
					<img src={post.card.media.previewUrl ?? post.card.media.url} alt="" loading="lazy" />
				{/if}
				<div>
					<strong>{post.card.title}</strong>
					{#if post.card.description}
						<span>{post.card.description}</span>
					{/if}
					<small>{cardHost(post.card.url)}</small>
				</div>
			</a>
		{/if}

		{#if post.quote?.length > 0}
			<div class="quote-stack">
				{#each post.quote.slice(0, 1) as quote}
					<QuoteCard post={quote} />
				{/each}
			</div>
		{/if}

		<PostActions actions={post.actions ?? []} {handleUrl} />
	</div>
</article>

<style>
	.status {
		display: grid;
		grid-template-columns: 46px minmax(0, 1fr);
		gap: 12px;
		padding: 16px 18px;
		border-bottom: 1px solid var(--border);
		background: var(--surface);
	}

	.status.plain {
		background: var(--surface-subtle);
	}

	.avatar-button,
	.identity,
	.time-button,
	.content-button {
		border: 0;
		background: transparent;
		color: inherit;
		font: inherit;
		text-align: left;
		cursor: pointer;
	}

	.avatar-button,
	.time-button {
		padding: 0;
	}

	.status-body {
		min-width: 0;
		display: grid;
		gap: 8px;
	}

	.status-header {
		display: flex;
		min-width: 0;
		align-items: baseline;
		justify-content: space-between;
		gap: 12px;
	}

	.identity {
		min-width: 0;
		display: flex;
		align-items: baseline;
		gap: 8px;
		padding: 0;
	}

	.identity strong,
	.identity span {
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.identity strong {
		color: var(--text-strong);
		font-size: 0.95rem;
		font-weight: 720;
	}

	.identity span,
	time {
		color: var(--muted);
		font-size: 0.86rem;
	}

	.platform {
		display: inline-grid;
		place-items: center;
		color: var(--muted);
	}

	.content-button {
		display: block;
		width: 100%;
		padding: 0;
	}

	.content-warning {
		width: fit-content;
		max-width: 100%;
		border: 1px solid var(--border);
		border-radius: 8px;
		background: var(--surface-subtle);
		padding: 7px 10px;
		color: var(--muted-strong);
		font-size: 0.88rem;
		font-weight: 650;
	}

	.post-text {
		margin: 0;
		color: var(--text);
		font-size: 0.98rem;
		line-height: 1.48;
	}

	.media-warning {
		min-height: 44px;
		border: 1px solid var(--border);
		border-radius: 8px;
		background: var(--surface-subtle);
		color: var(--muted-strong);
		cursor: pointer;
	}

	.link-card {
		display: grid;
		grid-template-columns: 96px minmax(0, 1fr);
		gap: 12px;
		min-width: 0;
		overflow: hidden;
		border: 1px solid var(--border);
		border-radius: 8px;
		color: inherit;
		text-decoration: none;
	}

	.link-card img {
		width: 96px;
		height: 100%;
		min-height: 92px;
		object-fit: cover;
		background: var(--surface-hover);
	}

	.link-card div {
		min-width: 0;
		display: grid;
		align-content: center;
		gap: 3px;
		padding: 10px 12px 10px 0;
	}

	.link-card strong,
	.link-card span,
	.link-card small {
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.link-card strong {
		font-size: 0.9rem;
	}

	.link-card span,
	.link-card small {
		color: var(--muted);
		font-size: 0.82rem;
	}

	@media (max-width: 640px) {
		.status {
			grid-template-columns: 38px minmax(0, 1fr);
			padding: 14px;
		}

		.link-card {
			grid-template-columns: minmax(0, 1fr);
		}

		.link-card img {
			width: 100%;
			height: 120px;
		}

		.link-card div {
			padding: 0 12px 12px;
		}
	}
</style>
