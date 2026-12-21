package com.urara.inject;

import android.app.Activity;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.widget.RelativeLayout;
import android.widget.Toast;

import java.io.InputStream;

/** Activity wrapper; compiler-generated patch$1 and patch$2 are restored inline. */
public class patch extends Activity {
    private Handler handler;

    public patch() {
        super();
        this.handler = new Handler() {
            @Override
            public void handleMessage(Message message) {
                switch (message.what) {
                    case 101:
                        Toast.makeText(
                                patch.this,
                                "Data injection failed",
                                Toast.LENGTH_LONG).show();
                        return;
                    case 100: {
                        String packageName = patch.this.getPackageName();
                        String nextClass =
                                release.getNextActivityClassName(patch.this);
                        if (nextClass == null) {
                            Toast.makeText(
                                    patch.this,
                                    "nextClass: null",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        try {
                            Intent intent = new Intent();
                            intent.setClassName(packageName, nextClass);
                            intent.setAction("android.intent.action.MAIN");
                            intent.addCategory("android.intent.category.LAUNCHER");
                            patch.this.startActivity(intent);
                            patch.this.finish();
                        } catch (Exception ignored) {
                            Toast.makeText(
                                    patch.this,
                                    "Unable to launch the next activity. Check ReleaseDataNextActivityClassName.",
                                    Toast.LENGTH_LONG).show();
                        }
                        return;
                    }
                    default:
                        super.handleMessage(message);
                }
            }
        };
    }

    private void releaseData() {
        System.out.println("releaseData: call");
        new Thread() {
            @Override
            public void run() {
                super.run();
                boolean succeeded = release.startReleaseData(patch.this);
                if (succeeded) {
                    patch.this.handler.sendEmptyMessageDelayed(100, 0L);
                } else {
                    patch.this.handler.sendEmptyMessageDelayed(101, 0L);
                }
            }
        }.start();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        final String backgroundAsset = "Miyo.png";
        System.out.println("onCreate: call");
        super.onCreate(savedInstanceState);

        InputStream input = null;
        try {
            RelativeLayout layout = new RelativeLayout(this);
            RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(
                    RelativeLayout.LayoutParams.MATCH_PARENT,
                    RelativeLayout.LayoutParams.MATCH_PARENT);

            input = getAssets().open(backgroundAsset);
            Drawable background = Drawable.createFromStream(input, backgroundAsset);
            input.close();
            input = null;

            layout.setBackground(background);
            addContentView(layout, params);
        } catch (Exception exception) {
            if (input != null) {
                try {
                    input.close();
                } catch (Exception ignored) {
                }
            }
            exception.printStackTrace();
        }

        boolean needRelease = release.isNeedReleaseData(this);
        System.out.println("isNeedReleaseData: " + needRelease);
        if (needRelease) {
            releaseData();
        } else {
            handler.sendEmptyMessage(100);
        }
    }
}
