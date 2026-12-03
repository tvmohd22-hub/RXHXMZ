# حالة الاتصال — Smart TV Connect

## تم تنفيذه في المصدر الحالي

- Windows Sender يستخدم `ClientWebSocket` للاتصال بعنوان IP ومنفذ يدويين.
- Android Receiver يفتح WebSocket server فعلياً على المنفذ `8765`.
- NSD يعلن المنفذ الفعلي `8765` بدلاً من `0`.
- Windows يرسل رسالة `Pair` مع رمز الاقتران ومعرف جلسة.
- Receiver يتحقق من الرمز ويرسل `PairingAccepted` أو `PairingRejected`.
- Windows لا يغيّر الحالة إلى Connected إلا بعد استلام `PairingAccepted`.
- Windows يرسل صورة Base64، وReceiver يفكها ويعرضها في ImageView ثم يرسل `ContentDisplayed`.
- Windows يرسل URL، وReceiver يفتحه في WebView ثم يرسل `ContentDisplayed`.
- EndSession يرسل رسالة للطرف الآخر ويحاول إغلاق WebSocket وإعادة Receiver إلى شاشة الاستعداد.
- مفاتيح الأسهم وOK وBack تمر عبر مسار input/تنتهي محلياً في Receiver، مع معالجة Back وإعادة الاستعداد.

## حدود مثبتة حالياً

- الاتصال الحالي هو `ws://` محلي، وليس `wss://` بعد. هذا مناسب لاختبار LAN أولي فقط، وليس اعتماداً أمنياً نهائياً لبيئة المستشفى.
- الاقتران الحالي يعتمد على رمز مؤقت، لكنه لا يتضمن بعد تبادل مفاتيح أو تثبيت شهادة TLS.
- لم يتم اختبار الطرفين على Windows وتلفزيون Android فعليين داخل هذه البيئة.
- لم يتم إثبات أن رسالة `ContentDisplayed` وصلت من جهاز Android TV حقيقي.
- لم يتم تنفيذ WebRTC أو بث سطح المكتب أو التحكم الكامل بالمواقع، حسب شرط عدم البدء بها قبل نجاح الصورة.

## البناء

- Windows: `dotnet publish` نجح وأنتج EXE جديداً بعد تغييرات WebSocket.
- Android: `assembleDebug` و`compileDebugKotlin` يتوقفان قبل Kotlin بسبب AAPT2 x86-64 على بيئة ARM64.
- السجل الكامل: `docs/logs/android-kotlin-compile.log`.

## قرار الصلاحية

لا تعتبر هذه النسخة جاهزة للإنتاج أو للاستخدام في المستشفى قبل استكمال WSS/تثبيت الهوية، إنتاج APK، وتشغيل اختبار فعلي بين Windows وAndroid TV. لا توجد نتيجة اقتران أو إرسال صورة حقيقية مدعاة في هذا التقرير.
