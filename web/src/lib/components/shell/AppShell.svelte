<script lang="ts">
	import { createWebDeepLinkPresenter } from '@flare/web-presenters/webDeepLink.svelte';
	import { createWebAppearanceSettingsPresenter } from '@flare/web-presenters/webAppearanceSettings.svelte';
	import { provideAppearanceContext } from '$lib/appearance.svelte';
	import { initRouter, navigate, openExternal, routeState, sectionForRoute } from '$lib/router.svelte';
	import NavigationRail from './NavigationRail.svelte';
	import RouteHost from './RouteHost.svelte';

	initRouter();

	const appearance = provideAppearanceContext(createWebAppearanceSettingsPresenter());

	const deepLink = createWebDeepLinkPresenter(
		(path) => navigate(path),
		(url) => openExternal(url)
	);

	const active = $derived(sectionForRoute(routeState.current));
	const themeClass = $derived(`theme-${appearance.theme.toLowerCase()}`);
	const avatarClass = $derived(appearance.avatarShape === 'SQUARE' ? 'avatar-square' : 'avatar-circle');
	const timelineWidth = $derived(appearance.fullWidthPost ? '980px' : '720px');
	const appStyle = $derived(
		`--accent: ${appearance.colorSeedHex}; --font-adjust: ${appearance.fontSizeDiff}; --line-adjust: ${appearance.lineHeightDiff}; --timeline-width: ${timelineWidth};`
	);

	function handleUrl(url: string) {
		if (!url) return;
		if (url.startsWith('/')) {
			navigate(url);
			return;
		}
		if (url.startsWith('flare://') || url.startsWith('flare-event://')) {
			deepLink.handle(url);
			return;
		}
		try {
			const parsed = new URL(url, window.location.origin);
			if (parsed.origin === window.location.origin) {
				navigate(`${parsed.pathname}${parsed.search}${parsed.hash}`);
			} else {
				deepLink.handle(url);
			}
		} catch {
			openExternal(url);
		}
	}
</script>

<main class={`app-shell ${themeClass} ${avatarClass}`} style={appStyle}>
	<NavigationRail {active} showLabels={appearance.showBottomBarLabels} />
	<section class="workspace">
		<RouteHost route={routeState.current} {handleUrl} />
	</section>
</main>

<style>
	:global(body) {
		margin: 0;
		font-family:
			Inter,
			ui-sans-serif,
			system-ui,
			-apple-system,
			BlinkMacSystemFont,
			'Segoe UI',
			sans-serif;
		background: #f3f6fa;
		color: #17202c;
	}

	:global(button),
	:global(input),
	:global(textarea),
	:global(select) {
		font: inherit;
	}

	:global(*),
	:global(*::before),
	:global(*::after) {
		box-sizing: border-box;
	}

	.app-shell {
		--bg: #f3f6fa;
		--mica: rgb(255 255 255 / 72%);
		--surface: #fff;
		--surface-subtle: #f8fafc;
		--surface-raised: #fff;
		--surface-hover: #eef2f7;
		--border: #dce2eb;
		--border-strong: #cbd5e1;
		--text: #17202c;
		--text-strong: #101828;
		--muted: #667085;
		--muted-strong: #475467;
		--danger: #b42318;
		--button-text: #fff;
		--shadow-soft: 0 18px 48px rgb(15 23 42 / 8%);
		--avatar-radius: 50%;
		--timeline-width: 720px;
		--rail-width: 72px;
		display: grid;
		grid-template-columns: var(--rail-width) minmax(0, 1fr);
		min-height: 100vh;
		background:
			linear-gradient(180deg, rgb(255 255 255 / 46%), transparent 180px),
			var(--bg);
		color: var(--text);
		font-size: calc(15px + (var(--font-adjust) * 1px));
		line-height: calc(1.45 + (var(--line-adjust) * 0.015));
	}

	.app-shell.avatar-square {
		--avatar-radius: 8px;
	}

	.app-shell.theme-dark {
		--bg: #101418;
		--mica: rgb(25 29 35 / 76%);
		--surface: #171b20;
		--surface-subtle: #11161b;
		--surface-raised: #1d2229;
		--surface-hover: #242a32;
		--border: #2f3843;
		--border-strong: #415061;
		--text: #e7edf4;
		--text-strong: #f8fafc;
		--muted: #a2adbc;
		--muted-strong: #c5ceda;
		--danger: #f97066;
		--button-text: #061012;
		--shadow-soft: 0 18px 48px rgb(0 0 0 / 28%);
	}

	@media (prefers-color-scheme: dark) {
		.app-shell.theme-system {
			--bg: #101418;
			--mica: rgb(25 29 35 / 76%);
			--surface: #171b20;
			--surface-subtle: #11161b;
			--surface-raised: #1d2229;
			--surface-hover: #242a32;
			--border: #2f3843;
			--border-strong: #415061;
			--text: #e7edf4;
			--text-strong: #f8fafc;
			--muted: #a2adbc;
			--muted-strong: #c5ceda;
			--danger: #f97066;
			--button-text: #061012;
			--shadow-soft: 0 18px 48px rgb(0 0 0 / 28%);
		}
	}

	.workspace {
		min-width: 0;
		display: grid;
		grid-template-rows: minmax(0, 1fr);
		background: var(--bg);
	}

	@media (max-width: 760px) {
		.app-shell {
			--rail-width: 56px;
		}
	}
</style>
