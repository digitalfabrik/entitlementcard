import 'package:ehrenamtskarte/category_assets.dart';
import 'package:ehrenamtskarte/graphql_gen/schema.graphql.dart';
import 'package:ehrenamtskarte/l10n/translations.g.dart';
import 'package:ehrenamtskarte/location/determine_position.dart';
import 'package:ehrenamtskarte/search/category_filter_sheet.dart';
import 'package:ehrenamtskarte/search/filter_chip_button.dart';
import 'package:ehrenamtskarte/search/results_loader.dart';
import 'package:ehrenamtskarte/search/scroll_to_top_button.dart';
import 'package:ehrenamtskarte/search/search_results_toolbar.dart';
import 'package:ehrenamtskarte/search/sorting_button.dart';
import 'package:ehrenamtskarte/widgets/app_bars.dart';
import 'package:flutter/material.dart';
import 'package:flutter/rendering.dart';

enum SortingMode { alphabetically, byDistance }

class SearchPage extends StatefulWidget {
  const SearchPage({super.key});

  @override
  State<StatefulWidget> createState() => _SearchPageState();
}

class _SearchPageState extends State<SearchPage> {
  static const int _minSearchTextLength = 2;

  final TextEditingController _searchController = TextEditingController();
  final ScrollController _scrollController = ScrollController();
  bool _showScrollToTopButton = false;
  String? searchFieldText;
  final Set<int> _selectedCategoryIds = {};
  Input$CoordinatesInput? _coordinates;
  int? _totalCount;

  final ValueNotifier<int?> _totalCountNotifier = ValueNotifier(null);
  final ValueNotifier<SortingMode> _sortingMode = ValueNotifier(SortingMode.alphabetically);
  final ValueNotifier<bool> _isRequestingLocation = ValueNotifier(false);

  @override
  void initState() {
    super.initState();
    _scrollController.addListener(_onScroll);
    // Sort by distance right away, if the location permission was already granted.
    WidgetsBinding.instance.addPostFrameCallback((_) => _determinePosition(userInteract: false));
  }

