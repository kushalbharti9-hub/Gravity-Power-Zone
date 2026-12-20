# Gravity Power Zone – Phase 1

## Run karne ke steps
1. Android Studio (Koala 2024.1 ya naya) install karein.
2. File > Open > `GravityPowerZone` folder chunein. Gradle sync hone dein (internet chahiye, sirf pehli baar).
   - Agar "gradle-wrapper.jar missing" aaye: Settings > Build > Gradle > "Use Gradle from: Android Studio embedded / specified location" chunein.
3. Phone/emulator (Android 8.0+) connect karke Run dabayein.
4. Debug APK: Build > Build Bundle(s)/APK(s) > Build APK(s)
   -> app/build/outputs/apk/debug/app-debug.apk

## Phase 1 mein kya hai
Dashboard, member add/edit/delete/search/photo, plans (editable), fee collection (cash/UPI/bank, partial, renewal), settings (gym info, Hindi/English, dark/light).
Payment history kabhi overwrite nahi hoti.

## Baaki phases
2: receipts + payment history, 3: reminders/WhatsApp/SMS + attendance, 4: reports PDF/Excel + backup/restore, 5: signed release APK.
