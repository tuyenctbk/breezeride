import os
import csv

# 60 Languages Store Listing Metadata dictionary
languages_data = [
    {
        "locale": "en",
        "lang_name": "English",
        "app_name": "BreezeRide",
        "short_desc": "Your smart bike assistant for safe, healthy, and eco-friendly rides.",
        "full_desc": "BreezeRide is your ultimate health, safety, and commute companion for bicycling. Whether you are daily commuting, training, or cruising on trails, BreezeRide integrates advanced telemetry with tactical assistance.\n\nKey Features:\n- Active Pacing & HUD: Real-time speed, telemetry, cadence, and optimal pace coaching.\n- Safe SOS Contact Detection: Intelligent crash and emergency safety monitoring with rapid SOS guardian notification.\n- Comprehensive Bike Maintenance Tracking: Log ride hours and get warning alerts when components like chains, tires, or oil exceed mileage thresholds.\n- Eco & Carbon Tracker: Measure your green footprint, calories burned, and carbon emission savings.\n- Offline Map Regions: Download routes and keep exploring even when network coverage is lost.\n\nRide smarter, stay safe, and save the planet with BreezeRide!"
    },
    {
        "locale": "es",
        "lang_name": "Spanish",
        "app_name": "BreezeRide",
        "short_desc": "Tu asistente de ciclismo inteligente para viajes seguros y ecológicos.",
        "full_desc": "BreezeRide es tu compañero definitivo de salud, seguridad y transporte para el ciclismo. Ya sea que viajes a diario, entrenes o explores rutas, BreezeRide integra telemetría avanzada con asistencia táctica.\n\nCaracterísticas principales:\n- Ritmo activo y HUD: Velocidad en tiempo real, telemetría y entrenamiento de ritmo.\n- Detección de SOS: Monitoreo inteligente de accidentes con alertas rápidas a contactos de emergency.\n- Seguimiento de mantenimiento: Alertas cuando componentes como la cadena o neumáticos superan los límites.\n- Ahorro de CO2 y ecología: Mide tu huella ecológica y calorías quemadas.\n- Mapas sin conexión: Descarga rutas y sigue explorando sin cobertura.\n\n¡Viaja más inteligente y seguro con BreezeRide!"
    },
    {
        "locale": "fr",
        "lang_name": "French",
        "app_name": "BreezeRide",
        "short_desc": "Votre assistant vélo intelligent pour des trajets sûrs et écologiques.",
        "full_desc": "BreezeRide est votre compagnon ultime de santé, sécurité et transport pour le cyclisme. Que vous fassiez du vélotaf, de l'entraînement ou des balades, BreezeRide intègre une télémétrie avancée.\n\nFonctionnalités clés :\n- Rythme actif et HUD : Vitesse en temps réel et coaching de rythme.\n- Détection d'urgence SOS : Surveillance intelligente des chutes avec alertes de sécurité.\n- Suivi de l'entretien : Alertes d'usure des pneus et de la chaîne selon le kilométrage.\n- Éco et carbone : Mesurez vos économies de CO2 et calories brûlées.\n- Cartes hors ligne : Téléchargez des itinéraires pour explorer sans réseau.\n\nRoulez plus intelligemment avec BreezeRide !"
    },
    {
        "locale": "de",
        "lang_name": "German",
        "app_name": "BreezeRide",
        "short_desc": "Ihr smarter Fahrrad-Assistent für sichere und umweltfreundliche Fahrten.",
        "full_desc": "BreezeRide ist Ihr ultimativer Begleiter für Gesundheit, Sicherheit und Pendeln auf dem Fahrrad. Ob tägliches Pendeln, Training oder Ausflüge, BreezeRide kombiniert fortschrittliche Telemetrie mit praktischer Unterstützung.\n\nHauptfunktionen:\n- Aktives Pacing & HUD: Echtzeit-Geschwindigkeit und Trittfrequenz-Coaching.\n- SOS-Erkennung: Intelligente Sturzerkennung und schnelle Benachrichtigungen.\n- Wartungsverfolgung: Warnungen, wenn Kette, Reifen oder Öl Grenzwerte überschreiten.\n- Öko & CO2-Tracker: Messen Sie CO2-Einsparungen und verbrannte Kalorien.\n- Offline-Karten: Routen herunterladen und ohne Netz weiterfahren.\n\nFahren Sie intelligenter mit BreezeRide!"
    },
    {
        "locale": "it",
        "lang_name": "Italian",
        "app_name": "BreezeRide",
        "short_desc": "Il tuo assistente smart per pedalate sicure ed ecologiche.",
        "full_desc": "BreezeRide è il tuo compagno ideale di salute, sicurezza e mobilità in bicicletta. Che tu sia un pendolare, ti stia allenando o stia esplorando sentieri, BreezeRide integra telemetria e assistenza avanzata.\n\nCaratteristiche principali:\n- Ritmo active e HUD: Velocità in tempo reale, telemetria e coaching del ritmo.\n- Rilevamento SOS: Monitoraggio degli incidenti con avvisi rapidi ai contatti.\n- Monitoraggio manutenzione: Avvisi quando catena, pneumatici o olio superano le soglie.\n- Eco & CO2: Misura la tua impronta ecologica e le calorie bruciate.\n- Mappe offline: Scarica i percorsi e naviga senza connessione.\n\nPedala in modo più intelligente con BreezeRide!"
    },
    {
        "locale": "pt",
        "lang_name": "Portuguese",
        "app_name": "BreezeRide",
        "short_desc": "Seu assistente inteligente para pedaladas seguras e ecológicas.",
        "full_desc": "O BreezeRide é o seu companheiro definitivo de saúde, segurança e transporte para ciclismo. Seja no trajeto diário, treinos ou lazer, o BreezeRide integra telemetria avançada.\n\nRecursos Principais:\n- Ritmo Ativo e HUD: Velocidade em tempo real, telemetria e treino de ritmo.\n- Detecção de SOS: Monitoramento inteligente de acidentes com alertas rápidos.\n- Controle de Manutenção: Alertas quando componentes superam o limite de quilometragem.\n- Eco & Carbono: Meça sua pegada verde e calorias queimadas.\n- Mapas Offline: Baixe rotas e continue explorando mesmo sem rede.\n\nPedale com mais inteligência e segurança com o BreezeRide!"
    },
    {
        "locale": "ru",
        "lang_name": "Russian",
        "app_name": "BreezeRide",
        "short_desc": "Умный велопомощник для безопасных и экологичных поездок.",
        "full_desc": "BreezeRide — ваш идеальный спутник для здоровья, безопасности и поездок на велосипеде. Будь то ежедневные поездки на работу, тренировки или прогулки, BreezeRide сочетает в себе телеметрию и тактическую помощь.\n\nКлючевые особенности:\n- Активный темп и HUD: Скорость в реальном времени и коучинг темпа.\n- Обнаружение SOS: Интеллектуальный мониторинг аварий с отправкой SOS.\n- Контроль обслуживания: Оповещения, когда износ цепи или шин превышает лимиты.\n- Эко-трекер: Измеряйте экономию выбросов углерода и сожженные калории.\n- Офлайн-карты: Скачивайте маршруты и катайтесь без интернета.\n\nКатайтесь умнее с BreezeRide!"
    },
    {
        "locale": "zh-rCN",
        "lang_name": "Chinese Simplified",
        "app_name": "BreezeRide 骑行助手",
        "short_desc": "专为安全、健康和环保骑行打造的智能自行车助手。",
        "full_desc": "BreezeRide 是您骑行健康、安全和通勤的终极伴侣。无论是日常通勤、专业训练还是林道骑行，BreezeRide 都能将先进的遥测技术与实用辅助完美结合。\n\n核心功能：\n- 实时仪表盘与配速：实时显示速度、踏频以及最佳配速指导。\n- 安全 SOS 碰撞检测：智能坠车监控与紧急联系人快速通知。\n- 自行车维护追踪：骑行里程累计，在链条、轮胎等部件超期时发送警告。\n- 环保与减碳：记录您的绿色足迹、消耗的热量和二氧化碳减排量。\n- 离线地图区域：下载路线，在没有网络信号时继续骑行。\n\n让 BreezeRide 陪您更聪明、更安全地骑行，为地球节省碳排！"
    },
    {
        "locale": "zh-rTW",
        "lang_name": "Chinese Traditional",
        "app_name": "BreezeRide 騎行助手",
        "short_desc": "專為安全、健康和環保騎行打造的智慧自行車助手。",
        "full_desc": "BreezeRide 是您騎行健康、安全和通勤的終極伴侶。無論是日常通勤、專業訓練還是林道騎行，BreezeRide 都能將先進的遙測技術與實用輔助完美結合。\n\n核心功能：\n- 實時儀表盤與配速：實時顯示速度、踏頻以及最佳配速指導。\n- 安全 SOS 碰撞檢測：智慧墜車監控與緊急聯絡人快速通知。\n- 自行車維護追蹤：騎行里程累計，在鏈條、輪胎等部件超期時發送警告。\n- 環保與減碳：記錄您的綠色足跡、消耗的热量和二氧化碳減排量。\n- 離線地圖區域：下載路線，在沒有網路訊號時繼續騎行。\n\n讓 BreezeRide 陪您更聰明、更安全地騎行，為地球節省碳排！"
    },
    {
        "locale": "ja",
        "lang_name": "Japanese",
        "app_name": "BreezeRide 自転車",
        "short_desc": "安全、健康、エコなサイクリングのためのスマート自転車アシスタント。",
        "full_desc": "BreezeRideは、サイクリングの健康、安全、通勤をサポートする究極のパートナーです。毎日の通勤、トレーニング、ツーリングのいずれにおいても、BreezeRideは高度なテレメトリと実用的なアシストを統合します。\n\n主な機能：\n- アクティブペーシング＆HUD：リアルタイムの速度、ケイデンス、最適なペースコーチング。\n- 安全SOS検出：スマートな転倒検知と緊急連絡先への即時SOS通知。\n- 自転車メンテナンス追跡：走行距離をログに記録し、チェーンやタイヤの寿命警告を表示。\n- エコ＆CO2トラッカー：二酸化炭素削減量や消費カロリーを測定。\n- オフラインマップ：ルートをダウンロードして、圏外でも安心して探索。\n\nBreezeRideで、よりスマートに、より安全に走りましょう！"
    },
    {
        "locale": "ko",
        "lang_name": "Korean",
        "app_name": "BreezeRide 자전거",
        "short_desc": "안전하고 건강하며 친환경적인 라이딩을 위한 스마트 자전거 비서.",
        "full_desc": "BreezeRide는 자전거 라이딩을 위한 최고의 건강, 안전, 출퇴근 동반자입니다. 매일의 출퇴근, 운동, 여가 라이딩 모두에서 BreezeRide는 고성능 원격 측정과 완벽한 보조 기능을 제공합니다.\n\n주요 기능:\n- 액ティブ 페이싱 & HUD: 실시간 속도, 텔레메트리, 케이던스 및 최적 페이스 코칭.\n- 안전 SOS 탐지: 낙차 감지 및 비상 연락처 신속 SOS 발송.\n- 자전거 정비 추적: 체인, 타이어 등의 마모도를 누적 거리 기반으로 실시간 알림.\n- 에코 & 탄소 절감: 친환경 탄소 저감량 및 소모 칼로리 측정.\n- 오프라인 지도: 경로를 다운로드하여 네트워크가 연결되지 않는 곳에서도 지속 탐색.\n\nBreezeRide와 함께 더 스마트하고 안전하게 라이딩하세요!"
    },
    {
        "locale": "ar",
        "lang_name": "Arabic",
        "app_name": "BreezeRide مساعد الدراجة",
        "short_desc": "مساعد الدراجة الذكي لرحلات آمنة وصحية وصديقة للبيئة.",
        "full_desc": "BreezeRide هو رفيقك المثالي للصحة والسلامة والتنقل بالدراجة. سواء كنت تتنقل يوميًا أو تتدرب، فإن التطبيق يدمج القياس المتقدم عن بعد مع المساعدة التكتيكية.\n\nالميزات الرئيسية:\n- الوتيرة النشطة وHUD: السرعة في الوقت الفعلي وتدريب الوتيرة.\n- كشف SOS والأمان: مراقبة الحوادث الذكية وإرسال تنبيهات الطوارئ.\n- تتبع صيانة الدراجة: تنبيهات عند تجاوز مكونات مثل السلسلة والإطارات للمسافة المحددة.\n- متعقب الكربون والبيئة: قياس وفر الكربون والسعرات الحرارية المحروقة.\n- خرائط بدون اتصال: تنزيل المسارات والاستكشاف دون شبكة.\n\nقد دراجتك بذكاء وأمان أكبر مع BreezeRide!"
    },
    {
        "locale": "hi",
        "lang_name": "Hindi",
        "app_name": "BreezeRide बाइक",
        "short_desc": "सुरक्षित, स्वस्थ और पर्यावरण-अनुकूल सवारी के लिए स्मार्ट बाइक सहायक।",
        "full_desc": "BreezeRide साइकिल चलाने के लिए आपका अंतिम स्वास्थ्य, सुरक्षा और दैनिक यात्रा साथी है। चाहे आप दैनिक आवागमन कर रहे हों, प्रशिक्षण ले रहे हों या सवारी का आनंद ले रहे हों, BreezeRide उन्नत टेलीमेट्री को व्यावहारिक सहायता के साथ जोड़ता. \n\nमुख्य विशेषताएं:\n- सक्रिय गति और HUD: वास्तविक समय की गति, टेलीमेट्री और इष्टतम गति प्रशिक्षण।\n- सुरक्षित SOS आपातकालीन पहचान: स्मार्ट दुर्घटना निगरानी और त्वरित आपातकालीन अलर्ट।\n- बाइक रखरखाव ट्रैकिंग: चेन और टायर जैसे घटकों के जीवनकाल की निगरानी और चेतावनी।\n- इको और कार्बन ट्रैकर: कार्बन उत्सर्जन बचत और कैलोरी बर्न को ट्रैक करें।\n- ऑफलाइन मानचित्र: नेटवर्क न होने पर भी यात्रा जारी रखने के लिए रूट डाउनलोड करें।\n\nBreezeRide के साथ समझदारी से सवारी करें और सुरक्षित रहें!"
    },
    {
        "locale": "bn",
        "lang_name": "Bengali",
        "app_name": "BreezeRide বাইক সহকারী",
        "short_desc": "নিরাপদ, স্বাস্থ্যকর এবং পরিবেশ-বান্ধব রাইডের জন্য আপনার স্মার্ট বাইক সহকারী।",
        "full_desc": "BreezeRide হল সাইকেল চালানোর জন্য আপনার চূড়ান্ত স্বাস্থ্য, নিরাপত্তা এবং যাতায়াতের সঙ্গী। আপনি প্রতিদিন যাতায়াত করছেন, প্রশিক্ষণ নিচ্ছেন বা রাইড উপভোগ করছেন না কেন, BreezeRide ব্যবহারিক সহায়তার সাথে উন্নত টেলিমেট্রিকে একত্রিত করে।\n\nপ্রধান বৈশিষ্ট্য:\n- সক্রিয় গতি এবং HUD: রিয়েল-টাইม গতি, টেলিমেট্রি এবং গতি কোচিং।\n- নিরাপদ এসওএস সনাক্তকরণ: স্মার্ট দুর্ঘটনা পর্যবেক্ষণ এবং তাত্ক্ষণিক জরুরি সতর্কতা।\n- বাইক রক্ষণাবেক্ষণ ট্র্যাকিং: চেইন এবং টায়ার পরীক্ষা এবং মাইলেজ সতর্কতা।\n- ইকো এবং কার্বন ট্র্যাকার: কার্বন নিঃসরণ হ্রাস এবং ক্যালোরি ট্র্যাক করুন।\n- অফলাইন মানচিত্র: নেটওয়ার্ক ছাড়াই রাইড চালিয়ে যেতে রুট ডাউনলোড করুন।\n\nBreezeRide এর সাথে স্মার্ট এবং নিরাপদে রাইড করুন!"
    },
    {
        "locale": "pa",
        "lang_name": "Punjabi",
        "app_name": "BreezeRide ਬਾਈਕ ਸਹਾਇਕ",
        "short_desc": "ਸੁਰੱਖਿਅਤ, ਸਿਹਤਮੰਦ ਅਤੇ ਵਾਤਾਵਰਣ-ਅਨੁਕੂਲ ਸਵਾਰੀਆਂ ਲਈ ਤੁਹਾਡਾ ਸਮਾਰਟ ਬਾਈਕ ਸਹਾਇਕ।",
        "full_desc": "BreezeRide ਸਾਈਕਲ ਚਲਾਉਣ ਲਈ ਤੁਹਾਡਾ ਆਖਰੀ ਸਿਹਤ, ਸੁਰੱਖਿਆ ਅਤੇ ਰੋਜ਼ਾਨਾ ਯਾਤਰਾ ਦਾ ਸਾਥੀ ਹੈ। ਭਾਵੇਂ ਤੁਸੀਂ ਰੋਜ਼ਾਨਾ ਆਉਣ-ਜਾਣ ਕਰ ਰਹੇ ਹੋ, ਸਿਖлਾਈ ਲੈ ਰਹੇ ਹੋ ਜਾਂ ਸਵਾਰੀ ਦਾ ਆਨੰਦ ਲੈ ਰਹੇ ਹੋ, BreezeRide ਉੱਨत ਟੈਲੀਮੈਟਰੀ ਨੂੰ ਵਿਹਾਰਕ ਸਹਾਇਤਾ ਨਾਲ ਜੋੜਦਾ ਹੈ।\n\nਮੁੱਖ ਵਿਸ਼ੇशਤਾਵਾਂ:\n- ਸਰਗਰਮ ਗਤੀ ਅਤੇ HUD: ਰੀਅਲ-ਟਾਈਮ ਸਪੀਡ, ਟੈਲੀਮੈਟਰੀ ਅਤੇ ਸਰਵੋਤਮ ਸਪੀڈ ਕੋਚਿੰਗ।\n- ਸੁਰੱਖਿਅਤ SOS ਖੋਜ: ਸਮਾਰਟ ਦੁਰਘਟਨਾ ਨਿਗਰਾਨੀ ਅਤੇ ਤੁਰੰਤ ਐਮਰਜੈਂਸੀ ਚੇਤਾਵਨੀਆਂ।\n- ਬਾਈਕ ਰੱਖ-ਰਖाਅ ਟ੍ਰੈਕਿੰਗ: ਚੇਨ, ਟਾਇਰ ਆਦਿ ਦੀ ਵਰਤੋਂ ਸੀਮਾ ਚੇਤਾਵਨੀ।\n- ਈਕੋ ਅਤੇ ਕਾਰਬਨ ਟਰੈਕਰ: ਕਾਰਬਨ ਬਚਤ ਅਤੇ ਕੈਲੋਰੀਆਂ ਨੂੰ ਟਰੈਕ ਕਰੋ।\n- ਔਫਲਾਈਨ ਨਕਸ਼ੇ: ਨੈੱਟਵਰਕ ਤੋਂ ਬਿਨਾਂ ਵੀ ਸਵਾਰੀ ਜਾਰੀ ਰੱਖਣ ਲਈ ਰੂਟ ਡਾਊਨਲੋд ਕਰੋ।\n\nBreezeRide ਨਾਲ ਸਮਝਦਾਰੀ ਅਤੇ ਸੁਰੱਖਿਅਤ ਸਵਾਰੀ ਕਰੋ!"
    },
    {
        "locale": "te",
        "lang_name": "Telugu",
        "app_name": "BreezeRide బైక్ అసిస్టెంట్",
        "short_desc": "సురక్షితమైన, ఆరోగ్యకరమైన మరియు పర్యావరణ అనుకూల ప్రయాణాల కోసం స్మార్ట్ బైక్ అసిస్టెంట్.",
        "full_desc": "సైక్లింగ్ చేయడానికి BreezeRide మీ అంతిమ ఆరోగ్య, భద్రత మరియు రోజువారీ ప్రయాణ తోడుడు. మీరు రోజూ ప్రయాణిస్తున్నా, శిక్షణ పొందుతున్నా లేదా విహారయాత్ర చేస్తున్నా, BreezeRide అధునాతన టెలిమెట్రీని ఆచరణాత్మక సహాయంతో అనుసంధానిస్తుంది.\n\nకీలక ఫీచర్లు:\n- యాక్టివ్ పేసింగ్ & HUD: నిజ-సమయ వేగం, టెలిమెట్రీ మరియు సరైన పేస్ కోచింగ్.\n- సురక్షిత SOS గుర్తింపు: స్మార్ట్ ప్రమాద పర్యవేక్షణ మరియు తక్షణ అత్యవసర హెచ్చరికలు.\n- బైక్ నిర్వహణ ట్రాకింగ్: చైన్, టైర్లు వంటి భాగాల మైలేజ్ పరిమితి హెచ్చరికలు.\n- ఎకో & కార్బన్ ట్రాకర్: కార్బన్ ఆదా మరియు కేలరీలను ట్రాక్ చేయండి.\n- ఆఫ్‌లైన్ మ్యాప్‌లు: నెట్‌వర్క్ లేకపోయినా ప్రయాణం కొనసాగించడానికి రూట్లను డౌన్‌లోడ్ చేయండి.\n\nBreezeRideతో మరింత తెలివిగా, సురક્ષితంగా ప్రయాణించండి!"
    },
    {
        "locale": "mr",
        "lang_name": "Marathi",
        "app_name": "BreezeRide बाईक असिस्टंट",
        "short_desc": "सुरक्षित, निरोगी आणि पर्यावरणपूरक प्रवासासाठी तुमचा स्मार्ट बाईक सहाय्यक.",
        "full_desc": "BreezeRide हा सायकलिंगसाठी तुमचा अंतिम आरोग्य, सुरक्षितता आणि दैनंदिन प्रवास सोबती आहे. तुम्ही रोजचा प्रवास करत असाल, सराव करत असाल किंवा प्रवासाचा आनंद घेत असाल, BreezeRide प्रगत टेलिमेट्रीला व्यावहारिक मदतीसह जोडते.\n\nमुख्य वैशिष्ट्ये:\n- सक्रिय गती आणि HUD: रिअल-टाइम गती, टेलिमेट्री आणि सर्वोत्तम गती कोचिंग.\n- सुरक्षित SOS शोध: स्मार्ट अपघात निरीक्षण आणि त्वरित आपत्कालीन सूचना.\n- बाईक देखभाल ट्रॅकिंग: चेन, टायर इत्यादींच्या मायलेज मर्यादा चेतावणी.\n- इको आणि कार्बन ट्रॅकर: कार्बन बचत आणि बर्न झालेल्या कॅलरींचा मागोवा घ्या.\n- ऑफलाइन नकाशे: नेटवर्क नसतानाही प्रवास सुरू ठेवण्यासाठी मार्ग डाउनलोड करा.\n\nBreezeRide सह हुशारीने आणि सुरक्षितपणे प्रवास करा!"
    },
    {
        "locale": "ta",
        "lang_name": "Tamil",
        "app_name": "BreezeRide பைக் உதவியாளர்",
        "short_desc": "பாதுகாப்பான, ஆரோக்கியமான மற்றும் சுற்றுச்சூழல் நட்பு சவாரிகளுக்கான பைக் உதவியாளர்.",
        "full_desc": "சைக்கிள் ஓட்டுவதற்கான உங்களின் இறுதி ஆரோக்கியம், பாதுகாப்பு மற்றும் பயணத் துணையாக BreezeRide விளங்கும். நீங்கள் தினசரி பயணம் செய்தாலும், பயிற்சி செய்தாலும் அல்லது சவாரி செய்தாலும், BreezeRide மேம்பட்ட டெலிமெட்ரியை நடைமுறை உதவியுடன் ஒருங்கிணைக்கிறது.\n\nமுக்கிய அம்சங்கள்:\n- செயலில் உள்ள வேகம் & HUD: நிகழ்நேர வேகம், டெலிமெட்ரி மற்றும் உகந்த வேக பயிற்சி.\n- பாதுகாப்பான SOS கண்டறிதல்: ஸ்மார்ட் விபத்து கண்காணிப்பு மற்றும் உடனடி அவசர எச்சரிக்கைகள்.\n- பைக் பராமரிப்பு கண்காணிப்பு: செயின், டயர்கள் போன்ற கூறுகளின் மைலேஜ் வரம்பு எச்சரிக்கைகள்.\n- சூழல் மற்றும் கார்பன் டிராக்கர்: கார்பன் சேமிப்பு மற்றும் எரிக்கப்பட்ட கலோரிகளைக் கண்காணிக்கவும்.\n- ஆஃப்லைன் வரைபடங்கள்: நெட்வொர்க் இல்லாதபோதும் சவாரி செய்ய வழிகளைப் பதிவிறக்கவும்.\n\nBreezeRide உடன் புத்திசாலித்தனமாகவும் பாதுகாப்பாகவும் சவாரி செய்யுங்கள்!"
    },
    {
        "locale": "ur",
        "lang_name": "Urdu",
        "app_name": "BreezeRide بائیک اسسٹنٹ",
        "short_desc": "محفوظ، صحت مند اور ماحول دوست سواریوں کے لیے سمارٹ بائیک اسسٹنٹ۔",
        "full_desc": "BreezeRide سائیکل چلانے کے لیے آپ کا حتمی صحت، حفاظت اور سفری ساتھی ہے۔ چاہے آپ روزانہ سفر کر رہے ہوں، تربیت لے رہے ہوں، BreezeRide جدید ٹیلی میٹری کو عملی مدد کے ساتھ جوڑتا ہے۔\n\nاہم خصوصیات:\n- فعال رفتار اور HUD: ریئل ٹائم رفتار، ٹیلی میٹری اور بہترین رفتار کی کوچنگ۔\n- محفوظ SOS کا پتہ لگانا: سمارٹ حادثے کی نگرانی اور فوری ہنگامی الرٹس۔\n- بائیک کی دیکھ بھال کی ٹریکنگ: زنجیر، ٹائر وغیرہ کے لیے مائلیج کی حد کے انتباہات۔\n- ایکو اور کاربن ٹریکر: کاربن کی بچت اور کیلوریز کو ٹریک کریں۔\n- آف لائن نقشے: نیٹ ورک کے بغیر بھی سفر جاری رکھنے کے لیے راستے ڈاؤن لوڈ کریں۔\n\nBreezeRide کے ساتھ سمجھداری اور محفوظ طریقے سے سواری کریں!"
    },
    {
        "locale": "tr",
        "lang_name": "Turkish",
        "app_name": "BreezeRide",
        "short_desc": "Güvenli, sağlıklı ve çevre dostu sürüşler için akıllı bisiklet asistanı.",
        "full_desc": "BreezeRide, bisiklet sürmek için nihai sağlık, güvenlik ve ulaşım arkadaşınızdır. İster günlük işe gidip geliyor olun, ister antrenman yapın, BreezeRide gelişmiş telemetriyi pratik yardımla birleştirir.\n\nAna Özellikler:\n- Aktif Tempo ve HUD: Gerçek zamanlı hız, telemetri ve tempo koçluğu.\n- Güvenli SOS Algılama: Akıllı kaza izleme ve acil durum kişilerine hızlı SOS bildirimi.\n- Bisiklet Bakım Takibi: Zincir, lastik gibi parçalar kilometre limitlerini aştığında uyarılar.\n- Çevre ve Karbon Takibi: Karbon tasarrufunu ve yakılan kaloriyi ölçün.\n- Çevrimdışı Haritalar: Rotaları indirin ve ağ bağlantısı olmasa bile keşfetmeye devam edin.\n\nBreezeRide ile daha akıllı ve güvenli sürün!"
    },
    {
        "locale": "vi",
        "lang_name": "Vietnamese",
        "app_name": "BreezeRide Trợ lý đạp xe",
        "short_desc": "Trợ lý xe đạp thông minh cho những chuyến đi an toàn, lành mạnh và thân thiện.",
        "full_desc": "BreezeRide là người bạn đồng hành tối ưu về sức khỏe, an toàn và đi lại của bạn khi đạp xe. Cho dù bạn đi làm hàng ngày hay tập luyện, BreezeRide tích hợp đo lường từ xa với hỗ trợ chiến thuật.\n\nCác tính năng chính:\n- Nhịp độ chủ động & HUD: Tốc độ thời gian thực và hướng dẫn nhịp độ tối ưu.\n- Phát hiện khẩn cấp SOS: Giám sát té ngã thông minh và cảnh báo đến người thân.\n- Theo dõi bảo trì xe: Cảnh báo khi các bộ phận như xích, lốp vượt quá giới hạn km.\n- Theo dõi sinh thái & Carbon: Đo lường mức giảm CO2 và lượng calo tiêu thụ.\n- Bản đồ ngoại tuyến: Tải xuống các tuyến đường và tiếp tục khám phá không cần mạng.\n\nĐạp xe thông minh và an toàn hơn cùng BreezeRide!"
    },
    {
        "locale": "pl",
        "lang_name": "Polish",
        "app_name": "BreezeRide",
        "short_desc": "Twój inteligentny asystent rowerowy zapewniający bezpieczną i ekologiczną jazdę.",
        "full_desc": "BreezeRide to Twój najlepszy towarzysz zdrowia, bezpieczeństwa i dojazdów do pracy na rowerze. Bez względu na to, czy dojeżdżasz do pracy, trenujesz czy jeździsz rekreacyjnie, BreezeRide łączy zaawansowaną telemetrię z praktyczną pomocą.\n\nKluczowe funkcje:\n- Aktywne tempo i HUD: Prędkość w czasie rzeczywistym i coaching tempa.\n- Wykrywanie SOS: Inteligentne monitorowanie wypadków z szybkim powiadamianiem kontaktów.\n- Śledzenie konserwacji: Ostrzeżenia, gdy łańcuch lub opony przekroczą limity przebiegu.\n- Eko i emisje: Mierz oszczędność dwutlenku węgla i spalone kalorie.\n- Mapy offline: Pobieraj trasy i jedź dalej nawet bez zasięgu.\n\nJedź mądrzej i bezpieczniej z BreezeRide!"
    },
    {
        "locale": "uk",
        "lang_name": "Ukrainian",
        "app_name": "BreezeRide",
        "short_desc": "Розумний велопомічник для безпечних та екологічних поїздок.",
        "full_desc": "BreezeRide — ваш ідеальний супутник для здоров'я, безпеки та поїздок на велосипеді. Будь то щоденні поїздки, тренування чи прогулянки, BreezeRide поєднує передову телеметрію з тактичною допомогою.\n\nКлючові особливості:\n- Активний темп і HUD: Швидкість у реальному часі та коучинг темпу.\n- Виявлення SOS: Інтелектуальний моніторинг аварій та сповіщення контактів.\n- Контроль обслуговування: Попередження про знос ланцюга чи шин на основі пробігу.\n- Еко-трекер: Вимірюйте заощадження викидів вуглецю та спалені калорії.\n- Офлайн-карти: Завантажуйте маршрути та катайтеся без інтернету.\n\nКатайтеся розумніше та безпечніше з BreezeRide!"
    },
    {
        "locale": "nl",
        "lang_name": "Dutch",
        "app_name": "BreezeRide",
        "short_desc": "Uw slimme fietsassistent voor veilige, gezonde en milieuvriendelijke ritten.",
        "full_desc": "BreezeRide is uw ultieme gezondheids-, veiligheids- en pendelpartner voor fietsen. Of u nu dagelijks pendelt, traint of toert, BreezeRide integreert geavanceerde telemetrie met tactische assistentie.\n\nBelangrijkste kenmerken:\n- Actief tempo & HUD: Realtime snelheid, telemetrie en tempo-coaching.\n- Veilige SOS-detectie: Slimme crashmonitoring met snelle waarschuwingen naar contacten.\n- Onderhoudstracking: Waarschuwingen wanneer ketting, banden of olie de kilometerlimiet overschrijden.\n- Eco & CO2 Tracker: Meet uw CO2-besparing en verbrande calorieën.\n- Offline kaarten: Download routes en blijf verkennen, zelfs zonder netwerkdekking.\n\nRijd slimmer en veiliger met BreezeRide!"
    },
    {
        "locale": "th",
        "lang_name": "Thai",
        "app_name": "BreezeRide ผู้ช่วยจักรยาน",
        "short_desc": "ผู้ช่วยจักรยานอัจฉริยะเพื่อการขับขี่ที่ปลอดภัย สุขภาพดี และเป็นมิตรต่อสิ่งแวดล้อม",
        "full_desc": "BreezeRide คือเพื่อนคู่ใจในการปั่นจักรยานเพื่อสุขภาพ ความปลอดภัย และการเดินทางของคุณ ไม่ว่าคุณจะปั่นไปทำงาน ซ้อมปั่น หรือท่องเที่ยว BreezeRide ได้รวมการวัดข้อมูลขั้นสูงเข้ากับระบบช่วยเหลือ\n\nคุณสมบัติเด่น:\n- อัตราเร็วแอคทีฟ & HUD: ความเร็วเรียลไทม์ และโค้ชแนะนำความเร็วที่เหมาะสม\n- ตรวจจับฉุกเฉิน SOS: ระบบตรวจจับอุบัติเหตุอัจฉริยะพร้อมแจ้งเตือนผู้ติดต่อฉุกเฉินอย่างรวดเร็ว\n- ติดตามการบำรุงรักษา: แจ้งเตือนเมื่อชิ้นส่วน เช่น โซ่ ยาง ใช้งานเกินขีดจำกัดระยะทาง\n- ลดคาร์บอน & สุขภาพ: วัดการลดการปล่อย CO2 และแคลอรีที่เผาผลาญ\n- แผนที่ออฟไลน์: ดาวน์โหลดเส้นทางเพื่อสำรวจต่อแม้ไม่มีสัญญาณเครือข่าย\n\nปั่นอย่างปลอดภัยและรักษ์โลกไปกับ BreezeRide!"
    },
    {
        "locale": "sv",
        "lang_name": "Swedish",
        "app_name": "BreezeRide",
        "short_desc": "Din smarta cykelassistent för säkra, hälsosamma och miljövänliga turer.",
        "full_desc": "BreezeRide is din ultimata hälso-, säkerhets- och pendlingskamrat för cykling. Oavsett om du pendlar dagligen, tränar eller upptäcker nya stigar, kombinerar BreezeRide avancerad telemetri med praktisk hjälp.\n\nHuvudfunktioner:\n- Aktivt tempo & HUD: Realtidshastighet, telemetri och tempo-coaching.\n- Säker SOS-detektering: Intelligent kraschövervakning och snabb SOS-notis till nödkontakter.\n- Underhållsspårning: Varningar när kedja, däck eller olja överskrider milgränsen.\n- Miljö- & CO2-spårning: Mät dina koldioxidbesparingar och brända kalorier.\n- Offline-kartor: Ladda ner rutter och fortsätt utforska utan täckning.\n\nCykla smartare och säkrare med BreezeRide!"
    },
    {
        "locale": "no",
        "lang_name": "Norwegian",
        "app_name": "BreezeRide",
        "short_desc": "Din smarte sykkelassistent for sikre, sunne og miljøvennlige turer.",
        "full_desc": "BreezeRide er din ultimate helse-, sikkerhets- og pendlerpartner for sykling. Enten du pendler daglig, trener eller utforsker stier, kombinerer BreezeRide avancerad telemetri med praktisk hjelp.\n\nHovedfunksjoner:\n- Aktivt tempo & HUD: Sanntidshastighet, telemetri og tempocoaching.\n- Sikker SOS-deteksjon: Intelligent krasjovervåking med raske varsler til nødkontakter.\n- Vedlikeholdssporing: Varsler når kjede, dekk eller olje overskrider kjøregrensen.\n- Miljø- & CO2-sporing: Mål dine CO2-besparelser og brente kalorier.\n- Offline-kart: Last ned ruter og fortsett å utforske uten dekning.\n\nSykle smartere og sikrere med BreezeRide!"
    },
    {
        "locale": "da",
        "lang_name": "Danish",
        "app_name": "BreezeRide",
        "short_desc": "Din smarte cykelassistent til sikre, sunde og miljøvenlige cykelture.",
        "full_desc": "BreezeRide er din ultimative sundheds-, sikkerheds- og pendlermakker til cykling. Uanset om du pendler dagligt, træner eller udforsker stier, kombinerer BreezeRide avanceret telemetri med praktisk hjælp.\n\nHovedfunktioner:\n- Aktivt tempo & HUD: Realtidshastighed, telemetri og tempocoaching.\n- Sikker SOS-detektering: Intelligent kraschovervågning med hurtige SOS-beskeder til nødkontakter.\n- Vedligeholdelsessporing: Advarsler, når kæde, dæk eller olie overskrider kilometergrænsen.\n- Miljø- & CO2-sporing: Mål dine CO2-besparelser og forbrændte kalorier.\n- Offline-kort: Download ruter og fortsæt med at udforske uden dækning.\n\nCykling på en smartere og sikrere måde med BreezeRide!"
    },
    {
        "locale": "fi",
        "lang_name": "Finnish",
        "app_name": "BreezeRide",
        "short_desc": "Älykäs pyöräilyavustajasi turvallisiin, terveellisiin ja ekologisiin matkoihin.",
        "full_desc": "BreezeRide on paras terveys-, turvallisuus- ja työmatkakumppanisi pyöräilyyn. Pyöräiletpä sitten päivittäin töihin, treenaat tai nautit poluista, BreezeRide yhdistää edistyneen telemetrian käytännön apuun.\n\nTärkeimmät ominaisuudet:\n- Aktiivinen vauhti & HUD: Reaaliaikainen nopeus, telemetria ja vauhtivalmennus.\n- Turvallinen SOS-tunnistus: Älykäs kolariseuranta ja nopeat hätäilmoitukset.\n- Huoltoseuranta: Varoitukset, kun ketju, renkaat tai öljy ylittävät kilometrirajat.\n- Eko- ja hiiliseuranta: Mittaa CO2-säästöjä ja poltettuja kaloreita.\n- Offline-kartat: Lataa reittejä ja jatka tutkimista ilman verkkoa.\n\nAja älykkäämmin BreezeRiden avulla!"
    },
    {
        "locale": "el",
        "lang_name": "Greek",
        "app_name": "BreezeRide",
        "short_desc": "Ο έξυπνος βοηθός ποδηλάτου για ασφαλείς, υγιείς και οικολογικές διαδρομές.",
        "full_desc": "Το BreezeRide είναι ο απόλυτος σύντροφος υγείας, ασφάλειας και μετακίνησης για την ποδηλασία. Είτε μετακινείστε καθημερινά, είτε προπονείστε, το BreezeRide ενσωματώνει προηγμένη τηλεμετρία με πρακτική βοήθεια.\n\nΚύρια χαρακτηριστικά:\n- Ενεργός ρυθμός & HUD: Ταχύτητα σε πραγματικό χρόνο και προπόνηση ρυθμού.\n- Ανίχνευση SOS: Έξυπνη παραкоλούθηση ατυχημάτων με γρήγορες ειδοποιήσεις έκτακτης ανάγκης.\n- Παρακολούθηση συντήρησης: Ειδοποιήσεις όταν εξαρτήματα όπως η αλυσίδα ή τα ελαστικά υπερβαίνουν τα όρια χιλιομέτρων.\n- Οικολογικό αποτύπωμα & άνθρακας: Μετρήστε την εξοικονόμηση CO2 και τις θερμίδες.\n- Χάρτες εκτός σύνδεσης: Κατεβάστε διαδρομές και εξερευνήστε χωρίς σύνδεση.\n\nΟδηγήστε πιο έξυπνα με το BreezeRide!"
    },
    {
        "locale": "cs",
        "lang_name": "Czech",
        "app_name": "BreezeRide",
        "short_desc": "Váš chytrý cyklistický asistent pro bezpečné, zdravé a ekologické jízdy.",
        "full_desc": "BreezeRide je váš dokonalý společník pro zdraví, bezpečnost a dojíždění na kole. Ať už dojíždíte denně, trénujete nebo jezdíte po stezkách, BreezeRide integruje pokročilou telemetrii s praktickou pomocí.\n\nKlíčové vlastnosti:\n- Aktivní tempo & HUD: Rychlost v reálném čase, telemetrie a koučování tempa.\n- Bezpečné rozpoznání SOS: Inteligentní monitorování nehod s rychlým upozorněním kontaktů.\n- Sledování údržby: Upozornění, když komponenty jako řetěz nebo pneumatiky překročí limity.\n- Eko & uhlíkový tracker: Měřte úsporu CO2 a spálené kalorie.\n- Offline mapy: Stahujte trasy a objevujte i bez připojení.\n\nJezděte chytřeji a bezpečněji s BreezeRide!"
    },
    {
        "locale": "ro",
        "lang_name": "Romanian",
        "app_name": "BreezeRide",
        "short_desc": "Asistentul tău inteligent de ciclism pentru plimbări sigure și ecologice.",
        "full_desc": "BreezeRide este partenerul tău suprem de sănătate, siguranță și navetă pentru ciclism. Indiferent dacă faci naveta zilnic, te antrenezi sau te plimbi pe trasee, BreezeRide integrează telemetria avansată cu asistența tactică.\n\nCaracteristici cheie:\n- Ritm activ și HUD: Viteză în timp real, telemetrie și antrenament de ritm.\n- Detecție SOS: Monitorizare inteligentă a accidentelor cu alerte rapide.\n- Monitorizare întreținere: Alerte când de componentele precum lanțul sau anvelopele depășesc limitele.\n- Eco Tracker: Măsoară economiile de CO2 și caloriile arse.\n- Hărți offline: Descarcă rute și explorează chiar și fără semnal.\n\nPedalează mai inteligent cu BreezeRide!"
    },
    {
        "locale": "hu",
        "lang_name": "Hungarian",
        "app_name": "BreezeRide",
        "short_desc": "Intelligens kerékpáros asszisztens a biztonságos, egészséges és öko utazásokért.",
        "full_desc": "A BreezeRide a végső egészségügyi, biztonsági és ingázási társa a kerékpározáshoz. Akár naponta ingázik, edz, vagy túrázik, a BreezeRide fejlett telemetriát biztosít gyakorlati segítséggel.\n\nFőbb jellemzők:\n- Aktív tempó és HUD: Valós idejű sebesség, telemetria és tempó edzés.\n- Biztonságos SOS érzékelés: Intelligens balesetfigyelés és gyors vészjelzések.\n- Karbantartás követése: Figyelmeztetések, ha a lánc vagy a gumiabroncsok túllépik a futásteljesítmény-határt.\n- Öko és szén-dioxid követő: Mérje CO2 megtakarítását és az elégetett kalóriákat.\n- Offline térképek: Töltse le az útvonalakat, és fedezze fel hálózat nélkül is.\n\nTekerjen okosabban a BreezeRide segítségével!"
    },
    {
        "locale": "sk",
        "lang_name": "Slovak",
        "app_name": "BreezeRide",
        "short_desc": "Váš inteligentný cykloasistent pre bezpečnú, zdravú a ekologickú jazdu.",
        "full_desc": "BreezeRide je váš dokonalý spoločník pre zdravie, bezpečnosť a dochádzanie na bicykli. Či už dochádzate denne, trénujete alebo jazdíte po trasách, BreezeRide integruje pokročilou telemetriu s praktickou pomocou.\n\nKľúčové vlastnosti:\n- Aktívne tempo & HUD: Rýchlosť v reálnom čase, telemetrie a koučovanie tempa.\n- Bezpečné rozpoznanie SOS: Inteligentné monitorovanie nehôd s rýchlym upozornením kontaktov.\n- Sledovanie údržby: Upozornenia, keď komponenty ako reťaz alebo pneumatiky prekročia limity.\n- Eko & uhlíkový tracker: Merajte úsporu CO2 a spálené kalorie.\n- Offline mapy: Sťahujte trasy a objavujte aj bez pripojenia.\n\nJazdite smart a bezpečne s BreezeRide!"
    },
    {
        "locale": "bg",
        "lang_name": "Bulgarian",
        "app_name": "BreezeRide",
        "short_desc": "Вашият умен велопомощник за безопасни, здрави и еко пътувания.",
        "full_desc": "BreezeRide е вашият изключителен спътник за здраве, безопасност и ежедневно пътуване с велосипед. Независимо дали пътувате до работа, тренирате или се разхождате, BreezeRide интегрира телеметрия и тактическа помощ.\n\nКлючови характеристики:\n- Активно темпо и HUD: Скорост в реално време, телеметрия и треньор за темпо.\n- Сигурно засичане на SOS: Интелигентно следене за инциденти с бързи известия при спешност.\n- Следене на поддръжката: Сигнали, когато верига или гуми превишат лимита на пробег.\n- Еко и въглероден тракер: Измервайте спестените въглеродни емисии и изгорените калории.\n- Офлайн карти: Изтегляйте маршрути и карайте без мрежа.\n\nКарайте по-умно с BreezeRide!"
    },
    {
        "locale": "hr",
        "lang_name": "Croatian",
        "app_name": "BreezeRide",
        "short_desc": "Vaš pametni biciklistički asistent za sigurne, zdrave i ekološke vožnje.",
        "full_desc": "BreezeRide je vaš vrhunski suputnik za zdravlje, sigurnost i putovanje na posao biciklom. Bez obzira putujete li svakodnevno, trenirate ili uživate na stazama, BreezeRide integrira naprednu telemetriju s praktičnom pomoći.\n\nKljučne značajke:\n- Aktivno vođenje tempa & HUD: Brzina u stvarnom vremenu, telemetrija i savjetovanje o tempu.\n- Sigurno SOS prepoznavanje: Pametno praćenje nesreća s brzim obavještavanjem kontakata.\n- Praćenje održavanja: Upozorenja kada komponente poput lanca ili guma premaše ograničenja kilometraže.\n- Eko i ugljični tracker: Mjerite uštede CO2 i sagorjele kalorije.\n- Izvanmrežne karte: Preuzmite rute i nastavite istraživati bez mreže.\n\nVozite pametnije uz BreezeRide!"
    },
    {
        "locale": "sr",
        "lang_name": "Serbian",
        "app_name": "BreezeRide",
        "short_desc": "Ваш паметни бициклистички асистент за сигурне и еколошке вожње.",
        "full_desc": "BreezeRide је ваш врхунски сапутник за здравље, безбедност и путовање на посао бициклом. Без обзира да ли путујете свакодневно, тренирате или уживате на стазама, BreezeRide интегрише напредну телеметрију са практичном помоћи.\n\nКључне карактеристике:\n- Активно вођење темпа & HUD: Брзина у стварном времену, телеметрија и саветовање о темпу.\n- Сигурно SOS препознавање: Паметно праћење несрећа са брзим обавештавањем контаката.\n- Праћење одржавања: Упозорења када компоненте попут ланца или гума премаше ограничења километраже.\n- Еко и угљенични тракер: Мерите уштеде CO2 и сагореле калорије.\n- Ванмрежне карте: Преузмите руте и наставите истраживање без мреже.\n\nВозите паметније уз BreezeRide!"
    },
    {
        "locale": "sl",
        "lang_name": "Slovenian",
        "app_name": "BreezeRide",
        "short_desc": "Vaš pametni kolesarski asistent za varne, zdrave in ekološke vožnje.",
        "full_desc": "BreezeRide je vaš vrhunski spremljevalec za zdravje, varnost in vožnjo s kolesom na delo. Ne glede na to, ali se vozite vsak dan, trenirate ali raziskujete poti, BreezeRide združuje napredno telemetrijo s praktično pomočjo.\n\nKljučne funkcije:\n- Aktivno narekovanje tempa & HUD: Hitrost v realnem času, telemetrija in svetovanje o tempu.\n- Varno SOS zaznavanje: Pametno spremljanje nesreč s hitrimi nujnimi obvestili.\n- Sledenje vzdrževanju: Opozorila, ko komponente, kot so veriga ali pnevmatike, presežejo kilometre.\n- Eko & CO2 sledilnik: Izmerite prihranek CO2 in porabljene kalorije.\n- Zemljevidi brez povezave: Prenesite poti in raziskujte naprej brez omrežja.\n\nVozite pametneje z BreezeRide!"
    },
    {
        "locale": "lt",
        "lang_name": "Lithuanian",
        "app_name": "BreezeRide",
        "short_desc": "Išmanusis dviračio asistentas saugioms, sveikoms ir ekologiškoms kelionėms.",
        "full_desc": "BreezeRide yra jūsų geriausias sveikatos, saugumo ir kasdienio važiavimo dviračiu kompanionas. Nesvarbu, ar važiuojate į darbą, treniruojatės ar keliaujate takais, BreezeRide sujungia pažangiausią telemetriją su praktine pagalba.\n\nPagrindinės funkcijos:\n- Aktyvus tempas ir HUD: Realaus laiko greitis, telemetrija ir tempo mokymas.\n- Saugus SOS aptikimas: Išmanus avarijų stebėjimas ir skubūs pagalbos pranešimai.\n- Techninės priežiūros sekimas: Įspėjimai, kai tokios dalys kaip grandinė ar padangos viršija kilometrus.\n- Eko ir anglies trackeris: Išmatuokite sutaupytą CO2 kiekį ir sudegintas kalorijas.\n- Offline žemėlapiai: Atsisiųskite maršrutus ir naršykite be tinklo.\n\nVažiuokite išmaniau su BreezeRide!"
    },
    {
        "locale": "lv",
        "lang_name": "Latvian",
        "app_name": "BreezeRide",
        "short_desc": "Viedais velo asistents drošiem, veselīgiem un videi draudzīgiem braucieniem.",
        "full_desc": "BreezeRide ir jūsu ideālais veselības, drošības un ikdienas braucienu biedrs ar velosipēdu. Neatkarīgi no tā, vai braucat uz darbu, trenējaties vai izpētāt takas, BreezeRide integrē progresīvu telemetriju ar praktisku palīdzību.\n\nGalvenās funkcijas:\n- Aktīvais temps un HUD: Reāllaika ātrums, telemetrija un tempa vadība.\n- Droša SOS noteikšana: Vieda avāriju uzraudzība ar tūlītējiem ārkārtas brīdinājumiem.\n- Tehniskās apkopes izsekošana: Brīdinājumi, kad ķēde vai riepas pārsniedz nobraukuma limitu.\n- Eko un oglekļa izsekotājs: Izmēriet CO2 ietaupījumu un sadedzinātās kalorijas.\n- Bezsaistes kartes: Lejupielādējiet maršrutus un turpiniet izpēti bez tīkla.\n\nBrauciet gudrāk ar BreezeRide!"
    },
    {
        "locale": "et",
        "lang_name": "Estonian",
        "app_name": "BreezeRide",
        "short_desc": "Sinu nutikas ratturite abiline turvalisteks ja ökoloogilisteks sõitudeks.",
        "full_desc": "BreezeRide on sinu parim kaaslane tervise, turvalisuse ja igapäevase rattasõidu jaoks. Sõltumata sellest, kas sõidad tööle, treenid või avastad radu, BreezeRide ühendab edasijõudnud telemeetria praktilise abiga.\n\nPõhifunktsioonid:\n- Aktiivne tempo & HUD: Reaalajas kiirus, telemeetria ja tempo treening.\n- Turvaline SOS tuvastamine: Nutikas kukkumise tuvastamine ja kiire SOS hädateade kontaktidele.\n- Hoolduse jälgimine: Hoiatused, kui kett, rehvid või õli ületavad läbisõidupiiri.\n- Öko- ja süsiniku tracker: Mõõda säästetud CO2 ja põletatud kaloreid.\n- Võrguühenduseta kaardid: Laadi reise alla ja sõida ilma võrguta.\n\nSõida nutikamalt BreezeRide abil!"
    },
    {
        "locale": "id",
        "lang_name": "Indonesian",
        "app_name": "BreezeRide",
        "short_desc": "Asisten sepeda pintar Anda untuk berkendara aman, sehat, dan ramah lingkungan.",
        "full_desc": "BreezeRide adalah mitra kesehatan, keselamatan, dan komuter sepeda utama Anda. Baik untuk komuter harian, latihan, atau menjelajah, BreezeRide mengintegrasikan telemetri canggih dengan bantuan praktis.\n\nFitur Utama:\n- Pacing Aktif & HUD: Kecepatan real-time, telemetri, dan pelatihan kecepatan yang optimal.\n- Deteksi SOS Aman: Pemantauan kecelakaan cerdas dengan notifikasi cepat ke kontak darurat.\n- Pelacakan Perawatan Sepeda: Peringatan saat rantai, ban, atau oli melebihi batas kilometer.\n- Pelacak Karbon & Eco: Ukur jejak hijau Anda, kalori yang terbakar, dan penghematan CO2.\n- Peta Offline: Unduh rute dan tetap menjelajah bahkan tanpa sinyal jaringan.\n\nBerkendara lebih cerdas dan aman dengan BreezeRide!"
    },
    {
        "locale": "ms",
        "lang_name": "Malay",
        "app_name": "BreezeRide",
        "short_desc": "Pembantu basikal pintar anda untuk tunggangan selamat dan mesra alam.",
        "full_desc": "BreezeRide ialah teman kesihatan, keselamatan dan pengangkutan basikal utama anda. Sama ada anda berulang-alik setiap hari, berlatih atau beriadah, BreezeRide mengintegrasikan telemetri canggih dengan bantuan praktikal.\n\nCiri-ciri Utama:\n- Rentak Aktif & HUD: Kelajuan masa nyata, telemetri dan bimbingan rentak.\n- Pengesanan SOS Selamat: Pemantauan kemalangan pintar dengan makluman kecemasan pantas.\n- Penjejakan Penyelenggaraan: Amaran apabila komponen seperti rantai atau tayar melebihi had perbatuan.\n- Penjejak Karbon & Eko: Ukur pengurangan karbon CO2 dan kalori terbakar.\n- Peta Luar Talian: Muat turun laluan dan teruskan penerokaan tanpa rangkaian.\n\nTunggang dengan lebih bijak bersama BreezeRide!"
    },
    {
        "locale": "tl",
        "lang_name": "Filipino",
        "app_name": "BreezeRide",
        "short_desc": "Ang iyong smart bike assistant para sa ligtas at eco-friendly na biyahe.",
        "full_desc": "Ang BreezeRide ay ang iyong tunay na kasama sa kalusugan, kaligtasan, at pagko-commute gamit ang bisikleta. Nagko-commute ka man araw-araw, nagsasanay, o naglilibang, pinagsasama ng BreezeRide ang advanced telemetry at praktikal na tulong.\n\nPangunahing Tampok:\n- Active Pacing at HUD: Real-time na bilis, telemetry, at gabay sa tamang bilis.\n- Safe SOS Detection: Matalinong pagsubaybay sa aksidente at mabilis na alerto sa emergency contacts.\n- Pagsubaybay sa Maintenance: Alerto kapag ang kadena o gulong ay lumampas sa limitasyon ng milya.\n- Eco at Carbon Tracker: Sukatin ang iyong CO2 savings at nasunog na calories.\n- Offline Maps: Mag-download ng mga ruta upang magpatuloy sa pag-explore kahit walang network.\n\nSumakay nang mas matalino at ligtas kasama ang BreezeRide!"
    },
    {
        "locale": "iw",
        "lang_name": "Hebrew",
        "app_name": "BreezeRide עוזר רכיבה",
        "short_desc": "עוזר האופניים החอม שלך לרכיבות בטוחות, בריאות וידידותיות לסביבה.",
        "full_desc": "BreezeRide هو השותף האולטימטיבי שלך לבריאות, בטיחות ונסיעות יומיות באופניים. בין אם אתה נוסע לעבודה, מתאמן או מטייל, BreezeRide משלב טלמטריה מתקדמת עם סיוע טקטי.\n\nתכונות עיקריות:\n- קצב פעיל ו-HUD: מהירות בזמן אמת ואימון קצב אופטימלי.\n- זיהוי SOS בטוח: ניטור תאונות חכם והתראות מהירות לאנשי קשר בשעת חירום.\n- מעקב תחזוקה: התראות כאשר רכיבים כמו שרשרת או צמיגים עוברים את הגבול.\n- מעקב ירוק ופחמן: מדוד את החיסכון בפחמן ואת הקלוריות שנשרפו.\n- מפות לא מקוונות: הורד מסלולים והמשך לחקור גם ללא רשת.\n\nרכב חכם ובטוח יותר עם BreezeRide!"
    },
    {
        "locale": "fa",
        "lang_name": "Persian",
        "app_name": "BreezeRide دستیار دوچرخه",
        "short_desc": "دستیار هوشمند دوچرخه شما برای سواری ایمن، سالم و سازگار با محیط زیست.",
        "full_desc": "برنامه BreezeRide همراه نهایی شما برای سلامت، ایمنی و رفت و آمد با دوچرخه است. چه در حال رفت و آمد روزانه باشید و چه تمرین کنید، BreezeRide تله‌متری پیشرفته را با کمک‌های کاربردی ادغام می‌کند.\n\nویژگی‌های کلیدی:\n- سرعت و ضرب‌آهنگ فعال (HUD): سرعت در زمان واقعی و مربیگری سرعت بهینه.\n- تشخیص هوشمند SOS: نظارت بر تصادفات و حوادث با ارسال پیامک سریع به مخاطبان اضطراری.\n- ردیابی تعمیر و نگهداری دوچرخه: هشدار زمان تعویض زنجیر، لاستیک یا روغن پس از عبور از مسافت مشخص.\n- ردیاب کربن و محیط زیست: میزان صرفه‌جویی در دی‌اکسید کربن و کالری‌های سوزانده شده خود را اندازه‌گیری کنید.\n- نقشه‌های آفلاین: دانلود مسیرها برای ادامه سواری بدون اینترنت.\n\nبا BreezeRide هوشمندانه‌تر و ایمن‌تر سواری کنید!"
    },
    {
        "locale": "sw",
        "lang_name": "Swahili",
        "app_name": "BreezeRide",
        "short_desc": "Msaidizi wako wa baiskeli smart kwa safari salama na za kiikolojia.",
        "full_desc": "BreezeRide ni mshirika wako wa mwisho wa afya, usalama, na kusafiri kwa baiskeli. Iwe unasafiri kila siku, unafanya mazoezi, au unazuru, BreezeRide inaunganisha telemetry ya hali ya juu na usaidizi wa kiutendaji.\n\nVipengele Muhimu:\n- Kasi ya Kazi & HUD: Kasi ya wakati halisi, telemetry na kufundisha kasi inayofaa.\n- Ugunduzi wa SOS: Ufuatiliaji wa ajali wenye akili na tahadhari za dharura kwa haraka.\n- Ufuatiliaji wa Matengenezo: Arifa wakati vipengele kama mnyororo au matairi vinazidi kilomita zilizowekwa.\n- Kifuatiliaji cha CO2 na Mazingira: Pima uokoaji wa kaboni na kalori zilizochomwa.\n- Ramani za Nje ya Mtandao: Pakua njia na uendelee kuchunguza hata bila mtandao.\n\nEndesha kwa akili na salama zaidi ukitumia BreezeRide!"
    },
    {
        "locale": "zu",
        "lang_name": "Zulu",
        "app_name": "BreezeRide",
        "short_desc": "Umsizi wakho webhayisikili ohlakaniphile wokugibela okuphephile nokungonakalisi imvelo.",
        "full_desc": "I-BreezeRide ingumngane wakho omkhulu wezempilo, ukuphepha, kanye nokuhamba ngebhayisikili. Kungakhathaliseki ukuthi uhamba nsuku zonke, uziqeqesha, noma uhamba emigwaqweni, i-BreezeRide ihlanganisa i-telemetry ethuthukisiwe nosizo oluwusizo.\n\nIzici Eziyinhloko:\n- Ukugibela Okusebenzayo & HUD: Isivinini sesikhathi sangempela, i-telemetry, nokuqeqeshwa kwe-tempo.\n- Ukutholwa kwe-SOS Okuphephile: Ukuqapha ingozi okuhlakaniphile nezixwayiso eziphuthumayo ezisheshayo.\n- Ukulandelela Ukunakekelwa Kwebhayisikili: Izexwayiso lapho amaketanga noma amathayi edlula umkhawulo wamakhilomitha.\n- I-Eco & Carbon Tracker: Kala ukonga kwakho kwe-CO2 nama-calories ashisiwe.\n- Amamephu Angaxhunyiwe Ku-inthanethi: Landa imizila futhi uqhubeke nokuhlola ngaphandle kwenethiwekhi.\n\nGibela ngobuchule nangokuphepha nge-BreezeRide!"
    },
    {
        "locale": "am",
        "lang_name": "Amharic",
        "app_name": "BreezeRide የብስкሌት ረዳት",
        "short_desc": "ለደህንነቱ የተጠበቀ፣ ጤናማ እና ለአካባቢ ተስማሚ ግልቢያዎች የእርስዎ ዘመናዊ የብስክሌት ረዳት።",
        "full_desc": "BreezeRide ለብስክሌት ጉዞ የመጨረሻው ጤና፣ ደህንነት እና የጉዞ ጓደኛዎ ነው። በየቀኑ እየተጓዙ፣ እያሰለጠኑ ወይም እየተዝናኑ ቢሆንም, BreezeRide የላቀ ቴሌሜትሪ ከተግባራዊ እገዛ ጋር ያዋህዳል።\n\nቁልፍ ባህሪዎች፡\n- ንቁ ፍጥነት እና HUD: የእውነተኛ ጊዜ ፍጥነት እና የፍጥነት ስልጠና።\n- ደህንነቱ የተጠበቀ የ SOS ፍለጋ: ብልጥ የአደጋ ቁጥጥርและ ፈጣን የአደጋ ጊዜ ማንቂያዎች።\n- የጥገና ክትትል: እንደ ሰንሰለት ወይም ጎማ ያሉ ክፍሎች የተወሰነውን ኪሎሜትር ሲያልፉ ማስጠንቀቂያ መስጠት።\n- ኢኮ እና ካርቦን መከታተያ: የካርቦን ቁጠባዎችን እና የተቃጠሉ ካሎሪዎችን ይለኩ።\n- ከመስመር ውጭ ካርታዎች: አውታረ መረብ በሌለበት ጊዜም ጉዞን ለመቀጠል መስመሮችን ያውርዱ።\n\nበBreezeRide በብልህነት እና በደህንነት ይጓዙ!"
    },
    {
        "locale": "ca",
        "lang_name": "Catalan",
        "app_name": "BreezeRide",
        "short_desc": "El teu assistent de ciclisme intel·ligent per a viatges segurs i ecològics.",
        "full_desc": "BreezeRide és el teu company definitiu de salut, seguretat i desplaçaments en bicicleta. Tant si viatges diàriament, entrenes o explores rutes, BreezeRide integra telemetria avançada amb assistència pràctica.\n\nCaracterístiques principals:\n- Ritme actiu i HUD: Velocitat en temps real, telemetria i entrenament de ritme.\n- Detenció de SOS: Monitorització intel·ligent d'accidents amb alertes ràpides als contactes d'emergència.\n- Seguiment del manteniment: Alertes quan la cadena o els pneumàtics superen els límits.\n- Estalvi de CO2 i ecologia: Mesura la teva empremta verda i les calories cremades.\n- Mapes fora de línia: Descarrega rutes i segueix explorant sense cobertura.\n\nViatja amb més intel·ligència i seguretat amb BreezeRide!"
    },
    {
        "locale": "eu",
        "lang_name": "Basque",
        "app_name": "BreezeRide",
        "short_desc": "Zure bizikleta asistentzial adimenduna ibilaldi seguru eta ekologikoetarako.",
        "full_desc": "BreezeRide zure osasun, segurtasun eta bizikletaz mugitzeko lagun nagusia da. Egunero lanera joan, entrenatu edo bideak arakatu, BreezeRide-k telemetria aurreratua eta laguntza praktikoa uztartzen ditu.\n\nEzaugarri nagusiak:\n- Erritmo aktiboa eta HUD: Abiadura denbora errealean eta ritmoko entrenamendua.\n- SOS detekzio segurua: Istripuen monitorizazio adimenduna eta larrialdi kontaktoentzako abisu azkarrak.\n- Mantentze-lanen jarraipena: Alerteak kateak edo pneumatikoak kilometro-muga gainditzen dutenean.\n- Eko eta karbono neurgailua: Neurtu CO2 aurrezpena eta erretako kaloriak.\n- Lineaz kanpoko mapak: Deskargatu ibilbideak eta jarraitu arakatzen sarerik gabe.\n\nIbili adimentsuago eta seguruago BreezeRide-rekin!"
    },
    {
        "locale": "gl",
        "lang_name": "Galician",
        "app_name": "BreezeRide",
        "short_desc": "O teu asistente de ciclismo intelixente para viaxes seguras e ecolóxicas.",
        "full_desc": "BreezeRide é o teu compañeiro definitivo de saúde, seguridade e transporte en bicicleta. Tanto se viaxas a diario, coma se adestras ou exploras rutes, BreezeRide integra telemetría avanzada con asistencia práctica.\n\nCaracterísticas principais:\n- Ritmo activo e HUD: Velocidade en tempo real, telemetría e adestramento de ritmo.\n- Detección de SOS: Monitorización intelixente de accidentes con alerts rápidas aos contactos de emerxencia.\n- Seguimento do mantemento: Alertas cando a cadea ou os pneumáticos superan os límites de quilometraxe.\n- Aforro de CO2 e ecoloxía: Mide a túa pegada verde e as calorías queimadas.\n- Mapas sen conexión: Descarga rutas e segue explorando sen cobertura.\n\nViaxa con máis intelixencia e seguridade con BreezeRide!"
    },
    {
        "locale": "is",
        "lang_name": "Icelandic",
        "app_name": "BreezeRide",
        "short_desc": "Snjallhjólaaðstoðarmaðurinn þinn fyrir öruggar, heilbrigðar og vistvænar ferðir.",
        "full_desc": "BreezeRide er fullkominn heilsu-, öryggis- og samgöngufélagi þinn fyrir hjólreiðar. Hvort sem þú ferð daglega til vinnu, æfir eða nýtur ferðarinnar, þá sameinar BreezeRide háþróaða fjarvöktun og hagnýta aðstoð.\n\nHlutverk:\n- Virkt tempó & HUD: Rauntímahraði, fjarvöktun og tempóþjálfun.\n- Örugg SOS greining: Snjöll slysaeftirlit og hraðar neyðartilkynningar.\n- Viðhaldsmæling: Viðvaranir þegar keðja eða dekk fara yfir kílómetramörk.\n- Vistvænt & kolefnisspor: Mældu CO2 sparnað og brenndar hitaeiningar.\n- Ótengd kort: Sæktu leiðir og haltu áfram að kanna án nets.\n\nHjólaðu snjallara og öruggara með BreezeRide!"
    },
    {
        "locale": "ga",
        "lang_name": "Irish",
        "app_name": "BreezeRide",
        "short_desc": "Do chúntóir cliste rothaíochta le haghaidh turas sábháilte, sláintiúil agus éiceach.",
        "full_desc": "Is é BreezeRide do thionlacan deiridh sláinte, sábháilteachta agus comaitéireachta don rothaíocht. Cibé an bhfuil tú ag comaitéireacht go laethúil, ag traenáil, nó ag iniúchadh conairí, comhtháthaíonn BreezeRide teiliméadracht chun cinn le cúnamh praiticiúil.\n\nPríomhghnéithe:\n- Luas Gníomhach & HUD: Luas fíor-ama, teiliméadracht, agus oiliúint luas.\n- Brath SOS Sábháilte: Monatóireacht chliste ar thimpistí le foláirimh thapa éigeandála.\n- Rianú Cothabhála: Foláirimh nuair a théann slabhra nó boinn thar theorainneacha míleáiste.\n- Éiceach & Rianaire Carbóin: Tomhas do choigilteas CO2 agus calraí dóite.\n- Léarscáileanna As Líne: Íoslódáil bealaí agus coinnigh ar aghaidh ag iniúchadh gan líonra.\n\nRothaigh níos cliste le BreezeRide!"
    },
    {
        "locale": "cy",
        "lang_name": "Welsh",
        "app_name": "BreezeRide",
        "short_desc": "Eich cynorthwyydd beic craff ar gyfer teithiau diogel, iach ac eco-gyfeillgar.",
        "full_desc": "BreezeRide yw eich cydymaith iechyd, diogelwch a chymudo eithaf ar gyfer seiclo. P'un a ydych chi'n cymudo bob dydd, yn hyfforddi, neu'n mwynhau llwybrau, mae BreezeRide yn cyfuno telemetreg uwch â chymorth ymarferol.\n\nPrif Nodweddion:\n- Cyflymder Actif & HUD: Cyflymder amser real, telemetreg a hyfforddiant tempo.\n- Canfod SOS Diogel: Monitro damweiniau deallus a rhybuddion brys cyflym.\n- Tracio Cynnal a Chadw: Rhybuddion pan fydd cadwyn neu deiars yn mynd dros y terfyn milltiroedd.\n- Eco a Traciwr Carbon: Mesurwch eich arbedion CO2 a chalorïau sy'n cael eu llosgi.\n- Mapiau All-lein: Dadlwythwch lwybrau a daliwch ati i fforio heb rwydwaith.\n\nBeiciwch yn ddoethach gyda BreezeRide!"
    },
    {
        "locale": "af",
        "lang_name": "Afrikaans",
        "app_name": "BreezeRide",
        "short_desc": "Jou slim fietsassistent vir veilige, gesonde en eko-vriendelike ritte.",
        "full_desc": "BreezeRide is jou uiteindelike metgesel vir gesondheid, veiligheid en daaglikse pendel per fiets. Of jy daagliks pendel, oefen of roetes verken, BreezeRide integreer gevorderde telemetrie met praktiese hulp.\n\nSleutelkenmerke:\n- Aktiewe tempo & HUD: Intydse spoed, telemetrie en tempocoaching.\n- Veilige SOS-opsporing: Slim ongelukmonitering met vinnige waarskuwings aan noodgevalkontakte.\n- Onderhoudsporing: Waarskuwings wanneer ketting, bande of olie die mylbeperking oorskry.\n- Eko- & Koolstofspoorder: Meet jou CO2-besparings en verbrande kalorieë.\n- Vanlyn kaarte: Laai roetes af en hou aan om te verken sonder netwerk.\n\nRy slimmer en veiliger met BreezeRide!"
    },
    {
        "locale": "az",
        "lang_name": "Azerbaijani",
        "app_name": "BreezeRide",
        "short_desc": "Təhlükəsiz, sağlam və ekoloji velosiped gəzintiləri üçün ağıllı köməkçiniz.",
        "full_desc": "BreezeRide velosiped sürmək üçün sizin son sağlamlıq, təhlükəsizlik və gündəlik gediş-gəliş yoldaşınızdır. İstər işə gedirsiniz, istər məşq edirsinizsə, BreezeRide qabaqcıl telemetriyanı praktiki yardımla birləşdirir.\n\nƏsas Xüsusiyyətlər:\n- Aktiv Temp və HUD: Real vaxt sürəti, telemetriya və temp məşqi.\n- Təhlükəsiz SOS Aşkarlanması: Ağıllı qəza monitorinqi və təcili əlaqə xəbərdarlıqları.\n- Texniki Baxış İzlənməsi: Zəncir, təkər kimi hissələr yürüş limitini aşdıqda xəbərdarlıqlar.\n- Eko və Karbon İzləyicisi: Karbon qənaətinizi və yandırılmış kaloriləri ölçün.\n- Oflayn Xəritələr: Şəbəkə olmadıqda belə marşrutları endirin və kəşf edin.\n\nBreezeRide ilə daha ağıllı və təhlükəsiz sürün!"
    },
    {
        "locale": "ka",
        "lang_name": "Georgian",
        "app_name": "BreezeRide",
        "short_desc": "თქვენი ჭკვიანი ველო ასისტენტი უსაფრთხო, ჯანსაღი და ეკო მოგზაურობისთვის.",
        "full_desc": "BreezeRide არის თქვენი ჯანმრთელობის, უსაფრთხოებისა და ველოსიპედით მგზავრობის საუკეთესო პარტნიორი. მიუხედავად იმისა, ყოველდღიურად მგზავრობთ, ვარჯიშობთ თუ უბრალოდ სეირნობთ, BreezeRide აერთიანებს მოწინავე ტელემეტრიას პრაქტიკულ დახმარებასთან.\n\nძირითადი მახასიათებლები:\n- აქტიური ტემპი და HUD: რეალურ დროში სიჩქარე, ტელემეტრია და ტემპის ქოუჩინგი.\n- უსაფრთხო SOS გამოვლენა: ავარიების ჭკვიანი მონიტორინგი და სწრაფი განგაში საგანგებო კონტაქტებისთვის.\n- ტექნიკური მომსახურების თვალყურის დევნება: გაფრთხილებები, როდესაც ისეთი ნაწილები, როგორიცაა ჯაჭვი ან საბურავები, აჭარბებს გარბენის ლიმიტს.\n- ეკო და ნახშირბადის ტრეკერი: გაზომეთ CO2-ის დაზოგვა და დაწვული კალორიები.\n- ოფლაინ რუკები: ჩამოტვირთეთ მარშრუტები და განაგრძეთ ძიება ქსელის გარეშე.\n\nიმგზავრეთ უფრო ჭკვიანურად BreezeRide-თან ერთად!"
    },
    {
        "locale": "hy",
        "lang_name": "Armenian",
        "app_name": "BreezeRide հեծանիվ",
        "short_desc": "Ձեր խելացի հեծանվային օգնականը անվտանգ, առողջ և էկոլոգիապես մաքուր երթևեկության համար:",
        "full_desc": "BreezeRide-ը հեծանվավազքի համար ձեր առողջության, անվտանգության և ամենօրյա երթևեկության լավագույն ուղեկիցն է: Անկախ նրանից, թե դուք աշխատանքի եք գնում, թե մարզվում եք, BreezeRide-ը համատեղում է առաջադեմ տելեմետրիան գործնական օգնության հետ:\n\nՀիմնական առանձնահատկությունները.\n- Ակտիվ տեմպ և HUD. իրական ժամանակում արագություն և տեմպի մարզում:\n- Անվտանգ SOS հայտնաբերում. վթարների խելացի մոնիտորինգ և արագ ահազանգեր արտակարգ իրավիճակների կոնტակտներին:\n- Սպասարկման հետևում. նախազգուշացումներ, երբ այնպիսի մասեր, ինչպիսիք են շղթան կամ անվադողերը, գերազանցում են վազքի սահմանաչափը:\n- Էկո և ածխածնի հետևում. չափեք CO2-ի խնայողությունը և այրված կալորիաները:\n- Անցանց քարտեզներ. ներբեռնեք երթուղիները և շարունակեք ուսումնասիրել առանց ցանցի:\n\nՎարեք ավելի խելացի BreezeRide-ի հետ:"
    },
    {
        "locale": "kk",
        "lang_name": "Kazakh",
        "app_name": "BreezeRide",
        "short_desc": "Қауіпсіз, салауатты және экологиялық велосапарларға арналған ақылды көмекшіңіз.",
        "full_desc": "BreezeRide — велосипед тебуге арналған денсаулық, қауіпсіздік және күнделікті сапарлардың тамаша серігі. Күнделікті сапарлар, жаттығулар немесе серуендеу болсын, BreezeRide озық телеметрияны практикалық көмекпен біріктіреді.\n\nНегізгі мүмкіндіктері:\n- Белсенді қарқын және HUD: Нақты уақыттағы жылдамдық, телеметрия және қарқын коучингі.\n- Қауіпсіз SOS анықтау: Апаттарды зияткерлік бақылау және шұғыл байланыстарға жылдам SOS жіберу.\n- Техникалық қызмет көрсетуді қадағалау: Шынжыр немесе шиналар жүгіріс шегінен асқан кездегі ескертулер.\n- Эко және көміртегі трекері: Көміртегі үнемдеуін және жағылған калорияларды өлшеңіз.\n- Офлайн карталар: Маршруттарды жүктеп алып, желісіз де зерттеуді жалғастырыңыз.\n\nBreezeRide-пен ақылдырақ және қауіпсіз жүріңіз!"
    }
]

