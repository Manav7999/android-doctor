const TRANSLATIONS = {
  hinglish: {
    dir: 'ltr',
    navFeatures: 'Features',
    navFixFinder: 'Fix Finder',
    navInstall: 'Install',
    navDownload: 'Download APK',
    heroTitle: 'Apne Android phone ko <span class="accent">scan, protect &amp; fix</span> karo.',
    heroSub: 'Security Shield, Health Score gauge, deep junk cleaner, 165Hz speaker cleaner, APK bug detector, aur hardware tests. Free, offline, no root, zero ads.',
    heroDownload: 'Download APK (82 KB)',
    heroLink: 'Check your problem &rarr;',
    phoneHint: 'Tap tabs inside the phone to preview',
    featTitle: 'Core <span class="accent">features</span>',
    f1t: 'Security Shield', f1d: 'Dedicated radar scan for spyware patterns, hidden APKs, disguised files, aur accessibility risks.',
    f2t: 'Health Score Gauge', f2d: 'Animated circular score tracking RAM, storage, battery health, voltage, temp, aur uptime lag.',
    f3t: 'Deep Junk Cleaner', f3d: 'Temp files, logs, thumbnail cache, empty folders, aur leftover APKs safely clean karta hai.',
    f4t: '165Hz Speaker Cleaner', f4d: 'Acoustic pulse wave se speaker grill ki dust aur moisture clear hoti hai.',
    f5t: 'APK Doctor & Privacy', f5d: 'Corrupt APKs, ColorOS <code>LayerDrawable</code> crashes, aur sensitive permissions check karta hai.',
    f6t: 'Hardware & Network Suite', f6d: 'Touch ghost test, dead pixel cycle, torch toggle, Wi-Fi latency check, aur sensors report.',
    probHeading: 'Kya <span class="accent">problem</span> hai?',
    ptSpeaker: 'Speaker slow hai', ptHang: 'Phone hang / lag', ptApk: 'APK install error', ptStorage: 'Storage full',
    instHeading: '3 steps mein <span class="accent">ready</span>',
    s1t: 'Download', s1d: '<strong>AndroidDoctor.apk</strong> download karo.',
    s2t: 'Install', s2d: 'Unknown Sources allow karke install karo.',
    s3t: 'Scan', s3d: 'Open karo aur 1 tap Scan chalao.',
    problems: {
      speaker: { title: 'Speaker Cleaner (165Hz)', desc: 'Media volume check karta hai aur 165Hz pulse wave se speaker grill saaf karta hai.', steps: ['1. Tests Tab', '2. Speaker neeche rakho', '3. Tap Speaker Cleaner'] },
      hang: { title: 'Anti Hang & Lag Check', desc: 'RAM pressure, uptime aur animation scale check karke smooth fixes batata hai.', steps: ['1. Run Scan', '2. Animation 0.5x', '3. Manage bloat apps'] },
      apk: { title: 'APK Doctor', desc: 'Corrupt APKs aur ColorOS LayerDrawable crash turant detect karta hai.', steps: ['1. APKs Tab', '2. Status badge dekho', '3. Install ya Delete'] },
      storage: { title: 'Deep Junk Cleanup', desc: 'Temp files, logs, thumbnails, empty folders aur leftover APKs 1 tap mein clean karo.', steps: ['1. Scan Tab', '2. Tap Clean Junk', '3. Select Safe Junk ya +APKs'] }
    }
  },
  en: {
    dir: 'ltr',
    navFeatures: 'Features', navFixFinder: 'Fix Finder', navInstall: 'Install', navDownload: 'Download APK',
    heroTitle: 'Scan, protect &amp; <span class="accent">fix your Android</span> phone.',
    heroSub: 'Security Shield, Health Score gauge, deep junk cleaner, 165Hz speaker cleaner, APK bug detector, and hardware tests. Free, offline, no root, zero ads.',
    heroDownload: 'Download APK (82 KB)', heroLink: 'Check your problem &rarr;',
    phoneHint: 'Tap tabs inside the phone to preview',
    featTitle: 'Core <span class="accent">features</span>',
    f1t: 'Security Shield', f1d: 'Dedicated radar scan for spyware patterns, hidden APKs, disguised files, and accessibility risks.',
    f2t: 'Health Score Gauge', f2d: 'Animated circular score tracking RAM, storage, battery health, voltage, temp, and uptime lag.',
    f3t: 'Deep Junk Cleaner', f3d: 'Safely cleans temp files, logs, thumbnail cache, empty folders, and leftover APKs.',
    f4t: '165Hz Speaker Cleaner', f4d: 'Acoustic pulse wave helps clear dust and moisture from your speaker grill.',
    f5t: 'APK Doctor & Privacy', f5d: 'Flags corrupt APKs, ColorOS <code>LayerDrawable</code> crashes, and sensitive app permissions.',
    f6t: 'Hardware & Network Suite', f6d: 'Touch ghost test, dead pixel cycle, torch toggle, Wi-Fi latency check, and sensors report.',
    probHeading: 'What is your <span class="accent">problem</span>?',
    ptSpeaker: 'Speaker is quiet', ptHang: 'Phone is lagging', ptApk: 'APK install failed', ptStorage: 'Storage full',
    instHeading: 'Ready in <span class="accent">3 steps</span>',
    s1t: 'Download', s1d: 'Download <strong>AndroidDoctor.apk</strong> to your phone.',
    s2t: 'Install', s2d: 'Allow Unknown Sources and install the APK.',
    s3t: 'Scan', s3d: 'Open the app and tap Scan.',
    problems: {
      speaker: { title: 'Speaker Cleaner (165Hz)', desc: 'Checks media volume and plays a 165Hz pulse wave to clear dust and moisture.', steps: ['1. Tests Tab', '2. Place speaker down', '3. Tap Speaker Cleaner'] },
      hang: { title: 'Anti Hang & Lag Check', desc: 'Checks RAM pressure, uptime, and animation scale with quick fixes.', steps: ['1. Run Scan', '2. Set animation 0.5x', '3. Manage bloat apps'] },
      apk: { title: 'APK Doctor', desc: 'Detects corrupt APKs and older ColorOS LayerDrawable installer crashes.', steps: ['1. APKs Tab', '2. Check status badge', '3. Install or Delete'] },
      storage: { title: 'Deep Junk Cleanup', desc: 'Finds temp files, logs, thumbnails, empty folders, and leftover APKs safely.', steps: ['1. Scan Tab', '2. Tap Clean Junk', '3. Choose Safe Junk or +APKs'] }
    }
  },
  hi: {
    dir: 'ltr',
    navFeatures: 'फ़ीचर्स', navFixFinder: 'समाधान', navInstall: 'इंस्टॉल', navDownload: 'डाउनलोड APK',
    heroTitle: 'अपने Android फ़ोन को <span class="accent">स्कैन, क्लीन और ठीक</span> करें।',
    heroSub: 'हेल्थ स्कैन, 165Hz स्पीकर क्लीनर, APK बग डिटेक्टर और हार्डवेयर टेस्ट। बिल्कुल मुफ़्त, बिना रूट, बिना विज्ञापन।',
    heroDownload: 'डाउनलोड APK (82 KB)', heroLink: 'अपनी समस्या देखें &rarr;',
    phoneHint: 'प्रीव्यू के लिए फ़ोन के अंदर टैब दबाएँ',
    featTitle: 'मुख्य <span class="accent">फ़ीचर्स</span>',
    f1t: 'हेल्थ स्कोर', f1d: 'RAM, स्टोरेज, बैटरी तापमान और लैग एक ही स्कैन में।',
    f2t: '165Hz स्पीकर क्लीनर', f2d: 'पल्स वेव से स्पीकर की धूल और नमी साफ़ करता है।',
    f3t: 'APK डॉक्टर', f3d: 'ख़राब APK और ColorOS <code>LayerDrawable</code> बग पहचानता है।',
    f4t: 'ब्लोटवेयर फ़ाइंडर', f4d: 'बेकार ऐप्स खोजकर 1 टैप में मैनेज करें।',
    f5t: 'हार्डवेयर टेस्ट', f5d: 'वाइब्रेट, स्पीकर टोन, डेड पिक्सल और सेंसर रिपोर्ट।',
    f6t: 'बहुत हल्का', f6d: 'सिर्फ़ 82 KB। कोई विज्ञापन नहीं, कोई रूट नहीं।',
    probHeading: 'आपके फ़ोन में क्या <span class="accent">समस्या</span> है?',
    ptSpeaker: 'स्पीकर धीमा है', ptHang: 'फ़ोन हैंग / लैग', ptApk: 'APK इंस्टॉल नहीं होता', ptStorage: 'स्टोरेज फुल',
    instHeading: '3 आसान <span class="accent">स्टेप्स</span>',
    s1t: 'डाउनलोड', s1d: '<strong>AndroidDoctor.apk</strong> डाउनलोड करें।',
    s2t: 'इंस्टॉल', s2d: 'Unknown Sources चालू करके इंस्टॉल करें।',
    s3t: 'स्कैन', s3d: 'ऐप खोलें और 1 टैप स्कैन चलाएँ।',
    problems: {
      speaker: { title: 'स्पीकर क्लीनर (165Hz)', desc: 'मीडिया वॉल्यूम जाँचता है और 165Hz वेव से स्पीकर साफ़ करता है।', steps: ['1. Tests टैब', '2. स्पीकर नीचे रखें', '3. Speaker Cleaner दबाएँ'] },
      hang: { title: 'हैंग और लैग जाँच', desc: 'RAM, अपटाइम और एनिमेशन स्केल देखकर तेज़ उपाय बताता है।', steps: ['1. स्कैन चलाएँ', '2. एनिमेशन 0.5x', '3. ब्लोट ऐप्स हटाएँ'] },
      apk: { title: 'APK डॉक्टर', desc: 'ख़राब APK और ColorOS LayerDrawable क्रैश तुरंत पकड़ता है।', steps: ['1. APKs टैब', '2. स्टेटस बैज देखें', '3. इंस्टॉल या डिलीट'] },
      storage: { title: 'डीप जंक क्लीनअप', desc: 'टेम्प फ़ाइलें, लॉग, थंबनेल, खाली फ़ोल्डर और पुरानी APK साफ़ करें।', steps: ['1. Scan टैब', '2. Clean Junk दबाएँ', '3. Safe Junk चुनें'] }
    }
  },
  bn: {
    dir: 'ltr',
    navFeatures: 'ফিচার্স', navFixFinder: 'সমাধান', navInstall: 'ইনস্টল', navDownload: 'ডাউনলোড APK',
    heroTitle: 'আপনার Android ফোন <span class="accent">স্ক্যান, ক্লিন ও ঠিক</span> করুন।',
    heroSub: 'হেলথ স্ক্যান, 165Hz স্পিকার ক্লিনার, APK বাগ ডিটেক্টর ও হার্ডওয়্যার টেস্ট। ফ্রি, রুট ছাড়া, বিজ্ঞাপন মুক্ত।',
    heroDownload: 'ডাউনলোড APK (82 KB)', heroLink: 'সমস্যা দেখুন &rarr;',
    phoneHint: 'প্রিভিউ দেখতে ফোনের ভেতরে ট্যাব ক্লিক করুন',
    featTitle: 'মূল <span class="accent">ফিচার্স</span>',
    f1t: 'হেলথ স্কোর', f1d: 'এক স্ক্যানে RAM, স্টোরেজ, ব্যাটারি তাপ ও ল্যাগ দেখুন।',
    f2t: '165Hz স্পিকার ক্লিনার', f2d: 'পালস ওয়েভে স্পিকারের ধুলা ও জল পরিষ্কার করে।',
    f3t: 'APK ডক্টর', f3d: 'নষ্ট APK এবং ColorOS <code>LayerDrawable</code> বাগ ধরে।',
    f4t: 'ব্লোটওয়্যার ফাইন্ডার', f4d: 'অপ্রয়োজনীয় অ্যাপ ফিল্টার করে ম্যানেজ করুন।',
    f5t: 'হার্ডওয়্যার টেস্ট', f5d: 'ভাইব্রেট, স্পিকার, ডেড পিক্সেল ও সেন্সর রিপোর্ট।',
    f6t: 'অতি হালকা', f6d: 'মাত্র 82 KB। কোনো বিজ্ঞাপন নেই, রুট নেই।',
    probHeading: 'আপনার ফোনে কী <span class="accent">সমস্যা</span>?',
    ptSpeaker: 'স্পিকার ধীর', ptHang: 'ফোন হ্যাং / ল্যাগ', ptApk: 'APK ইনস্টল এরর', ptStorage: 'স্টোরেজ ফুল',
    instHeading: '৩টি সহজ <span class="accent">ধাপ</span>',
    s1t: 'ডাউনলোড', s1d: '<strong>AndroidDoctor.apk</strong> ডাউনলোড করুন।',
    s2t: 'ইনস্টল', s2d: 'Unknown Sources চালু করে ইনস্টল করুন।',
    s3t: 'স্ক্যান', s3d: 'অ্যাপ খুলে স্ক্যান চালান।',
    problems: {
      speaker: { title: 'স্পিকার ক্লিনার (165Hz)', desc: 'মিডিয়া ভলিউম দেখে ও 165Hz ওয়েভে স্পিকার পরিষ্কার করে।', steps: ['1. Tests ট্যাব', '2. স্পিকার নিচে রাখুন', '3. Speaker Cleaner ট্যাপ করুন'] },
      hang: { title: 'হ্যাং ও ল্যাগ চেক', desc: 'RAM, আপটাইম ও অ্যানিমেশন স্কেল পরীক্ষা করে।', steps: ['1. স্ক্যান চালান', '2. অ্যানিমেশন 0.5x', '3. অপ্রয়োজনীয় অ্যাপ বন্ধ করুন'] },
      apk: { title: 'APK ডক্টর', desc: 'নষ্ট APK ও ColorOS বাগ শনাক্ত করে।', steps: ['1. APKs ট্যাব', '2. স্ট্যাটাস দেখুন', '3. ইনস্টল বা ডিলিট'] },
      storage: { title: 'ডিপ জাঙ্ক ক্লিনআপ', desc: 'টেম্প ফাইল, লগ, খালি ফোল্ডার ও পুরোনো APK মুছুন।', steps: ['1. Scan ট্যাব', '2. Clean Junk ট্যাপ করুন', '3. Safe Junk বেছে নিন'] }
    }
  },
  ta: {
    dir: 'ltr',
    navFeatures: 'அம்சங்கள்', navFixFinder: 'தீர்வு', navInstall: 'நிறுவு', navDownload: 'பதிவிறக்கம் APK',
    heroTitle: 'உங்கள் Android போனை <span class="accent">ஸ்கேன், கிளீன் &amp; சரி</span> செய்யுங்கள்.',
    heroSub: 'ஹெல்த் ஸ்கேன், 165Hz ஸ்பீக்கர் கிளீனர், APK பிழை கண்டறிதல் மற்றும் ஹார்டுவேர் டெஸ்ட். இலவசம், ரூட் இல்லை, விளம்பரம் இல்லை.',
    heroDownload: 'பதிவிறக்கம் APK (82 KB)', heroLink: 'பிரச்சனையை காண்க &rarr;',
    phoneHint: 'மாதிரியை பார்க்க போனில் உள்ள டேப்களை தட்டவும்',
    featTitle: 'முக்கிய <span class="accent">அம்சங்கள்</span>',
    f1t: 'ஹெல்த் ஸ்கோர்', f1d: 'RAM, ஸ்டோரேஜ், பேட்டரி வெப்பம் ஒரே ஸ்கேனில்.',
    f2t: '165Hz ஸ்பீக்கர் கிளீனர்', f2d: 'ஸ்பீக்கரில் உள்ள தூசி மற்றும் ஈரத்தை நீக்க உதவுகிறது.',
    f3t: 'APK டாக்டர்', f3d: 'பழுதடைந்த APK மற்றும் ColorOS <code>LayerDrawable</code> பிழையை கண்டறிகிறது.',
    f4t: 'ப்ளோட்வேர் தேடல்', f4d: 'தேவையற்ற செயலிகளை 1 தட்டலில் நிர்வகிக்கலாம்.',
    f5t: 'ஹார்டுவேர் டெஸ்ட்', f5d: 'வைப்ரேட், ஸ்பீக்கர், டெட் பிக்சல் மற்றும் சென்சார் அறிக்கை.',
    f6t: 'மிக இலகுவானது', f6d: '82 KB மட்டுமே. விளம்பரம் இல்லை, ரூட் இல்லை.',
    probHeading: 'உங்கள் போனில் என்ன <span class="accent">பிரச்சனை</span>?',
    ptSpeaker: 'ஸ்பீக்கர் குறைவு', ptHang: 'போன் ஹேங் / லேக்', ptApk: 'APK பிழை', ptStorage: 'ஸ்டோரேஜ் நிரம்பியது',
    instHeading: '3 எளிய <span class="accent">படிகள்</span>',
    s1t: 'பதிவிறக்கம்', s1d: '<strong>AndroidDoctor.apk</strong> பதிவிறக்கவும்.',
    s2t: 'நிறுவு', s2d: 'Unknown Sources அனுமதித்து நிறுவவும்.',
    s3t: 'ஸ்கேன்', s3d: 'செயலியை திறந்து ஸ்கேன் செய்யவும்.',
    problems: {
      speaker: { title: 'ஸ்பீக்கர் கிளீனர் (165Hz)', desc: 'ஒலி அளவை சரிபார்த்து 165Hz அலையால் ஸ்பீக்கரை சுத்தம் செய்கிறது.', steps: ['1. Tests டேப்', '2. ஸ்பீக்கரை கீழே வைக்கவும்', '3. Speaker Cleaner தட்டவும்'] },
      hang: { title: 'லேக் சரிபார்ப்பு', desc: 'RAM மற்றும் அனிமேஷன் வேகத்தை சரிபார்க்கிறது.', steps: ['1. ஸ்கேன் இயக்கவும்', '2. அனிமேஷன் 0.5x', '3. தேவையற்ற ஆப்ஸ் நீக்கவும்'] },
      apk: { title: 'APK டாக்டர்', desc: 'பழுதடைந்த APK மற்றும் ColorOS பிழையை கண்டுபிடிக்கிறது.', steps: ['1. APKs டேப்', '2. நிலையை பார்க்கவும்', '3. நிறுவு அல்லது நீக்கு'] },
      storage: { title: 'ஜங்க் கிளீனப்', desc: 'டெம்ப் கோப்புகள், காலி கோப்புறைகள், பழைய APK நீக்குங்கள்.', steps: ['1. Scan டேப்', '2. Clean Junk தட்டவும்', '3. Safe Junk தேர்வு'] }
    }
  },
  te: {
    dir: 'ltr',
    navFeatures: 'ఫీచర్లు', navFixFinder: 'పరిష్కారం', navInstall: 'ఇన్‌స్టాల్', navDownload: 'డౌన్‌లోడ్ APK',
    heroTitle: 'మీ Android ఫోన్‌ను <span class="accent">స్కాన్, క్లీన్ &amp; ఫిక్స్</span> చేయండి.',
    heroSub: 'హెల్త్ స్కాన్, 165Hz స్పీకర్ క్లీనర్, APK బగ్ డిటెక్టర్ మరియు హార్డ్‌వేర్ టెస్ట్‌లు. ఉచితం, రూట్ లేదు, యాడ్స్ లేవు.',
    heroDownload: 'డౌన్‌లోడ్ APK (82 KB)', heroLink: 'మీ సమస్య చూడండి &rarr;',
    phoneHint: 'ప్రివ్యూ కోసం ఫోన్‌లోని ట్యాబ్‌లను నొక్కండి',
    featTitle: 'ప్రధాన <span class="accent">ఫీచర్లు</span>',
    f1t: 'హెల్త్ స్కోర్', f1d: 'RAM, స్టోరేజ్, బ్యాటరీ వేడి ఒకే స్కాన్‌లో.',
    f2t: '165Hz స్పీకర్ క్లీనర్', f2d: 'పల్స్ వేవ్‌తో స్పీకర్ దుమ్ము మరియు తేమ తొలగిస్తుంది.',
    f3t: 'APK డాక్టర్', f3d: 'చెడిన APK మరియు ColorOS <code>LayerDrawable</code> బగ్ గుర్తిస్తుంది.',
    f4t: 'బ్లోట్‌వేర్ ఫైండర్', f4d: 'అనవసర యాప్‌లను సులభంగా నిర్వహించండి.',
    f5t: 'హార్డ్‌వేర్ టెస్ట్‌లు', f5d: 'వైబ్రేట్, స్పీకర్, డెడ్ పిక్సెల్ మరియు సెన్సార్ రిపోర్ట్.',
    f6t: 'చాలా తేలికైంది', f6d: 'కేవలం 82 KB. యాడ్స్ లేవు, రూట్ లేదు.',
    probHeading: 'మీ ఫోన్‌లో ఏమి <span class="accent">సమస్య</span>?',
    ptSpeaker: 'స్పీకర్ తక్కువగా ఉంది', ptHang: 'ఫోన్ హ్యాంగ్ / ల్యాగ్', ptApk: 'APK ఇన్‌స్టాల్ ఎర్రర్', ptStorage: 'స్టోరేజ్ నిండింది',
    instHeading: '3 సులభ <span class="accent">దశలు</span>',
    s1t: 'డౌన్‌లోడ్', s1d: '<strong>AndroidDoctor.apk</strong> డౌన్‌లోడ్ చేయండి.',
    s2t: 'ఇన్‌స్టాల్', s2d: 'Unknown Sources అనుమతించి ఇన్‌స్టాల్ చేయండి.',
    s3t: 'స్కాన్', s3d: 'యాప్ తెరిచి స్కాన్ చేయండి.',
    problems: {
      speaker: { title: 'స్పీకర్ క్లీనర్ (165Hz)', desc: 'వాల్యూమ్ చెక్ చేసి 165Hz వేవ్‌తో స్పీకర్ శుభ్రం చేస్తుంది.', steps: ['1. Tests ట్యాబ్', '2. స్పీకర్ క్రిందికి ఉంచండి', '3. Speaker Cleaner నొక్కండి'] },
      hang: { title: 'ల్యాగ్ చెక్', desc: 'RAM మరియు యానిమేషన్ స్కేల్‌ను తనిఖీ చేస్తుంది.', steps: ['1. స్కాన్ రన్ చేయండి', '2. యానిమేషన్ 0.5x', '3. బ్లోట్ యాప్స్ తీసేయండి'] },
      apk: { title: 'APK డాక్టర్', desc: 'చెడిన APK మరియు ColorOS క్రాష్‌లను గుర్తిస్తుంది.', steps: ['1. APKs ట్యాబ్', '2. బ్యాడ్జ్ చూడండి', '3. ఇన్‌స్టాల్ లేదా డిలీట్'] },
      storage: { title: 'డీప్ జంక్ క్లీనప్', desc: 'టెంప్ ఫైల్స్, ఖాళీ ఫోల్డర్లు, పాత APKలు తొలగించండి.', steps: ['1. Scan ట్యాబ్', '2. Clean Junk నొక్కండి', '3. Safe Junk ఎంచుకోండి'] }
    }
  },
  mr: {
    dir: 'ltr',
    navFeatures: 'वैशिष्ट्ये', navFixFinder: 'उपाय', navInstall: 'इंस्टॉल', navDownload: 'डाउनलोड APK',
    heroTitle: 'तुमचा Android फोन <span class="accent">स्कॅन, क्लीन आणि दुरुस्त</span> करा.',
    heroSub: 'हेल्थ स्कॅन, 165Hz स्पीकर क्लीनर, APK बग डिटेक्टर आणि हार्डवेअर टेस्ट. मोफत, रूट नाही, जाहिराती नाहीत.',
    heroDownload: 'डाउनलोड APK (82 KB)', heroLink: 'तुमची समस्या पहा &rarr;',
    phoneHint: 'प्रीव्ह्यू साठी फोनमधील टॅब दाबा',
    featTitle: 'मुख्य <span class="accent">वैशिष्ट्ये</span>',
    f1t: 'हेल्थ स्कोअर', f1d: 'RAM, स्टोरेज, बॅटरी तापमान एकाच स्कॅनमध्ये.',
    f2t: '165Hz स्पीकर क्लीनर', f2d: 'पल्स वेव्हने स्पीकरमधील धूळ आणि ओलावा साफ करतो.',
    f3t: 'APK डॉक्टर', f3d: 'खराब APK आणि ColorOS <code>LayerDrawable</code> बग शोधतो.',
    f4t: 'ब्लोटवेअर फाइंडर', f4d: 'नको असलेले अ‍ॅप्स सहज मॅनेज करा.',
    f5t: 'हार्डवेअर टेस्ट', f5d: 'व्हायब्रेट, स्पीकर, डेड पिक्सेल आणि सेन्सर रिपोर्ट.',
    f6t: 'अतिशय हलके', f6d: 'फक्त 82 KB. जाहिराती नाहीत, रूट नाही.',
    probHeading: 'तुमच्या फोनमध्ये काय <span class="accent">समस्या</span> आहे?',
    ptSpeaker: 'स्पीकर कमी आवाज', ptHang: 'फोन हँग / लॅग', ptApk: 'APK इंस्टॉल एरर', ptStorage: 'स्टोरेज फुल',
    instHeading: '3 सोप्या <span class="accent">पायऱ्या</span>',
    s1t: 'डाउनलोड', s1d: '<strong>AndroidDoctor.apk</strong> डाउनलोड करा.',
    s2t: 'इंस्टॉल', s2d: 'Unknown Sources चालू करून इंस्टॉल करा.',
    s3t: 'स्कॅन', s3d: 'अ‍ॅप उघडा आणि स्कॅन करा.',
    problems: {
      speaker: { title: 'स्पीकर क्लीनर (165Hz)', desc: 'आवाज तपासून 165Hz वेव्हने स्पीकर स्वच्छ करतो.', steps: ['1. Tests टॅब', '2. स्पीकर खाली ठेवा', '3. Speaker Cleaner दाबा'] },
      hang: { title: 'हँग आणि लॅग तपासणी', desc: 'RAM, अपटाइम आणि अ‍ॅनिमेशन स्केल तपासतो.', steps: ['1. स्कॅन चालवा', '2. अ‍ॅनिमेशन 0.5x', '3. ब्लोट अ‍ॅप्स बंद करा'] },
      apk: { title: 'APK डॉक्टर', desc: 'खराब APK आणि ColorOS बग लगेच शोधतो.', steps: ['1. APKs टॅब', '2. स्टेटस पहा', '3. इंस्टॉल किंवा डिलीट'] },
      storage: { title: 'डीप जंक क्लीनअप', desc: 'टेम्प फाईल्स, रिकामे फोल्डर आणि जुने APK साफ करा.', steps: ['1. Scan टॅब', '2. Clean Junk दाबा', '3. Safe Junk निवडा'] }
    }
  },
  gu: {
    dir: 'ltr',
    navFeatures: 'ફીચર્સ', navFixFinder: 'ઉકેલ', navInstall: 'ઇન્સ્ટોલ', navDownload: 'ડાઉનલોડ APK',
    heroTitle: 'તમારો Android ફોન <span class="accent">સ્કેન, ક્લીન અને ઠીક</span> કરો.',
    heroSub: 'હેલ્થ સ્કેન, 165Hz સ્પીકર ક્લીનર, APK બગ ડિટેક્ટર અને હાર્ડવેર ટેસ્ટ. મફત, રૂટ નહીં, જાહેરાત નહીં.',
    heroDownload: 'ડાઉનલોડ APK (82 KB)', heroLink: 'તમારી સમસ્યા જુઓ &rarr;',
    phoneHint: 'પ્રીવ્યૂ માટે ફોનના ટેબ પર ટેપ કરો',
    featTitle: 'મુખ્ય <span class="accent">ફીચર્સ</span>',
    f1t: 'હેલ્થ સ્કોર', f1d: 'RAM, સ્ટોરેજ, બેટરી તાપમાન એક સ્કેનમાં.',
    f2t: '165Hz સ્પીકર ક્લીનર', f2d: 'પલ્સ વેવથી સ્પીકરની ધૂળ અને ભેજ સાફ કરે છે.',
    f3t: 'APK ડોક્ટર', f3d: 'ખરાબ APK અને ColorOS <code>LayerDrawable</code> બગ પકડે છે.',
    f4t: 'બ્લોટવેર ફાઇન્ડર', f4d: 'બિનજરૂરી એપ્સ 1 ટેપમાં મેનેજ કરો.',
    f5t: 'હાર્ડવેર ટેસ્ટ', f5d: 'વાઇબ્રેટ, સ્પીકર, ડેડ પિક્સલ અને સેન્સર રિપોર્ટ.',
    f6t: 'અતિ હળવું', f6d: 'ફક્ત 82 KB. કોઈ જાહેરાત નહીં.',
    probHeading: 'તમારા ફોનમાં શું <span class="accent">સમસ્યા</span> છે?',
    ptSpeaker: 'સ્પીકર ધીમું છે', ptHang: 'ફોન હેંગ / લેગ', ptApk: 'APK ઇન્સ્ટોલ એરર', ptStorage: 'સ્ટોરેજ ફુલ',
    instHeading: '3 સરળ <span class="accent">પગલાં</span>',
    s1t: 'ડાઉનલોડ', s1d: '<strong>AndroidDoctor.apk</strong> ડાઉનલોડ કરો.',
    s2t: 'ઇન્સ્ટોલ', s2d: 'Unknown Sources ચાલુ કરીને ઇન્સ્ટોલ કરો.',
    s3t: 'સ્કેન', s3d: 'એપ ખોલો અને સ્કેન ચલાવો.',
    problems: {
      speaker: { title: 'સ્પીકર ક્લીનર (165Hz)', desc: 'વોલ્યુમ ચેક કરીને 165Hz વેવથી સ્પીકર સાફ કરે છે.', steps: ['1. Tests ટેબ', '2. સ્પીકર નીચે રાખો', '3. Speaker Cleaner દબાવો'] },
      hang: { title: 'હેંગ અને લેગ ચેક', desc: 'RAM અને એનિમેશન સ્કેલ ચેક કરે છે.', steps: ['1. સ્કેન ચલાવો', '2. એનિમેશન 0.5x', '3. બ્લોટ એપ્સ હટાવો'] },
      apk: { title: 'APK ડોક્ટર', desc: 'ખરાબ APK અને ColorOS બગ શોધે છે.', steps: ['1. APKs ટેબ', '2. સ્ટેટસ જુઓ', '3. ઇન્સ્ટોલ અથવા ડિલીટ'] },
      storage: { title: 'ડીપ જંક ક્લીનઅપ', desc: 'ટેમ્પ ફાઇલો, ખાલી ફોલ્ડર અને જૂની APK સાફ કરો.', steps: ['1. Scan ટેબ', '2. Clean Junk દબાવો', '3. Safe Junk પસંદ કરો'] }
    }
  },
  pa: {
    dir: 'ltr',
    navFeatures: 'ਫੀਚਰ', navFixFinder: 'ਹੱਲ', navInstall: 'ਇੰਸਟਾਲ', navDownload: 'ਡਾਊਨਲੋਡ APK',
    heroTitle: 'ਆਪਣੇ Android ਫੋਨ ਨੂੰ <span class="accent">ਸਕੈਨ, ਕਲੀਨ ਤੇ ਠੀਕ</span> ਕਰੋ।',
    heroSub: 'ਹੈਲਥ ਸਕੈਨ, 165Hz ਸਪੀਕਰ ਕਲੀਨਰ, APK ਬੱਗ ਡਿਟੈਕਟਰ ਅਤੇ ਹਾਰਡਵੇਅਰ ਟੈਸਟ। ਮੁਫ਼ਤ, ਬਿਨਾਂ ਰੂਟ, ਬਿਨਾਂ ਇਸ਼ਤਿਹਾਰ।',
    heroDownload: 'ਡਾਊਨਲੋਡ APK (82 KB)', heroLink: 'ਆਪਣੀ ਸਮੱਸਿਆ ਵੇਖੋ &rarr;',
    phoneHint: 'ਪ੍ਰੀਵਿਊ ਲਈ ਫੋਨ ਦੇ ਟੈਬ ਦਬਾਓ',
    featTitle: 'ਮੁੱਖ <span class="accent">ਫੀਚਰ</span>',
    f1t: 'ਹੈਲਥ ਸਕੋਰ', f1d: 'RAM, ਸਟੋਰੇਜ, ਬੈਟਰੀ ਤਾਪਮਾਨ ਇੱਕ ਸਕੈਨ ਵਿੱਚ।',
    f2t: '165Hz ਸਪੀਕਰ ਕਲੀਨਰ', f2d: 'ਪਲਸ ਵੇਵ ਨਾਲ ਸਪੀਕਰ ਦੀ ਮਿੱਟੀ ਤੇ ਨਮੀ ਸਾਫ਼ ਕਰਦਾ ਹੈ।',
    f3t: 'APK ਡਾਕਟਰ', f3d: 'ਖਰਾਬ APK ਅਤੇ ColorOS <code>LayerDrawable</code> ਬੱਗ ਫੜਦਾ ਹੈ।',
    f4t: 'ਬਲੋਟਵੇਅਰ ਫਾਈਂਡਰ', f4d: 'ਵਾਧੂ ਐਪਾਂ 1 ਟੈਪ ਵਿੱਚ ਮੈਨੇਜ ਕਰੋ।',
    f5t: 'ਹਾਰਡਵੇਅਰ ਟੈਸਟ', f5d: 'ਵਾਈਬ੍ਰੇਟ, ਸਪੀਕਰ, ਡੈੱਡ ਪਿਕਸਲ ਤੇ ਸੈਂਸਰ ਰਿਪੋਰਟ।',
    f6t: 'ਬਹੁਤ ਹਲਕਾ', f6d: 'ਸਿਰਫ਼ 82 KB। ਕੋਈ ਇਸ਼ਤਿਹਾਰ ਨਹੀਂ।',
    probHeading: 'ਤੁਹਾਡੇ ਫੋਨ ਵਿੱਚ ਕੀ <span class="accent">ਸਮੱਸਿਆ</span> ਹੈ?',
    ptSpeaker: 'ਸਪੀਕਰ ਹੌਲੀ ਹੈ', ptHang: 'ਫੋਨ ਹੈਂਗ / ਲੈਗ', ptApk: 'APK ਇੰਸਟਾਲ ਐਰਰ', ptStorage: 'ਸਟੋਰੇਜ ਫੁੱਲ',
    instHeading: '3 ਆਸਾਨ <span class="accent">ਕਦਮ</span>',
    s1t: 'ਡਾਊਨਲੋਡ', s1d: '<strong>AndroidDoctor.apk</strong> ਡਾਊਨਲੋਡ ਕਰੋ।',
    s2t: 'ਇੰਸਟਾਲ', s2d: 'Unknown Sources ਚਾਲੂ ਕਰਕੇ ਇੰਸਟਾਲ ਕਰੋ।',
    s3t: 'ਸਕੈਨ', s3d: 'ਐਪ ਖੋਲ੍ਹੋ ਅਤੇ ਸਕੈਨ ਚਲਾਓ।',
    problems: {
      speaker: { title: 'ਸਪੀਕਰ ਕਲੀਨਰ (165Hz)', desc: 'ਵਾਲੀਅਮ ਚੈੱਕ ਕਰਕੇ 165Hz ਵੇਵ ਨਾਲ ਸਪੀਕਰ ਸਾਫ਼ ਕਰਦਾ ਹੈ।', steps: ['1. Tests ਟੈਬ', '2. ਸਪੀਕਰ ਹੇਠਾਂ ਰੱਖੋ', '3. Speaker Cleaner ਦਬਾਓ'] },
      hang: { title: 'ਹੈਂਗ ਤੇ ਲੈਗ ਚੈੱਕ', desc: 'RAM ਅਤੇ ਐਨੀਮੇਸ਼ਨ ਸਕੇਲ ਚੈੱਕ ਕਰਦਾ ਹੈ।', steps: ['1. ਸਕੈਨ ਚਲਾਓ', '2. ਐਨੀਮੇਸ਼ਨ 0.5x', '3. ਵਾਧੂ ਐਪਾਂ ਹਟਾਓ'] },
      apk: { title: 'APK ਡਾਕਟਰ', desc: 'ਖਰਾਬ APK ਤੇ ColorOS ਬੱਗ ਲੱਭਦਾ ਹੈ।', steps: ['1. APKs ਟੈਬ', '2. ਸਟੇਟਸ ਵੇਖੋ', '3. ਇੰਸਟਾਲ ਜਾਂ ਡਿਲੀਟ'] },
      storage: { title: 'ਡੀਪ ਜੰਕ ਕਲੀਨਅਪ', desc: 'ਟੈਂਪ ਫਾਈਲਾਂ, ਖਾਲੀ ਫੋਲਡਰ ਤੇ ਪੁਰਾਣੇ APK ਸਾਫ਼ ਕਰੋ।', steps: ['1. Scan ਟੈਬ', '2. Clean Junk ਦਬਾਓ', '3. Safe Junk ਚੁਣੋ'] }
    }
  },
  es: {
    dir: 'ltr',
    navFeatures: 'Funciones', navFixFinder: 'Soluciones', navInstall: 'Instalar', navDownload: 'Descargar APK',
    heroTitle: 'Escanea, limpia y <span class="accent">repara tu Android</span>.',
    heroSub: 'Diagnóstico, limpiador de altavoz 165Hz, detector de errores APK y pruebas de hardware. Gratis, sin root, sin anuncios.',
    heroDownload: 'Descargar APK (82 KB)', heroLink: 'Buscar tu problema &rarr;',
    phoneHint: 'Toca las pestañas dentro del teléfono',
    featTitle: 'Funciones <span class="accent">principales</span>',
    f1t: 'Puntuación de salud', f1d: 'RAM, almacenamiento, batería y lag en un solo escaneo.',
    f2t: 'Limpiador 165Hz', f2d: 'Onda sonora para expulsar polvo y humedad del altavoz.',
    f3t: 'APK Doctor', f3d: 'Detecta APKs corruptos y el fallo <code>LayerDrawable</code> de ColorOS.',
    f4t: 'Bloatware', f4d: 'Filtra apps innecesarias y gestiónalas en un toque.',
    f5t: 'Pruebas hardware', f5d: 'Vibración, altavoz, píxeles muertos y sensores.',
    f6t: 'Ultra ligero', f6d: 'Solo 82 KB. Sin anuncios, sin root.',
    probHeading: '¿Cuál es tu <span class="accent">problema</span>?',
    ptSpeaker: 'Altavoz bajo', ptHang: 'Teléfono lento', ptApk: 'Error al instalar APK', ptStorage: 'Sin espacio',
    instHeading: 'Listo en <span class="accent">3 pasos</span>',
    s1t: 'Descargar', s1d: 'Descarga <strong>AndroidDoctor.apk</strong>.',
    s2t: 'Instalar', s2d: 'Permite orígenes desconocidos e instala.',
    s3t: 'Escanear', s3d: 'Abre la app y pulsa Scan.',
    problems: {
      speaker: { title: 'Limpiador de altavoz (165Hz)', desc: 'Revisa el volumen y reproduce una onda de 165Hz para limpiar el altavoz.', steps: ['1. Pestaña Tests', '2. Altavoz hacia abajo', '3. Pulsa Speaker Cleaner'] },
      hang: { title: 'Control de lag', desc: 'Revisa la RAM, tiempo encendido y animaciones.', steps: ['1. Ejecutar escaneo', '2. Animaciones 0.5x', '3. Gestionar bloatware'] },
      apk: { title: 'APK Doctor', desc: 'Detecta APKs corruptos y fallos de ColorOS.', steps: ['1. Pestaña APKs', '2. Ver estado', '3. Instalar o borrar'] },
      storage: { title: 'Limpieza profunda', desc: 'Elimina archivos temporales, carpetas vacías y APKs viejos.', steps: ['1. Pestaña Scan', '2. Clean Junk', '3. Elegir Safe Junk'] }
    }
  },
  fr: {
    dir: 'ltr',
    navFeatures: 'Fonctions', navFixFinder: 'Solutions', navInstall: 'Installer', navDownload: 'Télécharger APK',
    heroTitle: 'Analysez, nettoyez et <span class="accent">réparez votre Android</span>.',
    heroSub: 'Diagnostic, nettoyeur haut parleur 165Hz, vérificateur APK et tests matériel. Gratuit, sans root, sans pub.',
    heroDownload: 'Télécharger APK (82 KB)', heroLink: 'Voir votre problème &rarr;',
    phoneHint: 'Touchez les onglets dans le téléphone',
    featTitle: 'Fonctions <span class="accent">clés</span>',
    f1t: 'Score de santé', f1d: 'RAM, stockage, batterie et latence en un scan.',
    f2t: 'Nettoyeur 165Hz', f2d: 'Onde sonore pour chasser poussière et humidité.',
    f3t: 'APK Doctor', f3d: 'Détecte les APK corrompus et le bug <code>LayerDrawable</code>.',
    f4t: 'Bloatware', f4d: 'Filtrez et gérez les applis inutiles en un clic.',
    f5t: 'Tests matériel', f5d: 'Vibration, audio, pixels morts et capteurs.',
    f6t: 'Ultra léger', f6d: 'Seulement 82 KB. Sans pub, sans root.',
    probHeading: 'Quel est votre <span class="accent">problème</span> ?',
    ptSpeaker: 'Son faible', ptHang: 'Téléphone lent', ptApk: 'Erreur APK', ptStorage: 'Stockage plein',
    instHeading: 'Prêt en <span class="accent">3 étapes</span>',
    s1t: 'Télécharger', s1d: 'Téléchargez <strong>AndroidDoctor.apk</strong>.',
    s2t: 'Installer', s2d: 'Autorisez les sources inconnues et installez.',
    s3t: 'Scanner', s3d: 'Ouvrez l’app et lancez Scan.',
    problems: {
      speaker: { title: 'Nettoyeur haut parleur (165Hz)', desc: 'Vérifie le volume et joue une onde 165Hz.', steps: ['1. Onglet Tests', '2. Haut parleur vers le bas', '3. Lancer le nettoyage'] },
      hang: { title: 'Anti lag', desc: 'Vérifie la RAM et la vitesse d’animation.', steps: ['1. Scanner', '2. Animations 0.5x', '3. Gérer le bloatware'] },
      apk: { title: 'APK Doctor', desc: 'Détecte les APK invalides et le bug ColorOS.', steps: ['1. Onglet APKs', '2. Voir le badge', '3. Installer ou supprimer'] },
      storage: { title: 'Nettoyage profond', desc: 'Supprime fichiers temporaires, dossiers vides et vieux APK.', steps: ['1. Onglet Scan', '2. Clean Junk', '3. Safe Junk'] }
    }
  },
  de: {
    dir: 'ltr',
    navFeatures: 'Funktionen', navFixFinder: 'Hilfe', navInstall: 'Installieren', navDownload: 'APK laden',
    heroTitle: 'Scanne, reinige &amp; <span class="accent">repariere dein Android</span>.',
    heroSub: 'Systemcheck, 165Hz Lautsprecher Reiniger, APK Prüfer und Hardware Tests. Kostenlos, kein Root, keine Werbung.',
    heroDownload: 'APK laden (82 KB)', heroLink: 'Problem prüfen &rarr;',
    phoneHint: 'Tippe auf die Tabs im Telefon',
    featTitle: 'Haupt<span class="accent">funktionen</span>',
    f1t: 'Health Score', f1d: 'RAM, Speicher, Akku Temperatur und Laufzeit im Blick.',
    f2t: '165Hz Reiniger', f2d: 'Schallwelle hilft Staub und Wasser zu lösen.',
    f3t: 'APK Doctor', f3d: 'Erkennt defekte APKs und ColorOS <code>LayerDrawable</code> Fehler.',
    f4t: 'Bloatware Finder', f4d: 'Ungenutzte Apps filtern und verwalten.',
    f5t: 'Hardware Tests', f5d: 'Vibration, Ton, Pixelfehler Test und Sensoren.',
    f6t: 'Ultra leicht', f6d: 'Nur 82 KB. Keine Werbung, kein Root.',
    probHeading: 'Was ist dein <span class="accent">Problem</span>?',
    ptSpeaker: 'Lautsprecher leise', ptHang: 'Handy hängt', ptApk: 'APK Fehler', ptStorage: 'Speicher voll',
    instHeading: 'In <span class="accent">3 Schritten</span> bereit',
    s1t: 'Laden', s1d: '<strong>AndroidDoctor.apk</strong> herunterladen.',
    s2t: 'Installieren', s2d: 'Unbekannte Quellen erlauben und installieren.',
    s3t: 'Scannen', s3d: 'App öffnen und Scan starten.',
    problems: {
      speaker: { title: 'Lautsprecher Reiniger (165Hz)', desc: 'Prüft Lautstärke und startet eine 165Hz Reinigungswelle.', steps: ['1. Tab Tests', '2. Lautsprecher nach unten', '3. Cleaner starten'] },
      hang: { title: 'Lag Check', desc: 'Prüft RAM, Laufzeit und Animationsskala.', steps: ['1. Scan starten', '2. Animation 0.5x', '3. Bloatware prüfen'] },
      apk: { title: 'APK Doctor', desc: 'Findet defekte APKs und ColorOS Bugs.', steps: ['1. Tab APKs', '2. Status prüfen', '3. Installieren oder löschen'] },
      storage: { title: 'Tiefenreinigung', desc: 'Löscht Temp Dateien, leere Ordner und alte APKs.', steps: ['1. Tab Scan', '2. Clean Junk', '3. Safe Junk wählen'] }
    }
  },
  pt: {
    dir: 'ltr',
    navFeatures: 'Recursos', navFixFinder: 'Soluções', navInstall: 'Instalar', navDownload: 'Baixar APK',
    heroTitle: 'Escaneie, limpe e <span class="accent">corrija seu Android</span>.',
    heroSub: 'Diagnóstico, limpador de som 165Hz, verificador de APK e testes de hardware. Grátis, sem root, sem anúncios.',
    heroDownload: 'Baixar APK (82 KB)', heroLink: 'Ver seu problema &rarr;',
    phoneHint: 'Toque nas abas dentro do celular',
    featTitle: 'Recursos <span class="accent">principais</span>',
    f1t: 'Nota de saúde', f1d: 'RAM, armazenamento, bateria e lag em um toque.',
    f2t: 'Limpador 165Hz', f2d: 'Onda sonora para remover poeira e umidade.',
    f3t: 'APK Doctor', f3d: 'Detecta APKs corrompidos e bug <code>LayerDrawable</code>.',
    f4t: 'Bloatware', f4d: 'Filtre e gerencie apps desnecessários.',
    f5t: 'Testes hardware', f5d: 'Vibração, som, pixels mortos e sensores.',
    f6t: 'Ultra leve', f6d: 'Apenas 82 KB. Sem anúncios, sem root.',
    probHeading: 'Qual é o seu <span class="accent">problema</span>?',
    ptSpeaker: 'Som baixo', ptHang: 'Celular travando', ptApk: 'Erro APK', ptStorage: 'Memória cheia',
    instHeading: 'Pronto em <span class="accent">3 passos</span>',
    s1t: 'Baixar', s1d: 'Baixe <strong>AndroidDoctor.apk</strong>.',
    s2t: 'Instalar', s2d: 'Permita fontes desconhecidas e instale.',
    s3t: 'Escanear', s3d: 'Abra o app e toque em Scan.',
    problems: {
      speaker: { title: 'Limpador de som (165Hz)', desc: 'Verifica o volume e toca onda de 165Hz.', steps: ['1. Aba Tests', '2. Alto falante para baixo', '3. Iniciar limpador'] },
      hang: { title: 'Verificação de lag', desc: 'Checa RAM, tempo ligado e animações.', steps: ['1. Executar Scan', '2. Animação 0.5x', '3. Gerenciar bloatware'] },
      apk: { title: 'APK Doctor', desc: 'Identifica APKs inválidos e bugs ColorOS.', steps: ['1. Aba APKs', '2. Ver status', '3. Instalar ou excluir'] },
      storage: { title: 'Limpeza profunda', desc: 'Remove temporários, pastas vazias e APKs antigos.', steps: ['1. Aba Scan', '2. Clean Junk', '3. Safe Junk'] }
    }
  },
  ru: {
    dir: 'ltr',
    navFeatures: 'Функции', navFixFinder: 'Решения', navInstall: 'Установка', navDownload: 'Скачать APK',
    heroTitle: 'Сканируйте, чистите и <span class="accent">чините ваш Android</span>.',
    heroSub: 'Диагностика, очистка динамика 165Hz, проверка APK и тесты железа. Бесплатно, без root, без рекламы.',
    heroDownload: 'Скачать APK (82 KB)', heroLink: 'Найти решение &rarr;',
    phoneHint: 'Нажимайте вкладки внутри телефона',
    featTitle: 'Основные <span class="accent">функции</span>',
    f1t: 'Индекс здоровья', f1d: 'RAM, память, температура батареи и лаги за 1 скан.',
    f2t: 'Очистка 165Hz', f2d: 'Звуковая волна очищает динамик от пыли и влаги.',
    f3t: 'APK Доктор', f3d: 'Находит битые APK и баг <code>LayerDrawable</code> ColorOS.',
    f4t: 'Поиск bloatware', f4d: 'Фильтруйте и управляйте лишними приложениями.',
    f5t: 'Тесты железа', f5d: 'Вибро, динамик, битые пиксели и датчики.',
    f6t: 'Очень легкий', f6d: 'Всего 82 KB. Без рекламы и root.',
    probHeading: 'Какая у вас <span class="accent">проблема</span>?',
    ptSpeaker: 'Тихий динамик', ptHang: 'Телефон тормозит', ptApk: 'Ошибка APK', ptStorage: 'Нет памяти',
    instHeading: 'Готово за <span class="accent">3 шага</span>',
    s1t: 'Скачать', s1d: 'Скачайте <strong>AndroidDoctor.apk</strong>.',
    s2t: 'Установить', s2d: 'Разрешите установку и запустите.',
    s3t: 'Сканировать', s3d: 'Откройте приложение и нажмите Scan.',
    problems: {
      speaker: { title: 'Очистка динамика (165Hz)', desc: 'Проверяет громкость и запускает волну 165Hz.', steps: ['1. Вкладка Tests', '2. Динамиком вниз', '3. Запустить очистку'] },
      hang: { title: 'Проверка лагов', desc: 'Проверяет RAM, аптайм и скорость анимаций.', steps: ['1. Запустить Scan', '2. Анимации 0.5x', '3. Убрать лишние приложения'] },
      apk: { title: 'APK Доктор', desc: 'Выявляет битые APK и ошибки ColorOS.', steps: ['1. Вкладка APKs', '2. Статус', '3. Установить или удалить'] },
      storage: { title: 'Глубокая очистка', desc: 'Удаляет temp файлы, пустые папки и старые APK.', steps: ['1. Вкладка Scan', '2. Clean Junk', '3. Safe Junk'] }
    }
  },
  ar: {
    dir: 'rtl',
    navFeatures: 'المميزات', navFixFinder: 'الحلول', navInstall: 'التثبيت', navDownload: 'تحميل APK',
    heroTitle: 'افحص ونظّف و<span class="accent">أصلح هاتف Android</span>.',
    heroSub: 'فحص شامل، منظف السماعة 165Hz، فاحص ملفات APK، واختبارات العتاد. مجاني، بدون روت، بدون إعلانات.',
    heroDownload: 'تحميل APK (82 KB)', heroLink: 'اختر مشكلتك &rarr;',
    phoneHint: 'اضغط على التبويبات داخل الهاتف للتجربة',
    featTitle: 'المميزات <span class="accent">الأساسية</span>',
    f1t: 'مؤشر الصحة', f1d: 'الذاكرة، التخزين، حرارة البطارية والتهنيج في فحص واحد.',
    f2t: 'منظف السماعة 165Hz', f2d: 'موجة صوتية لإخراج الغبار والرطوبة من السماعة.',
    f3t: 'طبيب APK', f3d: 'يكشف الملفات التالفة ومشكلة <code>LayerDrawable</code>.',
    f4t: 'التطبيقات الزائدة', f4d: 'تصفية التطبيقات غير المستخدمة وإدارتها بلمسة واحدة.',
    f5t: 'اختبارات العتاد', f5d: 'الاهتزاز، الصوت، فحص الشاشة وتقرير الحساسات.',
    f6t: 'خفيف جداً', f6d: '53 كيلوبايت فقط. بدون إعلانات أو روت.',
    probHeading: 'ما هي <span class="accent">مشكلتك</span>؟',
    ptSpeaker: 'صوت السماعة ضعيف', ptHang: 'الهاتف يعلق', ptApk: 'فشل تثبيت APK', ptStorage: 'التخزين ممتلئ',
    instHeading: 'جاهز في <span class="accent">3 خطوات</span>',
    s1t: 'تحميل', s1d: 'حمّل ملف <strong>AndroidDoctor.apk</strong>.',
    s2t: 'تثبيت', s2d: 'اسمح بالتثبيت من مصادر غير معروفة.',
    s3t: 'فحص', s3d: 'افتح التطبيق واضغط Scan.',
    problems: {
      speaker: { title: 'منظف السماعة (165Hz)', desc: 'يفحص مستوى الصوت ويشغل موجة 165Hz لتنظيف السماعة.', steps: ['1. تبويب Tests', '2. اجعل السماعة للأسفل', '3. اضغط Speaker Cleaner'] },
      hang: { title: 'فحص التهنيج', desc: 'يفحص الذاكرة ومدة التشغيل والرسوم المتحركة.', steps: ['1. تشغيل الفحص', '2. الرسوم 0.5x', '3. إدارة التطبيقات'] },
      apk: { title: 'طبيب APK', desc: 'يكشف الملفات التالفة ومشاكل ColorOS.', steps: ['1. تبويب APKs', '2. تحقق من الحالة', '3. تثبيت أو حذف'] },
      storage: { title: 'تنظيف عميق', desc: 'يحذف الملفات المؤقتة والمجلدات الفارغة وملفات APK القديمة.', steps: ['1. تبويب Scan', '2. Clean Junk', '3. اختر Safe Junk'] }
    }
  },
  ja: {
    dir: 'ltr',
    navFeatures: '機能', navFixFinder: '解決方法', navInstall: 'インストール', navDownload: 'APK ダウンロード',
    heroTitle: 'Androidを<span class="accent">スキャン・清掃・修復</span>。',
    heroSub: '診断、165Hzスピーカー清掃、APKチェック、ハードウェアテスト。無料、root不要、広告なし。',
    heroDownload: 'APK ダウンロード (82 KB)', heroLink: '問題を確認 &rarr;',
    phoneHint: 'スマホ内のタブをタップして体験',
    featTitle: '主な<span class="accent">機能</span>',
    f1t: 'ヘルススコア', f1d: 'RAM、容量、バッテリー温度、ラグをまとめて確認。',
    f2t: '165Hz清掃', f2d: '低周波パルスでスピーカーのホコリや水分を排出。',
    f3t: 'APKドクター', f3d: '破損APKやColorOSの<code>LayerDrawable</code>不具合を検出。',
    f4t: '不要アプリ検出', f4d: '未使用アプリを絞り込んで簡単管理。',
    f5t: 'ハードウェア検査', f5d: 'バイブ、音、ドット抜け、センサー情報を確認。',
    f6t: '超軽量', f6d: 'わずか82 KB。広告なし、root不要。',
    probHeading: 'お困りの<span class="accent">症状</span>は？',
    ptSpeaker: '音が小さい', ptHang: '動作が重い', ptApk: 'APKが入らない', ptStorage: '容量不足',
    instHeading: '<span class="accent">3ステップ</span>で完了',
    s1t: 'ダウンロード', s1d: '<strong>AndroidDoctor.apk</strong>を取得。',
    s2t: 'インストール', s2d: '提供元不明アプリを許可して導入。',
    s3t: 'スキャン', s3d: 'アプリを開いてScanをタップ。',
    problems: {
      speaker: { title: 'スピーカー清掃 (165Hz)', desc: '音量を確認し165Hz波でスピーカーを清掃します。', steps: ['1. Testsタブ', '2. スピーカーを下向きに', '3. 清掃を開始'] },
      hang: { title: 'ラグ診断', desc: 'RAM、稼働時間、アニメーション倍率を確認します。', steps: ['1. Scan実行', '2. アニメーション0.5x', '3. 不要アプリ管理'] },
      apk: { title: 'APKドクター', desc: '破損APKやColorOSの不具合を検出します。', steps: ['1. APKsタブ', '2. ステータス確認', '3. 導入または削除'] },
      storage: { title: 'ジャンク清掃', desc: '一時ファイル、空フォルダ、古いAPKを削除します。', steps: ['1. Scanタブ', '2. Clean Junk', '3. Safe Junkを選択'] }
    }
  }
};

window.currentLang = 'hinglish';

window.applyLanguage = function (code) {
  const t = TRANSLATIONS[code] || TRANSLATIONS.hinglish;
  window.currentLang = TRANSLATIONS[code] ? code : 'hinglish';
  document.documentElement.lang = window.currentLang === 'hinglish' ? 'en' : window.currentLang;
  document.documentElement.dir = t.dir || 'ltr';

  document.querySelectorAll('[data-i18n]').forEach(el => {
    const key = el.dataset.i18n;
    if (t[key] !== undefined) {
      el.innerHTML = t[key];
    }
  });

  if (window.updateProblemView) {
    window.updateProblemView(window.activeProblemKey || 'speaker');
  }

  const sel = document.getElementById('langSelect');
  if (sel && sel.value !== window.currentLang) {
    sel.value = window.currentLang;
  }
  try {
    localStorage.setItem('ad_lang', window.currentLang);
  } catch (e) {}
};

window.getActiveProblems = function () {
  const t = TRANSLATIONS[window.currentLang] || TRANSLATIONS.hinglish;
  return t.problems;
};
