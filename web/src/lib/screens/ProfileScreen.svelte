<script lang="ts">
	import Avatar from '$lib/components/Avatar.svelte';
	import RichText from '$lib/components/RichText.svelte';
	import TopBar from '$lib/components/shell/TopBar.svelte';
	import StateView from '$lib/components/StateView.svelte';
	import PostActions from '$lib/components/timeline/PostActions.svelte';
	import UserPagingList from '$lib/components/timeline/UserPagingList.svelte';
	import { accountTypeFromRoute, key } from '$lib/presenter';
	import { navigate, type AppRoute } from '$lib/router.svelte';
	import { createFansPresenter } from '@flare/web-presenters/fans.svelte';
	import { createFollowingPresenter } from '@flare/web-presenters/following.svelte';
	import { createProfilePresenter } from '@flare/web-presenters/profile.svelte';
	import ProfileTimelinePanel from './ProfileTimelinePanel.svelte';

	let {
		route,
		handleUrl
	}: {
		route: AppRoute;
		handleUrl?: (url: string) => void;
	} = $props();

	const userKey = key(route.params.host, route.params.id);
	const accountType = accountTypeFromRoute(route, route.params.host ?? undefined);
	const profile = createProfilePresenter(accountType, userKey);
	const list =
		userKey && route.params.tab === 'following'
			? createFollowingPresenter(accountType, userKey)
			: userKey && route.params.tab === 'fans'
				? createFansPresenter(accountType, userKey)
				: null;

	const user = $derived(profile.userState.type === 'Success' ? profile.userState.data : null);
	let profileTab = $state<'Status' | 'StatusWithReplies' | 'Media'>('Status');
</script>

<div class="screen">
	<TopBar title={user?.name?.innerText ?? 'Profile'} subtitle={user?.handle?.raw ?? userKey?.host} />
	<div class="content">
		{#if profile.userState.type === 'Loading'}
			<StateView state="loading" />
		{:else if profile.userState.type === 'Error'}
			<StateView state="error" message={profile.userState.message ?? 'Failed to load profile'} />
		{:else if user}
			<section class="profile-header">
				{#if user.banner}
					<img class="banner" src={user.banner} alt="" loading="lazy" />
				{:else}
					<div class="banner fallback"></div>
				{/if}
				<div class="identity-row">
					<Avatar src={user.avatar} name={user.name?.innerText} size={72} />
					<div class="names">
						<strong>{user.name?.innerText || user.handleWithoutAt}</strong>
						<span>{user.handle?.raw}</span>
					</div>
				</div>
				{#if user.description}
					<RichText text={user.description} className="description" />
				{/if}
				<div class="metrics">
					<button type="button" onclick={() => userKey && navigate(`/following/${userKey.host}/${userKey.id}`)}>
						<strong>{user.matrices?.followsCountHumanized ?? '0'}</strong>
						<span>Following</span>
					</button>
					<button type="button" onclick={() => userKey && navigate(`/fans/${userKey.host}/${userKey.id}`)}>
						<strong>{user.matrices?.fansCountHumanized ?? '0'}</strong>
						<span>Followers</span>
					</button>
					<div>
						<strong>{user.matrices?.statusesCountHumanized ?? '0'}</strong>
						<span>Posts</span>
					</div>
				</div>
				<PostActions actions={profile.actions} {handleUrl} />
			</section>
			{#if list}
				<UserPagingList listState={list.listState} />
			{:else}
				<div class="profile-tabs">
					<button class:active={profileTab === 'Status'} type="button" onclick={() => (profileTab = 'Status')}>
						Posts
					</button>
					<button class:active={profileTab === 'StatusWithReplies'} type="button" onclick={() => (profileTab = 'StatusWithReplies')}>
						Replies
					</button>
					<button class:active={profileTab === 'Media'} type="button" onclick={() => (profileTab = 'Media')}>
						Media
					</button>
				</div>
				{#if userKey}
					{#key profileTab}
						<ProfileTimelinePanel {accountType} {userKey} tab={profileTab} {handleUrl} />
					{/key}
				{:else}
					<StateView state="empty" message="Invalid profile route" />
				{/if}
			{/if}
		{/if}
	</div>
</div>

<style>
	.screen {
		min-width: 0;
		display: grid;
		grid-template-rows: auto minmax(0, 1fr);
	}

	.content {
		width: min(100%, var(--timeline-width));
		min-width: 0;
		border-right: 1px solid var(--border);
		background: var(--surface);
	}

	.profile-header {
		display: grid;
		gap: 14px;
		border-bottom: 1px solid var(--border);
		padding-bottom: 16px;
	}

	.banner {
		width: 100%;
		height: 180px;
		object-fit: cover;
		background: var(--surface-hover);
	}

	.banner.fallback {
		background: linear-gradient(135deg, var(--surface-hover), var(--surface-subtle));
	}

	.identity-row {
		display: flex;
		min-width: 0;
		align-items: end;
		gap: 14px;
		padding: 0 18px;
		margin-top: -42px;
	}

	.names {
		min-width: 0;
		display: grid;
		padding-bottom: 4px;
	}

	.names strong,
	.names span {
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.names strong {
		font-size: 1.18rem;
	}

	.names span {
		color: var(--muted);
		font-size: 0.9rem;
	}

	.description {
		padding: 0 18px;
		color: var(--muted-strong);
		line-height: 1.45;
	}

	.metrics {
		display: flex;
		gap: 18px;
		padding: 0 18px;
	}

	.metrics button,
	.metrics div {
		display: inline-flex;
		gap: 5px;
		border: 0;
		background: transparent;
		color: inherit;
		padding: 0;
	}

	.metrics span {
		color: var(--muted);
	}

	.profile-header :global(.actions) {
		margin: 0 18px;
	}

	.profile-tabs {
		display: flex;
		gap: 8px;
		border-bottom: 1px solid var(--border);
		padding: 10px 18px;
	}

	.profile-tabs button {
		height: 38px;
		border: 0;
		border-radius: 8px;
		background: var(--surface-hover);
		color: var(--muted-strong);
		padding: 0 14px;
		cursor: pointer;
	}

	.profile-tabs button.active {
		background: var(--accent);
		color: var(--button-text);
	}

	@media (min-width: 1180px) {
		.content {
			margin-left: calc((100vw - var(--rail-width) - var(--timeline-width)) / 2);
			border-left: 1px solid var(--border);
		}
	}
</style>
