package dev.nearchess

data class BoardPalette(val name: String, val light: Long, val dark: Long)

/** Новые темы добавлять в конец: выбор хранится по номеру. */
val boardPalettes = listOf(
    BoardPalette("Мята", 0xFFE7E8D5, 0xFF56877C),
    BoardPalette("Орех", 0xFFF0D9B5, 0xFFB58863),
    BoardPalette("Океан", 0xFFE4EDF2, 0xFF668FA8),
    BoardPalette("Сланец", 0xFFE0E1E3, 0xFF777F89),
    BoardPalette("Сирень", 0xFFEDE3F2, 0xFF9681AD),
    BoardPalette("Ночь", 0xFFB7C0D8, 0xFF5A6489),
    BoardPalette("Вишня", 0xFFF2DCD5, 0xFF9E5A5F),
    BoardPalette("Песок", 0xFFF3E7C9, 0xFFC2A169),
    BoardPalette("Трава", 0xFFEEEED2, 0xFF6E9552),
    BoardPalette("Графит", 0xFFC9C9C9, 0xFF5E5E5E),
    BoardPalette("Лёд", 0xFFF0F6FA, 0xFF8CB4D2),
)

/** Те же имена перечислены в app/build.gradle.kts. */
val pieceSets = listOf("cburnett","merida","chessnut","spatial","fantasy","celtic","rhosgfx","mpchess")
