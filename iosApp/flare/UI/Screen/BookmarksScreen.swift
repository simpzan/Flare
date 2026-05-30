import SwiftUI
@preconcurrency import KotlinSharedUI

struct BookmarksScreen: View {
    @StateObject private var presenter: KotlinPresenter<AllBookmarksPresenterState> = .init(presenter: AllBookmarksPresenter())
    @State private var selectedAccountStableKey: String?

    private var bookmarkItems: [BookmarkAccountItem] {
        presenter.state.bookmarks
    }

    private var presenterSelectedAccountStableKey: String? {
        let selectedStableKey =
            presenter.state.selectedAccount.flatMap { profile in
                let stableKey = "\(profile.key.host):\(profile.key.id)"
                return bookmarkItems.contains(where: { $0.stableKey == stableKey }) ? stableKey : nil
            }
        return selectedStableKey ?? bookmarkItems.first?.stableKey
    }

    private var bookmarkItemsSignature: String {
        bookmarkItems.map(\.stableKey).joined(separator: "|")
    }

    private var timelineKey: String {
        [
            presenter.key,
            presenterSelectedAccountStableKey ?? "none",
        ].joined(separator: "::")
    }

    var body: some View {
        Group {
            if bookmarkItems.isEmpty {
                ContentUnavailableView {
                    Label {
                        Text("home_tab_bookmarks_title")
                    } icon: {
                        Image("fa-bookmark")
                    }
                }
            } else {
                TimelinePagingContent(
                    data: presenter.state.timeline,
                    detailStatusKey: nil,
                    key: timelineKey
                )
                .id(timelineKey)
                .refreshable {
                    try? await presenter.state.refreshSuspend()
                }
                .detectScrolling()
            }
        }
        .navigationTitle("home_tab_bookmarks_title")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            if bookmarkItems.count > 1 {
                ToolbarItem {
                    BookmarkAccountsMenu(
                        items: bookmarkItems,
                        selectedStableKey: $selectedAccountStableKey
                    )
                }
            }
        }
        .onAppear {
            syncSelectedAccountFromPresenter()
        }
        .onChange(of: presenterSelectedAccountStableKey) { _ in
            syncSelectedAccountFromPresenter()
        }
        .onChange(of: bookmarkItemsSignature) { _ in
            syncSelectedAccountFromPresenter()
        }
        .onChange(of: selectedAccountStableKey) { _ in
            syncSelectedAccountToPresenter()
        }
    }

    private func syncSelectedAccountFromPresenter() {
        if selectedAccountStableKey != presenterSelectedAccountStableKey {
            selectedAccountStableKey = presenterSelectedAccountStableKey
        }
    }

    private func syncSelectedAccountToPresenter() {
        guard
            let selectedAccountStableKey,
            selectedAccountStableKey != presenterSelectedAccountStableKey,
            let profile = bookmarkItems.first(where: { $0.stableKey == selectedAccountStableKey })?.profile
        else {
            return
        }
        presenter.state.setAccount(profile: profile)
    }
}

private struct BookmarkAccountsMenu: View {
    let items: [BookmarkAccountItem]
    @Binding var selectedStableKey: String?

    private var resolvedSelectedStableKey: String? {
        if let selectedStableKey,
           items.contains(where: { $0.stableKey == selectedStableKey }) {
            return selectedStableKey
        }
        return items.first?.stableKey
    }

    private var selectedItem: BookmarkAccountItem? {
        items.first(where: { $0.stableKey == resolvedSelectedStableKey }) ?? items.first
    }

    var body: some View {
        if items.count > 1 {
            Menu {
                ForEach(items, id: \.stableKey) { item in
                    Toggle(isOn: Binding(
                        get: { resolvedSelectedStableKey == item.stableKey },
                        set: { isSelected in
                            if isSelected {
                                selectedStableKey = item.stableKey
                            }
                        }
                    )) {
                        Label {
                            Text(item.profile.handle.canonical)
                        } icon: {
                            AvatarView(data: item.profile.avatar)
                        }
                    }
                }
            } label: {
                if let selectedItem {
                    HStack(spacing: 8) {
                        AvatarView(data: selectedItem.profile.avatar)
                            .frame(width: 24, height: 24)
                        Text(selectedItem.profile.handle.canonical)
                            .lineLimit(1)
                        Image("fa-chevron-down")
                            .font(.footnote)
                            .foregroundStyle(.secondary)
                            .scaledToFit()
                            .frame(width: 8, height: 8)
                            .padding(8)
                            .background(
                                Circle()
                                    .fill(Color.secondary.opacity(0.2))
                            )
                            .scaleEffect(0.66)
                    }
                }
            }
        }
    }
}
