package com.mayak.radar.i18n

import com.mayak.radar.model.AppLanguage
import com.mayak.radar.model.OfflinePreset
import com.mayak.radar.model.SignalCategory

object Strings {

    val OFFLINE_PRESETS = listOf(
        OfflinePreset("TAXI_CENTER", SignalCategory.TAXI),
        OfflinePreset("TAXI_AIRPORT", SignalCategory.TAXI),
        OfflinePreset("AUTO_JUMPSTART", SignalCategory.AUTO),
        OfflinePreset("AUTO_BLOCKED", SignalCategory.AUTO),
        OfflinePreset("HELP_CHARGER", SignalCategory.HELP),
        OfflinePreset("HELP_MEDS", SignalCategory.HELP),
        OfflinePreset("HELP_TOOLS", SignalCategory.HELP),
        OfflinePreset("FOUND_KEYS", SignalCategory.FOUND),
        OfflinePreset("FOUND_DOC", SignalCategory.FOUND)
    )

    val QUICK_REPLY_CODES = listOf("QR_ON_WAY", "QR_AT_ENTRANCE", "QR_TWO_MIN", "QR_CAN_HELP")

    fun presetText(code: String, lang: AppLanguage): String = when (code) {
        "TAXI_CENTER" -> when (lang) {
            AppLanguage.RU -> "Еду в центр, разделим такси?"
            AppLanguage.EN -> "Heading downtown, share a taxi?"
            AppLanguage.TR -> "Merkeze gidiyorum, taksi paylaşalım mı?"
            AppLanguage.DE -> "Fahre ins Zentrum, Taxi teilen?"
            AppLanguage.AR -> "متجه إلى وسط المدينة، هل نتشارك سيارة أجرة؟"
            AppLanguage.ES -> "Voy al centro, ¿compartimos taxi?"
            AppLanguage.FR -> "Je vais au centre-ville, on partage un taxi ?"
            AppLanguage.KA -> "ცენტრში მივდივარ, ტაქსი გავიყოთ?"
            AppLanguage.ZH -> "去市中心，拼车吗？"
            AppLanguage.UK -> "Їду в центр, розділимо таксі?"
        }
        "TAXI_AIRPORT" -> when (lang) {
            AppLanguage.RU -> "Кто сейчас едет в аэропорт? Скинемся на поездку"
            AppLanguage.EN -> "Anyone heading to the airport now? Split the ride"
            AppLanguage.TR -> "Şimdi havalimanına giden var mı? Ücreti bölüşelim"
            AppLanguage.DE -> "Fährt jemand zum Flughafen? Fahrt teilen"
            AppLanguage.AR -> "هل يتجه أحد إلى المطار الآن؟ لنتقاسم الأجرة"
            AppLanguage.ES -> "¿Alguien va al aeropuerto ahora? Compartimos gastos"
            AppLanguage.FR -> "Quelqu'un va à l'aéroport maintenant ? Partageons la course"
            AppLanguage.KA -> "ვინმე მიდის ახლა აეროპორტში? გავიყოთ მგზავრობა"
            AppLanguage.ZH -> "现在有人去机场吗？一起拼车吧"
            AppLanguage.UK -> "Хто зараз їде в аеропорт? Скинемося на поїздку"
        }
        "AUTO_JUMPSTART" -> when (lang) {
            AppLanguage.RU -> "Сел аккумулятор, нужны провода прикурить"
            AppLanguage.EN -> "Dead battery, need jumper cables"
            AppLanguage.TR -> "Akü bitti, takviye kablosu lazım"
            AppLanguage.DE -> "Batterie leer, brauche Starthilfekabel"
            AppLanguage.AR -> "بطارية السيارة فارغة، أحتاج كابلات شحن"
            AppLanguage.ES -> "Batería descargada, necesito pinzas de arranque"
            AppLanguage.FR -> "Batterie à plat, besoin de câbles de démarrage"
            AppLanguage.KA -> "აკუმულატორი დაჯდა, დასაქოქი კაბელები მჭირდება"
            AppLanguage.ZH -> "电瓶没电了，需要搭电线"
            AppLanguage.UK -> "Сів акумулятор, потрібні дроти прикурити"
        }
        "AUTO_BLOCKED" -> when (lang) {
            AppLanguage.RU -> "Перекрыт выезд с парковки, откликнитесь водитель"
            AppLanguage.EN -> "Exit is blocked on parking, driver please respond"
            AppLanguage.TR -> "Otopark çıkışı kapalı, sürücü lütfen ulaşsın"
            AppLanguage.DE -> "Ausfahrt zugeparkt, Fahrer bitte melden"
            AppLanguage.AR -> "مخرج موقف السيارات مسدود، يرجى من السائق الاستجابة"
            AppLanguage.ES -> "Salida bloqueada en el aparcamiento, conductor por favor responda"
            AppLanguage.FR -> "Sortie de parking bloquée, conducteur merci de répondre"
            AppLanguage.KA -> "პარკინგიდან გასასვლელი ჩაკეტილია, მძღოლი გამომეხმაურეთ"
            AppLanguage.ZH -> "停车场出口被挡住了，请车主联系"
            AppLanguage.UK -> "Перекрито виїзд з парковки, відгукніться водію"
        }
        "HELP_CHARGER" -> when (lang) {
            AppLanguage.RU -> "Нужен кабель Type-C / повербанк на 15 минут"
            AppLanguage.EN -> "Need a USB-C cable / power bank for 15 mins"
            AppLanguage.TR -> "15 dakikalığına Type-C kablo / powerbank lazım"
            AppLanguage.DE -> "Brauche kurz ein USB-C-Kabel / Powerbank (15 Min.)"
            AppLanguage.AR -> "أحتاج كابل USB-C أو شاحن متنقل لمدة 15 دقيقة"
            AppLanguage.ES -> "Necesito cable USB-C / batería externa por 15 min"
            AppLanguage.FR -> "Besoin d'un câble USB-C / batterie externe pour 15 min"
            AppLanguage.KA -> "მჭირდება Type-C კაბელი / პაუერბანკი 15 წუთით"
            AppLanguage.ZH -> "借用 Type-C 数据线或充电宝 15 分钟"
            AppLanguage.UK -> "Потрібен кабель Type-C / повербанк на 15 хвилин"
        }
        "HELP_MEDS" -> when (lang) {
            AppLanguage.RU -> "Есть у кого-нибудь таблетка от головы или пластырь?"
            AppLanguage.EN -> "Does anyone have a headache pill or band-aid?"
            AppLanguage.TR -> "Baş ağrısı hapı veya yara bandı olan var mı?"
            AppLanguage.DE -> "Hat jemand eine Kopfschmerztablette oder ein Pflaster?"
            AppLanguage.AR -> "هل لدى أحد مسكن للصداع أو لاصق جروح؟"
            AppLanguage.ES -> "¿Alguien tiene una pastilla para el dolor de cabeza o curita?"
            AppLanguage.FR -> "Quelqu'un a un comprimé contre le mal de tête ou un pansement ?"
            AppLanguage.KA -> "ვინმეს ხომ არ გაქვთ თავის ტკივილის წამალი ან პლასტირი?"
            AppLanguage.ZH -> "请问谁有止痛药或创可贴？"
            AppLanguage.UK -> "Чи є у когось таблетка від голови або пластир?"
        }
        "HELP_TOOLS" -> when (lang) {
            AppLanguage.RU -> "Нужна отвёртка / насос на 10 минут, верну сразу"
            AppLanguage.EN -> "Need a screwdriver / air pump for 10 mins"
            AppLanguage.TR -> "10 dakikalığına tornavida / pompa lazım"
            AppLanguage.DE -> "Brauche kurz Schraubenzieher / Pumpe (10 Min.)"
            AppLanguage.AR -> "أحتاج مفك براغي أو منفاخ هواء لمدة 10 دقائق"
            AppLanguage.ES -> "Necesito destornillador / bomba de aire por 10 min"
            AppLanguage.FR -> "Besoin d'un tournevis / pompe à air pour 10 min"
            AppLanguage.KA -> "მჭირდება სახრახნისი / ტუმბო 10 წუთით"
            AppLanguage.ZH -> "借用螺丝刀或打气筒 10 分钟，马上归还"
            AppLanguage.UK -> "Потрібна викрутка / насос на 10 хвилин, поверну одразу"
        }
        "FOUND_KEYS" -> when (lang) {
            AppLanguage.RU -> "Нашёл ключи рядом со входом, отдам владельцу"
            AppLanguage.EN -> "Found keys near the entrance, returning to owner"
            AppLanguage.TR -> "Giriş yakınında anahtar buldum, sahibine teslim edeceğim"
            AppLanguage.DE -> "Schlüssel am Eingang gefunden, gebe sie dem Besitzer"
            AppLanguage.AR -> "وجدت مفاتيح قرب المدخل، سأسلمها لصاحبها"
            AppLanguage.ES -> "Encontré llaves cerca de la entrada, las devuelvo al dueño"
            AppLanguage.FR -> "Clés trouvées près de l'entrée, à rendre au propriétaire"
            AppLanguage.KA -> "შესასვლელთან გასაღები ვიპოვე, დავუბრუნებ მფლობელს"
            AppLanguage.ZH -> "在入口附近捡到钥匙，请失主联系"
            AppLanguage.UK -> "Знайшов ключі біля входу, віддам власнику"
        }
        "FOUND_DOC" -> when (lang) {
            AppLanguage.RU -> "Найдена карта / документ, жду на месте"
            AppLanguage.EN -> "Found a bank card / ID nearby, waiting here"
            AppLanguage.TR -> "Kart / kimlik bulundu, burada bekliyorum"
            AppLanguage.DE -> "Karte / Ausweis gefunden, warte hier"
            AppLanguage.AR -> "تم العثور على بطاقة بنكية أو هوية، أنتظر في المكان"
            AppLanguage.ES -> "Tarjeta / documento encontrado, espero aquí"
            AppLanguage.FR -> "Carte / pièce d'identité trouvée, j'attends sur place"
            AppLanguage.KA -> "ნაპოვნია ბარათი / საბუთი, ადგილზე ველოდები"
            AppLanguage.ZH -> "捡到银行卡/证件，正在原地等待"
            AppLanguage.UK -> "Знайдено картку / документ, чекаю на місці"
        }
        else -> code
    }

