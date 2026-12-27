# Keep Xposed module entry point and reflection targets
-keep class io.github.unibluee.earthmorph.xposed.** { *; }
-keep class io.github.unibluee.earthmorph.model.** { *; }
-keep class io.github.unibluee.earthmorph.provider.ConfigProvider { *; }
-dontwarn de.robv.android.xposed.**
