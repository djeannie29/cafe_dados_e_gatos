package br.com.cafecomdadosegatos.tvprobe;

import android.app.Activity;
import android.app.Instrumentation;
import android.app.UiAutomation;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityNodeInfo;
import org.json.JSONArray;

public class Probe extends Instrumentation {
    @Override public void onCreate(Bundle arguments) {
        super.onCreate(arguments);
        start();
    }

    @Override public void onStart() {
        Bundle result = new Bundle();
        try {
            UiAutomation ui = getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES);
            AccessibilityNodeInfo root = null;
            for (int attempt = 0; attempt < 12 && root == null; attempt++) {
                root = ui.getRootInActiveWindow();
                if (root == null) SystemClock.sleep(50);
            }
            JSONArray values = new JSONArray();
            collect(root, values);
            result.putString("screenjson", values.toString());
            finish(Activity.RESULT_OK, result);
        } catch (RuntimeException error) {
            result.putString("failure", error.toString());
            finish(Activity.RESULT_CANCELED, result);
        }
    }

    private void collect(AccessibilityNodeInfo node, JSONArray values) {
        if (node == null) return;
        try {
            if (node.getText() != null) values.put(node.getText().toString());
            for (int i = 0; i < node.getChildCount(); i++) {
                collect(node.getChild(i), values);
            }
        } finally {
            node.recycle();
        }
    }
}
