<script lang="ts">
	import TimelineList from '$lib/components/timeline/TimelineList.svelte';
	import type { AccountType, MicroBlogKey } from '$lib/presenter';
	import { createWebProfileTimelinePresenter } from '@flare/web-presenters/webProfileTimeline.svelte';

	let {
		accountType,
		userKey,
		tab,
		handleUrl
	}: {
		accountType: AccountType;
		userKey: MicroBlogKey;
		tab: 'Status' | 'StatusWithReplies' | 'Media';
		handleUrl?: (url: string) => void;
	} = $props();

	const presenter = createWebProfileTimelinePresenter(accountType, userKey, tab);
</script>

<TimelineList listState={presenter.listState} {handleUrl} />
