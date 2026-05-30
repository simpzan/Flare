import { getContext, setContext } from 'svelte';
import type { WebAppearanceSettingsState } from '@flare/web-presenters/webAppearanceSettings.svelte';

const APPEARANCE_CONTEXT = Symbol('flare-web-appearance');

export type AppearanceContext = WebAppearanceSettingsState;

export function provideAppearanceContext(value: AppearanceContext): AppearanceContext {
	setContext(APPEARANCE_CONTEXT, value);
	return value;
}

export function useAppearance(): AppearanceContext | null {
	return getContext<AppearanceContext | null>(APPEARANCE_CONTEXT) ?? null;
}

export function timelineMode(appearance: AppearanceContext | null): 'Card' | 'Plain' {
	return appearance?.timelineDisplayMode === 'Plain' ? 'Plain' : 'Card';
}
