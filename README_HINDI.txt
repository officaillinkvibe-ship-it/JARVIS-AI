JARVIS AI — अपडेटेड Android सोर्स प्रोजेक्ट

इस ZIP में Android Studio / GitHub Actions के लिए source code है; तैयार APK नहीं।

इस संस्करण में:
- नया dark/light professional dashboard और assistant orb
- हिंदी और English voice recognition
- टेक्स्ट कमांड
- YouTube, Chrome, WhatsApp, Instagram, Camera और Settings खोलना
- Google Search
- समय बताना
- Alarm ऐप में समय भरना
- कॉल के लिए फोन dialer खोलना (कॉल उपयोगकर्ता खुद confirm करेगा)
- SMS ऐप खोलना (संदेश उपयोगकर्ता खुद जाँचकर भेजेगा)
- Settings में भाषा और theme बदलना

सुरक्षा और सीमाएँ:
- Microphone केवल माइक बटन दबाने पर उपयोग होता है।
- यह संस्करण ऐप बंद होने पर लगातार wake-word सुनने का दावा नहीं करता। Android में background microphone के लिए अलग foreground service, persistent notification, Android-version-specific restrictions और उपयोगकर्ता की स्पष्ट अनुमति आवश्यक है।
- कॉल और SMS अपने-आप नहीं भेजे जाते; Android dialer / messaging app में उपयोगकर्ता की पुष्टि जरूरी है।
- सभी installed apps को नाम से खोलने की universal सुविधा अभी नहीं है; फिलहाल लोकप्रिय ऐप और मुख्य system actions शामिल हैं।
- फोन में उपलब्ध speech recognition और Hindi TTS पर भाषा का व्यवहार निर्भर कर सकता है।

APK बनाने के लिए:
1. इस ZIP को extract करें।
2. GitHub repository में JARVIS-AI फ़ोल्डर के अंदर की सभी फाइलें upload करें।
3. GitHub Actions में Build JARVIS APK workflow चलाएँ।
4. Actions run के Artifacts से JARVIS-debug-APK डाउनलोड करें।
5. APK फोन में install करें और microphone permission दें।

Package: com.jarvis.assistant
Version: 1.0 (versionCode 1)
