<script lang="ts">
	import { navigate } from '$lib/router.svelte';
	import { profilePath } from '$lib/presenter';
	import Avatar from '../Avatar.svelte';
	import RichText from '../RichText.svelte';

	let { user }: { user: any } = $props();

	function openProfile() {
		if (user.key) navigate(profilePath(user.key));
	}
</script>

<article class="user-card">
	<button class="avatar-button" type="button" onclick={openProfile}>
		<Avatar src={user.avatar} name={user.name?.innerText ?? user.handleWithoutAt} />
	</button>
	<div class="body">
		<header>
			<button type="button" onclick={openProfile}>
				<strong>{user.name?.innerText || user.handleWithoutAt || 'Unknown'}</strong>
				<span>{user.handle?.raw ?? user.handle?.canonical ?? ''}</span>
			</button>
		</header>
		{#if user.description}
			<RichText text={user.description} className="description" />
		{/if}
	</div>
</article>

<style>
	.user-card {
		display: grid;
		grid-template-columns: 46px minmax(0, 1fr);
		gap: 12px;
		padding: 16px 18px;
		border-bottom: 1px solid var(--border);
		background: var(--surface);
	}

	button {
		border: 0;
		background: transparent;
		color: inherit;
		font: inherit;
		text-align: left;
		cursor: pointer;
	}

	.avatar-button {
		padding: 0;
	}

	.body {
		min-width: 0;
		display: grid;
		gap: 8px;
	}

	header button {
		display: grid;
		max-width: 100%;
		padding: 0;
	}

	strong,
	span {
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	strong {
		font-size: 0.95rem;
	}

	span {
		color: var(--muted);
		font-size: 0.86rem;
	}

	.description {
		color: var(--muted-strong);
		font-size: 0.93rem;
		line-height: 1.42;
	}
</style>
