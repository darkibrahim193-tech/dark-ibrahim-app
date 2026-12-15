# DARK IBRAHIM — Android App v1.0.0 (বাংলা নির্দেশিকা)

**DARK IBRAHIM — Bug Bounty Hunter & Cyber Security Expert**
**WE DEFEND, NOT DESTROY**

- App-এর নাম: **DARK IBRAHIM**
- Package ID: `com.darkibrahim.app`
- Version: **1.0.0**
- Website: https://darkibrahim193-tech.github.io/

## Website update করলে app-এ নিজে নিজে update হবে কীভাবে?

App-টা তোমার **live website**-টাই খোলে। Website-এর লেখা, ছবি, section —
কিছুই APK-র ভিতরে আটকে রাখা হয়নি।

তাই GitHub-এ website update করলেই:

- নতুন লেখা, design, section, bug fix — সব app-এ দেখা যাবে।
- নতুন APK download বা install করা লাগবে না।
- সাথে সাথে দেখতে চাইলে app-এ পেজটা উপর থেকে টেনে (pull-to-refresh)
  ছেড়ে দিলেই সবচেয়ে নতুন version আসবে।
- App অনেকক্ষণ (৩০ মিনিটের বেশি) বন্ধ থাকলে আবার খুললে একবার নিজে
  refresh হবে। পড়ার মাঝখানে কখনো reload হবে না।

**নতুন APK লাগবে শুধু তখন**, যখন app icon, splash screen, permission
বা native Android code বদলাবে।

## Phone দিয়ে GitHub-এ upload করে APK বানানো

1. GitHub-এ নতুন একটা repository খোলো, নাম দাও যেমন `dark-ibrahim-app`।
2. এই ZIP-টা phone-এ extract করো।
3. Browser-এ github.com খুলে (Desktop site mode চালু করলে সুবিধা হবে)
   repo-তে যাও → **Add file → Upload files** → extract করা সব ফাইল ও
   folder select করে upload করো → **Commit changes**।
   (`node_modules` folder থাকলে সেটা upload কোরো না।)
4. উপরের **Actions** tab-এ যাও। GitHub জিজ্ঞেস করলে workflow enable করো।
5. **Build Android APK (Debug)** → **Run workflow** চাপো।
6. সবুজ tick আসা পর্যন্ত অপেক্ষা করো (কয়েক মিনিট লাগতে পারে)।
7. শেষ হওয়া run-টা খুলে নিচ থেকে **DARK-IBRAHIM-v1.0.0-debug-apk**
   artifact download করো।
8. Download করা ZIP extract করে `DARK-IBRAHIM-v1.0.0-debug.apk`
   install করো। Android "unknown app install" অনুমতি চাইলে এই
   install-এর জন্য allow করে দাও।

Website-এর GitHub Pages যেমন আছে তেমনই থাকবে, বদলানোর দরকার নেই।

## Website-এ PWA যোগ করা (একবার, ইচ্ছা হলে)

1. `website-pwa/` folder-এর ভিতরের সবকিছু **website repository-র
   root-এ** copy করো (`icons/` folderসহ)।
2. `website-pwa/HEAD-SNIPPET.html`-এর লাইনগুলো website-এর
   `index.html`-এর `<head>`-এর ভিতরে বসাও।
3. Commit করো। Website-এর কোনো section, লেখা বা feature বদলাবে না।
   এরপর visitor-রা website-টাকে app-এর মতো install করতে পারবে,
   আর internet না থাকলেও offline page দেখাবে।

## Offline-এ কী হবে?

- Internet না থাকলে ফাঁকা সাদা screen আসবে না — logoসহ সুন্দর offline
  page আসবে, **Retry Connection** button থাকবে।
- Internet ফিরে এলেই app নিজে নিজে website-এ ফিরে যাবে।
- আগে খোলা পেজ cache থেকে খুলতে পারে, কিন্তু নতুন content-এর জন্য
  internet লাগবেই। প্রথমবার app খুলতেও internet লাগবে।
- PDF guide ইচ্ছা করেই cache করা হয় না।

## Signed release APK (ইচ্ছা হলে)

Debug APK নিজের ব্যবহার আর share করার জন্য ঠিক আছে। স্থায়ী signature
চাইলে:

1. Keystore ফাইল বানাতে হয় (JDK আছে এমন computer লাগবে) — এই ফাইল আর
   password খুব যত্নে রাখতে হবে, হারালে একই app আর update করা যাবে না।
2. GitHub repo-র Settings → Secrets and variables → Actions-এ
   `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`
   যোগ করতে হয়।
3. Actions → **Build Signed Release APK** → Run workflow।

Keystore বা password কখনো GitHub-এ সরাসরি upload কোরো না।

## সতর্কতা

- Debug APK থেকে release APK-তে গেলে আগে পুরনোটা uninstall করতে হবে,
  কারণ signature আলাদা।
- GitHub/Telegram-এর link app-এর ভিতরে খুলবে না — phone-এর browser-এ
  খুলবে, এটাই নিরাপদ নিয়ম।
