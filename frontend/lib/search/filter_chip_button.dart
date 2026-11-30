import 'package:ehrenamtskarte/l10n/translations.g.dart';
import 'package:flutter/material.dart';

class FilterChipButton extends StatelessWidget {
  final int activeFilterCount;
  final VoidCallback onPressed;

  const FilterChipButton({super.key, required this.activeFilterCount, required this.onPressed});

  @override
  Widget build(BuildContext context) {
    final t = context.t;
    final colorScheme = Theme.of(context).colorScheme;
    final label = activeFilterCount > 0 ? '${t.search.filter} ($activeFilterCount)' : t.search.filter;

    return ActionChip(
      onPressed: onPressed,
      avatar: Icon(Icons.tune, color: colorScheme.onSurface),
      label: Text(label),
    );
  }
}