    fun quickReply(code: String, lang: AppLanguage): String = when (code) {
        "QR_ON_WAY" -> when (lang) {
            AppLanguage.RU -> "Уже иду к вам"
            AppLanguage.EN -> "On my way"
            AppLanguage.TR -> "Geliyorum"
            AppLanguage.DE -> "Bin unterwegs"
            AppLanguage.AR -> "أنا في الطريق إليك"
            AppLanguage.ES -> "Voy en camino"
            AppLanguage.FR -> "J'arrive"
            AppLanguage.KA -> "უკვე მოვდივარ"
            AppLanguage.ZH -> "我正在过来"
            AppLanguage.UK -> "Вже йду до вас"
        }
        "QR_AT_ENTRANCE" -> when (lang) {
            AppLanguage.RU -> "Я у входа"
            AppLanguage.EN -> "I'm at the entrance"
            AppLanguage.TR -> "Girişteyim"
            AppLanguage.DE -> "Ich bin am Eingang"
            AppLanguage.AR -> "أنا عند المدخل"
            AppLanguage.ES -> "Estoy en la entrada"
            AppLanguage.FR -> "Je suis à l'entrée"
            AppLanguage.KA -> "შესასვლელთან ვარ"
            AppLanguage.ZH -> "我在入口处"
            AppLanguage.UK -> "Я біля входу"
        }
        "QR_TWO_MIN" -> when (lang) {
            AppLanguage.RU -> "Буду через 2 минуты"
            AppLanguage.EN -> "There in 2 minutes"
            AppLanguage.TR -> "2 dakikaya oradayım"
            AppLanguage.DE -> "In 2 Minuten da"
            AppLanguage.AR -> "سأكون هناك خلال دقيقتين"
            AppLanguage.ES -> "Llego en 2 minutos"
            AppLanguage.FR -> "J'y suis dans 2 minutes"
            AppLanguage.KA -> "2 წუთში ვიქნები"
            AppLanguage.ZH -> "2分钟后到"
            AppLanguage.UK -> "Буду за 2 хвилини"
        }
        "QR_CAN_HELP" -> when (lang) {
            AppLanguage.RU -> "Могу выручить, где вы?"
            AppLanguage.EN -> "I can help, where are you?"
            AppLanguage.TR -> "Yardım edebilirim, neredesiniz?"
            AppLanguage.DE -> "Kann helfen, wo sind Sie?"
            AppLanguage.AR -> "يمكنني المساعدة، أين أنت؟"
            AppLanguage.ES -> "Puedo ayudar, ¿dónde estás?"
            AppLanguage.FR -> "Je peux aider, où êtes-vous ?"
            AppLanguage.KA -> "დაგეხმარებით, სად ხართ?"
            AppLanguage.ZH -> "我可以帮忙，你在哪里？"
            AppLanguage.UK -> "Можу виручити, де ви?"
        }
        else -> code
    }

