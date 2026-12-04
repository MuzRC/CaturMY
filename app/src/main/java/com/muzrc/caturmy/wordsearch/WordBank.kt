package com.muzrc.caturmy.wordsearch

object WordBank {

    private val bmWords: Map<WordCategory, List<String>> = mapOf(
        WordCategory.ANIMALS to listOf(
            "HARIMAU", "GAJAH", "BUAYA", "KUCING", "ARNAB", "RUSA",
            "BERUANG", "KANCIL", "MONYET", "ZIRAFAH", "SINGA", "HELANG",
            "BURUNG", "PENYU", "KETAM", "UDANG", "SOTONG", "JERUNG",
            "PAUS", "DOLFIN", "KATAK", "CICAK", "BIAWAK", "ULAR",
            "LEBAH", "SEMUT", "KUPUKUPU", "LABAH", "TUPAI", "BADAK",
            "TAPIR", "ENGGANG"
        ),
        WordCategory.FOOD to listOf(
            "NASILEMAK", "SATAY", "RENDANG", "ROTI", "LAKSA", "MIGORENG",
            "KARIPAP", "DONAT", "KUIHMUIH", "BUBUR", "SUPAYAM", "SAMBAL",
            "DURIAN", "MANGGA", "RAMBUTAN", "BETIK", "TEMBIKAI", "NANAS",
            "PISANG", "EPAL", "OREN", "ANGGUR", "LAICI", "DUKU",
            "LANGSAT", "CEMPEDAK", "NANGKA", "KELAPA", "JAGUNG", "KELEDEK",
            "CENDOL", "AISKRIM"
        ),
        WordCategory.PLACES to listOf(
            "BEAUFORT", "KUNDASANG", "KINABALU", "SEMPORNA", "TENOM", "LABUAN",
            "TAWAU", "SANDAKAN", "KUDAT", "PAPAR", "RANAU", "SIPITANG",
            "KENINGAU", "TUARAN", "PENAMPANG", "TAMBUNAN", "SABAH", "SARAWAK",
            "MELAKA", "LANGKAWI", "KUCHING", "MIRI", "SIBU", "IPOH",
            "PENANG", "JOHOR", "PAHANG", "PERAK", "KEDAH", "PERLIS",
            "KELANTAN", "PUTRAJAYA"
        ),
        WordCategory.SPORTS to listOf(
            "BOLASEPAK", "BADMINTON", "CATUR", "RENANG", "LUMBA", "TENIS",
            "GOLF", "HOKI", "RAGBI", "TINJU", "SILAT", "KARATE",
            "TAEKWONDO", "MEMANAH", "BERBASIKAL", "BOLING", "SKUASY", "PINGPONG",
            "BOLA", "JARING", "TAMPAR", "KERANJANG", "KAYAK", "SEPAK",
            "TAKRAW", "MENDAKI", "LARIAN", "LOMPAT", "GIMNASTIK", "ANGKAT",
            "BERAT", "MARATON"
        ),
        WordCategory.NATURE to listOf(
            "GUNUNG", "SUNGAI", "LAUTAN", "PANTAI", "HUTAN", "RIMBA",
            "AWAN", "HUJAN", "RIBUT", "ANGIN", "PETIR", "KILAT",
            "PELANGI", "MENTARI", "BULAN", "BINTANG", "LANGIT", "BUMI",
            "TANAH", "BATU", "PASIR", "POKOK", "DAUN", "BUNGA",
            "AKAR", "RANTING", "TASIK", "PULAU", "LEMBAH", "BUKIT",
            "GAUNG", "EMBUN"
        ),
        WordCategory.OBJECTS to listOf(
            "MEJA", "KERUSI", "KATIL", "BANTAL", "SELIMUT", "ALMARI",
            "CERMIN", "LAMPU", "KIPAS", "PINGGAN", "MANGKUK", "CAWAN",
            "SUDU", "GARPU", "PISAU", "KUALI", "PERIUK", "CEREK",
            "PENYAPU", "BALDI", "SABUN", "TUALA", "KUNCI", "PINTU",
            "TINGKAP", "JAMDINDING", "BUKU", "PENANDA", "PENSEL", "PEMBARIS",
            "BEGGALAS", "PAYUNG"
        ),
        WordCategory.VEHICLES to listOf(
            "KERETA", "MOTOSIKAL", "BASIKAL", "LORI", "BASKILANG", "TEKSI",
            "VANSURAT", "KAPAL", "FERI", "BOTLAJU", "PERAHU", "PESAWAT",
            "JETPEJUANG", "ROKET", "TREN", "KOMUTER", "DOKTOR", "GURU",
            "POLIS", "BOMBA", "TENTERA", "JURURAWAT", "PEGUAM", "ARKITEK",
            "JURUTERA", "PETANI", "NELAYAN", "PENIAGA", "PEMANDU", "TUKANG",
            "CHEF", "PILOT"
        ),
        WordCategory.TECH to listOf(
            "KOMPUTER", "TELEFON", "TABLET", "INTERNET", "WIFI", "ROBOT",
            "SATELIT", "KAMERA", "SKRIN", "BATERI", "PENGECAS", "KABEL",
            "TETIKUS", "PAPAN", "KEKUNCI", "SISTEM", "PERISIAN", "DATA",
            "AWAN", "KODING", "SERVER", "RANGKAIAN", "SINYAL", "RADIO",
            "LASER", "SOLAR", "ELEKTRIK", "MAGNET", "ATOM", "PLANET",
            "GALAKSI", "ORBIT"
        )
    )

