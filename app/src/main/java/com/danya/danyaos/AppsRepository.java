package com.danya.danyaos;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Загрузка списка запускаемых приложений в фоновом потоке. */
public final class AppsRepository {

    public interface Callback {
        void onAppsReady(List<AppEntry> apps);
    }

    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private AppsRepository() {
    }

    public static void load(Context context, Callback callback) {
        final Context appContext = context.getApplicationContext();
        IO.execute(() -> {
            final List<AppEntry> result = query(appContext);
            MAIN.post(() -> callback.onAppsReady(result));
        });
    }

    private static List<AppEntry> query(Context context) {
        PackageManager pm = context.getPackageManager();

        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        List<ResolveInfo> resolved = pm.queryIntentActivities(intent, 0);
        List<AppEntry> apps = new ArrayList<>();

        for (ResolveInfo info : resolved) {
            if (info.activityInfo == null) {
                continue;
            }
            String pkg = info.activityInfo.packageName;
            if (pkg == null || pkg.equals(context.getPackageName())) {
                continue; // саму оболочку в список не показываем
            }
            CharSequence rawLabel = info.loadLabel(pm);
            String label = rawLabel == null ? pkg : rawLabel.toString();
            Drawable icon = info.loadIcon(pm);
            ComponentName component = new ComponentName(pkg, info.activityInfo.name);
            apps.add(new AppEntry(label, component, icon));
        }

        Collections.sort(apps, (a, b) -> a.label.compareToIgnoreCase(b.label));
        return apps;
    }
}