    fun categoryName(cat: SignalCategory, lang: AppLanguage): String = when (cat) {
        SignalCategory.HELP -> when (lang) {
            AppLanguage.RU -> "Выручите"
            AppLanguage.EN -> "Help"
            AppLanguage.TR -> "Yardım"
            AppLanguage.DE -> "Hilfe"
            AppLanguage.AR -> "مساعدة"
            AppLanguage.ES -> "Ayuda"
            AppLanguage.FR -> "Aide"
            AppLanguage.KA -> "დახმარება"
            AppLanguage.ZH -> "求助"
            AppLanguage.UK -> "Виручіть"
        }
        SignalCategory.TAXI -> when (lang) {
            AppLanguage.RU -> "Такси"
            AppLanguage.EN -> "Ride"
            AppLanguage.TR -> "Taksi"
            AppLanguage.DE -> "Taxi"
            AppLanguage.AR -> "توصيلة"
            AppLanguage.ES -> "Taxi"
            AppLanguage.FR -> "Taxi"
            AppLanguage.KA -> "ტაქსი"
            AppLanguage.ZH -> "拼车"
            AppLanguage.UK -> "Таксі"
        }
        SignalCategory.AUTO -> when (lang) {
            AppLanguage.RU -> "Авто"
            AppLanguage.EN -> "Auto"
            AppLanguage.TR -> "Araç"
            AppLanguage.DE -> "Auto"
            AppLanguage.AR -> "سيارة"
            AppLanguage.ES -> "Auto"
            AppLanguage.FR -> "Auto"
            AppLanguage.KA -> "ავტო"
            AppLanguage.ZH -> "车辆"
            AppLanguage.UK -> "Авто"
        }
        SignalCategory.FOUND -> when (lang) {
            AppLanguage.RU -> "Находка"
            AppLanguage.EN -> "Found"
            AppLanguage.TR -> "Buluntu"
            AppLanguage.DE -> "Fund"
            AppLanguage.AR -> "مفقودات"
            AppLanguage.ES -> "Hallazgo"
            AppLanguage.FR -> "Trouvé"
            AppLanguage.KA -> "ნაპოვნი"
            AppLanguage.ZH -> "失物"
            AppLanguage.UK -> "Знахідка"
        }
    }

