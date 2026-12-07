import 'package:collection/collection.dart';
import 'package:ehrenamtskarte/build_config/build_config.dart' show buildConfig;
import 'package:ehrenamtskarte/category_assets.dart' show categoryAssets, CategoryAsset;
import 'package:ehrenamtskarte/l10n/translations.g.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';

const _otherCategoryId = 9;

/// Returns the categories of the current project, sorted by the length of their short name,
/// so that longer names appear in the last rows to optimise space.
/// The category "other" is always last.
List<CategoryAsset> _filterableCategories(BuildContext context) {
  final assets = categoryAssets(context).where((category) => buildConfig.categories.contains(category.id));
  return [
    ...assets.where((category) => category.id != _otherCategoryId).sortedBy<num>((a) => a.shortName.length),
    ...assets.where((category) => category.id == _otherCategoryId),
  ];
}

/// Opens a bottom sheet to select the categories to filter by.
/// Changes are applied immediately via [onCategoryPress] and [onReset].
Future<void> showCategoryFilterSheet({
  required BuildContext context,
  required Set<int> selectedCategoryIds,
  required ValueListenable<int?> totalCount,
  required void Function(CategoryAsset, bool) onCategoryPress,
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
      onCategoryPress: onCategoryPress,
      onReset: onReset,
    ),
  );
}

class CategoryFilterSheet extends StatefulWidget {
  final Set<int> initialSelectedCategoryIds;

  /// The number of results for the current filters. Null, if it is not known yet.
  final ValueListenable<int?> totalCount;
  final void Function(CategoryAsset, bool) onCategoryPress;
  final VoidCallback onReset;

  const CategoryFilterSheet({
    super.key,
    required this.initialSelectedCategoryIds,
    required this.totalCount,
    required this.onCategoryPress,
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
                child: Semantics(
                  container: true,
                  header: true,
                  namesRoute: true,
                  label: t.search.filterByCategories,
                  excludeSemantics: true,
                  child: Text(t.search.categories, style: theme.textTheme.titleMedium),
                ),
              ),
              const SizedBox(width: 12),
              TextButton(
                onPressed: _selectedCategoryIds.isEmpty ? null : _reset,
                child: Text(t.search.resetCategories),
              ),
            ],
          ),
          Wrap(
            spacing: 8,
            children: categories.map((category) {
              final isSelected = _selectedCategoryIds.contains(category.id);
              final labelWithCheckmark = Row(
                mainAxisSize: MainAxisSize.min,
                children: [
                  Text(category.shortName),
                  const SizedBox(width: 6),
                  ExcludeSemantics(child: Icon(Icons.check, size: 18, color: colorScheme.onSurface)),
                ],
              );
              return FilterChip(
                key: ValueKey(category.id),
                label: Stack(
                  alignment: Alignment.center,
                  children: [
                    Visibility(
                      visible: false,
                      maintainSize: true,
                      maintainAnimation: true,
                      maintainState: true,
                      child: labelWithCheckmark,
                    ),
                    if (isSelected)
                      labelWithCheckmark
                    else
                      Padding(padding: const EdgeInsetsDirectional.only(end: 6), child: Text(category.shortName)),
                  ],
                ),
                tooltip: category.name,
                selected: isSelected,
                showCheckmark: false,
                onSelected: (isSelected) => _onCategoryPress(category, isSelected),
                labelPadding: const EdgeInsetsDirectional.only(start: 6, end: 1),
              );
            }).toList(),
          ),
          const SizedBox(height: 16),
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
    setState(_selectedCategoryIds.clear);
    widget.onReset();
  }
}
