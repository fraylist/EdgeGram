package org.telegram.messenger;

import android.text.Editable;
import android.text.Spanned;
import android.text.style.StrikethroughSpan;
import android.text.style.StyleSpan;
import android.text.style.UnderlineSpan;

import org.telegram.tgnet.TLRPC;

import java.util.ArrayList;

/** Converts the rich text of a profile note between editable spans and Telegram entities. */
public class EdgeNoteFormat {

    public static final int STYLE_BOLD = 1;
    public static final int STYLE_ITALIC = 2;

    /** Turns the editable text with its spans into the server side note with entities. */
    public static TLRPC.TL_textWithEntities toEntities(CharSequence text) {
        final TLRPC.TL_textWithEntities note = new TLRPC.TL_textWithEntities();
        note.text = text == null ? "" : text.toString();
        note.entities = new ArrayList<>();
        if (!(text instanceof Spanned)) {
            return note;
        }
        final Spanned spanned = (Spanned) text;
        final int length = spanned.length();
        for (StyleSpan span : spanned.getSpans(0, length, StyleSpan.class)) {
            final int start = Math.max(0, spanned.getSpanStart(span));
            final int end = Math.min(length, spanned.getSpanEnd(span));
            if (start >= end) {
                continue;
            }
            if ((span.getStyle() & android.graphics.Typeface.BOLD) != 0) {
                note.entities.add(entity(new TLRPC.TL_messageEntityBold(), start, end - start));
            }
            if ((span.getStyle() & android.graphics.Typeface.ITALIC) != 0) {
                note.entities.add(entity(new TLRPC.TL_messageEntityItalic(), start, end - start));
            }
        }
        for (UnderlineSpan span : spanned.getSpans(0, length, UnderlineSpan.class)) {
            final int start = Math.max(0, spanned.getSpanStart(span));
            final int end = Math.min(length, spanned.getSpanEnd(span));
            if (start < end) {
                note.entities.add(entity(new TLRPC.TL_messageEntityUnderline(), start, end - start));
            }
        }
        for (StrikethroughSpan span : spanned.getSpans(0, length, StrikethroughSpan.class)) {
            final int start = Math.max(0, spanned.getSpanStart(span));
            final int end = Math.min(length, spanned.getSpanEnd(span));
            if (start < end) {
                note.entities.add(entity(new TLRPC.TL_messageEntityStrike(), start, end - start));
            }
        }
        return note;
    }

    /** Restores the spans of an existing note inside the editor. */
    public static void applyEntities(Editable editable, TLRPC.TL_textWithEntities note) {
        if (editable == null || note == null || note.entities == null) {
            return;
        }
        final int length = editable.length();
        final int[] styles = new int[length];
        for (TLRPC.MessageEntity entity : note.entities) {
            final int start = Math.max(0, entity.offset);
            final int end = Math.min(length, entity.offset + entity.length);
            if (start >= end) {
                continue;
            }
            if (entity instanceof TLRPC.TL_messageEntityBold) {
                for (int i = start; i < end; i++) {
                    styles[i] |= STYLE_BOLD;
                }
            } else if (entity instanceof TLRPC.TL_messageEntityItalic) {
                for (int i = start; i < end; i++) {
                    styles[i] |= STYLE_ITALIC;
                }
            } else if (entity instanceof TLRPC.TL_messageEntityUnderline) {
                editable.setSpan(new UnderlineSpan(), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            } else if (entity instanceof TLRPC.TL_messageEntityStrike) {
                editable.setSpan(new StrikethroughSpan(), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        int i = 0;
        while (i < length) {
            final int style = styles[i];
            if (style == 0) {
                i++;
                continue;
            }
            int j = i + 1;
            while (j < length && styles[j] == style) {
                j++;
            }
            editable.setSpan(new StyleSpan(style), i, j, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            i = j;
        }
    }


    private static TLRPC.MessageEntity entity(TLRPC.MessageEntity entity, int offset, int length) {
        entity.offset = offset;
        entity.length = length;
        return entity;
    }
}
