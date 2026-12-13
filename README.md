# HACK AC — لوحة إدارة Android + Cloudflare Worker

تطبيق Kotlin/Jetpack Compose بواجهة عربية سوداء وقرمزية لإدارة صفحات توعية أمنية معلنة. يتضمن Dashboard وإحصاءات أساسية، عرض الصفحات المنشأة، تحديث القائمة، حذف صفحة، وإنشاء صفحة تدريب. لا ينتحل خدمات حقيقية ولا يطلب كلمات مرور أو يجمع بيانات اعتماد.

## المتطلبات
- Android Studio حديث + JDK 17 + Android SDK 35
- Node.js 20+
- حساب Cloudflare مع Workers وKV

## إعداد Cloudflare Worker
1. من مجلد `worker/` نفّذ `npm install`.
2. أنشئ مساحة KV: `npx wrangler kv namespace create PAGES`.
3. ضع المعرّف الناتج في `worker/wrangler.toml` مكان `REPLACE_WITH_KV_NAMESPACE_ID`.
4. اضبط `PUBLIC_BASE_URL` على رابط Worker الفعلي.
5. أنشئ رمز الإدارة: `npx wrangler secret put ADMIN_TOKEN`.
6. انشر: `npm run deploy`.

## تشغيل التطبيق
1. افتح مجلد المشروع `HACK_AC` في Android Studio.
2. انتظر Gradle Sync.
3. شغّل التطبيق على Android 8.0 أو أحدث.
4. أدخل رابط Worker بصيغة HTTPS ورمز الإدارة.
5. اضغط «اتصال وتحديث لوحة التحكم» ثم أنشئ صفحات التدريب أو اعرض الصفحات الموجودة واحذف غير المرغوب فيها.

## بناء APK محلياً
من Android Studio اختر Build > Build Bundle(s) / APK(s) > Build APK(s)، أو نفّذ بعد إعداد Gradle وSDK:

```bash
gradle test assembleDebug
```

المسار الناتج: `app/build/outputs/apk/debug/app-debug.apk`.

## بناء APK عبر GitHub Actions
يوجد Workflow في `.github/workflows/android-apk.yml`. ارفع المشروع إلى مستودع GitHub، ثم افتح Actions واختر **Build Android APK** واضغط **Run workflow**. بعد نجاح البناء نزّل Artifact باسم `HACK-AC-debug-apk`، وستجد داخله APK للتجربة. هذا APK تجريبي debug وليس إصداراً موقعاً للنشر على Google Play.

## واجهات API
- `POST /api/deploy` — إنشاء صفحة تدريب، يتطلب Bearer token.
- `GET /api/pages` — عرض الصفحات، يتطلب Bearer token.
- `DELETE /api/pages/:id` — حذف صفحة، يتطلب Bearer token.
- `GET /p/:id` — عرض صفحة التوعية العامة.

## ملاحظات أمان
- لا تضع Cloudflare API Token داخل التطبيق.
- استخدم Worker secret لرمز الإدارة، ودوّره دورياً.
- أضف Cloudflare Access أو مصادقة أقوى وتحديد معدل الطلبات قبل الاستخدام المؤسسي.
- احصل على موافقة المشاركين، ولا تجمع كلمات مرور أو معلومات شخصية.
- المشروع MVP ويحتاج مراجعة أمنية واختبارات على جهاز حقيقي قبل الإنتاج.