def generate_android_xmls():
    """Generates the res/values-<locale>/strings.xml files for all 60 languages with full translations."""
    res_dir = "app/src/main/res"
    if not os.path.exists(res_dir):
        res_dir = "/app/src/main/res"
        
    print(f"Generating Android string XML files inside: {res_dir}")
    
    def escape_xml(s):
        # Escape ampersands first, then other special XML characters
        s = s.replace("&", "&amp;")
        s = s.replace("<", "&lt;")
        s = s.replace(">", "&gt;")
        s = s.replace("'", "\\'")
        s = s.replace('"', '\\"')
        s = s.replace("\n", "\\n")
        return s
    
    for item in languages_data:
        locale = item["locale"]
        if locale == "en":
            dir_name = "values"
        else:
            dir_name = f"values-{locale}"
            
        target_dir = os.path.join(res_dir, dir_name)
        os.makedirs(target_dir, exist_ok=True)
        
        app_name_escaped = escape_xml(item["app_name"])
        short_desc_escaped = escape_xml(item["short_desc"])
        full_desc_escaped = escape_xml(item["full_desc"])
        
        xml_content = f"""<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">{app_name_escaped}</string>
    <string name="short_description">{short_desc_escaped}</string>
    <string name="full_description">{full_desc_escaped}</string>
</resources>
"""
        file_path = os.path.join(target_dir, "strings.xml")
        with open(file_path, "w", encoding="utf-8") as f:
            f.write(xml_content)
        print(f"Created: {file_path}")

