import 'package:ehrenamtskarte/l10n/translations.g.dart';
import 'package:ehrenamtskarte/search/search_page.dart';
import 'package:flutter/material.dart';

extension SortingModeLabel on SortingMode {
  String label(BuildContext context) {
    final t = context.t;
    return switch (this) {
      SortingMode.byDistance => t.search.sortNearby,
      SortingMode.alphabetically => t.search.sortAlphabetically,
    };
  }
}

class SortingButton extends StatefulWidget {
  final SortingMode sortingMode;

  /// Whether the location is currently requested, e.g. to sort by distance.
  final bool isRequestingLocation;
  final ValueChanged<SortingMode> onSelected;

  const SortingButton({
    super.key,
    required this.sortingMode,
    required this.isRequestingLocation,
    required this.onSelected,
  });

  @override
  State<StatefulWidget> createState() => _SortingButtonState();
}

class _SortingButtonState extends State<SortingButton> {
  bool _isMenuOpen = false;

  @override
  Widget build(BuildContext context) {
    final t = context.t;
    final theme = Theme.of(context);
    final colorScheme = theme.colorScheme;
    final foregroundColor = colorScheme.onSurface;
    final isRequesting = widget.isRequestingLocation;

    return MenuAnchor(
      onOpen: () => setState(() => _isMenuOpen = true),
      onClose: () => setState(() => _isMenuOpen = false),
      style: MenuStyle(
        backgroundColor: WidgetStatePropertyAll(colorScheme.surfaceContainer),
        shape: WidgetStatePropertyAll(RoundedRectangleBorder(borderRadius: BorderRadius.circular(12))),
        padding: const WidgetStatePropertyAll(EdgeInsets.all(8)),
      ),
      menuChildren: SortingMode.values.map((mode) {
        final isSelected = mode == widget.sortingMode;
        return MenuItemButton(
          onPressed: () => _onSelected(mode),
          style: MenuItemButton.styleFrom(
            backgroundColor: isSelected ? colorScheme.surfaceContainerHighest : null,
            shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(8)),
            textStyle: theme.textTheme.bodyLarge,
          ),
          leadingIcon: Visibility.maintain(
            visible: isSelected,
            child: Icon(Icons.check, color: colorScheme.onSurface),
          ),
          child: Text(mode.label(context), style: TextStyle(color: colorScheme.onSurface)),
        );
      }).toList(),
      builder: (context, controller, _) => Tooltip(
        message: t.search.sortBy,
        child: InkWell(
          onTap: isRequesting ? null : () => controller.isOpen ? controller.close() : controller.open(),
          child: ConstrainedBox(
            constraints: const BoxConstraints(minHeight: kMinInteractiveDimension),
            child: Row(
              mainAxisSize: MainAxisSize.min,
              children: [
                SizedBox.square(
                  dimension: 24,
                  child: isRequesting
                      ? Padding(
                          padding: const EdgeInsets.all(4),
                          child: CircularProgressIndicator(strokeWidth: 2, color: foregroundColor),
                        )
                      : Icon(Icons.sort, color: foregroundColor),
                ),
                const SizedBox(width: 12),
                Text(
                  widget.sortingMode.label(context),
                  style: theme.textTheme.bodyLarge?.copyWith(color: foregroundColor, height: 1),
                ),
                const SizedBox(width: 4),
                Icon(_isMenuOpen ? Icons.keyboard_arrow_up : Icons.keyboard_arrow_down, color: foregroundColor),
              ],
            ),
          ),
        ),
      ),
    );
  }

  void _onSelected(SortingMode sortingMode) {
    setState(() => _isMenuOpen = false);
    widget.onSelected(sortingMode);
  }
}