    fun t(key: String, lang: AppLanguage): String = when (key) {
        "app_name" -> when (lang) {
            AppLanguage.RU, AppLanguage.UK -> "Маяк"
            AppLanguage.AR -> "منارة"
            AppLanguage.KA -> "მაიაკი"
            else -> "Mayak"
        }
        "tab_radar" -> when (lang) {
            AppLanguage.RU, AppLanguage.UK -> "Радар"
            AppLanguage.AR -> "الرادار"
            AppLanguage.KA -> "რადარი"
            AppLanguage.ZH -> "雷达"
            else -> "Radar"
        }
        "tab_chats" -> when (lang) {
            AppLanguage.RU -> "Чаты"
            AppLanguage.UK -> "Чати"
            AppLanguage.TR -> "Sohbet"
            AppLanguage.AR -> "المحادثات"
            AppLanguage.KA -> "ჩატები"
            AppLanguage.ZH -> "聊天"
            else -> "Chats"
        }
        "tab_tools" -> when (lang) {
            AppLanguage.RU -> "Инструменты"
            AppLanguage.UK -> "Інструменти"
            AppLanguage.EN -> "Tools"
            AppLanguage.TR -> "Araçlar"
            AppLanguage.DE -> "Tools"
            AppLanguage.AR -> "الأدوات"
            AppLanguage.ES -> "Herramientas"
            AppLanguage.FR -> "Outils"
            AppLanguage.KA -> "ინსტრუმენტები"
            AppLanguage.ZH -> "工具"
        }
        "status_online" -> when (lang) {
            AppLanguage.RU -> "Онлайн · GPS"
            AppLanguage.UK -> "Онлайн · GPS"
            AppLanguage.TR -> "Çevrimiçi · GPS"
            AppLanguage.AR -> "متصل · GPS"
            AppLanguage.ZH -> "在线 · GPS"
            else -> "Online · GPS"
        }
        "status_mesh" -> when (lang) {
            AppLanguage.RU -> "Офлайн · Mesh"
            AppLanguage.UK -> "Офлайн · Mesh"
            AppLanguage.TR -> "Çevrimdışı · Mesh"
            AppLanguage.AR -> "بدون إنترنت · Mesh"
            AppLanguage.ZH -> "离线 · Mesh"
            else -> "Offline · Mesh"
        }
        "peers_short" -> when (lang) {
            AppLanguage.RU -> "рядом"
            AppLanguage.UK -> "поруч"
            AppLanguage.TR -> "yakında"
            AppLanguage.DE -> "nah"
            AppLanguage.AR -> "بالقرب"
            AppLanguage.ES -> "cerca"
            AppLanguage.FR -> "proches"
            AppLanguage.KA -> "ახლოს"
            AppLanguage.ZH -> "附近"
            else -> "nearby"
        }
        "all" -> when (lang) {
            AppLanguage.RU -> "Все"
            AppLanguage.UK -> "Усі"
            AppLanguage.TR -> "Tümü"
            AppLanguage.DE -> "Alle"
            AppLanguage.AR -> "الكل"
            AppLanguage.ES -> "Todos"
            AppLanguage.FR -> "Tous"
            AppLanguage.KA -> "ყველა"
            AppLanguage.ZH -> "全部"
            else -> "All"
        }
        "new_signal" -> when (lang) {
            AppLanguage.RU, AppLanguage.UK -> "Сигнал"
            AppLanguage.TR -> "Sinyal"
            AppLanguage.AR -> "إشارة"
            AppLanguage.ES -> "Señal"
            AppLanguage.KA -> "სიგნალი"
            AppLanguage.ZH -> "发送信号"
            else -> "Signal"
        }
        "send_signal" -> when (lang) {
            AppLanguage.RU -> "Отправить сигнал"
            AppLanguage.UK -> "Надіслати сигнал"
            AppLanguage.TR -> "Sinyal Gönder"
            AppLanguage.DE -> "Signal senden"
            AppLanguage.AR -> "إرسال إشارة"
            AppLanguage.ES -> "Enviar señal"
            AppLanguage.FR -> "Envoyer le signal"
            AppLanguage.KA -> "სიგნალის გაგზავნა"
            AppLanguage.ZH -> "广播信号"
            else -> "Broadcast Signal"
        }
        "respond" -> when (lang) {
            AppLanguage.RU -> "Откликнуться"
            AppLanguage.UK -> "Відгукнутися"
            AppLanguage.TR -> "Yanıtla"
            AppLanguage.DE -> "Antworten"
            AppLanguage.AR -> "استجابة"
            AppLanguage.ES -> "Responder"
            AppLanguage.FR -> "Répondre"
            AppLanguage.KA -> "გამოხმაურება"
            AppLanguage.ZH -> "回应"
            else -> "Respond"
        }
        "open_chat" -> when (lang) {
            AppLanguage.RU -> "Открыть чат"
            AppLanguage.UK -> "Відкрити чат"
            AppLanguage.TR -> "Sohbeti aç"
            AppLanguage.DE -> "Chat öffnen"
            AppLanguage.AR -> "فتح المحادثة"
            AppLanguage.ES -> "Abrir chat"
            AppLanguage.FR -> "Ouvrir le chat"
            AppLanguage.KA -> "ჩატის გახსნა"
            AppLanguage.ZH -> "打开聊天"
            else -> "Open chat"
        }
        "your_signal" -> when (lang) {
            AppLanguage.RU -> "Ваш сигнал"
            AppLanguage.UK -> "Ваш сигнал"
            AppLanguage.TR -> "Sinyaliniz"
            AppLanguage.DE -> "Dein Signal"
            AppLanguage.AR -> "إشارتك"
            AppLanguage.ES -> "Tu señal"
            AppLanguage.FR -> "Votre signal"
            AppLanguage.KA -> "თქვენი სიგნალი"
            AppLanguage.ZH -> "你的信号"
            else -> "Your signal"
        }
        "offline_translated" -> when (lang) {
            AppLanguage.RU -> "Автоперевод (офлайн-код)"
            AppLanguage.UK -> "Автопереклад (офлайн-код)"
            AppLanguage.TR -> "Otomatik çeviri (çevrimdışı)"
            AppLanguage.DE -> "Auto-Übersetzung (Offline-Code)"
            AppLanguage.AR -> "ترجمة تلقائية بدون إنترنت"
            AppLanguage.ES -> "Traducción automática sin conexión"
            AppLanguage.FR -> "Traduction automatique hors ligne"
            AppLanguage.KA -> "ავტომატური თარგმანი"
            AppLanguage.ZH -> "离线自动翻译"
            else -> "Auto-translated (offline code)"
        }
        "min_left" -> when (lang) {
            AppLanguage.RU -> "мин"
            AppLanguage.UK -> "хв"
            AppLanguage.TR -> "dk"
            AppLanguage.DE -> "Min"
            AppLanguage.AR -> "د"
            AppLanguage.KA -> "წთ"
            AppLanguage.ZH -> "分"
            else -> "m"
        }
        "meters" -> when (lang) {
            AppLanguage.RU, AppLanguage.UK -> "м"
            AppLanguage.AR -> "م"
            AppLanguage.KA -> "მ"
            AppLanguage.ZH -> "米"
            else -> "m"
        }
        "create_signal_title" -> when (lang) {
            AppLanguage.RU -> "Подать сигнал рядом"
            AppLanguage.UK -> "Подати сигнал поруч"
            AppLanguage.TR -> "Yakına Sinyal Gönder"
            AppLanguage.DE -> "Signal in der Nähe senden"
            AppLanguage.AR -> "إرسال إشارة قريبة"
            AppLanguage.ES -> "Enviar señal cercana"
            AppLanguage.FR -> "Envoyer un signal à proximité"
            AppLanguage.KA -> "სიგნალის გაგზავნა"
            AppLanguage.ZH -> "发送附近信号"
            else -> "Send Nearby Signal"
        }
        "presets_label" -> when (lang) {
            AppLanguage.RU -> "Быстрые шаблоны (переводятся в офлайне)"
            AppLanguage.UK -> "Швидкі шаблони (перекладаються офлайн)"
            AppLanguage.TR -> "Hızlı şablonlar (çevrimdışı çevrilir)"
            AppLanguage.DE -> "Schnellvorlagen (Offline-Übersetzung)"
            AppLanguage.AR -> "قوالب سريعة (تترجم بدون إنترنت)"
            AppLanguage.ES -> "Plantillas rápidas (traducción sin conexión)"
            AppLanguage.FR -> "Modèles rapides (traduction hors ligne)"
            AppLanguage.KA -> "სწრაფი შაბლონები"
            AppLanguage.ZH -> "快捷模板（离线自动翻译）"
            else -> "Quick presets (auto-translate offline)"
        }
        "custom_text_hint" -> when (lang) {
            AppLanguage.RU -> "Или свой текст до 140 символов (без ссылок и телефонов)"
            AppLanguage.UK -> "Або свій текст до 140 символів (без посилань і телефонів)"
            AppLanguage.TR -> "Veya 140 karaktere kadar metin (link/telefon yok)"
            AppLanguage.DE -> "Oder eigener Text bis 140 Zeichen (ohne Links/Nummern)"
            AppLanguage.AR -> "أو نص مخصص حتى 140 حرفاً (بدون روابط أو أرقام)"
            AppLanguage.ES -> "O texto propio hasta 140 caracteres (sin enlaces/teléfonos)"
            AppLanguage.FR -> "Ou texte libre jusqu'à 140 caractères (sans liens/numéros)"
            AppLanguage.KA -> "ან საკუთარი ტექსტი 140 სიმბოლომდე"
            AppLanguage.ZH -> "或输入不超过140字的自定义内容（禁止链接和电话）"
            else -> "Or custom text up to 140 chars (no links/phones)"
        }
        "ttl_label" -> when (lang) {
            AppLanguage.RU -> "Время жизни сигнала"
            AppLanguage.UK -> "Час життя сигналу"
            AppLanguage.TR -> "Otomatik silinme süresi"
            AppLanguage.DE -> "Lebensdauer"
            AppLanguage.AR -> "مدة بقاء الإشارة"
            AppLanguage.ES -> "Duración de la señal"
            AppLanguage.FR -> "Durée de vie"
            AppLanguage.KA -> "სიგნალის დრო"
            AppLanguage.ZH -> "有效时长"
            else -> "Auto-erase timer"
        }
        "antispam_blocked" -> when (lang) {
            AppLanguage.RU -> "Антиспам: ссылки, номера телефонов и нецензурная лексика запрещены"
            AppLanguage.UK -> "Антиспам: посилання, номери телефонів та лайка заборонені"
            AppLanguage.TR -> "Anti-spam: link, telefon numarası ve küfür engellendi"
            AppLanguage.DE -> "Anti-Spam: Links, Telefonnummern und Beleidigungen sind gesperrt"
            AppLanguage.AR -> "مكافحة البريد العشوائي: الروابط وأرقام الهواتف والألفاظ النابية محظورة"
            AppLanguage.ES -> "Antispam: enlaces, teléfonos y groserías bloqueados"
            AppLanguage.FR -> "Anti-spam : liens, numéros et grossièretés interdits"
            AppLanguage.KA -> "ანტისპამი: ბმულები და ტელეფონის ნომრები აკრძალულია"
            AppLanguage.ZH -> "反垃圾过滤：禁止发送链接、电话号码及不文明用语"
            else -> "Anti-spam: links, phone numbers and profanity are blocked"
        }
        "no_signals" -> when (lang) {
            AppLanguage.RU -> "В радиусе пока тихо. Нажмите «+ Сигнал», чтобы позвать помощь рядом."
            AppLanguage.UK -> "У радіусі поки тихо. Натисніть «+ Сигнал», щоб покликати допомогу поруч."
            AppLanguage.TR -> "Yakında aktif sinyal yok. Yardım istemek için '+ Sinyal'e dokunun."
            AppLanguage.DE -> "Noch ruhig in der Nähe. Tippe auf '+ Signal', um Hilfe zu rufen."
            AppLanguage.AR -> "لا توجد إشارات نشطة بالجوار حالياً. اضغط على '+ إشارة' لطلب المساعدة."
            AppLanguage.ES -> "Sin señales activas cerca. Pulsa '+ Señal' para pedir ayuda."
            AppLanguage.FR -> "Aucun signal actif à proximité. Appuyez sur '+ Signal' pour demander de l'aide."
            AppLanguage.KA -> "ახლოს ჯერ სიგნალები არ არის. დააჭირეთ '+ სიგნალი'."
            AppLanguage.ZH -> "附近暂无信号。点击“+ 发送信号”呼叫周围帮助。"
            else -> "Quiet nearby. Tap '+ Signal' to broadcast a real request."
        }
        "no_chats" -> when (lang) {
            AppLanguage.RU -> "Активных одноразовых чатов пока нет. Откликнитесь на любой сигнал на радаре."
            AppLanguage.UK -> "Активних одноразових чатів поки немає. Відгукніться на будь-який сигнал на радарі."
            AppLanguage.TR -> "Aktif geçici sohbet yok. Radardaki bir sinyale yanıt verin."
            AppLanguage.DE -> "Keine aktiven Einweg-Chats. Antworte auf ein Signal im Radar."
            AppLanguage.AR -> "لا توجد محادثات مؤقتة نشطة. استجب لأي إشارة على الرادار."
            AppLanguage.ES -> "No hay chats temporales activos. Responde a una señal en el radar."
            AppLanguage.FR -> "Aucun chat éphémère actif. Répondez à un signal sur le radar."
            AppLanguage.KA -> "აქტიური ჩატები ჯერ არ არის."
            AppLanguage.ZH -> "暂无临时聊天。请在雷达中回应任意信号。"
            else -> "No active ephemeral chats yet. Respond to any signal on the radar."
        }
        "solve_and_erase" -> when (lang) {
            AppLanguage.RU -> "Решено — стереть"
            AppLanguage.UK -> "Вирішено — стерти"
            AppLanguage.TR -> "Çözüldü — sil"
            AppLanguage.DE -> "Gelöst — löschen"
            AppLanguage.AR -> "تم الحل — مسح"
            AppLanguage.ES -> "Resuelto — borrar"
            AppLanguage.FR -> "Résolu — effacer"
            AppLanguage.KA -> "მოგვარდა — წაშლა"
            AppLanguage.ZH -> "已解决 — 销毁"
            else -> "Solved — erase"
        }
        "message_hint" -> when (lang) {
            AppLanguage.RU -> "Сообщение..."
            AppLanguage.UK -> "Повідомлення..."
            AppLanguage.TR -> "Mesaj..."
            AppLanguage.DE -> "Nachricht..."
            AppLanguage.AR -> "رسالة..."
            AppLanguage.ES -> "Mensaje..."
            AppLanguage.FR -> "Message..."
            AppLanguage.KA -> "შეტყობინება..."
            AppLanguage.ZH -> "输入消息..."
            else -> "Message..."
        }
        "qr_section_title" -> when (lang) {
            AppLanguage.RU -> "QR-табличка под лобовое стекло"
            AppLanguage.UK -> "QR-табличка під лобове скло"
            AppLanguage.TR -> "Araç Ön Camı QR Kartı"
            AppLanguage.DE -> "Auto-Windschutzscheiben-QR"
            AppLanguage.AR -> "بطاقة QR للزجاج الأمامي للسيارة"
            AppLanguage.ES -> "Tarjeta QR para parabrisas"
            AppLanguage.FR -> "Plaque QR pare-brise"
            AppLanguage.KA -> "ავტომობილის QR ბარათი"
            AppLanguage.ZH -> "前挡风玻璃挪车 QR 码牌"
            else -> "Car Windshield QR Plate"
        }
        "qr_mode_sms" -> when (lang) {
            AppLanguage.RU -> "SMS (без интернета)"
            AppLanguage.UK -> "SMS (без інтернету)"
            AppLanguage.TR -> "SMS (çevrimdışı)"
            AppLanguage.DE -> "SMS (Offline)"
            AppLanguage.AR -> "رسالة SMS"
            AppLanguage.ES -> "SMS (sin internet)"
            AppLanguage.FR -> "SMS (hors ligne)"
            AppLanguage.KA -> "SMS (ინტერნეტის გარეშე)"
            AppLanguage.ZH -> "短信 SMS（无需网络）"
            else -> "SMS (Offline)"
        }
        "qr_mode_tg" -> "Telegram"
        "qr_mode_wa" -> "WhatsApp"
        "qr_mode_url" -> when (lang) {
            AppLanguage.RU -> "Ссылка"
            AppLanguage.UK -> "Посилання"
            AppLanguage.TR -> "Bağlantı"
            AppLanguage.DE -> "Link"
            AppLanguage.AR -> "رابط"
            AppLanguage.ES -> "Enlace"
            AppLanguage.FR -> "Lien"
            AppLanguage.KA -> "ბმული"
            AppLanguage.ZH -> "链接"
            else -> "URL"
        }
        "qr_mode_anon" -> when (lang) {
            AppLanguage.RU -> "Анонимный веб-чат"
            AppLanguage.UK -> "Анонімний веб-чат"
            AppLanguage.TR -> "Anonim Web Sohbet"
            AppLanguage.DE -> "Anonymer Web-Chat"
            AppLanguage.AR -> "دردشة ويب مجهولة"
            AppLanguage.ES -> "Chat web anónimo"
            AppLanguage.FR -> "Chat web anonyme"
            AppLanguage.KA -> "ანონიმური ვებ-ჩატი"
            AppLanguage.ZH -> "匿名网页聊天"
            else -> "Anon Web Chat"
        }
        "qr_plate_hint" -> when (lang) {
            AppLanguage.RU -> "Госномер (например, А777МР 123)"
            AppLanguage.UK -> "Держномер (наприклад, АА7777МР)"
            AppLanguage.TR -> "Plaka (örn. 34 ABC 777)"
            AppLanguage.DE -> "Kennzeichen (z.B. F-MK 777)"
            AppLanguage.AR -> "رقم لوحة السيارة"
            AppLanguage.ES -> "Matrícula del vehículo"
            AppLanguage.FR -> "Plaque d'immatriculation"
            AppLanguage.KA -> "სახელმწიფო ნომერი"
            AppLanguage.ZH -> "车牌号"
            else -> "License plate (e.g. A777MR)"
        }
        "qr_caption_hint" -> when (lang) {
            AppLanguage.RU -> "Подпись на табличке"
            AppLanguage.UK -> "Підпис на табличці"
            AppLanguage.TR -> "Kart açıklaması"
            AppLanguage.DE -> "Text auf der Karte"
            AppLanguage.AR -> "النص على البطاقة"
            AppLanguage.ES -> "Texto en la tarjeta"
            AppLanguage.FR -> "Texte sur la plaque"
            AppLanguage.KA -> "წარწერა ბარათზე"
            AppLanguage.ZH -> "标牌说明文字"
            else -> "Plate caption"
        }
        "qr_contact_sms" -> when (lang) {
            AppLanguage.RU -> "Номер телефона для SMS (например, +79180000000)"
            AppLanguage.UK -> "Номер телефону для SMS (наприклад, +380000000000)"
            AppLanguage.TR -> "SMS için telefon numarası (örn. +905551234567)"
            AppLanguage.DE -> "Telefonnummer für SMS (z.B. +49170123456)"
            AppLanguage.AR -> "رقم الهاتف لاستقبال رسائل SMS"
            AppLanguage.ES -> "Número de teléfono para SMS"
            AppLanguage.FR -> "Numéro de téléphone pour SMS"
            AppLanguage.KA -> "ტელეფონის ნომერი SMS-ისთვის"
            AppLanguage.ZH -> "接收短信的手机号码"
            else -> "Phone number for SMS (e.g. +15551234567)"
        }
        "qr_sms_info" -> when (lang) {
            AppLanguage.RU -> "Основной режим: при наведении камеры откроется готовое SMS водителю. Работает без Telegram, WhatsApp и интернета."
            AppLanguage.UK -> "Основний режим: при наведенні камери відкриється готове SMS водієві. Працює без Telegram та інтернету."
            AppLanguage.TR -> "Ana mod: kamera okutulduğunda sürücüye hazır SMS açılır. İnternet veya Telegram gerektirmez."
            AppLanguage.DE -> "Hauptmodus: Kamera-Scan öffnet direkt eine vorformulierte SMS an den Fahrer – ohne Internet."
            AppLanguage.AR -> "الوضع الأساسي: مسح الرمز يفتح رسالة SMS جاهزة للسائق بدون الحاجة للإنترنت."
            AppLanguage.ES -> "Modo principal: al escanear se abre un SMS listo para el conductor sin necesidad de internet."
            AppLanguage.FR -> "Mode principal : le scan ouvre un SMS pré-rempli vers le conducteur sans internet."
            AppLanguage.KA -> "ძირითადი რეჟიმი: კამერის მიშვერისას იხსნება მზა SMS მძღოლთან ინტერნეტის გარეშე."
            AppLanguage.ZH -> "默认模式：扫码直接调起预设短信联系车主，无需网络或第三方应用。"
            else -> "Primary mode: scanning opens a pre-filled SMS to the driver. Works with zero internet or messengers."
        }
        "qr_contact_tg" -> when (lang) {
            AppLanguage.RU -> "Ваш ник Telegram (без @)"
            AppLanguage.UK -> "Ваш нік Telegram (без @)"
            AppLanguage.TR -> "Telegram kullanıcı adı (@ olmadan)"
            AppLanguage.DE -> "Telegram-Benutzername (ohne @)"
            AppLanguage.AR -> "اسم مستخدم تيليجرام (بدون @)"
            AppLanguage.ES -> "Usuario de Telegram (sin @)"
            AppLanguage.FR -> "Nom d'utilisateur Telegram (sans @)"
            AppLanguage.KA -> "Telegram მომხმარებელი (@-ის გარეშე)"
            AppLanguage.ZH -> "Telegram 用户名（不含 @）"
            else -> "Telegram username (without @)"
        }
        "qr_contact_wa" -> when (lang) {
            AppLanguage.RU -> "Номер WhatsApp (цифры, напр. 79001234567)"
            AppLanguage.UK -> "Номер WhatsApp (цифри)"
            AppLanguage.TR -> "WhatsApp numarası (rakam, örn. 905551234567)"
            AppLanguage.DE -> "WhatsApp-Nummer (Ziffern, z.B. 49170123456)"
            AppLanguage.AR -> "رقم واتساب (أرقام فقط)"
            AppLanguage.ES -> "Número de WhatsApp (solo dígitos)"
            AppLanguage.FR -> "Numéro WhatsApp (chiffres uniquement)"
            AppLanguage.KA -> "WhatsApp ნომერი (მხოლოდ ციფრები)"
            AppLanguage.ZH -> "WhatsApp 号码（纯数字）"
            else -> "WhatsApp number (digits, e.g. 49170123456)"
        }
        "qr_contact_url" -> when (lang) {
            AppLanguage.RU -> "Любая ссылка (https://...)"
            AppLanguage.UK -> "Будь-яке посилання (https://...)"
            AppLanguage.TR -> "Herhangi bir bağlantı (https://...)"
            AppLanguage.DE -> "Beliebiger Link (https://...)"
            AppLanguage.AR -> "أي رابط (https://...)"
            AppLanguage.ES -> "Cualquier enlace (https://...)"
            AppLanguage.FR -> "Tout lien (https://...)"
            AppLanguage.KA -> "ნებისმიერი ბმული (https://...)"
            AppLanguage.ZH -> "任意链接 (https://...)"
            else -> "Any link (https://...)"
        }
        "qr_anon_info" -> when (lang) {
            AppLanguage.RU -> "Открывает одноразовый веб-чат без номера телефона. Сообщения прилетят прямо в «Маяк» (нужен URL базы Firebase ниже)."
            AppLanguage.UK -> "Відкриває одноразовий веб-чат без номера телефону (потрібен URL бази Firebase нижче)."
            AppLanguage.TR -> "Telefon numarası olmadan geçici web sohbeti açar (aşağıda Firebase URL gerekir)."
            AppLanguage.DE -> "Öffnet anonymen Web-Chat ohne Nummer (Firebase-URL unten erforderlich)."
            AppLanguage.AR -> "يفتح دردشة ويب مجهولة بدون رقم هاتف (يتطلب رابط Firebase أدناه)."
            AppLanguage.ES -> "Abre un chat web anónimo sin número (requiere URL de Firebase abajo)."
            AppLanguage.FR -> "Ouvre un chat web anonyme sans numéro (URL Firebase requise ci-dessous)."
            AppLanguage.KA -> "ხსნის ანონიმურ ვებ-ჩატს ნომრის გარეშე."
            AppLanguage.ZH -> "打开无需手机号的匿名网页聊天（需在下方配置 Firebase 地址）。"
            else -> "Opens a disposable web chat with no phone number. Messages arrive inside Mayak (requires Firebase DB URL below)."
        }
        "save_png" -> when (lang) {
            AppLanguage.RU -> "Сохранить PNG"
            AppLanguage.UK -> "Зберегти PNG"
            AppLanguage.TR -> "PNG Kaydet"
            AppLanguage.DE -> "PNG speichern"
            AppLanguage.AR -> "حفظ PNG"
            AppLanguage.ES -> "Guardar PNG"
            AppLanguage.FR -> "Enregistrer PNG"
            AppLanguage.KA -> "PNG შენახვა"
            AppLanguage.ZH -> "保存 PNG"
            else -> "Save PNG"
        }
        "share" -> when (lang) {
            AppLanguage.RU -> "Поделиться"
            AppLanguage.UK -> "Поділитися"
            AppLanguage.TR -> "Paylaş"
            AppLanguage.DE -> "Teilen"
            AppLanguage.AR -> "مشاركة"
            AppLanguage.ES -> "Compartir"
            AppLanguage.FR -> "Partager"
            AppLanguage.KA -> "გაზიარება"
            AppLanguage.ZH -> "分享"
            else -> "Share"
        }
        "saved_to_gallery" -> when (lang) {
            AppLanguage.RU -> "Табличка сохранена в Галерею (Pictures/Mayak)"
            AppLanguage.UK -> "Табличку збережено в Галерею (Pictures/Mayak)"
            AppLanguage.TR -> "Galeriye kaydedildi (Pictures/Mayak)"
            AppLanguage.DE -> "In Galerie gespeichert (Pictures/Mayak)"
            AppLanguage.AR -> "تم الحفظ في المعرض (Pictures/Mayak)"
            AppLanguage.ES -> "Guardado en Galería (Pictures/Mayak)"
            AppLanguage.FR -> "Enregistré dans la Galerie (Pictures/Mayak)"
            AppLanguage.KA -> "შენახულია გალერეაში (Pictures/Mayak)"
            AppLanguage.ZH -> "已保存到相册 (Pictures/Mayak)"
            else -> "Saved to Gallery (Pictures/Mayak)"
        }
        "theme_title" -> when (lang) {
            AppLanguage.RU -> "Тема оформления"
            AppLanguage.UK -> "Тема оформлення"
            AppLanguage.TR -> "Tema"
            AppLanguage.DE -> "Design-Theme"
            AppLanguage.AR -> "المظهر"
            AppLanguage.ES -> "Tema"
            AppLanguage.FR -> "Thème"
            AppLanguage.KA -> "თემა"
            AppLanguage.ZH -> "外观主题"
            else -> "Appearance Theme"
        }
        "theme_dark" -> when (lang) {
            AppLanguage.RU -> "Тёмная"
            AppLanguage.UK -> "Темна"
            AppLanguage.TR -> "Koyu"
            AppLanguage.DE -> "Dunkel"
            AppLanguage.AR -> "داكن"
            AppLanguage.ES -> "Oscuro"
            AppLanguage.FR -> "Sombre"
            AppLanguage.KA -> "მუქი"
            AppLanguage.ZH -> "深色"
            else -> "Dark"
        }
        "theme_light" -> when (lang) {
            AppLanguage.RU -> "Светлая"
            AppLanguage.UK -> "Світла"
            AppLanguage.TR -> "Açık"
            AppLanguage.DE -> "Hell"
            AppLanguage.AR -> "فاتح"
            AppLanguage.ES -> "Claro"
            AppLanguage.FR -> "Clair"
            AppLanguage.KA -> "ნათელი"
            AppLanguage.ZH -> "浅色"
            else -> "Light"
        }
        "theme_system" -> when (lang) {
            AppLanguage.RU -> "Системная"
            AppLanguage.UK -> "Системна"
            AppLanguage.TR -> "Sistem"
            AppLanguage.DE -> "System"
            AppLanguage.AR -> "النظام"
            AppLanguage.ES -> "Sistema"
            AppLanguage.FR -> "Système"
            AppLanguage.KA -> "სისტემური"
            AppLanguage.ZH -> "跟随系统"
            else -> "System"
        }
        "lang_title" -> when (lang) {
            AppLanguage.RU -> "Язык интерфейса и автоперевода (10 языков)"
            AppLanguage.UK -> "Мова інтерфейсу та автоперекладу (10 мов)"
            AppLanguage.TR -> "Uygulama ve Çeviri Dili (10 dil)"
            AppLanguage.DE -> "App- & Übersetzungssprache (10 Sprachen)"
            AppLanguage.AR -> "لغة التطبيق والترجمة التلقائية (10 لغات)"
            AppLanguage.ES -> "Idioma de interfaz y traducción (10 idiomas)"
            AppLanguage.FR -> "Langue de l'interface et traduction (10 langues)"
            AppLanguage.KA -> "ინტერფეისისა და თარგმანის ენა (10 ენა)"
            AppLanguage.ZH -> "界面与自动翻译语言（10种语言）"
            else -> "App & Auto-Translate Language (10 languages)"
        }
        "network_title" -> when (lang) {
            AppLanguage.RU -> "Гибридная связь (GPS + Bluetooth Mesh)"
            AppLanguage.UK -> "Гібридний зв'язок (GPS + Bluetooth Mesh)"
            AppLanguage.TR -> "Hibrit Ağ (GPS + Bluetooth Mesh)"
            AppLanguage.DE -> "Hybrid-Netz (GPS + Bluetooth Mesh)"
            AppLanguage.AR -> "الشبكة الهجينة (GPS + Bluetooth Mesh)"
            AppLanguage.ES -> "Red híbrida (GPS + Bluetooth Mesh)"
            AppLanguage.FR -> "Réseau hybride (GPS + Bluetooth Mesh)"
            AppLanguage.KA -> "ჰიბრიდული ქსელი (GPS + Bluetooth Mesh)"
            AppLanguage.ZH -> "混合网络 (GPS + Bluetooth Mesh)"
            else -> "Hybrid Network (GPS + Bluetooth Mesh)"
        }
        "mesh_only_switch" -> when (lang) {
            AppLanguage.RU -> "Режим «Только Mesh» (самолёт / без сети)"
            AppLanguage.UK -> "Режим «Тільки Mesh» (літак / без мережі)"
            AppLanguage.TR -> "Sadece Mesh Modu (uçak / çevrimdışı)"
            AppLanguage.DE -> "Nur-Mesh-Modus (Flugzeug / Offline)"
            AppLanguage.AR -> "وضع Mesh فقط (وضع الطيران / بدون شبكة)"
            AppLanguage.ES -> "Modo Solo Mesh (avión / sin red)"
            AppLanguage.FR -> "Mode Mesh uniquement (avion / hors ligne)"
            AppLanguage.KA -> "მხოლოდ Mesh რეჟიმი"
            AppLanguage.ZH -> "仅 Mesh 模式（飞行/无网）"
            else -> "Mesh-Only Mode (airplane / offline)"
        }
        "grant_permissions" -> when (lang) {
            AppLanguage.RU -> "Выдать права Bluetooth и GPS"
            AppLanguage.UK -> "Надати права Bluetooth та GPS"
            AppLanguage.TR -> "Bluetooth ve GPS İzinlerini Ver"
            AppLanguage.DE -> "Bluetooth- & GPS-Rechte erteilen"
            AppLanguage.AR -> "منح أذونات البلوتوث و GPS"
            AppLanguage.ES -> "Conceder permisos de Bluetooth y GPS"
            AppLanguage.FR -> "Accorder les autorisations Bluetooth et GPS"
            AppLanguage.KA -> "Bluetooth და GPS უფლებების მიცემა"
            AppLanguage.ZH -> "授予蓝牙和 GPS 权限"
            else -> "Grant Bluetooth & GPS Permissions"
        }
        "backend_title" -> when (lang) {
            AppLanguage.RU -> "Облако для Онлайн-GPS и Веб-чата"
            AppLanguage.UK -> "Хмара для Онлайн-GPS та Веб-чату"
            AppLanguage.TR -> "Çevrimiçi GPS ve Web Sohbet Bulutu"
            AppLanguage.DE -> "Cloud für Online-GPS & Web-Chat"
            AppLanguage.AR -> "السحابة لـ GPS المباشر ودردشة الويب"
            AppLanguage.ES -> "Nube para GPS en línea y chat web"
            AppLanguage.FR -> "Cloud pour GPS en ligne et chat web"
            AppLanguage.KA -> "ღრუბელი ონლაინ GPS-ისთვის"
            AppLanguage.ZH -> "在线 GPS 与网页聊天云端配置"
            else -> "Cloud for Online GPS & Web Chat"
        }
        "firebase_url_hint" -> "https://your-project-default-rtdb.firebaseio.com"
        "web_chat_url_hint" -> "https://username.github.io/mayak-radar/web-qr-chat/"
        "save_cloud" -> when (lang) {
            AppLanguage.RU -> "Сохранить адреса облака"
            AppLanguage.UK -> "Зберегти адреси хмари"
            AppLanguage.TR -> "Bulut adreslerini kaydet"
            AppLanguage.DE -> "Cloud-URLs speichern"
            AppLanguage.AR -> "حفظ روابط السحابة"
            AppLanguage.ES -> "Guardar URLs de la nube"
            AppLanguage.FR -> "Enregistrer les URLs cloud"
            AppLanguage.KA -> "ღრუბლის მისამართების შენახვა"
            AppLanguage.ZH -> "保存云端地址"
            else -> "Save cloud URLs"
        }
        "cloud_saved" -> when (lang) {
            AppLanguage.RU -> "Настройки облака сохранены"
            AppLanguage.UK -> "Налаштування хмари збережено"
            AppLanguage.TR -> "Bulut ayarları kaydedildi"
            AppLanguage.DE -> "Cloud-Einstellungen gespeichert"
            AppLanguage.AR -> "تم حفظ إعدادات السحابة"
            AppLanguage.ES -> "Configuración de nube guardada"
            AppLanguage.FR -> "Paramètres cloud enregistrés"
            AppLanguage.KA -> "ღრუბლის პარამეტრები შენახულია"
            AppLanguage.ZH -> "云端设置已保存"
            else -> "Cloud settings saved"
        }
        "qr_card_default_caption" -> when (lang) {
            AppLanguage.RU -> "Мешает машина? Наведите камеру — откроется SMS водителю"
            AppLanguage.UK -> "Заважає авто? Наведіть камеру — відкриється SMS водієві"
            AppLanguage.TR -> "Araç engel mi oluyor? Sürücüye SMS göndermek için okutun"
            AppLanguage.DE -> "Auto im Weg? Scannen für direkte SMS an den Fahrer"
            AppLanguage.AR -> "هل تعيقك السيارة؟ امسح الرمز لإرسال SMS للسائق"
            AppLanguage.ES -> "¿El coche estorba? Escanea para enviar SMS al conductor"
            AppLanguage.FR -> "Voiture gênante ? Scannez pour envoyer un SMS au conducteur"
            AppLanguage.KA -> "ხელს გიშლით მანქანა? დაასკანერეთ SMS-ის გასაგზავნად"
            AppLanguage.ZH -> "挡路挪车？微信/相机扫码直接发送短信给车主"
            else -> "Car blocking you? Scan to send an SMS to the driver"
        }
        "qr_sms_prefill" -> when (lang) {
            AppLanguage.RU -> "Здравствуйте! Ваша машина %s мешает проезду, подойдите пожалуйста."
            AppLanguage.UK -> "Вітаю! Ваше авто %s заважає проїзду, підійдіть будь ласка."
            AppLanguage.TR -> "Merhaba! %s plakalı aracınız çıkışı engelliyor, lütfen gelir misiniz?"
            AppLanguage.DE -> "Hallo! Ihr Fahrzeug %s blockiert die Ausfahrt, bitte kurz kommen."
            AppLanguage.AR -> "مرحباً! سيارتك %s تعيق الطريق، يرجى الحضور."
            AppLanguage.ES -> "¡Hola! Su vehículo %s bloquea el paso, por favor acérquese."
            AppLanguage.FR -> "Bonjour ! Votre véhicule %s gêne le passage, merci de venir."
            AppLanguage.KA -> "გამარჯობა! თქვენი მანქანა %s ხელს უშლის გასვლას, გთხოვთ მოხვიდეთ."
            AppLanguage.ZH -> "您好！您的车辆 %s 挡住了通道，请帮忙挪一下车。"
            else -> "Hello! Your car %s is blocking the exit, please come move it."
        }
        "channel_online" -> when (lang) {
            AppLanguage.RU, AppLanguage.UK -> "GPS Онлайн"
            AppLanguage.TR -> "GPS Çevrimiçi"
            AppLanguage.AR -> "GPS مباشر"
            AppLanguage.ZH -> "GPS 在线"
            else -> "GPS Online"
        }
        "channel_bt" -> when (lang) {
            AppLanguage.RU -> "BT Напрямую"
            AppLanguage.UK -> "BT Напряму"
            AppLanguage.TR -> "BT Doğrudan"
            AppLanguage.DE -> "BT Direkt"
            AppLanguage.AR -> "بلوتوث مباشر"
            AppLanguage.ES -> "BT Directo"
            AppLanguage.FR -> "BT Direct"
            AppLanguage.KA -> "BT პირდაპირი"
            AppLanguage.ZH -> "蓝牙直连"
            else -> "BT Direct"
        }
        "channel_mesh" -> when (lang) {
            AppLanguage.RU -> "Mesh ретрансляция"
            AppLanguage.UK -> "Mesh ретрансляція"
            AppLanguage.TR -> "Mesh Aktarım"
            AppLanguage.DE -> "Mesh-Relay"
            AppLanguage.AR -> "نقل Mesh"
            AppLanguage.ES -> "Retransmisión Mesh"
            AppLanguage.FR -> "Relais Mesh"
            AppLanguage.KA -> "Mesh რეტრანსლაცია"
            AppLanguage.ZH -> "Mesh 中继"
            else -> "Mesh Relay"
        }
        "channel_qr" -> when (lang) {
            AppLanguage.RU -> "QR Веб-чат"
            AppLanguage.UK -> "QR Веб-чат"
            AppLanguage.TR -> "QR Web Sohbet"
            AppLanguage.DE -> "QR Web-Chat"
            AppLanguage.AR -> "دردشة QR"
            AppLanguage.ES -> "Chat Web QR"
            AppLanguage.FR -> "Chat Web QR"
            AppLanguage.KA -> "QR ვებ-ჩატი"
            AppLanguage.ZH -> "QR 网页聊天"
            else -> "QR Web Chat"
        }
        "exit_app" -> when (lang) {
            AppLanguage.RU -> "Выход из приложения"
            AppLanguage.UK -> "Вихід із застосунку"
            AppLanguage.TR -> "Uygulamadan Çık"
            AppLanguage.DE -> "App beenden"
            AppLanguage.AR -> "إغلاق التطبيق"
            AppLanguage.ES -> "Salir de la aplicación"
            AppLanguage.FR -> "Quitter l'application"
            AppLanguage.KA -> "აპლიკაციიდან გასვლა"
            AppLanguage.ZH -> "退出应用"
            else -> "Exit Application"
        }
        "exit_app_desc" -> when (lang) {
            AppLanguage.RU -> "Полностью останавливает фоновую службу, Bluetooth и Wi-Fi Mesh."
            AppLanguage.UK -> "Повністю зупиняє фонову службу, Bluetooth та Wi-Fi Mesh."
            AppLanguage.TR -> "Arka plan servisini, Bluetooth ve Wi-Fi Mesh ağını tamamen durdurur."
            AppLanguage.DE -> "Beendet Hintergrunddienst sowie Bluetooth- und Wi-Fi-Mesh vollständig."
            AppLanguage.AR -> "يوقف خدمة الخلفية وشبكة Bluetooth و Wi-Fi Mesh بالكامل."
            AppLanguage.ES -> "Detiene por completo el servicio en segundo plano y Bluetooth/Wi-Fi Mesh."
            AppLanguage.FR -> "Arrête complètement le service en arrière-plan et le réseau Bluetooth/Wi-Fi Mesh."
            AppLanguage.KA -> "სრულად აჩერებს ფონურ სერვისს და Bluetooth/Wi-Fi Mesh-ს."
            AppLanguage.ZH -> "完全停止后台服务以及蓝牙 / Wi-Fi Mesh 网络。"
            else -> "Completely stops background service, Bluetooth and Wi-Fi Mesh."
        }
        else -> key
    }
}
