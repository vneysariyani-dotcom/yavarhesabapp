# یاور حساب — پروژه اندروید تازه

## ساخت APK
1. تمام محتویات این پوشه را در ریشه مخزن GitHub آپلود کنید.
2. مطمئن شوید `.github/workflows/android.yml` وجود دارد.
3. GitHub → Actions → Build Yavar Hesab APK → Run workflow.
4. بعد از موفقیت، از Artifacts فایل `yavar-hesab-debug-apk` را دریافت کنید.

## ساختار
- اپ Native با Java، بدون WebView
- Android Gradle Plugin 8.7.3 / Java 17 / compile SDK 35
- صفحه ورود و داشبورد اولیه
- درخواست API برای ورود Apps Script

## نکته اتصال
آدرس Apps Script در `MainActivity.java` به صورت ثابت و قابل ویرایش است. API فعلی اگر در `doPost` به `YAVAR_PWA_API_SECRET` نیاز داشته باشد، ورود از اپ بدون تنظیم backend مناسب انجام نمی‌شود. secret محرمانه را در APK نگذارید؛ APK قابل استخراج است. قبل از استفاده واقعی، API را با احراز هویت توکن و مسیر عمومی محدود login تنظیم کنید.

این پروژه هنوز فرم‌های کامل حقوق/حضورغیاب/فیش PDF را ندارد؛ داشبورد فعلی پایه اولیه است.
