package com.example.androidautostarter.data

data class InfoItem(
    val category: FocusCategory,
    val title: String,
    val badge: String,
    val summary: String,
    val details: List<Pair<String, String>>,
    val warning: String? = null
)

enum class FocusCategory(val label: String) {
    OVERVIEW("Genel"),
    ENGINES("Motorlar"),
    WHEELS_BULBS("Jant & Ampul"),
    TRIMS("Donanım"),
    ISSUES("Kronik & Bakım")
}

object Focus3Repository {

    val allItems: List<InfoItem> = listOf(
        // === GENEL BAKIŞ ===
        InfoItem(
            category = FocusCategory.OVERVIEW,
            title = "Ford Focus 3 Nesil Özeti (Mk3 & Mk3.5)",
            badge = "2011–2018",
            summary = "C segmentinde yol tutuşu ve bağımsız arka süspansiyonuyla öne çıkan 3. nesil Focus; 2014 sonunda makyajlanarak Mk3.5 olarak yenilendi.",
            details = listOf(
                "Üretim Yılları" to "2011–2014 (Mk3) • 2014–2018 (Mk3.5)",
                "Kasa Tipleri" to "Hatchback (5K), Sedan (4K), Station Wagon",
                "Çekiş / Süspansiyon" to "Önden çekiş • Ön MacPherson, arka çok kollu bağımsız",
                "Platform" to "Ford Global C1",
                "Direksiyon" to "Elektrik destekli (EPAS)"
            )
        ),
        InfoItem(
            category = FocusCategory.OVERVIEW,
            title = "Boyutlar, Bagaj ve Yakıt Deposu",
            badge = "HB / Sedan",
            summary = "Avrupa/Türkiye pazarı standart gövde ölçüleri. Arka diz mesafesi sınıfındaki bazı rakiplerine göre daha kompakttır.",
            details = listOf(
                "Uzunluk (HB)" to "435,8 cm",
                "Uzunluk (Sedan)" to "453,4 cm",
                "Genişlik / Yükseklik" to "182,3 cm / 148,4 cm",
                "Dingil Mesafesi" to "264,8 cm",
                "Bagaj Hacmi (HB)" to "316–363 L (stepne tipine göre) / 1101–1148 L",
                "Bagaj Hacmi (Sedan)" to "476 L",
                "Yakıt Deposu" to "53–55 L (motor ve gövde tipine göre)"
            )
        ),
        InfoItem(
            category = FocusCategory.OVERVIEW,
            title = "Mk3 vs Mk3.5 Makyaj Farkları (2014+)",
            badge = "Makyaj",
            summary = "Makyajlı kasada dış tasarımda Aston Martin tarzı ön panjur, iç mekânda ise çok daha sade orta konsol ve gelişmiş multimedya geldi.",
            details = listOf(
                "Ön Tasarım" to "Daha ince farlar, tek parça trapez panjur",
                "İç Konsol" to "Tuş kalabalığı azaltıldı, yeni direksiyon",
                "Motor Geçişi" to "1.6 TDCi yerine Euro 6 uyumlu 1.5 TDCi (120 PS)",
                "Benzinli Geçiş" to "1.6 EcoBoost yerine 1.5 EcoBoost eklendi",
                "Multimedya" to "SYNC 1 → SYNC 2 (MyFord Touch) / SYNC 3 (son yıllar)"
            )
        ),

        // === MOTORLAR ===
        InfoItem(
            category = FocusCategory.ENGINES,
            title = "1.6 Ti-VCT (105 / 125 PS) — Benzinli",
            badge = "Atmosferik",
            summary = "Türkiye'de en yaygın atmosferik benzinli seçenek. Basit yapısı nedeniyle LPG uyumu yüksektir; ancak alt devir torku düşüktür.",
            details = listOf(
                "Hacim / Silindir" to "1596 cc • 4 silindir, 16V atmosferik",
                "Güç / Tork" to "125 PS @ 6000 d/d • 159 Nm @ 4000 d/d",
                "0–100 km/s (125 PS)" to "~10,9 sn • Azami ~195–198 km/s",
                "Şanzıman" to "5 ileri Manuel veya 6 ileri PowerShift",
                "Gerçekçi Tüketim" to "Ş.içi 8,5–10,0 L • Ş.dışı 5,8–6,7 L"
            ),
            warning = "LPG takılıysa subap erimesi ve düzenli subap ayarı kontrol edilmelidir. PowerShift seçeneğinde kuru kavrama silkelemesine dikkat edin."
        ),
        InfoItem(
            category = FocusCategory.ENGINES,
            title = "1.5 TDCi (120 PS) — Dizel",
            badge = "Euro 6 • Mk3.5",
            summary = "Makyajlı Focus 3.5'in en çok tercih edilen dizel motoru. Alt devir çekişi güçlü, tüketimi düşük ve Euro 6 uyumludur.",
            details = listOf(
                "Hacim / Silindir" to "1499 cc • 4 silindir turbo dizel",
                "Güç" to "120 PS @ 3600 d/d",
                "Tork" to "270 Nm (Manuel) / 300 Nm (PowerShift)",
                "Şanzıman" to "6 ileri Manuel veya 6 ileri PowerShift",
                "Tüketim" to "Karma ~4,0–5,0 L/100 km (kullanıma göre)"
            ),
            warning = "Kısa mesafe şehir içi kullanımda DPF doluluğu ve EGR kurumlanması görülebilir; bakım geçmişi ve enjektör değerleri kontrol edilmelidir."
        ),
        InfoItem(
            category = FocusCategory.ENGINES,
            title = "1.6 TDCi (95 / 115 PS) — Dizel",
            badge = "Euro 5 • Mk3",
            summary = "2011–2014 arası makyajsız kasada çok yaygın ekonomik dizel motor. Uzun yolda çok düşük tüketim sunar.",
            details = listOf(
                "Hacim / Silindir" to "1560 cc • 4 silindir turbo dizel",
                "Güç" to "95 PS veya 115 PS @ 3600 d/d",
                "Tork" to "270–285 Nm (overboost ile, 115 PS)",
                "Azami Hız (115 PS)" to "~193–195 km/s",
                "Şanzıman" to "6 ileri Manuel"
            ),
            warning = "DPF tıkanıklığı, EGR valfi, turbo yağ kaçağı/hortum yırtılması ve çift kütle volan sesi mutlaka ekspertizde dinlenmelidir."
        ),
        InfoItem(
            category = FocusCategory.ENGINES,
            title = "1.0 EcoBoost (100 / 125 PS) — Benzinli",
            badge = "3 Silindir Turbo",
            summary = "Ödüllü küçük hacimli turbo motor. 125 PS versiyonu 1.6 Ti-VCT'den daha canlı alt devir tepkisi ve düşük vergi avantajı sunar.",
            details = listOf(
                "Hacim / Silindir" to "998–999 cc • 3 silindir turbo",
                "Güç" to "100 PS veya 125 PS",
                "Tork (125 PS)" to "170 Nm (overboost ile 200 Nm)",
                "0–100 km/s (125 PS)" to "~11,0–11,3 sn • Azami ~193 km/s",
                "Şanzıman" to "5/6 ileri Manuel veya 6 ileri otomatik (Mk3.5)"
            ),
            warning = "Islak triger kayışı (yağ içinde çalışan kayış) kritik bir bakım kalemidir! Doğru Ford onaylı yağ kullanılmadıysa kayış parçalanıp yağ süzgecini tıkayabilir."
        ),
        InfoItem(
            category = FocusCategory.ENGINES,
            title = "1.5 & 1.6 EcoBoost (150 / 182 PS) — Benzinli",
            badge = "Performans",
            summary = "Yüksek hızlanma ve esneklik arayanlara yönelik turbo benzinli aile. 1.6 EcoBoost Mk3'te, 1.5 EcoBoost Mk3.5'te sunulmuştur.",
            details = listOf(
                "1.5 EcoBoost (Mk3.5)" to "1499 cc • 150 / 182 PS • 240 Nm",
                "0–100 km/s (1.5 EB)" to "8,9 sn (150 PS) / 8,6 sn (182 PS)",
                "Azami Hız (1.5 EB)" to "212 km/s (150 PS) / 224 km/s (182 PS)",
                "1.6 EcoBoost (Mk3)" to "1596 cc • 150 / 182 PS turbo benzinli",
                "Karakter" to "Düşük devirden güçlü ara hızlanma"
            ),
            warning = "Soğutma suyu genleşme kabı, hortumlar ve silindir kapağı / su kaçağı geçmişi özellikle kontrol edilmelidir."
        ),

        // === JANT & AMPUL ===
        InfoItem(
            category = FocusCategory.WHEELS_BULBS,
            title = "Jant, Bijon ve Göbek Ölçüleri",
            badge = "5x108",
            summary = "Focus Mk3 ailesinde tüm standart jantlar 5x108 bijon aralığı ve 63,4 mm merkez göbek çapı kullanır.",
            details = listOf(
                "Bijon Aralığı (PCD)" to "5 x 108 mm",
                "Göbek Çapı (CB)" to "63,4 mm",
                "Bijon Ölçüsü" to "M12 x 1.5 somun",
                "Standart 16\" Jant" to "6.5J x 16 • ET50",
                "Standart 17\" Jant" to "7.0J x 17 • ET50",
                "Yaygın Offset (ET)" to "ET50 – ET52 (fabrika çıkışı)"
            )
        ),
        InfoItem(
            category = FocusCategory.WHEELS_BULBS,
            title = "Yaygın Fabrika Lastik Ebatları",
            badge = "16\" / 17\" / 18\"",
            summary = "Lastik ebadı donanım paketine (Trend / Style / Titanium) ve jant çapına göre değişir. Kapı içi etiketi mutlaka doğrulayın.",
            details = listOf(
                "16\" Standart" to "205/55 R16 veya 215/55 R16",
                "17\" Opsiyonel" to "215/50 R17",
                "18\" Sport / ST Paket" to "235/40 R18",
                "TPMS Notu" to "2014+ modellerde lastik basınç sensörü yaygındır"
            )
        ),
        InfoItem(
            category = FocusCategory.WHEELS_BULBS,
            title = "Far ve Aydınlatma Ampul Tipleri",
            badge = "H7 / H1 / H11",
            summary = "Ampul kodu halojen/Bi-Xenon far tipine ve makyaj öncesi/sonrası versiyona göre farklılık gösterebilir; sökerken kontrol edin.",
            details = listOf(
                "Kısa Far (Halojen)" to "H7 (55W, Avrupa) • bazı versiyonlarda H11",
                "Uzun Far (Halojen)" to "H1 (bazı paketlerde H15)",
                "Bi-Xenon Far" to "D3S",
                "Ön Sis Farı" to "H11 / H8",
                "Park / Gündüz" to "W5W (T10) • opsiyon LED",
                "Sinyal" to "PY21W / P21W"
            ),
            warning = "Farlarda LED dönüşümünde odaklama/muayene uyumu ve canbus hata uyarısına dikkat edin."
        ),

        // === DONANIM ===
        InfoItem(
            category = FocusCategory.TRIMS,
            title = "Türkiye Donanım Paketleri",
            badge = "Trend → Titanium",
            summary = "Donanım içerikleri model yılına ve opsiyon paketlerine (Smart, Tekno, X vb.) göre değişebilir.",
            details = listOf(
                "Trend" to "Temel paket; ESP, HLA, manuel klima, çelik jant",
                "Trend X" to "Alaşımlı jant, hız sabitleyici, sis farı eklentileri",
                "Style" to "Daha zengin iç trim, park sensörü/konfor detayları",
                "Titanium" to "Dijital çift bölge klima, anahtarsız çalıştırma, ambiyans aydınlatma",
                "Opsiyonlar" to "Otomatik Park Asistanı, Şerit Takip, Bi-Xenon, Sony ses"
            )
        ),
        InfoItem(
            category = FocusCategory.TRIMS,
            title = "SYNC Multimedya ve Android Auto",
            badge = "SYNC 1 / 2 / 3",
            summary = "Fabrika çıkışı Android Auto / Apple CarPlay yalnızca SYNC 3 (genellikle 2016+ bazı araçlar) ünitesinde yerel olarak bulunur.",
            details = listOf(
                "SYNC 1 (2011–2014)" to "Küçük ekran, Bluetooth müzik/telefon • AA yok",
                "SYNC 2 (2014–2016)" to "8\" dokunmatik (MyFord Touch) • yerel AA yok",
                "SYNC 3 (2016–2018)" to "8\" kapasitif ekran • yerel Android Auto / CarPlay",
                "Güvenlik Sistemleri" to "ESP, TCS, EBA, TVC (Dinamik Tork Kontrolü), MyKey"
            )
        ),

        // === KRONİKLER & BAKIM ===
        InfoItem(
            category = FocusCategory.ISSUES,
            title = "PowerShift Şanzıman (Kuru vs Islak)",
            badge = "Kritik Kontrol",
            summary = "Focus 3'teki en önemli ekspertiz noktasıdır. Motor tipine göre kuru kavrama veya ıslak kavrama kullanılır.",
            details = listOf(
                "1.6 Ti-VCT + PowerShift" to "6DCT250 kuru kavrama (silkeleme/kavrama riski yüksek)",
                "1.5 TDCi + PowerShift" to "6DCT450 ıslak kavrama (daha dayanıklı; yağ bakımı şart)",
                "Test Sürüşü" to "Yokuş kalkışta ve 1-2-3 geçişlerinde titreşim/gecikme bakın"
            ),
            warning = "Kuru tip PowerShift'te TCM (şanzıman beyni) ve kavrama aşınması yüksek onarım maliyeti doğurabilir."
        ),
        InfoItem(
            category = FocusCategory.ISSUES,
            title = "Sık Görülen Kronik Noktalar",
            badge = "Ekspertiz Listesi",
            summary = "Yaş ve kilometreye bağlı olarak Focus 3 sahiplerinin en sık kontrol ettiği mekanik ve elektrikli başlıklar:",
            details = listOf(
                "1.0 EcoBoost" to "Islak triger kayışı ve yağ süzgeci tıkanması",
                "TDCi Dizeller" to "DPF, EGR, turbo hortumu yırtığı, çift kütle volan",
                "1.5 / 1.6 EcoBoost" to "Soğutma suyu kaçağı / genleşme kabı çatlaması",
                "Direksiyon (EPAS)" to "Arıza uyarısı veya direksiyon kutusu boşluğu/sesi",
                "Kaporta & Kabin" to "Kapı fitili ses/sızıntısı, far buğulanması, SYNC donmaları",
                "Yürüyen Aksam" to "Arka çok kollu süspansiyon burçları ve Z-rot aşınması"
            )
        ),
        InfoItem(
            category = FocusCategory.ISSUES,
            title = "Periyodik Bakım İpuçları",
            badge = "Bakım",
            summary = "Düzenli ve doğru spesifikasyonlu yağ/filtre kullanımı Focus 3 motor ve şanzıman ömrünü doğrudan uzatır.",
            details = listOf(
                "Yağ & Filtre" to "Yıllık veya 10.000–15.000 km (ağır şehir içi için 10.000 km)",
                "Yağ Onayı" to "Ford spesifikasyonuna uygun viskozite (özellikle EcoBoost'ta kritik)",
                "PowerShift Yağı" to "Islak tip 6DCT450 için düzenli yağ + filtre değişimi",
                "Soğutma Sistemi" to "Antifriz seviyesi ve hortumların düzenli gözle kontrolü",
                "Fren & Lastik" to "Disk/balata kalınlığı, balans ve bijon tork kontrolü"
            )
        )
    )

