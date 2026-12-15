package org.telegram.messenger;

import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;

/** Saves media of messages that may be deleted soon: preloads it and retries downloading at deletion. */
public class EdgeDeletedMedia {

    private static final int KIND_PHOTO = 0;
    private static final int KIND_VIDEO = 1;
    private static final int KIND_FILE = 2;
    private static final long FRESH_SECONDS = 15 * 60;
    private static final long DOWNLOAD_WAIT_MS = 90_000L;

    private static final HashSet<String> inFlight = new HashSet<>();
    private static final HashSet<String> preloaded = new HashSet<>();
    private static final HashSet<String> redownloads = new HashSet<>();

    private static final class MediaInfo {
        int kind;
        long size;
        TLRPC.PhotoSize photoSize;
        TLRPC.Document document;
    }

    /** Called on the UI thread for newly arrived messages. */
    public static void onNewMessages(int account, ArrayList<MessageObject> messages) {
        if (messages == null || messages.isEmpty() || !EdgeConfig.keepDeleted() || !EdgeConfig.preloadDeletedMedia()) {
            return;
        }
        final int now = ConnectionsManager.getInstance(account).getCurrentTime();
        for (int i = 0; i < messages.size(); i++) {
            final MessageObject obj = messages.get(i);
            if (obj == null || obj.messageOwner == null) {
                continue;
            }
            final TLRPC.Message message = obj.messageOwner;
            if (message.media == null || message.date < now - FRESH_SECONDS) {
                continue;
            }
            final long dialogId = obj.getDialogId();
            if (EdgeConfig.isNoSaveDialog(account, dialogId)) {
                continue;
            }
            final MediaInfo info = mediaInfo(message);
            if (info == null || !isKindAllowed(info.kind) || !isNetworkAllowed() || !isSizeAllowed(info.size)) {
                continue;
            }
            final String key = account + ":" + dialogId + ":" + message.id;
            synchronized (inFlight) {
                if (inFlight.contains(key)) {
                    continue;
                }
                inFlight.add(key);
            }
            boolean already;
            synchronized (preloaded) {
                already = preloaded.contains(key);
                if (!already) {
                    preloaded.add(key);
                    if (preloaded.size() > 1000) {
                        preloaded.clear();
                        preloaded.add(key);
                    }
                }
            }
            if (already) {
                synchronized (inFlight) {
                    inFlight.remove(key);
                }
                continue;
            }
            requestDownload(account, message);
            // the download itself may take a while: let the same message be requested again later
            Utilities.globalQueue.postRunnable(() -> {
                try {
                    Thread.sleep(30_000L);
                } catch (InterruptedException ignore) {
                }
                synchronized (inFlight) {
                    inFlight.remove(key);
                }
            });
        }
    }

    /** Called on the messages storage queue when a message was deleted and no cached file was found. */
    public static void onDeleted(int account, long uid, int mid, TLRPC.Message message) {
        if (message == null || message.media == null || !EdgeConfig.redownloadDeletedMedia()) {
            return;
        }
        if (EdgeConfig.isNoSaveDialog(account, uid)) {
            return;
        }
        final MediaInfo info = mediaInfo(message);
        if (info == null || !isKindAllowed(info.kind) || !isNetworkAllowed() || !isSizeAllowed(info.size)) {
            return;
        }
        final String key = account + ":" + uid + ":" + mid;
        try {
            final File ready = FileLoader.getInstance(account).getPathToMessage(message);
            if (ready != null && ready.isFile() && ready.length() > 0) {
                MessagesStorage.getInstance(account).getStorageQueue().postRunnable(() ->
                        EdgeStore.getInstance(account).saveDeletedMedia(uid, mid, message));
                return;
            }
        } catch (Throwable ignore) {
        }
        synchronized (redownloads) {
            if (redownloads.contains(key)) {
                return;
            }
            redownloads.add(key);
        }
        requestDownload(account, message);
        new Thread(() -> {
            try {
                final long deadline = System.currentTimeMillis() + DOWNLOAD_WAIT_MS;
                while (System.currentTimeMillis() < deadline) {
                    try {
                        Thread.sleep(700L);
                    } catch (InterruptedException e) {
                        break;
                    }
                    final File file;
                    try {
                        file = FileLoader.getInstance(account).getPathToMessage(message);
                    } catch (Throwable e) {
                        continue;
                    }
                    if (file != null && file.isFile() && file.length() > 0) {
                        MessagesStorage.getInstance(account).getStorageQueue().postRunnable(() ->
                                EdgeStore.getInstance(account).saveDeletedMedia(uid, mid, message));
                        return;
                    }
                }
            } finally {
                synchronized (redownloads) {
                    redownloads.remove(key);
                }
            }
        }, "EdgeDeletedMedia").start();
    }

    private static MediaInfo mediaInfo(TLRPC.Message message) {
        if (message == null || message.media == null) {
            return null;
        }
        final MediaInfo info = new MediaInfo();
        if (message.media instanceof TLRPC.TL_messageMediaPhoto && message.media.photo != null) {
            final TLRPC.PhotoSize size = FileLoader.getClosestPhotoSizeWithSize(
                    message.media.photo.sizes, AndroidUtilities.getPhotoSize(true));
            if (size == null || size.size <= 0) {
                return null;
            }
            info.kind = KIND_PHOTO;
            info.photoSize = size;
            info.size = size.size;
            return info;
        }
        if (message.media instanceof TLRPC.TL_messageMediaDocument && message.media.document != null) {
            if (MessageObject.isStickerMessage(message) || MessageObject.isAnimatedStickerMessage(message)
                    || MessageObject.isVoiceMessage(message)) {
                return null;
            }
            info.document = message.media.document;
            info.kind = (MessageObject.isVideoMessage(message) || MessageObject.isRoundVideoMessage(message)
                    || MessageObject.isGifMessage(message)) ? KIND_VIDEO : KIND_FILE;
            info.size = info.document.size;
            return info;
        }
        return null;
    }

    private static boolean isKindAllowed(int kind) {
        return kind <= EdgeConfig.deletedMediaKind();
    }

    private static boolean isNetworkAllowed() {
        return !EdgeConfig.deletedMediaWifiOnly() || ApplicationLoader.isConnectedOrConnectingToWiFi();
    }

    private static boolean isSizeAllowed(long size) {
        return size > 0 && size <= EdgeConfig.deletedMediaLimitBytes();
    }

    private static void requestDownload(int account, TLRPC.Message message) {
        AndroidUtilities.runOnUIThread(() -> {
            try {
                final MediaInfo info = mediaInfo(message);
                if (info == null) {
                    return;
                }
                if (info.photoSize != null) {
                    final ImageLocation location = ImageLocation.getForPhoto(info.photoSize, message.media.photo);
                    FileLoader.getInstance(account).loadFile(location, message, null, FileLoader.PRIORITY_LOW, 0);
                } else if (info.document != null) {
                    FileLoader.getInstance(account).loadFile(info.document, message, FileLoader.PRIORITY_LOW, 0);
                }
            } catch (Throwable e) {
                FileLog.e(e);
            }
        });
    }
}
