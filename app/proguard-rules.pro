# Keep Xposed module entry point and reflection targets
-keep class io.geekcrimesunit.earthmorph.xposed.** { *; }
-keep class io.geekcrimesunit.earthmorph.model.** { *; }
-keep class io.geekcrimesunit.earthmorph.provider.ConfigProvider { *; }
-dontwarn de.robv.android.xposed.**
