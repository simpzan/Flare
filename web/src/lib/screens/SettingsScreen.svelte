<script lang="ts">
	import { useAppearance } from '$lib/appearance.svelte';
	import TopBar from '$lib/components/shell/TopBar.svelte';
	import StateView from '$lib/components/StateView.svelte';
	import { navigate, type AppRoute } from '$lib/router.svelte';
	import { isMastodonAccount } from '$lib/presenter';
	import { createAccountsPresenter } from '@flare/web-presenters/accounts.svelte';
	import { createAiConfigPresenter } from '@flare/web-presenters/aiConfig.svelte';
	import { createDevModePresenter } from '@flare/web-presenters/devMode.svelte';
	import { createStoragePresenter } from '@flare/web-presenters/storage.svelte';
	import { createWebDataPortabilityPresenter } from '@flare/web-presenters/webDataPortability.svelte';
	import { createWebLocalFilterPresenter } from '@flare/web-presenters/webLocalFilter.svelte';

	let { route }: { route: AppRoute } = $props();

	const appearance = useAppearance();
	const accounts = createAccountsPresenter();
	const storage = createStoragePresenter();
	const data = createWebDataPortabilityPresenter();
	const filters = createWebLocalFilterPresenter();
	const ai = createAiConfigPresenter();
	const logs = createDevModePresenter();

	let importText = $state('');
	let keyword = $state('');
	let filterTimeline = $state(true);
	let filterNotification = $state(true);
	let filterSearch = $state(true);
	let filterRegex = $state(false);
	let excludedLanguagesText = $state('');

	const tab = $derived(route.params.tab ?? 'main');
	const logText = $derived(logs.printMessageToString());

	const groups = [
		{
			title: 'General',
			items: [
				{ id: 'main', label: 'Settings' },
				{ id: 'accounts', label: 'Accounts' },
				{ id: 'storage', label: 'Storage' },
				{ id: 'data', label: 'Import / Export' },
				{ id: 'logs', label: 'App Log' },
				{ id: 'about', label: 'About' }
			]
		},
		{
			title: 'Appearance',
			items: [
				{ id: 'appearance-theme', label: 'Theme' },
				{ id: 'appearance-layout', label: 'Layout' },
				{ id: 'appearance-display', label: 'Display' },
				{ id: 'appearance-media', label: 'Media' }
			]
		},
		{
			title: 'Content',
			items: [{ id: 'filters', label: 'Local Filter' }]
		},
		{
			title: 'AI',
			items: [
				{ id: 'ai', label: 'AI Config' },
				{ id: 'translation', label: 'Translation' }
			]
		}
	];

	const tabTitle = $derived(groups.flatMap((group) => group.items).find((item) => item.id === tab)?.label ?? 'Settings');

	function selectTab(id: string) {
		navigate(`/settings/${id}`);
	}

	function setOption(setter: ((value: string) => void) | undefined, value: string) {
		setter?.(value);
	}

	function boolText(value: boolean) {
		return value ? 'On' : 'Off';
	}

	function syncExcludedLanguages() {
		ai.setAutoTranslateExcludedLanguages(
			excludedLanguagesText
				.split(/[\n,]/)
				.map((value) => value.trim())
				.filter(Boolean)
		);
	}

	$effect(() => {
		const next = ai.autoTranslateExcludedLanguages.join('\n');
		if (!excludedLanguagesText && next) excludedLanguagesText = next;
	});
</script>

