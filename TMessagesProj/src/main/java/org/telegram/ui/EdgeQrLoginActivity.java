package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.Base64;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ContactsController;
import org.telegram.messenger.EdgeConfig;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.R;
import org.telegram.messenger.TelegramQRCodeWriter;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeBind;
import org.telegram.ui.Components.LayoutHelper;

import java.util.ArrayList;
import java.util.HashMap;

import com.google.zxing.EncodeHintType;

/** Sign in by scanning a QR code with a phone that is already logged in: no SMS code needed. */
public class EdgeQrLoginActivity extends BaseFragment {

    private ImageView qrImage;
    private TextView subtitleView;
    private TextView timerView;
    private LinearLayout card;

    private int tokenRequestId = -1;
    private long tokenExpiresAt;
    private int tokenTtlSeconds = 30;

    private final Runnable pollRunnable = this::requestToken;
    private final Runnable tickRunnable = this::updateCountdown;
    private final Runnable retryRunnable = this::requestToken;

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle(EdgeConfig.tr("Log in by QR code", "Р’С…РѕРґ РїРѕ QR-РєРѕРґСѓ"));
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(getThemedColor(Theme.key_windowBackgroundGray));

        android.widget.ScrollView scroll = new android.widget.ScrollView(context);
        scroll.setFillViewport(true);
        root.addView(scroll, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(18), dp(18), dp(18), dp(24));
        scroll.addView(column, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(getThemedColor(Theme.key_windowBackgroundWhite));
        cardBg.setCornerRadius(dp(20));
        card.setBackground(cardBg);
        column.addView(card, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        FrameLayout qrHolder = new FrameLayout(context);
        GradientDrawable qrBg = new GradientDrawable();
        qrBg.setColor(0xffffffff);
        qrBg.setCornerRadius(dp(16));
        qrHolder.setBackground(qrBg);
        card.addView(qrHolder, LayoutHelper.createLinear(272, 272, Gravity.CENTER_HORIZONTAL, 0, 22, 0, 0));

        qrImage = new ImageView(context);
        qrImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
        qrHolder.addView(qrImage, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, Gravity.CENTER, 12, 12, 12, 12));

        subtitleView = new TextView(context);
        subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
        subtitleView.setGravity(Gravity.CENTER);
        subtitleView.setLineSpacing(dp(2), 1.0f);
        ThemeBind.textColor(subtitleView, Theme.key_windowBackgroundWhiteBlackText);
        subtitleView.setText(EdgeConfig.tr("Scan this code with a phone where Telegram is already open",
                "РћС‚СЃРєР°РЅРёСЂСѓР№С‚Рµ РєРѕРґ С‚РµР»РµС„РѕРЅРѕРј, РіРґРµ Telegram СѓР¶Рµ РѕС‚РєСЂС‹С‚"));
        card.addView(subtitleView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL, 20, 18, 20, 0));