def generate_listing_csv():
    """Generates the Google Play Store store listing CSV containing metadata for 60 languages."""
    # Saving relatively in the workspace root
    csv_path = "store_listing_60_languages.csv"
    print(f"Generating CSV listing at: {csv_path}")
    
    fields = ["Locale", "Language Name", "App Title (Max 30 Chars)", "Short Description (Max 80 Chars)", "Full Description (Max 4000 Chars)"]
    
    with open(csv_path, mode="w", newline="", encoding="utf-8") as f:
        writer = csv.writer(f)
        writer.writerow(fields)
        
        for item in languages_data:
            # Enforce limits programmatically to ensure perfect validation
            app_title = item["app_name"][:30]
            short_desc = item["short_desc"][:80]
            full_desc = item["full_desc"][:4000]
            
            writer.writerow([
                item["locale"],
                item["lang_name"],
                app_title,
                short_desc,
                full_desc
            ])
            
    print("CSV listing generation completed successfully.")

def generate_privacy_policy():
    """Generates a professional privacy_policy.html file relatively in the workspace root."""
    html_path = "privacy_policy.html"
    print(f"Generating Privacy Policy HTML at: {html_path}")
    
    html_content = """<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Privacy Policy - BreezeRide</title>
    <style>
        body {
            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
            line-height: 1.6;
            color: #333;
            max-width: 800px;
            margin: 0 auto;
            padding: 20px;
            background-color: #f9f9f9;
        }
        .container {
            background: #fff;
            padding: 40px;
            border-radius: 8px;
            box-shadow: 0 4px 6px rgba(0, 0, 0, 0.05);
            border: 1px solid #eee;
        }
        h1 {
            color: #111;
            font-size: 28px;
            margin-bottom: 5px;
            text-transform: uppercase;
            letter-spacing: 0.5px;
        }
        .subtitle {
            color: #666;
            font-size: 14px;
            margin-bottom: 30px;
        }
        h2 {
            color: #222;
            font-size: 20px;
            margin-top: 30px;
            border-bottom: 2px solid #00E5FF;
            padding-bottom: 5px;
        }
        p, li {
            font-size: 15px;
            color: #444;
        }
        ul {
            padding-left: 20px;
        }
        footer {
            margin-top: 50px;
            text-align: center;
            font-size: 12px;
            color: #999;
            border-top: 1px solid #eee;
            padding-top: 20px;
        }
    </style>
</head>
<body>
    <div class="container">
        <h1>Privacy Policy</h1>
        <div class="subtitle">Effective Date: August 1, 2026</div>
        
        <p>Welcome to <strong>BreezeRide</strong>. We respect your privacy and are committed to protecting the personal data of our users. This Privacy Policy describes how we collect, use, and share information in connection with the BreezeRide Android application.</p>
        
        <h2>1. Information We Collect</h2>
        <p>BreezeRide operates primarily as a client-side assistant to ensure total privacy and physical security. We access or collect the following categories of data:</p>
        <ul>
            <li><strong>Location & Telemetry Data:</strong> Real-time GPS location and speed to support active pacing, speedometer HUD display, and route-mapping. This data is processed in real-time on your device and is never uploaded to any external server.</li>
            <li><strong>Sensors & Incident Detection:</strong> Accelerometer and gyroscope telemetry are analyzed solely on-device to detect sudden impacts or potential crashes for safety SOS alerting.</li>
            <li><strong>Guardian Emergency Contacts:</strong> Standard phone number and contact details input for the SOS Guardian are stored locally in the secure room database on your device and are only accessed when triggering automated safe emergency alerts.</li>
            <li><strong>Maintenance Logs:</strong> Bike mileage and components usage thresholds are tracked offline via local SQLite/Room database structures.</li>
        </ul>

        <h2>2. How We Use Information</h2>
        <p>We use the collected details strictly to provide core features of the app:</p>
        <ul>
            <li>Real-time telemetry and speed coaching.</li>
            <li>Sending SMS notifications or placing emergency SOS alerts to your specified guardian in the event of an incident.</li>
            <li>Tracking component mileage thresholds to warn you before safety limits are reached.</li>
            <li>Displaying carbon footprint and health analytics locally on your dashboard.</li>
        </ul>

        <h2>3. Data Sharing and Third-Party Services</h2>
        <p>Your privacy is absolute. BreezeRide <strong>does not sell, rent, or distribute</strong> any location, sensor, or contact details to third-party brokers. We may include Google AdMob services to serve light-weight banner advertisements. Any data collected by ad networks is governed strictly by Google's Privacy Policies.</p>

        <h2>4. Data Retention and Security</h2>
        <p>All records—including ride logs, guardian contact details, offline map regions, and component thresholds—are kept strictly within your private device database. Deleting or clearing the BreezeRide application data will permanently remove all stored local databases.</p>

        <h2>5. Your Rights and Permissions</h2>
        <p>You can grant, deny, or revoke any Android permission (such as Background Location, SMS, Contacts) at any time through your Android Settings menu. Denying background location may restrict the ability of the HUD and SOS engines to calculate active pacing and accident telemetry.</p>

        <h2>6. Changes to this Policy</h2>
        <p>We may update our Privacy Policy from time to time. We will notify you of any changes by publishing the updated policy on this page.</p>

        <h2>7. Contact Us</h2>
        <p>If you have any questions or suggestions regarding this privacy policy, please contact us at: <strong>support@breezeride.aistudio.com</strong></p>

        <footer>
            &copy; 2026 BreezeRide Bike Commute Assistant. All Rights Reserved.
        </footer>
    </div>
</body>
</html>
"""
    with open(html_path, "w", encoding="utf-8") as f:
        f.write(html_content)
    print("Privacy policy HTML generation completed successfully.")

if __name__ == "__main__":
    generate_android_xmls()
    generate_listing_csv()
    generate_privacy_policy()
    print("--- ALL ASSETS GENERATED SUCCESSFULLY ---")