    private val enWords: Map<WordCategory, List<String>> = mapOf(
        WordCategory.ANIMALS to listOf(
            "TIGER", "ELEPHANT", "CROCODILE", "RABBIT", "DEER", "BEAR",
            "MONKEY", "GIRAFFE", "LION", "EAGLE", "TURTLE", "CRAB",
            "SHRIMP", "OCTOPUS", "SHARK", "WHALE", "DOLPHIN", "FROG",
            "LIZARD", "SNAKE", "HONEYBEE", "BUTTERFLY", "SPIDER", "SQUIRREL",
            "RHINO", "TAPIR", "HORNBILL", "PANDA", "ZEBRA", "PENGUIN",
            "FALCON", "PANTHER"
        ),
        WordCategory.FOOD to listOf(
            "PIZZA", "BURGER", "NOODLES", "CURRY", "SATAY", "SANDWICH",
            "PANCAKE", "DONUT", "MUFFIN", "COOKIE", "CHEESE", "BUTTER",
            "DURIAN", "MANGO", "PAPAYA", "BANANA", "APPLE", "ORANGE",
            "GRAPES", "LYCHEE", "COCONUT", "PINEAPPLE", "MELON", "CHERRY",
            "PEACH", "LEMON", "AVOCADO", "CARROT", "POTATO", "TOMATO",
            "POPCORN", "ICECREAM"
        ),
        WordCategory.PLACES to listOf(
            "BEAUFORT", "KUNDASANG", "KINABALU", "SEMPORNA", "LABUAN", "MALAYSIA",
            "BORNEO", "TOKYO", "SEOUL", "LONDON", "PARIS", "SYDNEY",
            "CAIRO", "ROME", "MADRID", "BERLIN", "TORONTO", "DUBAI",
            "JAKARTA", "BANGKOK", "MANILA", "HANOI", "TAIPEI", "OSAKA",
            "ISTANBUL", "ATHENS", "VIENNA", "ZURICH", "PRAGUE", "LISBON",
            "MOSCOW", "BEIJING"
        ),
        WordCategory.SPORTS to listOf(
            "FOOTBALL", "BADMINTON", "CHESS", "SWIMMING", "TENNIS", "GOLF",
            "HOCKEY", "RUGBY", "BOXING", "KARATE", "ARCHERY", "CYCLING",
            "BOWLING", "SQUASH", "PINGPONG", "CRICKET", "BASEBALL", "VOLLEY",
            "KAYAKING", "CLIMBING", "RUNNING", "MARATHON", "SURFING", "SKATING",
            "FENCING", "ROWING", "SAILING", "DIVING", "SPRINT", "JUDO",
            "WRESTLING", "BILLIARD"
        ),
        WordCategory.NATURE to listOf(
            "MOUNTAIN", "RIVER", "OCEAN", "BEACH", "FOREST", "JUNGLE",
            "CLOUD", "RAINBOW", "STORM", "THUNDER", "LIGHTNING", "SUNRISE",
            "SUNSET", "MOONLIGHT", "STARLIGHT", "EARTH", "VOLCANO", "ISLAND",
            "VALLEY", "CANYON", "DESERT", "GLACIER", "WATERFALL", "MEADOW",
            "FLOWER", "BRANCH", "PEBBLE", "BREEZE", "AUTUMN", "WINTER",
            "SPRING", "SUMMER"
        ),
        WordCategory.OBJECTS to listOf(
            "TABLE", "CHAIR", "PILLOW", "BLANKET", "CABINET", "MIRROR",
            "LANTERN", "CURTAIN", "PLATE", "SAUCER", "SPOON", "KNIFE",
            "KETTLE", "TEAPOT", "BUCKET", "TOWEL", "WINDOW", "DOORBELL",
            "CLOCK", "NOTEBOOK", "PENCIL", "RULER", "BACKPACK", "UMBRELLA",
            "COMPASS", "CANDLE", "WALLET", "GLASSES", "HAMMER", "WRENCH",
            "SCISSORS", "BASKET"
        ),
        WordCategory.VEHICLES to listOf(
            "SEDAN", "BICYCLE", "SCOOTER", "TRUCK", "TRAIN", "SUBWAY",
            "FERRY", "YACHT", "AIRPLANE", "ROCKET", "TRACTOR", "AMBULANCE",
            "DOCTOR", "TEACHER", "POLICE", "FIREMAN", "SOLDIER", "NURSE",
            "LAWYER", "ARCHITECT", "ENGINEER", "FARMER", "FISHER", "DRIVER",
            "PILOT", "CAPTAIN", "BAKER", "PAINTER", "WRITER", "SINGER",
            "DENTIST", "MECHANIC"
        ),
        WordCategory.TECH to listOf(
            "COMPUTER", "ANDROID", "TABLET", "INTERNET", "ROUTER", "ROBOT",
            "SATELLITE", "CAMERA", "SCREEN", "BATTERY", "CHARGER", "CABLE",
            "KEYBOARD", "MOUSE", "SOFTWARE", "HARDWARE", "DATABASE", "SERVER",
            "NETWORK", "SIGNAL", "RADAR", "LASER", "SOLAR", "ELECTRIC",
            "MAGNET", "QUANTUM", "PLANET", "GALAXY", "ORBIT", "SENSOR",
            "CODING", "KERNEL"
        )
    )

    fun getCandidateWords(
        language: WordLanguage,
        category: WordCategory,
        difficulty: WordDifficulty
    ): List<String> {
        val sourceMap = if (language == WordLanguage.BM) bmWords else enWords
        val rawPool = if (category == WordCategory.MIX) {
            sourceMap.values.flatten()
        } else {
            sourceMap[category].orEmpty()
        }

        val maxLen = when (difficulty) {
            WordDifficulty.EASY -> 7
            WordDifficulty.MEDIUM -> 9
            WordDifficulty.HARD -> 11
        }

        return rawPool
            .asSequence()
            .map { it.uppercase().filter { ch -> ch in 'A'..'Z' } }
            .filter { it.length in 4..maxLen }
            .distinct()
            .toList()
    }
}
