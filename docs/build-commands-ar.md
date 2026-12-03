# أوامر البناء

## Windows Sender (على Windows أو بيئة .NET قادرة على WPF)

```powershell
dotnet restore windows-sender/SmartTvConnect.Sender.sln
dotnet build windows-sender/SmartTvConnect.Sender.sln -c Release
```

## Android TV Receiver (على بيئة Android SDK متوافقة)

```bash
cd android-tv-receiver
./gradlew assembleDebug
```

المشروع يحتاج Android SDK Platform 35 وBuild Tools متوافقة مع معمارية بيئة البناء. لا يتم اعتبار APK موجوداً إلا بعد نجاح الأمر وفحصه على Android TV فعلي.
