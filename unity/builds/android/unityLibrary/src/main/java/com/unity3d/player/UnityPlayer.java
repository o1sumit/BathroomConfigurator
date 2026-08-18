package com.unity3d.player;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Method;

/**
 * Stand-in Unity player so the RN plugin can be exercised without a Unity Editor export.
 * Replace {@code unity/builds/android} with a Unity-as-a-Library export when Unity is available.
 */
public class UnityPlayer extends FrameLayout {
  private static final String TAG = "StubUnityPlayer";
  private static UnityPlayer instance;

  private final IUnityPlayerLifecycleEvents lifecycleEvents;
  private final TextView statusView;
  private final Handler mainHandler = new Handler(Looper.getMainLooper());

  public UnityPlayer(Context context, IUnityPlayerLifecycleEvents lifecycleEvents) {
    super(context);
    this.lifecycleEvents = lifecycleEvents;
    instance = this;
    setBackgroundColor(Color.parseColor("#1B2A32"));
    setContentDescription("Game view");

    LinearLayout column = new LinearLayout(context);
    column.setOrientation(LinearLayout.VERTICAL);
    column.setGravity(Gravity.CENTER);
    int pad = dp(24);
    column.setPadding(pad, pad, pad, pad);

    TextView title = new TextView(context);
    title.setText("Unity player");
    title.setTextColor(Color.WHITE);
    title.setTypeface(Typeface.DEFAULT_BOLD);
    title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
    title.setGravity(Gravity.CENTER_HORIZONTAL);

    TextView subtitle = new TextView(context);
    subtitle.setText("Stub scene (replace with a Unity export)");
    subtitle.setTextColor(Color.parseColor("#B7C4CC"));
    subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
    subtitle.setGravity(Gravity.CENTER_HORIZONTAL);
    LinearLayout.LayoutParams subtitleLp =
        new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    subtitleLp.topMargin = dp(8);
    subtitle.setLayoutParams(subtitleLp);

    statusView = new TextView(context);
    statusView.setText("Waiting for React Native…");
    statusView.setTextColor(Color.parseColor("#E8F1F5"));
    statusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
    statusView.setGravity(Gravity.CENTER_HORIZONTAL);
    LinearLayout.LayoutParams statusLp =
        new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    statusLp.topMargin = dp(24);
    statusView.setLayoutParams(statusLp);

    Button sendButton = new Button(context);
    sendButton.setText("Send to React Native");
    sendButton.setAllCaps(false);
    sendButton.setMinHeight(dp(40));
    sendButton.setMinWidth(dp(220));
    LinearLayout.LayoutParams buttonLp =
        new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, dp(40));
    buttonLp.topMargin = dp(24);
    buttonLp.gravity = Gravity.CENTER_HORIZONTAL;
    sendButton.setLayoutParams(buttonLp);
    sendButton.setOnClickListener(
        v -> sendMessageToMobileApp("The button has been tapped!"));

    column.addView(title);
    column.addView(subtitle);
    column.addView(statusView);
    column.addView(sendButton);
    addView(column, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
  }

  public static void UnitySendMessage(String gameObject, String methodName, String message) {
    UnityPlayer player = instance;
    if (player == null) {
      Log.w(TAG, "UnitySendMessage ignored; player is not mounted");
      return;
    }
    player.mainHandler.post(() -> player.onMessageFromReactNative(gameObject, methodName, message));
  }

  public void pause() {}

  public void resume() {}

  public void unload() {
    if (lifecycleEvents != null) {
      lifecycleEvents.onUnityPlayerUnloaded();
    }
  }

  public void destroy() {
    if (instance == this) {
      instance = null;
    }
    if (lifecycleEvents != null) {
      lifecycleEvents.onUnityPlayerQuitted();
    }
  }

  public void windowFocusChanged(boolean hasFocus) {}

  public void configurationChanged(android.content.res.Configuration newConfig) {}

  private void onMessageFromReactNative(String gameObject, String methodName, String message) {
    String summary = gameObject + "." + methodName + " ← " + message;
    statusView.setText(summary);
    sendMessageToMobileApp("unity-received:" + message);
  }

  private void sendMessageToMobileApp(String message) {
    try {
      Class<?> manager =
          Class.forName("com.azesmwayreactnativeunity.ReactNativeUnityViewManager");
      Method send = manager.getMethod("sendMessageToMobileApp", String.class);
      send.invoke(null, message);
    } catch (Exception e) {
      Log.e(TAG, "Failed to send message to React Native", e);
    }
  }

  private int dp(int value) {
    return Math.round(value * getResources().getDisplayMetrics().density);
  }
}