        timerView = new TextView(context);
        timerView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        timerView.setGravity(Gravity.CENTER);
        ThemeBind.textColor(timerView, Theme.key_windowBackgroundWhiteGrayText);
        card.addView(timerView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL, 20, 8, 20, 22));

        TextView steps = new TextView(context);
        steps.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        steps.setLineSpacing(dp(4), 1.0f);
        ThemeBind.textColor(steps, Theme.key_windowBackgroundWhiteGrayText);
        steps.setText(EdgeConfig.tr(
                "1. On the other phone: Settings \u2192 Devices\n2. \u00ABLink Desktop Device\u00BB \u2192 point the camera here\n3. Confirm the sign-in",
                "1. РќР° РґСЂСѓРіРѕРј С‚РµР»РµС„РѕРЅРµ: РќР°СЃС‚СЂРѕР№РєРё \u2192 РЈСЃС‚СЂРѕР№СЃС‚РІР°\n2. В«РЎРІСЏР·Р°С‚СЊ СѓСЃС‚СЂРѕР№СЃС‚РІРѕВ» \u2192 РЅР°РІРµРґРёС‚Рµ РєР°РјРµСЂСѓ\n3. РџРѕРґС‚РІРµСЂРґРёС‚Рµ РІС…РѕРґ"));
        column.addView(steps, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 16, 16, 16, 0));

        TextView phoneLogin = new TextView(context);
        phoneLogin.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        phoneLogin.setGravity(Gravity.CENTER);
        phoneLogin.setPadding(dp(12), dp(12), dp(12), dp(12));
        ThemeBind.textColor(phoneLogin, Theme.key_windowBackgroundWhiteBlueText);
        phoneLogin.setText(EdgeConfig.tr("Log in by phone number", "Р’РѕР№С‚Рё РїРѕ РЅРѕРјРµСЂСѓ С‚РµР»РµС„РѕРЅР°"));
        phoneLogin.setOnClickListener(v -> finishFragment());
        column.addView(phoneLogin, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 14, 0, 0));

        fragmentView = root;
        requestToken();
        return root;
    }

    private void requestToken() {
        if (getParentActivity() == null) {
            return;
        }
        AndroidUtilities.cancelRunOnUIThread(pollRunnable);
        AndroidUtilities.cancelRunOnUIThread(retryRunnable);
        if (subtitleView != null && qrImage != null && qrImage.getDrawable() == null) {
            subtitleView.setText(EdgeConfig.tr("Getting the code\u2026", "РџРѕР»СѓС‡Р°РµРј РєРѕРґ\u2026"));
            if (timerView != null) {
                timerView.setText("");
            }
        }
        final TLRPC.TL_auth_exportLoginToken req = new TLRPC.TL_auth_exportLoginToken();
        req.api_id = org.telegram.messenger.BuildVars.APP_ID;
        req.api_hash = org.telegram.messenger.BuildVars.APP_HASH;
        req.except_ids = new ArrayList<>();
        tokenRequestId = getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            tokenRequestId = -1;
            if (fragmentView == null || getParentActivity() == null) {
                return;
            }
            if (error != null || response == null) {
                final String detail = error != null ? (error.text + " (" + error.code + ")") : "no response";
                FileLog.d("EdgeQR: exportLoginToken failed, " + detail);
                if (error != null && error.text != null && error.text.contains("SESSION_PASSWORD_NEEDED")) {
                    // the scan went through, the account is protected by a two-step password
                    showPasswordStep();
                    return;
                }
                // While a code is on screen a failed poll means nothing: the shown token is
                // still valid and the next poll reports the scan.
                if (qrImage == null || qrImage.getDrawable() == null) {
                    showState(EdgeConfig.tr("Could not get a code. Check the connection.", "РќРµ СѓРґР°Р»РѕСЃСЊ РїРѕР»СѓС‡РёС‚СЊ РєРѕРґ. РџСЂРѕРІРµСЂСЊС‚Рµ СЃРѕРµРґРёРЅРµРЅРёРµ."));
                    if (timerView != null) {
                        timerView.setText(" " + detail);
                    }
                }
                AndroidUtilities.runOnUIThread(retryRunnable, 5000);
                return;
            }
            if (response instanceof TLRPC.TL_auth_loginTokenSuccess) {
                final TLRPC.TL_auth_loginTokenSuccess success = (TLRPC.TL_auth_loginTokenSuccess) response;
                if (success.authorization instanceof TLRPC.TL_auth_authorization) {
                    finishWithAuth((TLRPC.TL_auth_authorization) success.authorization);
                } else {
                    showState(EdgeConfig.tr("Signed in, but the server asked for a password. Use the usual sign-in.",
                            "Р’С…РѕРґ РїРѕРґС‚РІРµСЂР¶РґС‘РЅ, РЅРѕ СЃРµСЂРІРµСЂ РїСЂРѕСЃРёС‚ РїР°СЂРѕР»СЊ. Р’РѕР№РґРёС‚Рµ РѕР±С‹С‡РЅС‹Рј СЃРїРѕСЃРѕР±РѕРј."));
                }
                return;
            }
            if (response instanceof TLRPC.TL_auth_loginTokenMigrateTo) {
                // The account lives on another data centre: the plain flow needs a session there.
                showState(EdgeConfig.tr("This account is on another server. Use the usual sign-in.",
                        "РђРєРєР°СѓРЅС‚ РЅР° РґСЂСѓРіРѕРј СЃРµСЂРІРµСЂРµ. Р’РѕР№РґРёС‚Рµ РѕР±С‹С‡РЅС‹Рј СЃРїРѕСЃРѕР±РѕРј."));
                return;
            }
            if (response instanceof TLRPC.TL_auth_loginToken) {
                final TLRPC.TL_auth_loginToken token = (TLRPC.TL_auth_loginToken) response;
                tokenTtlSeconds = Math.max(20, token.expires - (int) (System.currentTimeMillis() / 1000));
                tokenExpiresAt = System.currentTimeMillis() + tokenTtlSeconds * 1000L;
                showQr(token.token);
                AndroidUtilities.runOnUIThread(pollRunnable, 4000);
                updateCountdown();
            }
        }), ConnectionsManager.RequestFlagFailOnServerErrors | ConnectionsManager.RequestFlagWithoutLogin);
    }

    private void showQr(byte[] token) {
        try {
            // Telegram parses the payload with the plain URL-safe Base64 decoder, so the
            // trailing '=' padding has to be there: without it the other app sees a broken
            // token and reports AUTH_TOKEN_EXPIRED.
            final String payload = "tg://login?token=" + Base64.encodeToString(token, Base64.URL_SAFE | Base64.NO_WRAP);
            final HashMap<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            hints.put(EncodeHintType.MARGIN, 0);
            final TelegramQRCodeWriter writer = new TelegramQRCodeWriter();
            final Bitmap bitmap = writer.encode(payload, 720, 720, hints, null);
            if (bitmap == null) {
                FileLog.d("EdgeQR: encode returned null for payload length " + payload.length());
                showState(EdgeConfig.tr("Could not draw the code. Try again.", "РќРµ СѓРґР°Р»РѕСЃСЊ РЅР°СЂРёСЃРѕРІР°С‚СЊ РєРѕРґ. РџРѕРїСЂРѕР±СѓР№С‚Рµ РµС‰С‘ СЂР°Р·."));
                return;
            }
            FileLog.d("EdgeQR: code ready, payload length " + payload.length());
            qrImage.setImageBitmap(bitmap);
            subtitleView.setText(EdgeConfig.tr("Scan this code with a phone where Telegram is already open",
                    "РћС‚СЃРєР°РЅРёСЂСѓР№С‚Рµ РєРѕРґ С‚РµР»РµС„РѕРЅРѕРј, РіРґРµ Telegram СѓР¶Рµ РѕС‚РєСЂС‹С‚"));
        } catch (Throwable e) {
            FileLog.e(e);
        }
    }

    private void showState(String text) {
        subtitleView.setText(text);
    }

    /** The scan was accepted, but the account has a two-step verification password. */
    private void showPasswordStep() {
        if (getParentActivity() == null) {
            return;
        }
        AndroidUtilities.cancelRunOnUIThread(pollRunnable);
        AndroidUtilities.cancelRunOnUIThread(retryRunnable);
        final org.telegram.ui.Components.EditTextBoldCursor edit = new org.telegram.ui.Components.EditTextBoldCursor(getParentActivity());
        edit.setHintText(EdgeConfig.tr("Password", "РџР°СЂРѕР»СЊ"), true);
        edit.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        edit.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18);
        edit.setPadding(dp(16), dp(14), dp(16), dp(14));
        ThemeBind.textColor(edit, Theme.key_windowBackgroundWhiteBlackText);
        ThemeBind.hintTextColor(edit, Theme.key_windowBackgroundWhiteHintText);
        final FrameLayout box = new FrameLayout(getParentActivity());
        box.setPadding(dp(18), dp(10), dp(18), 0);
        box.addView(edit, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        final android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(getParentActivity());
        builder.setTitle(EdgeConfig.tr("Two-step verification", "Р”РІСѓС…СЌС‚Р°РїРЅР°СЏ РїСЂРѕРІРµСЂРєР°"));
        builder.setView(box);
        builder.setPositiveButton(EdgeConfig.tr("Done", "Р“РѕС‚РѕРІРѕ"), (d, w) -> checkPassword(edit.getText().toString()));
        builder.setNegativeButton(EdgeConfig.tr("Cancel", "РћС‚РјРµРЅР°"), (d, w) -> requestToken());
        showDialog(builder.create());
    }

    private void checkPassword(String password) {
        if (TextUtils.isEmpty(password)) {
            return;
        }
        showState(EdgeConfig.tr("Checking the password\u2026", "РџСЂРѕРІРµСЂСЏРµРј РїР°СЂРѕР»СЊ\u2026"));
        final org.telegram.tgnet.tl.TL_account.getPassword req = new org.telegram.tgnet.tl.TL_account.getPassword();
        getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (response instanceof org.telegram.tgnet.tl.TL_account.TL_password) {
                performPasswordCheck((org.telegram.tgnet.tl.TL_account.TL_password) response, password);
            } else {
                showState(EdgeConfig.tr("Could not check the password. Try again.", "РќРµ СѓРґР°Р»РѕСЃСЊ РїСЂРѕРІРµСЂРёС‚СЊ РїР°СЂРѕР»СЊ. РџРѕРїСЂРѕР±СѓР№С‚Рµ РµС‰С‘ СЂР°Р·."));
            }
        }), ConnectionsManager.RequestFlagWithoutLogin);
    }

    private void performPasswordCheck(final org.telegram.tgnet.tl.TL_account.TL_password pwd, final String password) {
        org.telegram.messenger.Utilities.globalQueue.postRunnable(() -> {
            TLRPC.TL_inputCheckPasswordSRP check = null;
            final TLRPC.PasswordKdfAlgo algo = pwd.current_algo;
            if (algo instanceof TLRPC.TL_passwordKdfAlgoSHA256SHA256PBKDF2HMACSHA512iter100000SHA256ModPow) {
                final TLRPC.TL_passwordKdfAlgoSHA256SHA256PBKDF2HMACSHA512iter100000SHA256ModPow modPow =
                        (TLRPC.TL_passwordKdfAlgoSHA256SHA256PBKDF2HMACSHA512iter100000SHA256ModPow) algo;
                final byte[] x = org.telegram.messenger.SRPHelper.getX(AndroidUtilities.getStringBytes(password), modPow);
                check = org.telegram.messenger.SRPHelper.startCheck(x, pwd.srp_id, pwd.srp_B, modPow);
            }
            final TLRPC.TL_inputCheckPasswordSRP finalCheck = check;
            AndroidUtilities.runOnUIThread(() -> {
                if (finalCheck == null) {
                    showState(EdgeConfig.tr("Wrong password. Try again.", "РќРµРІРµСЂРЅС‹Р№ РїР°СЂРѕР»СЊ. РџРѕРїСЂРѕР±СѓР№С‚Рµ РµС‰С‘ СЂР°Р·."));
                    showPasswordStep();
                    return;
                }
                final TLRPC.TL_auth_checkPassword req = new TLRPC.TL_auth_checkPassword();
                req.password = finalCheck;
                getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
                    if (response instanceof TLRPC.TL_auth_authorization) {
                        finishWithAuth((TLRPC.TL_auth_authorization) response);
                    } else {
                        FileLog.d("EdgeQR: checkPassword failed, " + (error != null ? error.text : "no response"));
                        showState(EdgeConfig.tr("Wrong password. Try again.", "РќРµРІРµСЂРЅС‹Р№ РїР°СЂРѕР»СЊ. РџРѕРїСЂРѕР±СѓР№С‚Рµ РµС‰С‘ СЂР°Р·."));
                        showPasswordStep();
                    }
                }), ConnectionsManager.RequestFlagFailOnServerErrors | ConnectionsManager.RequestFlagWithoutLogin);
            });
        });
    }

    private void updateCountdown() {
        if (timerView == null || fragmentView == null) {
            return;
        }
        final long left = Math.max(0, (tokenExpiresAt - System.currentTimeMillis()) / 1000);
        timerView.setText(EdgeConfig.tr("The code refreshes in " + left + " s", "РљРѕРґ РѕР±РЅРѕРІРёС‚СЃСЏ С‡РµСЂРµР· " + left + " СЃ"));
        AndroidUtilities.cancelRunOnUIThread(tickRunnable);
        if (left > 0) {
            AndroidUtilities.runOnUIThread(tickRunnable, 1000);
        }
    }

    private void finishWithAuth(TLRPC.TL_auth_authorization auth) {
        try {
            AndroidUtilities.cancelRunOnUIThread(pollRunnable);
            AndroidUtilities.cancelRunOnUIThread(tickRunnable);
            final int account = currentAccount;
            MessagesController.getInstance(account).cleanup();
            ConnectionsManager.getInstance(account).setUserId(auth.user.id);
            UserConfig.getInstance(account).clearConfig();
            UserConfig.getInstance(account).setCurrentUser(auth.user);
            UserConfig.getInstance(account).saveConfig(true);
            MessagesStorage.getInstance(account).cleanup(true);
            final ArrayList<TLRPC.User> users = new ArrayList<>();
            users.add(auth.user);
            MessagesStorage.getInstance(account).putUsersAndChats(users, null, true, true);
            MessagesController.getInstance(account).putUser(auth.user, false);
            ContactsController.getInstance(account).checkAppAccount();
            ConnectionsManager.getInstance(account).updateDcSettings();
            MessagesController.getInstance(account).loadAppConfig();
            EdgeConfig.restartApp(org.telegram.messenger.ApplicationLoader.applicationContext);
        } catch (Throwable e) {
            FileLog.e(e);
        }
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        AndroidUtilities.cancelRunOnUIThread(pollRunnable);
        AndroidUtilities.cancelRunOnUIThread(tickRunnable);
        AndroidUtilities.cancelRunOnUIThread(retryRunnable);
        if (tokenRequestId >= 0) {
            getConnectionsManager().cancelRequest(tokenRequestId, true);
            tokenRequestId = -1;
        }
    }
}
