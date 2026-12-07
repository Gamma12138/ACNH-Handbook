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
    public <init>(...);
}