<div class="screen">
	<TopBar title="Settings" subtitle={tabTitle} />
	<div class="layout">
		<nav class="settings-nav" aria-label="Settings sections">
			{#each groups as group}
				<section>
					<h3>{group.title}</h3>
					{#each group.items as item}
						<button class:active={tab === item.id} type="button" onclick={() => selectTab(item.id)}>
							{item.label}
						</button>
					{/each}
				</section>
			{/each}
		</nav>

		<section class="panel">
			{#if tab === 'main'}
				<h2>Settings</h2>
				<div class="tiles">
					<button type="button" onclick={() => selectTab('appearance-theme')}>
						<strong>Appearance</strong>
						<span>Theme, layout, display, media</span>
					</button>
					<button type="button" onclick={() => selectTab('accounts')}>
						<strong>Accounts</strong>
						<span>Mastodon accounts imported from desktop data</span>
					</button>
					<button type="button" onclick={() => selectTab('filters')}>
						<strong>Local Filter</strong>
						<span>Keyword filters for timeline, notification, and search</span>
					</button>
					<button type="button" onclick={() => selectTab('ai')}>
						<strong>AI / Translation</strong>
						<span>OpenAI, DeepL, Google, LibreTranslate settings</span>
					</button>
				</div>
			{:else if tab === 'accounts'}
				<h2>Accounts</h2>
				{#if accounts.accounts.type === 'Loading'}
					<StateView state="loading" />
				{:else if accounts.accounts.type === 'Error'}
					<StateView state="error" message={accounts.accounts.message ?? 'Failed to load accounts'} />
				{:else}
					{@const mastodonAccounts = accounts.accounts.data.filter((item) => isMastodonAccount(item.account))}
					{@const unsupportedAccounts = accounts.accounts.data.filter((item) => !isMastodonAccount(item.account))}
					{#if mastodonAccounts.length === 0}
						<StateView state="empty" message="No Mastodon account data found. Import desktop data to enable account features." />
					{:else}
						<div class="stack">
							{#each mastodonAccounts as item}
								<div class="row">
									<div>
										<strong>{item.account.accountKey.id}@{item.account.accountKey.host}</strong>
										<span>{item.account.platformType}</span>
									</div>
									<div class="row-actions">
										<button type="button" onclick={() => navigate(`/lists/${item.account.accountKey.host}/${item.account.accountKey.id}`)}>
											Lists
										</button>
										<button type="button" onclick={() => accounts.setActiveAccount(item.account.accountKey)}>
											Use
										</button>
										<button type="button" onclick={() => accounts.removeAccount(item.account.accountKey)}>
											Remove
										</button>
									</div>
								</div>
							{/each}
						</div>
					{/if}
					{#if unsupportedAccounts.length > 0}
						<p class="muted">
							Unsupported imported accounts are hidden on web: {unsupportedAccounts.map((item) => item.account.platformType).join(', ')}
						</p>
					{/if}
				{/if}
			{:else if tab === 'appearance-theme'}
				<h2>Theme</h2>
				<div class="section-card">
					<label class="field">
						<span>Theme</span>
						<div class="segmented compact">
							{#each ['LIGHT', 'SYSTEM', 'DARK'] as value}
								<button class:active={appearance?.theme === value} type="button" onclick={() => setOption(appearance?.setTheme, value)}>
									{value === 'LIGHT' ? 'Light' : value === 'DARK' ? 'Dark' : 'System'}
								</button>
							{/each}
						</div>
					</label>
					<label class="field two">
						<span>Accent color</span>
						<input type="color" value={appearance?.colorSeedHex ?? '#02EBD2'} oninput={(event) => appearance?.setColorSeedHex(event.currentTarget.value)} />
					</label>
					<label class="field two">
						<span>Font size</span>
						<input
							type="range"
							min="-4"
							max="4"
							step="0.5"
							value={appearance?.fontSizeDiff ?? 0}
							oninput={(event) => appearance?.setFontSizeDiff(Number(event.currentTarget.value))}
						/>
					</label>
					<label class="toggle">
						<span><strong>Pure color mode</strong><small>{boolText(appearance?.pureColorMode ?? true)}</small></span>
						<input type="checkbox" checked={appearance?.pureColorMode ?? true} onchange={(event) => appearance?.setPureColorMode(event.currentTarget.checked)} />
					</label>
					<label class="toggle">
						<span><strong>Dynamic theme</strong><small>Persisted for parity with desktop</small></span>
						<input type="checkbox" checked={appearance?.dynamicTheme ?? true} onchange={(event) => appearance?.setDynamicTheme(event.currentTarget.checked)} />
					</label>
					<label class="field">
						<span>Avatar shape</span>
						<div class="segmented compact">
							<button class:active={appearance?.avatarShape === 'CIRCLE'} type="button" onclick={() => appearance?.setAvatarShape('CIRCLE')}>Circle</button>
							<button class:active={appearance?.avatarShape === 'SQUARE'} type="button" onclick={() => appearance?.setAvatarShape('SQUARE')}>Square</button>
						</div>
					</label>
				</div>
			{:else if tab === 'appearance-layout'}
				<h2>Layout</h2>
				<div class="section-card">
					<label class="field">
						<span>Bottom bar style</span>
						<div class="segmented compact">
							{#each ['Classic', 'Floating'] as value}
								<button class:active={appearance?.bottomBarStyle === value} type="button" onclick={() => appearance?.setBottomBarStyle(value)}>{value}</button>
							{/each}
						</div>
					</label>
					<label class="field">
						<span>Bottom bar behavior</span>
						<select value={appearance?.bottomBarBehavior ?? 'MinimizeOnScroll'} onchange={(event) => appearance?.setBottomBarBehavior(event.currentTarget.value)}>
							<option value="AlwaysShow">Always show</option>
							<option value="HideOnScroll">Hide on scroll</option>
							<option value="MinimizeOnScroll">Minimize on scroll</option>
						</select>
					</label>
					<label class="toggle">
						<span><strong>Show navigation labels</strong><small>Applies to the web left rail</small></span>
						<input type="checkbox" checked={appearance?.showBottomBarLabels ?? false} onchange={(event) => appearance?.setShowBottomBarLabels(event.currentTarget.checked)} />
					</label>
					<label class="toggle">
						<span><strong>Show compose in home timeline</strong><small>{boolText(appearance?.showComposeInHomeTimeline ?? true)}</small></span>
						<input type="checkbox" checked={appearance?.showComposeInHomeTimeline ?? true} onchange={(event) => appearance?.setShowComposeInHomeTimeline(event.currentTarget.checked)} />
					</label>
					<label class="field">
						<span>Timeline display</span>
						<div class="segmented compact">
							<button class:active={appearance?.timelineDisplayMode === 'Card'} type="button" onclick={() => appearance?.setTimelineDisplayMode('Card')}>Card</button>
							<button class:active={appearance?.timelineDisplayMode === 'Plain'} type="button" onclick={() => appearance?.setTimelineDisplayMode('Plain')}>Plain</button>
							<button type="button" disabled>Gallery</button>
						</div>
						<small>Web timeline stays a standard virtual list; gallery/waterfall is disabled.</small>
					</label>
					<label class="toggle">
						<span><strong>Full width post</strong><small>Widens the timeline column</small></span>
						<input type="checkbox" checked={appearance?.fullWidthPost ?? false} onchange={(event) => appearance?.setFullWidthPost(event.currentTarget.checked)} />
					</label>
					<label class="field">
						<span>Post actions</span>
						<select value={appearance?.postActionStyle ?? 'LeftAligned'} onchange={(event) => appearance?.setPostActionStyle(event.currentTarget.value)}>
							<option value="Hidden">Hidden</option>
							<option value="LeftAligned">Left aligned</option>
							<option value="RightAligned">Right aligned</option>
							<option value="Stretch">Stretch</option>
						</select>
					</label>
					<label class="toggle">
						<span><strong>Show action numbers</strong><small>{boolText(appearance?.showNumbers ?? true)}</small></span>
						<input type="checkbox" checked={appearance?.showNumbers ?? true} onchange={(event) => appearance?.setShowNumbers(event.currentTarget.checked)} />
					</label>
					<div class="disabled-row">
						<strong>Deck mode</strong>
						<span>Disabled on web MVP</span>
					</div>
				</div>
			{:else if tab === 'appearance-display'}
				<h2>Display</h2>
				<div class="section-card">
					<label class="toggle">
						<span><strong>Absolute timestamp</strong><small>{boolText(appearance?.absoluteTimestamp ?? false)}</small></span>
						<input type="checkbox" checked={appearance?.absoluteTimestamp ?? false} onchange={(event) => appearance?.setAbsoluteTimestamp(event.currentTarget.checked)} />
					</label>
					<label class="toggle">
						<span><strong>Show platform logo</strong><small>{boolText(appearance?.showPlatformLogo ?? true)}</small></span>
						<input type="checkbox" checked={appearance?.showPlatformLogo ?? true} onchange={(event) => appearance?.setShowPlatformLogo(event.currentTarget.checked)} />
					</label>
					<label class="toggle">
						<span><strong>Show link preview</strong><small>{boolText(appearance?.showLinkPreview ?? true)}</small></span>
						<input type="checkbox" checked={appearance?.showLinkPreview ?? true} onchange={(event) => appearance?.setShowLinkPreview(event.currentTarget.checked)} />
					</label>
					<label class="toggle">
						<span><strong>Compatibility link preview</strong><small>{boolText(appearance?.compatLinkPreview ?? false)}</small></span>
						<input type="checkbox" checked={appearance?.compatLinkPreview ?? false} onchange={(event) => appearance?.setCompatLinkPreview(event.currentTarget.checked)} />
					</label>
					<label class="toggle">
						<span><strong>In-app browser</strong><small>External links still open in browser tabs on web</small></span>
						<input type="checkbox" checked={appearance?.inAppBrowser ?? true} onchange={(event) => appearance?.setInAppBrowser(event.currentTarget.checked)} />
					</label>
				</div>
			{:else if tab === 'appearance-media'}
				<h2>Media</h2>
				<div class="section-card">
					<label class="toggle">
						<span><strong>Show media</strong><small>{boolText(appearance?.showMedia ?? true)}</small></span>
						<input type="checkbox" checked={appearance?.showMedia ?? true} onchange={(event) => appearance?.setShowMedia(event.currentTarget.checked)} />
					</label>
					<label class="toggle">
						<span><strong>Show sensitive content</strong><small>{boolText(appearance?.showSensitiveContent ?? false)}</small></span>
						<input type="checkbox" checked={appearance?.showSensitiveContent ?? false} onchange={(event) => appearance?.setShowSensitiveContent(event.currentTarget.checked)} />
					</label>
					<label class="toggle">
						<span><strong>Expand media size</strong><small>{boolText(appearance?.expandMediaSize ?? true)}</small></span>
						<input type="checkbox" checked={appearance?.expandMediaSize ?? true} onchange={(event) => appearance?.setExpandMediaSize(event.currentTarget.checked)} />
					</label>
					<label class="field">
						<span>Video autoplay</span>
						<select value={appearance?.videoAutoplay ?? 'WIFI'} onchange={(event) => appearance?.setVideoAutoplay(event.currentTarget.value)}>
							<option value="ALWAYS">Always</option>
							<option value="WIFI">Wi-Fi</option>
							<option value="NEVER">Never</option>
						</select>
					</label>
				</div>
			{:else if tab === 'storage'}
				<h2>Storage</h2>
				<div class="stat-grid">
					<div><strong>{storage.statusCount}</strong><span>cached statuses</span></div>
					<div><strong>{storage.userCount}</strong><span>cached users</span></div>
				</div>
				<div class="section-card">
					<button class="primary" type="button" onclick={() => storage.clearCache()}>Clear cache</button>
				</div>
			{:else if tab === 'data'}
				<h2>Import / Export</h2>
				<div class="section-card stack">
					<button class="primary" type="button" disabled={data.busy} onclick={() => data.exportData()}>Export data</button>
					{#if data.exportText}
						<textarea readonly value={data.exportText}></textarea>
					{/if}
					<textarea bind:value={importText} placeholder="Paste exported Flare JSON"></textarea>
					<button class="primary" type="button" disabled={data.busy || !importText.trim()} onclick={() => data.importData(importText)}>
						Import data
					</button>
					{#if data.error}<p class="error">{data.error}</p>{/if}
					{#if data.imported}<p class="muted">Imported</p>{/if}
				</div>
			{:else if tab === 'filters'}
				<h2>Local Filter</h2>
				<form
					class="section-card filter-form"
					onsubmit={(event) => {
						event.preventDefault();
						if (keyword.trim()) {
							filters.addKeyword(keyword.trim(), filterTimeline, filterNotification, filterSearch, filterRegex);
							keyword = '';
						}
					}}
				>
					<label class="field">
						<span>Keyword</span>
						<input bind:value={keyword} placeholder="Keyword or regex" />
					</label>
					<div class="checks">
						<label><input type="checkbox" bind:checked={filterTimeline} /> Timeline</label>
						<label><input type="checkbox" bind:checked={filterNotification} /> Notification</label>
						<label><input type="checkbox" bind:checked={filterSearch} /> Search</label>
						<label><input type="checkbox" bind:checked={filterRegex} /> Regex</label>
					</div>
					<button class="primary" type="submit">Add</button>
				</form>
				{#if filters.items.type === 'Success'}
					<div class="stack">
						{#each filters.items.data as item}
							<div class="row">
								<div><strong>{item.keyword}</strong><span>{item.isRegex ? 'Regex' : 'Keyword'}</span></div>
								<button type="button" onclick={() => filters.delete(item.keyword)}>Delete</button>
							</div>
						{/each}
					</div>
				{:else}
					<StateView state={filters.items.type === 'Error' ? 'error' : 'loading'} message={filters.items.type === 'Error' ? filters.items.message : null} />
				{/if}
			{:else if tab === 'ai'}
				<h2>AI Config</h2>
				<div class="section-card">
					<label class="field">
						<span>AI type</span>
						<select value={ai.aiType} onchange={(event) => ai.setAIType(event.currentTarget.value as never)}>
							{#each ai.supportedTypes as value}
								<option value={value}>{value}</option>
							{/each}
						</select>
					</label>
					<label class="field">
						<span>OpenAI server URL</span>
						<input value={ai.openAIServerUrl} oninput={(event) => ai.setOpenAIServerUrl(event.currentTarget.value)} placeholder="https://api.openai.com/v1" />
					</label>
					<label class="field">
						<span>OpenAI API key</span>
						<input type="password" value={ai.openAIApiKey} oninput={(event) => ai.setOpenAIApiKey(event.currentTarget.value)} />
					</label>
					<label class="field">
						<span>OpenAI model</span>
						<input list="openai-models" value={ai.openAIModel} oninput={(event) => ai.setOpenAIModel(event.currentTarget.value)} />
						<datalist id="openai-models">
							{#if ai.openAIModels.type === 'Success'}
								{#each ai.openAIModels.data as model}
									<option value={model}></option>
								{/each}
							{/if}
						</datalist>
					</label>
					<label class="field">
						<span>Reasoning effort</span>
						<select value={ai.openAIReasoningEffort} onchange={(event) => ai.setOpenAIReasoningEffort(event.currentTarget.value as never)}>
							{#each ai.supportedOpenAIReasoningEfforts as value}
								<option value={value}>{value}</option>
							{/each}
						</select>
					</label>
					<label class="field">
						<span>Extra request body</span>
						<textarea value={ai.openAIExtraBody} oninput={(event) => ai.setOpenAIExtraBody(event.currentTarget.value)}></textarea>
					</label>
					<label class="toggle">
						<span><strong>AI TLDR</strong><small>{boolText(ai.aiTldr)}</small></span>
						<input type="checkbox" checked={ai.aiTldr} onchange={(event) => ai.setAITldr(event.currentTarget.checked)} />
					</label>
					<label class="field">
						<span>TLDR prompt</span>
						<textarea value={ai.tldrPrompt} oninput={(event) => ai.setTldrPrompt(event.currentTarget.value)}></textarea>
					</label>
				</div>
			{:else if tab === 'translation'}
				<h2>Translation</h2>
				<div class="section-card">
					<label class="field">
						<span>Provider</span>
						<select value={ai.translateProvider} onchange={(event) => ai.setTranslateProvider(event.currentTarget.value as never)}>
							{#each ai.supportedTranslateProviders as value}
								<option value={value}>{value}</option>
							{/each}
						</select>
					</label>
					<label class="field">
						<span>Translation prompt</span>
						<textarea value={ai.translatePrompt} oninput={(event) => ai.setTranslatePrompt(event.currentTarget.value)}></textarea>
					</label>
					<label class="toggle">
						<span><strong>Pre-translate</strong><small>{boolText(ai.preTranslate)}</small></span>
						<input type="checkbox" checked={ai.preTranslate} onchange={(event) => ai.setPreTranslate(event.currentTarget.checked)} />
					</label>
					<label class="field">
						<span>Auto-translate excluded languages</span>
						<textarea bind:value={excludedLanguagesText} onblur={syncExcludedLanguages}></textarea>
					</label>
					<label class="field">
						<span>DeepL API key</span>
						<input type="password" value={ai.deepLApiKey} oninput={(event) => ai.setDeepLApiKey(event.currentTarget.value)} />
					</label>
					<label class="toggle">
						<span><strong>DeepL Pro</strong><small>{boolText(ai.deepLUsePro)}</small></span>
						<input type="checkbox" checked={ai.deepLUsePro} onchange={(event) => ai.setDeepLUsePro(event.currentTarget.checked)} />
					</label>
					<label class="field">
						<span>Google Cloud API key</span>
						<input type="password" value={ai.googleCloudApiKey} oninput={(event) => ai.setGoogleCloudApiKey(event.currentTarget.value)} />
					</label>
					<label class="field">
						<span>LibreTranslate URL</span>
						<input value={ai.libreTranslateBaseUrl} oninput={(event) => ai.setLibreTranslateBaseUrl(event.currentTarget.value)} />
					</label>
					<label class="field">
						<span>LibreTranslate API key</span>
						<input type="password" value={ai.libreTranslateApiKey} oninput={(event) => ai.setLibreTranslateApiKey(event.currentTarget.value)} />
					</label>
				</div>
			{:else if tab === 'logs'}
				<h2>App Log</h2>
				<div class="section-card stack">
					<label class="toggle">
						<span><strong>Dev logging</strong><small>{boolText(logs.enabled)}</small></span>
						<input type="checkbox" checked={logs.enabled} onchange={(event) => logs.setEnabled(event.currentTarget.checked)} />
					</label>
					<textarea readonly value={logText}></textarea>
					<button type="button" onclick={() => logs.clear()}>Clear</button>
				</div>
			{:else}
				<h2>About</h2>
				<div class="section-card stack">
					<p class="muted">Flare web MVP supports Mastodon and RSS. vvo, xqt, and nostr are hidden in this build.</p>
					<p class="muted">OAuth login, custom scheme registration, deck mode, and waterfall timeline are disabled on web.</p>
				</div>
			{/if}
		</section>
	</div>
</div>

<style>
	.screen {
		display: grid;
		grid-template-rows: auto minmax(0, 1fr);
		min-width: 0;
	}

	.layout {
		display: grid;
		grid-template-columns: 260px minmax(0, var(--timeline-width));
		min-width: 0;
	}

	.settings-nav {
		display: grid;
		align-content: start;
		gap: 16px;
		min-height: calc(100vh - 64px);
		border-right: 1px solid var(--border);
		background: var(--mica);
		padding: 16px 12px;
	}

	.settings-nav section {
		display: grid;
		gap: 4px;
	}

	.settings-nav h3 {
		margin: 4px 10px 6px;
		color: var(--muted);
		font-size: 0.72rem;
		font-weight: 750;
		text-transform: uppercase;
	}

	.settings-nav button {
		height: 38px;
		border: 0;
		border-radius: 8px;
		background: transparent;
		color: var(--muted-strong);
		padding: 0 10px;
		text-align: left;
		cursor: pointer;
	}

	.settings-nav button.active,
	.settings-nav button:hover {
		background: var(--surface-hover);
		color: var(--text-strong);
	}

	.panel {
		min-width: 0;
		min-height: calc(100vh - 64px);
		border-right: 1px solid var(--border);
		background: var(--surface);
		padding: 20px;
	}

	h2 {
		margin: 0 0 16px;
		color: var(--text-strong);
		font-size: 1.15rem;
	}

	.section-card,
	.row,
	.stat-grid {
		border: 1px solid var(--border);
		border-radius: 8px;
		background: var(--surface-raised);
	}

	.section-card {
		display: grid;
		gap: 14px;
		padding: 14px;
	}

	.tiles {
		display: grid;
		grid-template-columns: repeat(2, minmax(0, 1fr));
		gap: 12px;
	}

	.tiles button,
	.row,
	.toggle,
	.disabled-row {
		display: grid;
		grid-template-columns: minmax(0, 1fr) auto;
		gap: 12px;
		align-items: center;
	}

	.tiles button {
		min-height: 88px;
		border: 1px solid var(--border);
		border-radius: 8px;
		background: var(--surface-raised);
		color: inherit;
		padding: 14px;
		text-align: left;
		cursor: pointer;
	}

	.tiles button:hover {
		background: var(--surface-hover);
	}

	.tiles strong,
	.row strong {
		color: var(--text-strong);
	}

	.tiles span,
	.row span,
	.field > span,
	.toggle small,
	.disabled-row span,
	.muted {
		color: var(--muted);
	}

	.row {
		margin-bottom: 10px;
		padding: 12px;
	}

	.row div:first-child,
	.toggle span,
	.disabled-row {
		min-width: 0;
		display: grid;
		gap: 3px;
	}

	.row strong,
	.row span,
	.tiles strong,
	.tiles span {
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.row-actions,
	.segmented,
	.checks {
		display: flex;
		flex-wrap: wrap;
		gap: 8px;
	}

	button,
	select,
	input,
	textarea {
		font: inherit;
	}

	button {
		height: 36px;
		border: 1px solid var(--border);
		border-radius: 8px;
		background: var(--surface-raised);
		color: var(--text);
		padding: 0 12px;
		cursor: pointer;
	}

	button:hover:not(:disabled) {
		background: var(--surface-hover);
	}

	button.primary,
	.segmented button.active {
		border-color: var(--accent);
		background: var(--accent);
		color: var(--button-text);
	}

	button:disabled {
		cursor: default;
		opacity: 0.55;
	}

	.stat-grid {
		display: grid;
		grid-template-columns: repeat(2, minmax(0, 1fr));
		margin-bottom: 14px;
	}

	.stat-grid div {
		display: grid;
		gap: 3px;
		padding: 14px;
	}

	.stat-grid div + div {
		border-left: 1px solid var(--border);
	}

	.stat-grid strong {
		color: var(--text-strong);
		font-size: 1.25rem;
	}

	.stat-grid span {
		color: var(--muted);
	}

	.stack,
	.filter-form,
	.field {
		display: grid;
		gap: 10px;
	}

	.field.two {
		grid-template-columns: 180px minmax(0, 1fr);
		align-items: center;
	}

	.field > small {
		color: var(--muted);
	}

	input,
	textarea,
	select {
		width: 100%;
		min-width: 0;
		border: 1px solid var(--border-strong);
		border-radius: 8px;
		background: var(--surface);
		color: var(--text);
		padding: 9px 11px;
	}

	input[type='checkbox'] {
		width: 18px;
		height: 18px;
		accent-color: var(--accent);
	}

	input[type='color'] {
		width: 52px;
		height: 34px;
		padding: 3px;
	}

	input[type='range'] {
		accent-color: var(--accent);
	}

	textarea {
		min-height: 140px;
		resize: vertical;
	}

	.checks label {
		display: inline-flex;
		align-items: center;
		gap: 6px;
		color: var(--muted-strong);
	}

	.error {
		color: var(--danger);
	}

	@media (min-width: 1180px) {
		.layout {
			margin-left: calc((100vw - var(--rail-width) - 260px - var(--timeline-width)) / 2);
		}
	}

	@media (max-width: 900px) {
		.layout {
			grid-template-columns: minmax(0, 1fr);
		}

		.settings-nav {
			display: flex;
			min-height: auto;
			overflow-x: auto;
			border-right: 0;
			border-bottom: 1px solid var(--border);
		}

		.settings-nav section {
			display: flex;
			flex: 0 0 auto;
			align-items: center;
		}

		.settings-nav h3 {
			display: none;
		}

		.settings-nav button {
			flex: 0 0 auto;
		}

		.panel {
			border-right: 0;
		}

		.tiles {
			grid-template-columns: minmax(0, 1fr);
		}

		.field.two {
			grid-template-columns: minmax(0, 1fr);
		}
	}
</style>
