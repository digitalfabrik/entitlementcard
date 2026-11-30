import 'package:collection/collection.dart';
import 'package:ehrenamtskarte/build_config/build_config.dart' show buildConfig;
import 'package:ehrenamtskarte/category_assets.dart' show categoryAssets, CategoryAsset;
import 'package:ehrenamtskarte/l10n/translations.g.dart';
import 'package:ehrenamtskarte/search/search_page.dart' show SortingMode;
import 'package:ehrenamtskarte/search/sorting_button.dart' show SortingModeLabel;
import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';

const _otherCategoryId = 9;

/// Returns the categories of the current project, sorted by the length of their short name.
/// The category "other" is always shown last.
List<CategoryAsset> _filterableCategories(BuildContext context) {
  final assets = categoryAssets(context).where((category) => buildConfig.categories.contains(category.id));
  return [
    ...assets.where((category) => category.id != _otherCategoryId).sortedBy<num>((a) => a.shortName.length),
    ...assets.where((category) => category.id == _otherCategoryId),
  ];
}

/// Opens a bottom sheet to select the categories to filter by and the sorting.
/// Changes are applied immediately via [onCategoryPress], [onSortingModeSelected] and [onReset].
Future<void> showCategoryFilterSheet({
  required BuildContext context,
  required Set<int> selectedCategoryIds,
  required ValueListenable<int?> totalCount,
  required ValueListenable<SortingMode> sortingMode,
  required ValueListenable<bool> isRequestingLocation,
  required void Function(CategoryAsset, bool) onCategoryPress,
  required ValueChanged<SortingMode> onSortingModeSelected,
  required VoidCallback onReset,
}) {
  return showModalBottomSheet<void>(
    context: context,
    isScrollControlled: true,
    showDragHandle: true,
    useSafeArea: true,
    builder: (context) => CategoryFilterSheet(
      initialSelectedCategoryIds: selectedCategoryIds,
      totalCount: totalCount,
      sortingMode: sortingMode,
      isRequestingLocation: isRequestingLocation,
      onCategoryPress: onCategoryPress,
      onSortingModeSelected: onSortingModeSelected,
      onReset: onReset,
    ),
  );
}

class CategoryFilterSheet extends StatefulWidget {
  final Set<int> initialSelectedCategoryIds;

  /// The number of results for the current filters. Null, if it is not known yet.
  final ValueListenable<int?> totalCount;

  /// The current sorting. It is only changed by the opener, e.g. after the location was determined.
  final ValueListenable<SortingMode> sortingMode;

  /// Whether the location is currently requested to sort by distance.
  final ValueListenable<bool> isRequestingLocation;
  final void Function(CategoryAsset, bool) onCategoryPress;
  final ValueChanged<SortingMode> onSortingModeSelected;
  final VoidCallback onReset;

  const CategoryFilterSheet({
    super.key,
    required this.initialSelectedCategoryIds,
    required this.totalCount,
    required this.sortingMode,
    required this.isRequestingLocation,
    required this.onCategoryPress,
    required this.onSortingModeSelected,
    required this.onReset,
  });

  @override
  State<CategoryFilterSheet> createState() => _CategoryFilterSheetState();
}

class _CategoryFilterSheetState extends State<CategoryFilterSheet> {
  late final Set<int> _selectedCategoryIds = {...widget.initialSelectedCategoryIds};

  @override
  void didChangeDependencies() {
    super.didChangeDependencies();
    // The sheet is opened in the navigator of the search tab. Close it, if the user switches to another tab,
    // so it is not still open when coming back. The tabs are shown in an IndexedStack, which reports hidden tabs here.
    if (!Visibility.of(context)) {
      WidgetsBinding.instance.addPostFrameCallback((_) {
        final route = ModalRoute.of(context);
        if (mounted && route != null && route.isActive) Navigator.of(context).removeRoute(route);
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    final t = context.t;
    final theme = Theme.of(context);
    final colorScheme = theme.colorScheme;
    final categories = _filterableCategories(context);

    return SingleChildScrollView(
      padding: const EdgeInsets.fromLTRB(16, 0, 16, 16),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Row(
            children: [
              Expanded(
                child: Semantics(header: true, child: Text(t.search.categories, style: theme.textTheme.titleMedium)),
              ),
              const SizedBox(width: 12),
              TextButton(
                onPressed: _reset,
                style: TextButton.styleFrom(tapTargetSize: MaterialTapTargetSize.shrinkWrap),
                child: Text(t.search.resetCategories),
              ),
            ],
          ),
          const SizedBox(height: 4),
          Wrap(
            spacing: 8,
            children: categories.map((category) {
              final isSelected = _selectedCategoryIds.contains(category.id);
              return FilterChip(
                key: ValueKey(category.id),
                label: Row(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Text(category.shortName),
                    if (isSelected) ...[
                      const SizedBox(width: 8),
                      ExcludeSemantics(child: Icon(Icons.check, size: 18, color: colorScheme.onSurface)),
                    ],
                  ],
                ),
                tooltip: category.name,
                selected: isSelected,
                showCheckmark: false,
                onSelected: (isSelected) => _onCategoryPress(category, isSelected),
                labelPadding: isSelected ? const EdgeInsetsDirectional.only(start: 8, end: 2) : null,
              );
            }).toList(),
          ),
          const SizedBox(height: 24),
          Semantics(header: true, child: Text(t.search.sortByTitle, style: theme.textTheme.titleMedium)),
          const SizedBox(height: 8),
          ListenableBuilder(
            listenable: Listenable.merge([widget.sortingMode, widget.isRequestingLocation]),
            builder: (context, _) => RadioGroup<SortingMode>(
              groupValue: widget.sortingMode.value,
              onChanged: (sortingMode) {
                if (sortingMode != null && !widget.isRequestingLocation.value) {
                  widget.onSortingModeSelected(sortingMode);
                }
              },
              child: Column(
                children: SortingMode.values
                    .map(
                      (sortingMode) => RadioListTile<SortingMode>(
                        value: sortingMode,
                        title: Text(sortingMode.label(context), style: theme.textTheme.bodyLarge),
                        contentPadding: EdgeInsets.zero,
                        visualDensity: VisualDensity.compact,
                        // Shown while the location is requested to sort by distance.
                        secondary: sortingMode == SortingMode.byDistance && widget.isRequestingLocation.value
                            ? const SizedBox.square(dimension: 20, child: CircularProgressIndicator(strokeWidth: 2))
                            : null,
                      ),
                    )
                    .toList(),
              ),
            ),
          ),
          const SizedBox(height: 8),
          FilledButton(
            onPressed: () => Navigator.of(context).pop(),
            child: ValueListenableBuilder(
              valueListenable: widget.totalCount,
              builder: (context, totalCount, _) => Text(
                totalCount != null ? t.search.showResultCount(n: totalCount) : t.search.showResults,
                textAlign: TextAlign.center,
              ),
            ),
          ),
        ],
      ),
    );
  }

  void _onCategoryPress(CategoryAsset category, bool isSelected) {
    setState(() {
      if (isSelected) {
        _selectedCategoryIds.add(category.id);
      } else {
        _selectedCategoryIds.remove(category.id);
      }
    });
    widget.onCategoryPress(category, isSelected);
  }

  void _reset() {
    widget.onReset();
    Navigator.of(context).pop();
  }
}
