import 'package:ehrenamtskarte/l10n/translations.g.dart';
import 'package:flutter/material.dart';

class SearchResultsToolbar extends StatelessWidget implements PreferredSizeWidget {
  static const double _rowHeight = 40;
  static const double _topPadding = 8;
  static const double height = _topPadding + 2 * _rowHeight;

  final Widget filterButton;
  final Widget sortingButton;
  final int? totalCount;

  const SearchResultsToolbar({super.key, required this.filterButton, required this.sortingButton, this.totalCount});

  @override
  Size get preferredSize => const Size.fromHeight(height);

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final totalCount = this.totalCount;
    return ColoredBox(
      color: theme.colorScheme.surfaceDim,
      child: SafeArea(
        top: false,
        bottom: false,
        child: Padding(
          padding: const EdgeInsets.fromLTRB(16, _topPadding, 16, 0),
          child: Column(
            children: [
              SizedBox(
                height: _rowHeight,
                child: Align(alignment: AlignmentDirectional.centerStart, child: filterButton),
              ),
              SizedBox(
                height: _rowHeight,
                child: Row(
                  children: [
                    sortingButton,
                    const Spacer(),
                    if (totalCount != null)
                      Text(
                        context.t.search.resultCount(n: totalCount),
                        style: theme.textTheme.bodyMedium?.copyWith(color: theme.colorScheme.onSurfaceVariant),
                      ),
                  ],
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
