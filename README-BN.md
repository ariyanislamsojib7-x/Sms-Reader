# ARIYANTOPUP SMS Reader (Android source)

## বর্তমান MVP
- Android অ্যাপের ARIYANTOPUP ব্র্যান্ডেড ড্যাশবোর্ড
- ব্যবহারকারীর অনুমতি নিয়ে নতুন incoming SMS গ্রহণ
- কেবল bKash/Nagad শব্দযুক্ত SMS লোকালি History-তে রাখা
- সম্ভাব্য Amount ও TrxID বের করার প্রাথমিক pattern matching
- সর্বোচ্চ ২০০টি ম্যাচড/রিভিউ SMS ফোনে রাখা
- কোনো SMS বা ব্যক্তিগত মেসেজ সার্ভারে আপলোড হয় না

## গুরুত্বপূর্ণ সীমাবদ্ধতা
এই ZIP-এ Android Studio source project আছে; তৈরি করা signed APK নয়। Build করতে Android Studio-তে project খুলে Gradle Sync করে Build > Build APK(s) ব্যবহার করুন।

ওয়েবসাইটের বর্তমান API-তে SMS ingestion endpoint নেই। বিদ্যমান `/api/customer/deposits` গ্রাহকের নিজের লগইন টোকেন, amount, method ও trxId চায়; এটি SMS reader-এর merchant-side যাচাই API নয়। তাই এই MVP কোনো SMS-কে অর্ডার/ওয়ালেট পেমেন্ট হিসেবে auto-approve করে না এবং ওয়েবসাইটে SMS পাঠায় না। পরের ধাপে নিরাপদ Admin-authenticated endpoint, duplicate protection এবং server-side payment verification যোগ করতে হবে।

## Permission
অ্যাপ শুধু `RECEIVE_SMS` permission চায়। অনুমতি না দিলে SMS capture হবে না। এটি Play Store-এ প্রকাশের আগে Google Play SMS permission policy যাচাই করতে হবে; প্রয়োজনে sideload/private distribution বিবেচনা করুন।

## Test
1. নিজের পরীক্ষামূলক ডিভাইসে অ্যাপ ইনস্টল করুন।
2. SMS detection চালু করতে permission দিন।
3. নিজের অনুমোদিত test sender থেকে bKash/Nagad-এর sample/test notification এলে History-তে দেখুন।
4. ভুলভাবে Amount/TrxID ধরলে parser pattern সংশোধন করুন।

কোনো OTP, PIN, password বা unrelated SMS অ্যাপের মাধ্যমে শেয়ার করবেন না।

## ফোন থেকে GitHub Actions দিয়ে APK Build
1. এই ZIP Extract করুন।
2. GitHub-এ নতুন repository তৈরি করুন (যেমন `ARIYANTOPUP-SMS-Reader`)।
3. ZIP-এর ভেতরের `ARIYANTOPUP-SMS-Reader` ফোল্ডারের সব ফাইল ও `.github` ফোল্ডার repository-র root-এ upload করুন। খেয়াল রাখুন `.github/workflows/android.yml` যেন ঠিক ওই path-এ থাকে।
4. সব ফাইল `main` branch-এ commit করুন।
5. GitHub repository > Actions খুলুন। `Build ARIYANTOPUP SMS Reader APK` workflow চলবে।
6. সফল হলে workflow run খুলে নিচের Artifacts থেকে `ARIYANTOPUP-SMS-Reader-debug-apk` ডাউনলোড করুন।
