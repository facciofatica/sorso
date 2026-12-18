# Room entities are kept by Room's own consumer rules.

# WorkManager (used by Glance to redraw the widgets) creates its input mergers by reflection.
# Without this, R8 removes their constructors and the widgets never leave the loading state.
-keep class * extends androidx.work.InputMerger { <init>(); }
-keep class * extends androidx.work.ListenableWorker {
    <init>(android.content.Context, androidx.work.WorkerParameters);
}
