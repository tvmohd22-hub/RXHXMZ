# بناء Smart TV Connect عبر GitHub Actions

تمت إضافة ثلاثة Workflows إلى المصدر:

- `.github/workflows/build-android.yml`: يبني Android TV Receiver على `ubuntu-24.04` x64، ويثبت Android SDK، ثم يرفع APK وسجل البناء كـ Artifacts.
- `.github/workflows/build-windows.yml`: يبني Windows Sender على `windows-2022` x64، وينتج Self-contained EXE ويرفعه مع سجلات البناء.
- `.github/workflows/build-all.yml`: يستدعي Workflow النظامين معاً.

## ما تم التحقق منه محلياً

تم فحص ملفات YAML والمصدر محلياً وإضافتها إلى حزمة المصدر. لم يتم تشغيل GitHub Actions من هذه الجلسة، لذلك لا يوجد APK أو Artifact صادر من GitHub حتى الآن.

## خطوات الربط المطلوبة

1. أنشئ مستودع GitHub خاصاً أو استخدم مستودعاً موجوداً.
2. ارفع كامل محتويات `smart-tv-connect-source.zip` إلى المستودع مع الحفاظ على المسارات.
3. لا ترفع أي ملف `.env` أو شهادة أو كلمة مرور أو مفتاح خاص.
4. افتح تبويب **Actions** في المستودع.
5. شغّل `Build Smart TV Connect (all platforms)` عبر **Run workflow**، أو ادفع Commit لتشغيل Workflows تلقائياً.
6. بعد نجاح التشغيل، افتح صفحة الـ Run وحمّل:
   - `smart-tv-connect-android-apk-<sha>`.
   - `smart-tv-connect-windows-exe-<sha>`.
   - سجلات Android وWindows المنفصلة.

لا يحتاج هذا التصميم إلى Secrets خاصة للبناء. إذا أضفت لاحقاً توقيع APK أو شهادة TLS، خزّنها في GitHub Actions Secrets/Environments ولا تضعها في المصدر.

## ملاحظات مهمة

- نجاح GitHub Actions يثبت قابلية البناء فقط، ولا يثبت الاقتران أو البث أو عرض الصورة على جهاز حقيقي.
- اختبار الوظائف يحتاج Android TV Emulator أو تلفزيون Android TV فعلياً، وجهاز Windows فعلياً.
- Workflows لا تنتقل إلى WebRTC ولا تغير WPF أو Kotlin.
