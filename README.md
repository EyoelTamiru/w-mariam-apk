# Wudase Mariam

The Android application source is in [`WudaseMariamAndroid/`](WudaseMariamAndroid/).
It is a native Kotlin and Jetpack Compose project. The project is kept in its own
directory so the browser preview in [`preview/`](preview/) can remain independent.

`WudaseMariam-modified-source.zip` is the original source archive; its contents are
also extracted into `WudaseMariamAndroid/` for normal builds. `extracted.zip` is a
decoded APK inspection bundle, not a source project, so it is retained as an archive
and is not part of the build.

The **Build and Release APK** workflow can be started manually or by pushing a `v*`
tag. It builds a debug APK, uploads it as an Actions artifact, and attaches it to
tagged GitHub Releases. It also detects standalone HTML projects and wraps their
`index.html` in a WebView APK when no Android Gradle project is present.

To build locally, use JDK 17, Android SDK 35, and Gradle 8.9:

```sh
cd WudaseMariamAndroid
gradle assembleDebug
```
