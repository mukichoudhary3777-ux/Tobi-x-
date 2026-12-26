TOBI X RIN - Supabase Android Rebuild (source project)

Is update me ye safe native features add kiye gaye hain:
1. License key Supabase RPC public.verify_license_key(p_license_key) se verify hoti hai.
2. Root button su -c id se root availability/permission check karta hai. Phone rooted na ho ya user deny kare to app root access claim nahi karti.
3. Overlay mode Android 'Display over other apps' permission maangta hai. Permission milne par screen par ek simple TOBI x RIN floating label dikhta hai.
4. Stop & Clean floating label ko band karta hai. Ye game process ya game files ko modify nahi karta.
5. Safe/Brutal launch action selected Free Fire MAX/India app ko normal Android launch intent se open karta hai, agar installed ho.

SUPABASE:
- Project URL aur publishable key app/src/main/assets/supabase-config.properties me configured hain.
- APK me sirf publishable/anon key honi chahiye; service_role/secret key kabhi nahi.
- Supabase SQL Editor me verify_license_key function run hona chahiye.

BUILD:
1. Android Studio me is folder ko Open karein.
2. Gradle sync hone dein (Android SDK 35 installed hona chahiye).
3. Build > Build APK(s) select karein.

IMPORTANT LIMITATIONS:
- Ye purane APK ka complete original source nahi hai; ye rebuilt app hai.
- Original root payload, game injection/cheat menu, memory modification, anti-cheat bypass aur purane proprietary native modules recover nahi hue aur is project me implement nahi hain.
- Root button sirf root permission/status check karta hai.
- Overlay sirf ek floating label hai.
- Game launch Android ke normal app-launch mechanism se hota hai.
- Build/signing ke liye Android Studio + Android SDK chahiye. Is environment me Android SDK/Gradle installed nahi tha, isliye yahan se APK compile/test nahi ki gayi.

ANDROID STUDIO NA HO TO ONLINE BUILD:
- Is folder ko apne GitHub repository me upload karein.
- GitHub repo ke Actions tab me 'Build TOBI X RIN APK' workflow chalega (push par automatic, ya Run workflow se manual).
- Successful run ke Artifacts section se TOBI-X-RIN-debug-apk download karein.
- Ye debug-signed test APK hogi; Play Store release ke liye apni release signing alag se karni hogi.

FLOATING MENU UPDATE:
- Floating TOBI x RIN bubble ab draggable hai.
- Tap karne par Quick Menu khulta hai: Open Control Panel / Close Floating Menu.
- Ye safe shortcut hai; game memory, game process, anti-cheat ya game files ko modify nahi karta.

OLD APK NATIVE MODULES:
- Extracted old APK me libtxr_sec.so aur libtxr_boot.so compiled native libraries ke roop me mili hain.
- Ye obfuscated/protected loader ke saath linked hain; original source/required encrypted runtime ke bina inhe naye app me copy karna reliable ya safe nahi hai.
- Is rebuild me unka injector/anti-cheat-bypass behavior restore nahi hua.
