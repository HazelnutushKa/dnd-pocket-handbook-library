package ru.tavern.dnd;

/** Widths are pixels after removing the gap and include the icon and padding. */
final class TabWidths {
    private TabWidths() {}

    static int first(int available, int left, int right) {
        if (left + right <= available) {
            // Keep equal columns wherever possible, giving longer labels room when needed.
            return Math.max(left, Math.min(available / 2, available - right));
        }
        return Math.max(1, Math.min(available - 1, Math.round(available * (left / (float)(left + right)))));
    }
}
