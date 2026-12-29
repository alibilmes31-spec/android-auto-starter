# Android Auto Starter (`NavigationTemplate` + `VirtualDisplay` / `Presentation`)

Bu proje, paylaştığınız Android Auto kontrol listesine göre hazırlanmış, çalışır bir Kotlin başlangıç iskeletidir.

## Neler dahil?
1. **`AndroidManifest.xml`**
   - `androidx.car.app.NAVIGATION_TEMPLATES` ve `androidx.car.app.ACCESS_SURFACE` izinleri
   - `android.permission.FOREGROUND_SERVICE`
   - `androidx.car.app.minCarApiLevel` = `2` (`Action.PAN`, `onScroll`, `onFling`, `onScale`; `onClick` API 5+ destekleyen host'larda otomatik iletilir)
   - `com.google.android.gms.car.application` → `@xml/automotive_app_desc`
   - `exported="true"` olarak kayıtlı `StarterCarAppService` (`androidx.car.app.category.NAVIGATION`)
2. **`res/xml/automotive_app_desc.xml`**
   - `<uses name="template" />`
   - *Medya uygulamaları için:* `CarAppService` yerine Media3 `MediaLibraryService` (veya `MediaBrowserServiceCompat`) ve `<uses name="media" />` kullanılır.
3. **`StarterCarAppService.kt`**
   - Debug derlemelerinde `HostValidator.ALLOW_ALL_HOSTS_VALIDATOR` (DHU ve geliştirme testleri için)
   - Release derlemelerinde `androidx.car.app.R.array.hosts_allowlist_sample` (bilinen Google/Android Auto host imzaları)
4. **`StarterCarSession.kt` + `StarterCarScreen.kt`**
   - `NavigationTemplate`, `ActionStrip` ve ikon-only `mapActionStrip` (`Action.PAN` ile)
5. **`CarSurfaceController.kt` + `CarPresentation.kt`**
   - `AppManager.setSurfaceCallback` üzerinden `VirtualDisplay` + `Presentation`
   - `onSurfaceAvailable` öncesi eski yüzeyin temizlenmesi
   - `onVisibleAreaChanged` boşluklarının uygulanması
   - `onClick`, `onScroll`, `onFling`, `onScale` olaylarının `Presentation` penceresine iletilmesi

## Derleme ve Test
```bash
gradle assembleDebug
```
Üretilen APK: `app/build/outputs/apk/debug/app-debug.apk`

Telefonda veya DHU üzerinde görünmesi için:
1. Telefonda **Android Auto → Ayarlar → Sürüm** üzerine art arda dokunarak Geliştirici Ayarlarını açın.
2. Sağ üst menüden **Geliştirici Ayarları → Bilinmeyen kaynaklar** kutucuğunu işaretleyin.
3. İmzalı debug veya release APK'yı yükleyip Android Auto / Desktop Head Unit (DHU) bağlantısını başlatın.