    fun byCategory(category: FocusCategory): List<InfoItem> =
        allItems.filter { it.category == category }

    fun search(query: String, category: FocusCategory? = null): List<InfoItem> {
        val base = if (category != null) byCategory(category) else allItems
        val trimmed = query.trim().lowercase()
        if (trimmed.isEmpty()) return base
        return base.filter { item ->
            item.title.lowercase().contains(trimmed) ||
                item.badge.lowercase().contains(trimmed) ||
                item.summary.lowercase().contains(trimmed) ||
                item.details.any { (k, v) ->
                    k.lowercase().contains(trimmed) || v.lowercase().contains(trimmed)
                } ||
                (item.warning?.lowercase()?.contains(trimmed) == true)
        }
    }

    /** Compact slides designed for glanceable Android Auto head unit display. */
    val carSlides: List<Pair<String, List<String>>> = listOf(
        "Ford Focus 3 • Genel" to listOf(
            "Mk3: 2011–2014  |  Mk3.5: 2014–2018",
            "HB: 435,8 cm  |  Sedan: 453,4 cm  |  Dingil: 264,8 cm",
            "Bagaj: HB 316–363 L  |  Sedan 476 L",
            "Yakıt Deposu: 53–55 L  •  Arka bağımsız süspansiyon"
        ),
        "Motorlar • Benzinli" to listOf(
            "1.6 Ti-VCT: 105 / 125 PS • 159 Nm (LPG uyumlu)",
            "1.0 EcoBoost: 100 / 125 PS • 170 (200 OB) Nm",
            "1.5 EcoBoost (Mk3.5): 150 / 182 PS • 240 Nm",
            "Dikkat: 1.0 EcoBoost ıslak triger kayışı!"
        ),
        "Motorlar • Dizel" to listOf(
            "1.5 TDCi (Mk3.5): 120 PS • 270 / 300 Nm • Euro 6",
            "1.6 TDCi (Mk3): 95 / 115 PS • 270–285 Nm • Euro 5",
            "Ekonomik uzun yol: ~4,0–5,0 L/100 km",
            "Kontrol: DPF, EGR, enjektör, volan, turbo hortumu"
        ),
        "Jant • Lastik • Ampul" to listOf(
            "Bijon: 5x108  •  Göbek: 63,4 mm  •  M12x1.5",
            "16\": 6.5J ET50 (205/55–215/55 R16)  |  17\": 215/50 R17",
            "Kısa Far: H7 (bazı H11)  •  Uzun: H1 / H15  •  Xenon: D3S",
            "Sis: H11 / H8  •  Park: W5W  •  Sinyal: PY21W"
        ),
        "Kronik & PowerShift" to listOf(
            "1.6 Ti-VCT PowerShift: 6DCT250 kuru kavrama",
            "1.5 TDCi PowerShift: 6DCT450 ıslak kavrama (yağ bakımı!)",
            "EcoBoost: Soğutma suyu kaçağı & ıslak kayış kontrolü",
            "Diğer: EPAS direksiyon, far buğusu, arka burçlar"
        )
    )
}
