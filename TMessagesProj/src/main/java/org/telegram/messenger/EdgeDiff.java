package org.telegram.messenger;

import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.StrikethroughSpan;

import java.util.ArrayList;

/** Word level diff for message edits: what exactly was removed and what was added. */
public class EdgeDiff {

    public static final int REMOVED_COLOR = 0xffff6b6b;
    public static final int ADDED_COLOR = 0xff6ee7a8;
    private static final int REMOVED_BG = 0x22ff6b6b;
    private static final int ADDED_BG = 0x226ee7a8;

    public static class Result {
        public CharSequence before;
        public CharSequence after;
        public String removed;
        public String added;
        public boolean changed;
    }

    public static Result build(String oldText, String newText) {
        final Result result = new Result();
        if (oldText == null) {
            oldText = "";
        }
        if (newText == null) {
            newText = "";
        }
        final String[] oldWords = oldText.split(" ");
        final String[] newWords = newText.split(" ");
        final int n = oldWords.length;
        final int m = newWords.length;

        // longest common subsequence over words
        final int[][] lcs = new int[n + 1][m + 1];
        for (int i = n - 1; i >= 0; i--) {
            for (int j = m - 1; j >= 0; j--) {
                if (oldWords[i].equals(newWords[j])) {
                    lcs[i][j] = lcs[i + 1][j + 1] + 1;
                } else {
                    lcs[i][j] = Math.max(lcs[i + 1][j], lcs[i][j + 1]);
                }
            }
        }

        final boolean[] oldKept = new boolean[n];
        final boolean[] newKept = new boolean[m];
        int i = 0, j = 0;
        while (i < n && j < m) {
            if (oldWords[i].equals(newWords[j])) {
                oldKept[i] = true;
                newKept[j] = true;
                i++;
                j++;
            } else if (lcs[i + 1][j] >= lcs[i][j + 1]) {
                i++;
            } else {
                j++;
            }
        }

        final SpannableStringBuilder before = new SpannableStringBuilder();
        final ArrayList<String> removed = new ArrayList<>();
        for (int a = 0; a < n; a++) {
            if (a > 0) {
                before.append(' ');
            }
            final int start = before.length();
            before.append(oldWords[a]);
            if (!oldKept[a]) {
                before.setSpan(new ForegroundColorSpan(REMOVED_COLOR), start, before.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                before.setSpan(new BackgroundColorSpan(REMOVED_BG), start, before.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                before.setSpan(new StrikethroughSpan(), start, before.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                removed.add(oldWords[a]);
            }
        }

        final SpannableStringBuilder after = new SpannableStringBuilder();
        final ArrayList<String> added = new ArrayList<>();
        for (int a = 0; a < m; a++) {
            if (a > 0) {
                after.append(' ');
            }
            final int start = after.length();
            after.append(newWords[a]);
            if (!newKept[a]) {
                after.setSpan(new ForegroundColorSpan(ADDED_COLOR), start, after.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                after.setSpan(new BackgroundColorSpan(ADDED_BG), start, after.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                added.add(newWords[a]);
            }
        }

        result.before = before;
        result.after = after;
        result.removed = join(removed);
        result.added = join(added);
        result.changed = removed.size() > 0 || added.size() > 0 || !oldText.equals(newText);
        return result;
    }

    private static String join(ArrayList<String> words) {
        final StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(word);
        }
        return sb.toString();
    }
}
