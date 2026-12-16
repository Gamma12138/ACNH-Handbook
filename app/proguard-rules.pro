# Glance AppWidget transitively pulls in WorkManager + Room (initialized via
# androidx.startup.InitializationProvider). Under R8 full mode these reflective
# Room/WorkManager entry points must be kept explicitly.
-keep class * extends androidx.room.RoomDatabase {
    <init>(...);
}

-keep class androidx.work.impl.WorkDatabase_Impl {
    <init>(...);
}

-keep class * extends androidx.work.Worker {
    public <init>(...);
}

-keep class * extends androidx.work.InputMerger {
    <init>(...);
}