  @override
  Widget build(BuildContext context) {
    // The scroll to top button is drawn above the results, but must be reached first by keyboard and screen reader
    // navigation. Otherwise, users would have to navigate through all search results to reach it.
    return FocusTraversalGroup(
      policy: OrderedTraversalPolicy(),
      child: Stack(
        children: [
          FocusTraversalOrder(
            order: const NumericFocusOrder(1),
            child: Semantics(
              container: true,
              sortKey: OrdinalSortKey(1),
              child: ColoredBox(color: Theme.of(context).colorScheme.surfaceDim, child: _buildResults()),
            ),
          ),
          PositionedDirectional(
            end: kFloatingActionButtonMargin,
            bottom: kFloatingActionButtonMargin,
            child: SafeArea(
              top: false,
              bottom: false,
              child: FocusTraversalOrder(
                order: const NumericFocusOrder(0),
                child: Semantics(
                  container: true,
                  sortKey: OrdinalSortKey(0),
                  child: AnimatedSwitcher(
                    duration: const Duration(milliseconds: 200),
                    child: _showScrollToTopButton
                        ? ScrollToTopButton(onPressed: _scrollToTop)
                        : const SizedBox.shrink(),
                  ),
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildResults() {
    return CustomScrollView(
      controller: _scrollController,
      slivers: [
        SliverSearchAppBar(
          onChanged: (text) => setState(() => searchFieldText = _effectiveSearchText(text)),
          textEditingController: _searchController,
          footer: SearchResultsToolbar(
            totalCount: _totalCount,
            filterButton: FilterChipButton(
              activeFilterCount: _selectedCategoryIds.length,
              onPressed: () => showCategoryFilterSheet(
                context: context,
                selectedCategoryIds: _selectedCategoryIds,
                totalCount: _totalCountNotifier,
                sortingMode: _sortingMode,
                isRequestingLocation: _isRequestingLocation,
                onCategoryPress: _onCategoryPress,
                onSortingModeSelected: _onSortingModeSelected,
                onReset: () => setState(() => _selectedCategoryIds.clear()),
              ),
            ),
            sortingButton: SortingButton(
              sortingMode: _sortingMode.value,
              isRequestingLocation: _isRequestingLocation.value,
              onSelected: _onSortingModeSelected,
            ),
          ),
        ),
        SliverResultsLoader(
          searchText: searchFieldText,
          categoryIds: _selectedCategoryIds.toList(),
          coordinates: _sortingMode.value == SortingMode.byDistance ? _coordinates : null,
          hasActiveFilters: _hasActiveFilters,
          onResetFilters: _resetFilters,
          onTotalCountChanged: (totalCount) {
            _totalCountNotifier.value = totalCount;
            if (totalCount != _totalCount) setState(() => _totalCount = totalCount);
          },
        ),
      ],
    );
  }

  void _onScroll() {
    final position = _scrollController.position;
    // Show the button as soon as the user scrolled down by more than two screen heights.
    final showScrollToTopButton = position.pixels > 2 * position.viewportDimension;
    if (showScrollToTopButton != _showScrollToTopButton) {
      setState(() => _showScrollToTopButton = showScrollToTopButton);
    }
  }

  void _scrollToTop() {
    _scrollController.animateTo(0, duration: const Duration(milliseconds: 300), curve: Curves.easeOut);
  }

  bool get _hasActiveFilters => (searchFieldText?.isNotEmpty ?? false) || _selectedCategoryIds.isNotEmpty;

  String? _effectiveSearchText(String text) {
    final trimmedText = text.trim();
    return trimmedText.length >= _minSearchTextLength ? trimmedText : null;
  }

  void _onCategoryPress(CategoryAsset asset, bool isSelected) {
    setState(() {
      if (isSelected) {
        _selectedCategoryIds.add(asset.id);
      } else {
        _selectedCategoryIds.remove(asset.id);
      }
    });
  }

  void _onSortingModeSelected(SortingMode sortingMode) {
    switch (sortingMode) {
      case SortingMode.alphabetically:
        setState(() => _sortingMode.value = SortingMode.alphabetically);
      case SortingMode.byDistance:
        // Request the location again, as it might have changed or the permission might have been granted meanwhile.
        _determinePosition(userInteract: true);
    }
  }

  /// Determines the position of the user and sorts by distance, if successful.
  /// If [userInteract] is true, the location permission is requested, if it was not granted yet.
  Future<void> _determinePosition({required bool userInteract}) async {
    setState(() => _isRequestingLocation.value = true);
    final RequestedPosition requestedPosition;
    if (userInteract) {
      requestedPosition = await determinePosition(context, requestIfNotGranted: true);
    } else {
      requestedPosition = await determinePosition(
        context,
        requestIfNotGranted: false,
      ).timeout(const Duration(milliseconds: 2000), onTimeout: () => RequestedPosition.unknown());
    }
    if (!mounted) return;

    if (userInteract && requestedPosition.locationStatus == LocationStatus.deniedForever) {
      _showLocationAccessDeactivated();
    }

    final position = requestedPosition.position;
    setState(() {
      _isRequestingLocation.value = false;
      if (position != null) {
        _coordinates = Input$CoordinatesInput(lat: position.latitude, lng: position.longitude);
        _sortingMode.value = SortingMode.byDistance;
      }
    });
  }

  void _showLocationAccessDeactivated() {
    final t = context.t;
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        behavior: SnackBarBehavior.floating,
        content: Text(t.location.locationAccessDeactivated),
        action: SnackBarAction(
          label: t.common.settings,
          onPressed: () async {
            await openSettingsToGrantPermissions(context);
          },
        ),
      ),
    );
  }

  void _resetFilters() {
    _searchController.clear();
    setState(() {
      searchFieldText = null;
      _selectedCategoryIds.clear();
    });
  }

  @override
  void dispose() {
    _searchController.dispose();
    _scrollController.dispose();
    _totalCountNotifier.dispose();
    _sortingMode.dispose();
    _isRequestingLocation.dispose();
    super.dispose();
  }
}
