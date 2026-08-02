# Room entities are referenced by generated code. These rules also keep generic
# signatures used by Kotlin coroutines and Flow during release optimization.
-keepattributes Signature,InnerClasses,EnclosingMethod
-keep class * extends androidx.room.RoomDatabase { *; }
