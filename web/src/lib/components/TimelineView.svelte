<script lang="ts">
	import { bindTimelinePresenter } from '@flare/web-presenters/timeline.svelte';
	import type { TimelineTabItemV2 } from '@flare/web-presenters/homeTimelineWithTabs.svelte';
	import TimelineList from './timeline/TimelineList.svelte';

	let {
		tab,
		handleUrl
	}: {
		tab: TimelineTabItemV2;
		handleUrl?: (url: string) => void;
	} = $props();

	// svelte-ignore state_referenced_locally -- parent keys this component by tab id.
	const timeline = bindTimelinePresenter(tab.createPresenter());
</script>

<TimelineList listState={timeline.listState} {handleUrl} />
