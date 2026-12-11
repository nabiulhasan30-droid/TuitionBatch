package com.tuitionbatch.app.util

import java.time.LocalDate
import java.time.YearMonth

enum class HolidayCategory(val label: String) {
    GOVT_HOLIDAY("West Bengal Govt. Holiday"),
    FESTIVAL("Religious & Cultural Festival"),
    OBSERVANCE("National & Memorial Day")
}

data class HolidayInfo(
    val name: String,
    val englishName: String,
    val isPublicHoliday: Boolean,
    val category: HolidayCategory,
    val description: String,
    val icon: String = "",
    val originAndHistory: String = "",
    val significance: String = "",
    val celebrationStyle: String = "",
    val academicStatus: String = "",
    val traditions: String = "",
    val tag: String = if (isPublicHoliday) "Govt. Holiday" else "Festival / Observance"
)

data class CalendarDayData(
    val date: LocalDate,
    val englishDay: Int,
    val bengaliDate: BengaliDate,
    val hijriDate: HijriDate,
    val holiday: HolidayInfo?,
    val isSunday: Boolean,
    val isFriday: Boolean,
    val isToday: Boolean
)

object WestBengalCalendarHelper {

    // Lunisolar / Tithi and movable holiday mapping for 2024 to 2030 (YYYY-MM-DD -> HolidayInfo)
    private val movableHolidaysMap = mutableMapOf<LocalDate, HolidayInfo>()

    init {
        registerMovableHolidays()
    }

    private fun registerMovableHolidays() {
        // --- 2024 ---
        addH(2024, 2, 14, "Saraswati Puja / Vasant Panchami", "Saraswati Puja", true, HolidayCategory.GOVT_HOLIDAY, "Worship of Goddess Saraswati, the deity of knowledge and music. A day of pushpanjali and book worship for students, with a 2-day holiday in West Bengal.")
        addH(2024, 2, 15, "Saraswati Puja (Addl. Holiday)", "Saraswati Puja (Addl)", true, HolidayCategory.GOVT_HOLIDAY, "West Bengal government holiday for immersion and post-puja rituals following Saraswati Puja.")
        addH(2024, 3, 8, "Maha Shivratri", "Maha Shivratri", true, HolidayCategory.GOVT_HOLIDAY, "Sacred tithi of fasting and worship dedicated to Lord Shiva.")
        addH(2024, 3, 25, "Doljatra", "Doljatra", true, HolidayCategory.GOVT_HOLIDAY, "Festival of colors and abir celebrating Sri Krishna and Sri Radha, observed with great joy in West Bengal.")
        addH(2024, 3, 26, "Holi", "Holi", true, HolidayCategory.GOVT_HOLIDAY, "Festival of colors celebrated the day after Doljatra; a West Bengal state government holiday.")
        addH(2024, 3, 29, "Good Friday", "Good Friday", true, HolidayCategory.GOVT_HOLIDAY, "Sacred day commemorating the crucifixion and sacrifice of Jesus Christ for humanity.")
        addH(2024, 4, 17, "Sri Ram Navami", "Ram Navami", true, HolidayCategory.GOVT_HOLIDAY, "Public holiday in West Bengal celebrating the birth anniversary of Lord Sri Rama.")
        addH(2024, 4, 21, "Mahavir Jayanti", "Mahavir Jayanti", true, HolidayCategory.GOVT_HOLIDAY, "Sacred birth anniversary of Lord Mahavir, the 24th Tirthankara of Jainism.")
        addH(2024, 5, 23, "Buddha Purnima", "Buddha Purnima", true, HolidayCategory.GOVT_HOLIDAY, "Commemoration of the birth, enlightenment, and Mahaparinirvana of Lord Gautama Buddha.")
        addH(2024, 7, 7, "Rath Yatra", "Rath Yatra", true, HolidayCategory.GOVT_HOLIDAY, "Chariot festival of Lord Jagannath, celebrated with grandeur in Mahesh and Mayapur.")
        addH(2024, 8, 19, "Raksha Bandhan", "Raksha Bandhan", false, HolidayCategory.FESTIVAL, "Festival celebrating the bond of love between brothers and sisters, and Rabindranath Tagore's Rakhi of harmony.")
        addH(2024, 8, 26, "Sri Krishna Janmashtami", "Janmashtami", true, HolidayCategory.GOVT_HOLIDAY, "Sacred birth anniversary of Lord Sri Krishna.")
        addH(2024, 10, 2, "Mahalaya", "Mahalaya", true, HolidayCategory.GOVT_HOLIDAY, "Auspicious beginning of Devi Paksha and the day of Tarpan for ancestors.")
        addH(2024, 10, 9, "Durga Puja (Maha Sasthi)", "Durga Puja (Maha Sasthi)", true, HolidayCategory.GOVT_HOLIDAY, "Bodhon of Goddess Durga and the grand beginning of Durga Puja.")
        addH(2024, 10, 10, "Durga Puja (Maha Saptami)", "Durga Puja (Maha Saptami)", true, HolidayCategory.GOVT_HOLIDAY, "Nabapatrika entrance and Maha Saptami worship.")
        addH(2024, 10, 11, "Durga Puja (Maha Ashtami)", "Durga Puja (Maha Ashtami)", true, HolidayCategory.GOVT_HOLIDAY, "Maha Ashtami puja, pushpanjali, and Sandhi Puja—the most joyous highlight for Bengalis.")
        addH(2024, 10, 12, "Durga Puja (Maha Nabami)", "Durga Puja (Maha Nabami)", true, HolidayCategory.GOVT_HOLIDAY, "Maha Nabami rituals and sacred homa-yajna.")
        addH(2024, 10, 13, "Vijaya Dashami", "Vijaya Dashami", true, HolidayCategory.GOVT_HOLIDAY, "Idol immersion, sindoor khela, and exchanging Subho Bijoya greetings.")
        addH(2024, 10, 16, "Kojagari Lakshmi Puja", "Lakshmi Puja", true, HolidayCategory.GOVT_HOLIDAY, "Household worship of Goddess Lakshmi, the deity of wealth and prosperity.")
        addH(2024, 10, 31, "Kali Puja & Diwali", "Kali Puja & Diwali", true, HolidayCategory.GOVT_HOLIDAY, "Worship of Goddess Kali and the festival of lights, Diwali.")
        addH(2024, 11, 3, "Bhratridwitiya / Bhai Phota", "Bhai Phota", true, HolidayCategory.GOVT_HOLIDAY, "Sisters apply sandalwood and kajal tilak on their brothers' foreheads, praying for their long life.")
        addH(2024, 11, 7, "Chhath Puja", "Chhath Puja", true, HolidayCategory.GOVT_HOLIDAY, "Sacred fast and offerings to the Sun God and Chhathi Maiya by the riverside.")
        addH(2024, 11, 15, "Guru Nanak Jayanti", "Guru Nanak Jayanti", true, HolidayCategory.GOVT_HOLIDAY, "Sacred Prakash Parv (birth anniversary) of Sri Guru Nanak Dev Ji, founder of Sikhism.")

        // --- 2025 ---
        addH(2025, 2, 2, "Saraswati Puja / Vasant Panchami", "Saraswati Puja", true, HolidayCategory.GOVT_HOLIDAY, "Worship of Goddess Saraswati and pushpanjali. Public holiday in West Bengal.")
        addH(2025, 2, 3, "Saraswati Puja (Addl. Holiday)", "Saraswati Puja (Addl)", true, HolidayCategory.GOVT_HOLIDAY, "Additional government holiday following Saraswati Puja.")
        addH(2025, 2, 26, "Maha Shivratri", "Maha Shivratri", true, HolidayCategory.GOVT_HOLIDAY, "Fasting and night-long vigil dedicated to Lord Shiva.")
        addH(2025, 3, 14, "Doljatra", "Doljatra", true, HolidayCategory.GOVT_HOLIDAY, "Bengali spring festival of colors and abir.")
        addH(2025, 3, 15, "Holi", "Holi", true, HolidayCategory.GOVT_HOLIDAY, "Colorful Holi festival and state government holiday.")
        addH(2025, 4, 6, "Sri Ram Navami", "Ram Navami", true, HolidayCategory.GOVT_HOLIDAY, "Public holiday in West Bengal for Sri Ram Navami.")
        addH(2025, 4, 11, "Mahavir Jayanti", "Mahavir Jayanti", true, HolidayCategory.GOVT_HOLIDAY, "Birth anniversary of Lord Mahavir.")
        addH(2025, 4, 18, "Good Friday", "Good Friday", true, HolidayCategory.GOVT_HOLIDAY, "Holy Good Friday commemorating the sacrifice of Jesus Christ.")
        addH(2025, 5, 12, "Buddha Purnima", "Buddha Purnima", true, HolidayCategory.GOVT_HOLIDAY, "Sacred tithi of Gautama Buddha's birth and enlightenment.")
        addH(2025, 6, 27, "Rath Yatra", "Rath Yatra", true, HolidayCategory.GOVT_HOLIDAY, "Rath Yatra chariot festival of Lord Jagannath.")
        addH(2025, 8, 9, "Raksha Bandhan", "Raksha Bandhan", false, HolidayCategory.FESTIVAL, "Raksha Bandhan festival of brotherhood and harmony.")
        addH(2025, 8, 16, "Sri Krishna Janmashtami", "Janmashtami", true, HolidayCategory.GOVT_HOLIDAY, "Grand celebration of Lord Sri Krishna's birth anniversary.")
        addH(2025, 9, 21, "Mahalaya", "Mahalaya", true, HolidayCategory.GOVT_HOLIDAY, "Advent of Devi Paksha and Amavasya Tarpan on Mahalaya.")
        addH(2025, 9, 28, "Durga Puja (Maha Sasthi)", "Durga Puja (Maha Sasthi)", true, HolidayCategory.GOVT_HOLIDAY, "Inauguration of Sharadiya Durga Puja and Kalparambha.")
        addH(2025, 9, 29, "Durga Puja (Maha Saptami)", "Durga Puja (Maha Saptami)", true, HolidayCategory.GOVT_HOLIDAY, "Nabapatrika snan and Maha Saptami worship.")
        addH(2025, 9, 30, "Durga Puja (Maha Ashtami)", "Durga Puja (Maha Ashtami)", true, HolidayCategory.GOVT_HOLIDAY, "Maha Ashtami with pushpanjali and Kumari Puja.")
        addH(2025, 10, 1, "Durga Puja (Maha Nabami)", "Durga Puja (Maha Nabami)", true, HolidayCategory.GOVT_HOLIDAY, "Maha Nabami homa and traditional rituals.")
        addH(2025, 10, 2, "Vijaya Dashami", "Vijaya Dashami", true, HolidayCategory.GOVT_HOLIDAY, "Idol immersion and Subho Bijoya greetings.")
        addH(2025, 10, 6, "Kojagari Lakshmi Puja", "Lakshmi Puja", true, HolidayCategory.GOVT_HOLIDAY, "Worship of Goddess Lakshmi on Kojagari full moon night.")
        addH(2025, 10, 20, "Kali Puja & Diwali", "Kali Puja & Diwali", true, HolidayCategory.GOVT_HOLIDAY, "Shyama Puja and the dazzling lights of Diwali.")
        addH(2025, 10, 23, "Bhratridwitiya / Bhai Phota", "Bhai Phota", true, HolidayCategory.GOVT_HOLIDAY, "Praying for brothers' well-being with traditional Bhai Phota rituals.")
        addH(2025, 10, 28, "Chhath Puja", "Chhath Puja", true, HolidayCategory.GOVT_HOLIDAY, "Evening offerings during the sacred Chhath fast.")
        addH(2025, 11, 5, "Guru Nanak Jayanti", "Guru Nanak Jayanti", true, HolidayCategory.GOVT_HOLIDAY, "Birth anniversary celebration of Sri Guru Nanak Dev Ji.")

        // --- 2026 ---
        addH(2026, 1, 23, "Saraswati Puja / Vasant Panchami", "Saraswati Puja", true, HolidayCategory.GOVT_HOLIDAY, "Worship of Goddess Saraswati, goddess of wisdom, coinciding with Netaji Jayanti.")
        addH(2026, 1, 24, "Saraswati Puja (Addl. Holiday)", "Saraswati Puja (Addl)", true, HolidayCategory.GOVT_HOLIDAY, "Additional government holiday following Saraswati Puja.")
        addH(2026, 2, 15, "Maha Shivratri", "Maha Shivratri", true, HolidayCategory.GOVT_HOLIDAY, "Sacred night of worshiping Lord Shiva.")
        addH(2026, 3, 3, "Doljatra", "Doljatra", true, HolidayCategory.GOVT_HOLIDAY, "Spring festival of colors, Doljatra.")
        addH(2026, 3, 4, "Holi", "Holi", true, HolidayCategory.GOVT_HOLIDAY, "Joyous Holi festival and government holiday.")
        addH(2026, 3, 27, "Sri Ram Navami", "Ram Navami", true, HolidayCategory.GOVT_HOLIDAY, "Birth anniversary of Lord Sri Rama.")
        addH(2026, 3, 31, "Mahavir Jayanti", "Mahavir Jayanti", true, HolidayCategory.GOVT_HOLIDAY, "Birth anniversary of Jain Tirthankara Lord Mahavir.")
        addH(2026, 4, 3, "Good Friday", "Good Friday", true, HolidayCategory.GOVT_HOLIDAY, "Holy Good Friday commemorating Jesus Christ's sacrifice.")
        addH(2026, 5, 31, "Buddha Purnima", "Buddha Purnima", true, HolidayCategory.GOVT_HOLIDAY, "Sacred full moon day of Tathagata Gautama Buddha.")
        addH(2026, 7, 16, "Rath Yatra", "Rath Yatra", true, HolidayCategory.GOVT_HOLIDAY, "Rath Yatra festival of Lord Sri Jagannath.")
        addH(2026, 8, 28, "Raksha Bandhan", "Raksha Bandhan", false, HolidayCategory.FESTIVAL, "Raksha Bandhan and Day of Harmony.")
        addH(2026, 9, 4, "Sri Krishna Janmashtami", "Janmashtami", true, HolidayCategory.GOVT_HOLIDAY, "Sri Krishna Janmashtami grand festival.")
        addH(2026, 10, 10, "Mahalaya", "Mahalaya", true, HolidayCategory.GOVT_HOLIDAY, "Auspicious beginning of Devi Paksha and Tarpan tithi.")
        addH(2026, 10, 16, "Durga Puja (Maha Sasthi)", "Durga Puja (Maha Sasthi)", true, HolidayCategory.GOVT_HOLIDAY, "Bodhon and the joyful start of Sharadotsav.")
        addH(2026, 10, 17, "Durga Puja (Maha Saptami)", "Durga Puja (Maha Saptami)", true, HolidayCategory.GOVT_HOLIDAY, "Nabapatrika entrance and Saptami puja.")
        addH(2026, 10, 18, "Durga Puja (Maha Ashtami)", "Durga Puja (Maha Ashtami)", true, HolidayCategory.GOVT_HOLIDAY, "Maha Ashtami pushpanjali and Sandhi Puja.")
        addH(2026, 10, 19, "Durga Puja (Maha Nabami)", "Durga Puja (Maha Nabami)", true, HolidayCategory.GOVT_HOLIDAY, "Maha Nabami grand yajna and worship.")
        addH(2026, 10, 20, "Vijaya Dashami", "Vijaya Dashami", true, HolidayCategory.GOVT_HOLIDAY, "Vijaya Dashami and immersion of Goddess Durga.")
        addH(2026, 10, 24, "Kojagari Lakshmi Puja", "Lakshmi Puja", true, HolidayCategory.GOVT_HOLIDAY, "Worship of Goddess Lakshmi on Kojagari full moon.")
        addH(2026, 11, 8, "Kali Puja & Diwali", "Kali Puja & Diwali", true, HolidayCategory.GOVT_HOLIDAY, "Worship of Goddess Kali and the festival of lights, Diwali.")
        addH(2026, 11, 11, "Bhratridwitiya / Bhai Phota", "Bhai Phota", true, HolidayCategory.GOVT_HOLIDAY, "Joyful sibling festival with sweets and tilak.")
        addH(2026, 11, 15, "Chhath Puja", "Chhath Puja", true, HolidayCategory.GOVT_HOLIDAY, "Fasting and prayers for the sacred Chhath festival.")
        addH(2026, 11, 24, "Guru Nanak Jayanti", "Guru Nanak Jayanti", true, HolidayCategory.GOVT_HOLIDAY, "Birth anniversary celebration of Sri Guru Nanak Dev Ji.")

        // --- 2027 ---
        addH(2027, 2, 11, "Saraswati Puja / Vasant Panchami", "Saraswati Puja", true, HolidayCategory.GOVT_HOLIDAY, "Worship and pushpanjali for Goddess Saraswati.")
        addH(2027, 3, 6, "Maha Shivratri", "Maha Shivratri", true, HolidayCategory.GOVT_HOLIDAY, "Sacred Maha Shivratri dedicated to Lord Shiva.")
        addH(2027, 3, 22, "Doljatra", "Doljatra", true, HolidayCategory.GOVT_HOLIDAY, "Spring Dol festival and play of colors.")
        addH(2027, 3, 23, "Holi", "Holi", true, HolidayCategory.GOVT_HOLIDAY, "Holi festival and government holiday.")
        addH(2027, 3, 26, "Good Friday", "Good Friday", true, HolidayCategory.GOVT_HOLIDAY, "Holy Good Friday.")
        addH(2027, 4, 15, "Sri Ram Navami", "Ram Navami", true, HolidayCategory.GOVT_HOLIDAY, "Sri Ram Navami.")
        addH(2027, 4, 19, "Mahavir Jayanti", "Mahavir Jayanti", true, HolidayCategory.GOVT_HOLIDAY, "Lord Mahavir Jayanti.")
        addH(2027, 5, 20, "Buddha Purnima", "Buddha Purnima", true, HolidayCategory.GOVT_HOLIDAY, "Buddha Purnima festival.")
        addH(2027, 7, 6, "Rath Yatra", "Rath Yatra", true, HolidayCategory.GOVT_HOLIDAY, "Rath Yatra of Lord Sri Jagannath.")
        addH(2027, 8, 25, "Sri Krishna Janmashtami", "Janmashtami", true, HolidayCategory.GOVT_HOLIDAY, "Birth anniversary of Lord Sri Krishna.")
        addH(2027, 9, 29, "Mahalaya", "Mahalaya", true, HolidayCategory.GOVT_HOLIDAY, "Mahalaya and ancestral Tarpan.")
        addH(2027, 10, 6, "Durga Puja (Maha Sasthi)", "Durga Puja (Maha Sasthi)", true, HolidayCategory.GOVT_HOLIDAY, "Durga Puja Sasthi.")
        addH(2027, 10, 7, "Durga Puja (Maha Saptami)", "Durga Puja (Maha Saptami)", true, HolidayCategory.GOVT_HOLIDAY, "Maha Saptami puja.")
        addH(2027, 10, 8, "Durga Puja (Maha Ashtami)", "Durga Puja (Maha Ashtami)", true, HolidayCategory.GOVT_HOLIDAY, "Maha Ashtami anjali and Sandhi Puja.")
        addH(2027, 10, 9, "Durga Puja (Maha Nabami)", "Durga Puja (Maha Nabami)", true, HolidayCategory.GOVT_HOLIDAY, "Maha Nabami.")
        addH(2027, 10, 10, "Vijaya Dashami", "Vijaya Dashami", true, HolidayCategory.GOVT_HOLIDAY, "Vijaya Dashami.")
        addH(2027, 10, 14, "Kojagari Lakshmi Puja", "Lakshmi Puja", true, HolidayCategory.GOVT_HOLIDAY, "Kojagari Lakshmi Puja.")
        addH(2027, 10, 29, "Kali Puja & Diwali", "Kali Puja & Diwali", true, HolidayCategory.GOVT_HOLIDAY, "Diwali and Kali Puja.")
        addH(2027, 11, 1, "Bhratridwitiya / Bhai Phota", "Bhai Phota", true, HolidayCategory.GOVT_HOLIDAY, "Bhai Phota celebration.")
        addH(2027, 11, 5, "Chhath Puja", "Chhath Puja", true, HolidayCategory.GOVT_HOLIDAY, "Chhath fast and offerings.")
        addH(2027, 11, 14, "Guru Nanak Jayanti", "Guru Nanak Jayanti", true, HolidayCategory.GOVT_HOLIDAY, "Sri Guru Nanak Jayanti.")

        // --- 2028 ---
        addH(2028, 1, 31, "Saraswati Puja / Vasant Panchami", "Saraswati Puja", true, HolidayCategory.GOVT_HOLIDAY, "Worship and pushpanjali for Goddess Saraswati.")
        addH(2028, 2, 23, "Maha Shivratri", "Maha Shivratri", true, HolidayCategory.GOVT_HOLIDAY, "Holy Maha Shivratri.")
        addH(2028, 3, 11, "Doljatra", "Doljatra", true, HolidayCategory.GOVT_HOLIDAY, "Spring Dol festival.")
        addH(2028, 3, 12, "Holi", "Holi", true, HolidayCategory.GOVT_HOLIDAY, "Holi festival.")
        addH(2028, 4, 14, "Good Friday", "Good Friday", true, HolidayCategory.GOVT_HOLIDAY, "Holy Good Friday.")
        addH(2028, 5, 8, "Buddha Purnima", "Buddha Purnima", true, HolidayCategory.GOVT_HOLIDAY, "Buddha Purnima festival.")
        addH(2028, 6, 24, "Rath Yatra", "Rath Yatra", true, HolidayCategory.GOVT_HOLIDAY, "Rath Yatra of Lord Jagannath.")
        addH(2028, 8, 13, "Sri Krishna Janmashtami", "Janmashtami", true, HolidayCategory.GOVT_HOLIDAY, "Sri Krishna Janmashtami.")
        addH(2028, 9, 18, "Mahalaya", "Mahalaya", true, HolidayCategory.GOVT_HOLIDAY, "Mahalaya and ancestral Tarpan.")
        addH(2028, 9, 25, "Durga Puja (Maha Sasthi)", "Durga Puja (Maha Sasthi)", true, HolidayCategory.GOVT_HOLIDAY, "Durga Puja Sasthi.")
        addH(2028, 9, 26, "Durga Puja (Maha Saptami)", "Durga Puja (Maha Saptami)", true, HolidayCategory.GOVT_HOLIDAY, "Maha Saptami.")
        addH(2028, 9, 27, "Durga Puja (Maha Ashtami)", "Durga Puja (Maha Ashtami)", true, HolidayCategory.GOVT_HOLIDAY, "Maha Ashtami.")
        addH(2028, 9, 28, "Durga Puja (Maha Nabami)", "Durga Puja (Maha Nabami)", true, HolidayCategory.GOVT_HOLIDAY, "Maha Nabami.")
        addH(2028, 9, 29, "Vijaya Dashami", "Vijaya Dashami", true, HolidayCategory.GOVT_HOLIDAY, "Vijaya Dashami.")
        addH(2028, 10, 3, "Kojagari Lakshmi Puja", "Lakshmi Puja", true, HolidayCategory.GOVT_HOLIDAY, "Kojagari Lakshmi Puja.")
        addH(2028, 10, 17, "Kali Puja & Diwali", "Kali Puja & Diwali", true, HolidayCategory.GOVT_HOLIDAY, "Diwali and Kali Puja.")
        addH(2028, 10, 20, "Bhratridwitiya / Bhai Phota", "Bhai Phota", true, HolidayCategory.GOVT_HOLIDAY, "Bhai Phota celebration.")
        addH(2028, 10, 24, "Chhath Puja", "Chhath Puja", true, HolidayCategory.GOVT_HOLIDAY, "Chhath Puja.")
        addH(2028, 11, 2, "Guru Nanak Jayanti", "Guru Nanak Jayanti", true, HolidayCategory.GOVT_HOLIDAY, "Guru Nanak Jayanti.")

        // --- 2029 & 2030 Highlights ---
        addH(2029, 2, 18, "Saraswati Puja / Vasant Panchami", "Saraswati Puja", true, HolidayCategory.GOVT_HOLIDAY, "Worship and pushpanjali for Goddess Saraswati.")
        addH(2029, 3, 1, "Doljatra", "Doljatra", true, HolidayCategory.GOVT_HOLIDAY, "Doljatra.")
        addH(2029, 10, 16, "Durga Puja (Maha Ashtami)", "Durga Puja (Maha Ashtami)", true, HolidayCategory.GOVT_HOLIDAY, "Durga Puja Maha Ashtami.")
        addH(2029, 11, 5, "Kali Puja & Diwali", "Kali Puja & Diwali", true, HolidayCategory.GOVT_HOLIDAY, "Kali Puja & Diwali.")

        addH(2030, 2, 7, "Saraswati Puja / Vasant Panchami", "Saraswati Puja", true, HolidayCategory.GOVT_HOLIDAY, "Worship and pushpanjali for Goddess Saraswati.")
        addH(2030, 3, 19, "Doljatra", "Doljatra", true, HolidayCategory.GOVT_HOLIDAY, "Doljatra.")
        addH(2030, 10, 5, "Durga Puja (Maha Ashtami)", "Durga Puja (Maha Ashtami)", true, HolidayCategory.GOVT_HOLIDAY, "Durga Puja Maha Ashtami.")
        addH(2030, 10, 26, "Kali Puja & Diwali", "Kali Puja & Diwali", true, HolidayCategory.GOVT_HOLIDAY, "Kali Puja & Diwali.")
    }

    fun getHolidayIconByName(name: String, engName: String = ""): String {
        val n = (name + " " + engName).lowercase()
        return when {
            n.contains("saraswati") -> "🪕"
            n.contains("durga") || n.contains("mahalaya") || n.contains("dashami") || n.contains("vijaya") -> "🔱"
            n.contains("kali") || n.contains("diwali") -> "🪔"
            n.contains("eid") || n.contains("ramadan") || n.contains("ashura") || n.contains("muharram") || n.contains("milad") || n.contains("shab-e-barat") || n.contains("arafah") -> "🕌"
            n.contains("christmas") -> "🎄"
            n.contains("good friday") || n.contains("easter") -> "✝️"
            n.contains("independence") || n.contains("republic") -> "🇮🇳"
            n.contains("netaji") || n.contains("subhas") || n.contains("gandhi") || n.contains("vivekananda") || n.contains("birsa") -> "🎖️"
            n.contains("rabindra") || n.contains("nazrul") || n.contains("tagore") -> "✍️"
            n.contains("dol") || n.contains("holi") -> "🎨"
            n.contains("baisakh") || n.contains("boishakh") || n.contains("bengali new year") || n.contains("sankranti") -> "🌾"
            n.contains("buddha") || n.contains("mahavir") -> "☸️"
            n.contains("rath") || n.contains("jagannath") -> "🚩"
            n.contains("shiv") -> "🔱"
            n.contains("lakshmi") -> "🪙"
            n.contains("chhath") -> "☀️"
            n.contains("rakhi") || n.contains("raksha") || n.contains("bhai phota") -> "🏵️"
            n.contains("teacher") || n.contains("children") || n.contains("book") || n.contains("education") -> "📚"
            n.contains("worker") || n.contains("may day") -> "⚒️"
            n.contains("guru nanak") -> "🕯️"
            n.contains("vishwakarma") -> "⚙️"
            n.contains("new year") -> "🎉"
            else -> "🎉"
        }
    }

    fun getHolidayNoticeText(holiday: HolidayInfo, date: LocalDate): String {
        val bDate = DateHelper.getWestBengalBengaliDate(date)
        val engDateStr = DateHelper.getEnglishFormattedDate(date)
        val dayOfWeekName = when (date.dayOfWeek) {
            java.time.DayOfWeek.SATURDAY -> "Saturday"
            java.time.DayOfWeek.SUNDAY -> "Sunday"
            java.time.DayOfWeek.MONDAY -> "Monday"
            java.time.DayOfWeek.TUESDAY -> "Tuesday"
            java.time.DayOfWeek.WEDNESDAY -> "Wednesday"
            java.time.DayOfWeek.THURSDAY -> "Thursday"
            java.time.DayOfWeek.FRIDAY -> "Friday"
        }
        return """
📢 *Tuition Batch Notice - Holiday Announcement* 🎓
----------------------------------------
Dear Students and Respected Parents,
We are pleased to inform you that on *${engDateStr} (${dayOfWeekName})* [${bDate.formatShort()}], all our tuition batch classes will remain suspended on the auspicious occasion of *"${holiday.name}"*.

📌 *Significance & Details:*
${holiday.description}

Wishing everyone a joyful and blessed celebration! 💐
- *Tuition Batch*
        """.trimIndent()
    }

    private fun addH(
        year: Int, month: Int, day: Int,
        name: String, engName: String, isPublic: Boolean,
        cat: HolidayCategory, desc: String,
        icon: String = "",
        origin: String = "",
        significance: String = "",
        traditions: String = "",
        academic: String = ""
    ) {
        val date = LocalDate.of(year, month, day)
        val assignedIcon = icon.ifBlank { getHolidayIconByName(name, engName) }
        val academicText = academic.ifBlank {
            if (isPublic) "Under the West Bengal Govt. N.I. Act, schools, colleges, universities, and all government offices will remain closed for the full day. Tuition batches are generally suspended."
            else "Schools and offices will remain open as usual, though special assemblies or tributes may be held."
        }
        movableHolidaysMap[date] = HolidayInfo(
            name = name,
            englishName = engName,
            isPublicHoliday = isPublic,
            category = cat,
            description = desc,
            icon = assignedIcon,
            originAndHistory = origin.ifBlank { desc },
            significance = significance.ifBlank { desc },
            celebrationStyle = traditions,
            academicStatus = academicText,
            traditions = traditions
        )
    }

    private fun makeHoliday(
        name: String,
        englishName: String,
        isPublicHoliday: Boolean,
        category: HolidayCategory,
        description: String,
        icon: String = "",
        origin: String = "",
        significance: String = "",
        celebration: String = "",
        academic: String = ""
    ): HolidayInfo {
        val assignedIcon = icon.ifBlank { getHolidayIconByName(name, englishName) }
        val academicText = academic.ifBlank {
            if (isPublicHoliday) "Under the West Bengal Govt. N.I. Act, schools, colleges, universities, and all government offices will remain closed for the full day. Tuition batches are generally closed."
            else "Schools and tuition batches will remain open as usual, though special tributes or discussions may be held."
        }
        return HolidayInfo(
            name = name,
            englishName = englishName,
            isPublicHoliday = isPublicHoliday,
            category = category,
            description = description,
            icon = assignedIcon,
            originAndHistory = origin.ifBlank { description },
            significance = significance.ifBlank { description },
            celebrationStyle = celebration,
            academicStatus = academicText,
            traditions = celebration
        )
    }

    /**
     * Completely offline perpetual holiday and festival determination for any date in West Bengal
     */
    fun getHolidayForDate(date: LocalDate): HolidayInfo? {
        val month = date.monthValue
        val day = date.dayOfMonth

        // 1. First check registered Hindu / Lunisolar / Movable Gazetted Holidays
        movableHolidaysMap[date]?.let { return it }

        // 2. Fixed Gregorian West Bengal & National Holidays
        when (month) {
            1 -> {
                if (day == 1) return makeHoliday(
                    name = "New Year's Day",
                    englishName = "New Year's Day",
                    isPublicHoliday = true,
                    category = HolidayCategory.GOVT_HOLIDAY,
                    description = "First day of the Gregorian calendar year. Celebrated across West Bengal and designated as a state government holiday.",
                    icon = "🎉",
                    origin = "Roman Emperor Julius Caesar introduced January 1 as the start of the new year in 46 BCE. Later, in 1582, Pope Gregory XIII retained it in the Gregorian calendar.",
                    significance = "An international celebration to leave behind past regrets and begin anew with hope, aspirations, and fresh resolutions.",
                    celebration = "Exchanging greetings with family and friends, picnics, sightseeing, and midnight fireworks."
                )
                if (day == 12) return makeHoliday(
                    name = "Swami Vivekananda Jayanti",
                    englishName = "Swami Vivekananda Jayanti",
                    isPublicHoliday = true,
                    category = HolidayCategory.GOVT_HOLIDAY,
                    description = "Birth anniversary of Swami Vivekananda and National Youth Day. A day to inspire youth with patriotism and self-confidence.",
                    icon = "🎖️",
                    origin = "Born as Narendranath Dutta (Swami Vivekananda) on January 12, 1863, in Simla, Kolkata. His historic 1893 address at the Parliament of the World's Religions in Chicago introduced Vedanta to the world.",
                    significance = "He called upon the youth: 'Arise, awake, and stop not until the goal is reached.' His birthday has been celebrated as National Youth Day since 1985.",
                    celebration = "Morning processions across West Bengal, special prayers at Ramakrishna Mission and schools, sports competitions, and youth conventions."
                )
                if (day == 23) return makeHoliday(
                    name = "Netaji Subhas Chandra Bose Jayanti",
                    englishName = "Netaji Subhas Chandra Bose Jayanti",
                    isPublicHoliday = true,
                    category = HolidayCategory.GOVT_HOLIDAY,
                    description = "Birth anniversary of Netaji Subhas Chandra Bose (Parakram Diwas). A humble tribute to the great hero of India's freedom struggle.",
                    icon = "🇮🇳",
                    origin = "Netaji Subhas Chandra Bose was born on January 23, 1897, in Cuttack. He formed the Azad Hind Fauj (INA) to lead an armed struggle against British imperialism.",
                    significance = "His battle cry 'Give me blood, and I shall give you freedom' propelled India's independence movement to its climax. The Government of India observes this day as 'Parakram Diwas'.",
                    celebration = "Statewide national flag hoisting, siren sounding, parades, garlanding Netaji's portraits, and blood donation camps."
                )
                if (day == 26) return makeHoliday(
                    name = "Republic Day",
                    englishName = "Republic Day",
                    isPublicHoliday = true,
                    category = HolidayCategory.GOVT_HOLIDAY,
                    description = "Republic Day of India. The Constitution of India came into effect on January 26, 1950. National and state government holiday.",
                    icon = "🇮🇳",
                    origin = "On January 26, 1950, the Constitution adopted by the Constituent Assembly came into force, establishing India as a sovereign democratic republic.",
                    significance = "The foundation of the world's largest democracy was laid on this day. The Constitution symbolizes every citizen's fundamental rights, equality, and sovereignty.",
                    celebration = "Grand military parades and cultural processions at Kartavya Path in Delhi and Red Road in Kolkata, with flag hoisting and patriotic songs in all schools and colleges."
                )
            }
            2 -> {
                if (day == 21) return makeHoliday(
                    name = "International Mother Language Day",
                    englishName = "International Mother Language Day",
                    isPublicHoliday = false,
                    category = HolidayCategory.OBSERVANCE,
                    description = "Global observance of International Mother Language Day and Amar Ekushey, honoring those who sacrificed their lives for the dignity of their mother tongue.",
                    icon = "🗣️",
                    origin = "On February 21, 1952, Salam, Barkat, Rafiq, Jabbar, and others were martyred defending the right to the Bengali language. UNESCO recognized this day globally in 1999.",
                    significance = "A unique global inspiration to preserve linguistic diversity and honor mother languages.",
                    celebration = "Morning processions, laying wreaths at Shaheed Minar, literary gatherings, poetry recitations, and discussions on Bengali language enrichment."
                )
            }
            5 -> {
                if (day == 1) return makeHoliday(
                    name = "May Day / International Workers' Day",
                    englishName = "May Day / International Workers' Day",
                    isPublicHoliday = true,
                    category = HolidayCategory.GOVT_HOLIDAY,
                    description = "World Workers' Day commemorating the rights and sacrifices of working people. Full public holiday in West Bengal.",
                    icon = "⚒️",
                    origin = "Observed in memory of the workers who sacrificed their lives during the May 1, 1886 movement for an 8-hour workday at Haymarket Square in Chicago, USA.",
                    significance = "A symbol of the dignity of labor, fair rights, and the unity and solidarity of working people worldwide.",
                    celebration = "Rallies by labor unions, red flag processions, seminars, and cultural programs."
                )
                if (day == 9) return makeHoliday(
                    name = "Rabindra Jayanti",
                    englishName = "Rabindra Jayanti",
                    isPublicHoliday = true,
                    category = HolidayCategory.GOVT_HOLIDAY,
                    description = "Birth anniversary of Nobel laureate Rabindranath Tagore (25th Boishakh). Observed across West Bengal with songs, poetry, drama, and a government holiday.",
                    icon = "✍️",
                    origin = "Rabindranath Tagore, Asia's first Nobel laureate in literature, was born on 25th Boishakh 1268 BS (May 7, 1861) at Jorasanko Thakurbari in Kolkata.",
                    significance = "Tagore is the soul of Bengali intellect, emotion, philosophy, and culture. His works are a priceless treasure of world literature.",
                    celebration = "Celebrated at Jorasanko Thakurbari and Santiniketan with Rabindra Sangeet, dance dramas, and poetry recitations."
                )
            }
            8 -> {
                if (day == 15) return makeHoliday(
                    name = "Independence Day",
                    englishName = "Independence Day",
                    isPublicHoliday = true,
                    category = HolidayCategory.GOVT_HOLIDAY,
                    description = "India gained independence from British rule on August 15, 1947. Full national and West Bengal government holiday.",
                    icon = "🇮🇳",
                    origin = "After nearly 200 years of struggle and the sacrifice of countless martyrs, India achieved freedom from British rule at midnight on August 15, 1947.",
                    significance = "A symbol of breaking the chains of subjugation and ushering in a new dawn of patriotism and national unity.",
                    celebration = "National flag hoisting by the Prime Minister at Red Fort in Delhi and the Chief Minister in Kolkata, distribution of sweets, and patriotic songs."
                )
            }
            9 -> {
                if (day == 5) return makeHoliday(
                    name = "Teachers' Day",
                    englishName = "Teachers' Day",
                    isPublicHoliday = false,
                    category = HolidayCategory.OBSERVANCE,
                    description = "A special day of respect and gratitude to teachers on the birth anniversary of Dr. Sarvepalli Radhakrishnan.",
                    icon = "📚",
                    origin = "Celebrated since 1962 in honor of the birthday of Dr. Sarvepalli Radhakrishnan (September 5, 1888), India's second President, noted philosopher, and educationist.",
                    significance = "Honoring the immense contribution of teachers and mentors in building society and shaping future generations.",
                    celebration = "Students presenting gifts and flowers to teachers, educational skits, and cultural programs."
                )
                if (day == 17) return makeHoliday(
                    name = "Vishwakarma Puja",
                    englishName = "Vishwakarma Puja",
                    isPublicHoliday = false,
                    category = HolidayCategory.FESTIVAL,
                    description = "Worship of Lord Vishwakarma, the divine architect. Celebrated in factories, workshops, and construction sites, along with kite flying.",
                    icon = "⚙️",
                    origin = "According to Hindu mythology, Lord Vishwakarma is the divine architect of heaven, celestial weapons, and all engineering crafts.",
                    significance = "Honoring the sanctity of tools and machinery, and offering devotion to labor and technical excellence.",
                    celebration = "Puja rituals in factories and workshops, prasad distribution, and colorful kite-flying competitions across the sky."
                )
            }
            10 -> {
                if (day == 2) return makeHoliday(
                    name = "Mahatma Gandhi Jayanti",
                    englishName = "Mahatma Gandhi Jayanti",
                    isPublicHoliday = true,
                    category = HolidayCategory.GOVT_HOLIDAY,
                    description = "Birth anniversary of Mahatma Gandhi, Father of the Nation, and International Day of Non-Violence. National and government holiday.",
                    icon = "🎖️",
                    origin = "Mohandas Karamchand Gandhi was born on October 2, 1869, in Porbandar, Gujarat. He guided the world through Satyagraha and non-violent resistance.",
                    significance = "A symbol of non-violence, truth, and self-respect. The United Nations declared this day the 'International Day of Non-Violence'.",
                    celebration = "Prayer meetings at Raj Ghat in Delhi and Gandhi Ghat in West Bengal, spinning khadi, and singing Ramdhun."
                )
            }
            11 -> {
                if (day == 14) return makeHoliday(
                    name = "Children's Day",
                    englishName = "Children's Day",
                    isPublicHoliday = false,
                    category = HolidayCategory.OBSERVANCE,
                    description = "A day celebrating children's rights and joy on the birth anniversary of Pandit Jawaharlal Nehru.",
                    icon = "🎈",
                    origin = "Birthday of India's first Prime Minister, Pandit Jawaharlal Nehru (November 14, 1889), affectionately called 'Chacha Nehru' by children.",
                    significance = "A reminder of society's responsibility toward children's education, nutrition, safety, and loving upbringing.",
                    celebration = "Sports competitions, quizzes, plays, and distribution of sweets for children in schools."
                )
                if (day == 15) return makeHoliday(
                    name = "Birsa Munda Jayanti",
                    englishName = "Birsa Munda Jayanti",
                    isPublicHoliday = true,
                    category = HolidayCategory.GOVT_HOLIDAY,
                    description = "Birth anniversary of tribal freedom fighter Dharti Aaba Bhagwan Birsa Munda. Public holiday in West Bengal.",
                    icon = "🏹",
                    origin = "Born on November 15, 1875, tribal liberation hero Birsa Munda led the 'Ulgulan' (rebellion) against British rule and landlord exploitation.",
                    significance = "An enduring inspiration for indigenous rights over water, forest, and land, as well as India's freedom struggle.",
                    celebration = "Tribal cultural festivals, archery displays, and official tributes."
                )
            }
            12 -> {
                if (day == 25) return makeHoliday(
                    name = "Christmas Day",
                    englishName = "Christmas Day",
                    isPublicHoliday = true,
                    category = HolidayCategory.GOVT_HOLIDAY,
                    description = "Birth anniversary of Lord Jesus Christ, spreading the message of harmony, peace, and forgiveness. Celebrated with festive lights and a public holiday in West Bengal.",
                    icon = "🎄",
                    origin = "Lord Jesus Christ, savior of humanity, was born to Virgin Mary in a manger in Bethlehem.",
                    significance = "Spreading the message of love, forgiveness, peace, and universal brotherhood.",
                    celebration = "Illuminations on Park Street in Kolkata, midnight mass at St. Paul's Cathedral, carol singing, Christmas cakes, and Santa Claus gifts."
                )
                if (day == 31) return makeHoliday(
                    name = "New Year's Eve",
                    englishName = "New Year's Eve",
                    isPublicHoliday = false,
                    category = HolidayCategory.OBSERVANCE,
                    description = "The final day of the outgoing year. Preparations to welcome the new year with joy and good wishes.",
                    icon = "✨",
                    origin = "Observed according to the Roman calendar tradition as the final sunset and closing night of the year.",
                    significance = "Reflecting on memories of the passing year and exchanging wishes for the year ahead.",
                    celebration = "Family gatherings, evening get-togethers, and countdown parties."
                )
            }
        }

        // 3. Bengali Solar Calendar Holidays (West Bengal Rules)
        val bDate = DateHelper.getWestBengalBengaliDate(date)
        if ((bDate.monthName.equals("Boishakh", ignoreCase = true) || bDate.monthName.equals("Baishakh", ignoreCase = true)) && bDate.day == 1) {
            return makeHoliday(
                name = "Poila Baisakh / Bengali New Year",
                englishName = "Poila Baisakh / Bengali New Year",
                isPublicHoliday = true,
                category = HolidayCategory.GOVT_HOLIDAY,
                description = "Major cultural and universal festival of Bengalis. Celebrated with grandeur across West Bengal with new ledger books (Haalkhata) and sweets.",
                icon = "🌾",
                origin = "Mughal Emperor Akbar introduced the Fasli calendar in 1584 CE by harmonizing solar and lunar calendars for revenue collection, which later evolved into Bangabda (Bengali Era).",
                significance = "A celebration of Bengali identity, culture, and prosperity. Merchants open new Haalkhata ledgers and settle old accounts to start anew.",
                celebration = "Wearing new clothes, morning Mangal Shobhajatra, Haalkhata with sweets for customers, traditional ilish-khichuri, and cultural programs."
            )
        }
        if (bDate.monthName.equals("Chaitra", ignoreCase = true) && (bDate.day >= 30 || (date.monthValue == 4 && date.dayOfMonth in 13..14))) {
            return makeHoliday(
                name = "Chaitra Sankranti & Charak Puja",
                englishName = "Chaitra Sankranti",
                isPublicHoliday = true,
                category = HolidayCategory.GOVT_HOLIDAY,
                description = "The last day of the Bengali year. Folk traditions of Neel Puja and rural Charak fairs; a West Bengal state government holiday.",
                icon = "🎪",
                origin = "Observed as the sun transitions from Pisces (Meen) to Aries (Mesh). In Bengal's folk culture, Gajan and Charak fairs have ancient roots in Lord Shiva worship.",
                significance = "Observing vows to ward off all negativity of the outgoing year and welcome good fortune in the new year.",
                celebration = "Spinning on the Charak pole, Shiva's symbolic wedding in Neel Puja, and rural fairs."
            )
        }
        if ((bDate.monthName.equals("Boishakh", ignoreCase = true) || bDate.monthName.equals("Baishakh", ignoreCase = true)) && bDate.day == 25 && date.dayOfMonth != 9) {
            return makeHoliday(
                name = "Rabindra Jayanti (25th Boishakh)",
                englishName = "Rabindra Jayanti",
                isPublicHoliday = true,
                category = HolidayCategory.GOVT_HOLIDAY,
                description = "Sacred birth anniversary of Rabindranath Tagore on 25th Boishakh. Cultural tributes and holiday across West Bengal.",
                icon = "✍️",
                origin = "Born on 25th Boishakh 1268 BS at Jorasanko Thakurbari in Kolkata.",
                significance = "Universal tribute to the literary and musical legacy of Rabindranath Tagore.",
                celebration = "Morning processions, Rabindra Sangeet recitals, and cultural festivals."
            )
        }
        if ((bDate.monthName.equals("Jyoishtho", ignoreCase = true) || bDate.monthName.equals("Jaishtha", ignoreCase = true)) && bDate.day == 11) {
            return makeHoliday(
                name = "Kazi Nazrul Islam Jayanti",
                englishName = "Kazi Nazrul Islam Jayanti",
                isPublicHoliday = false,
                category = HolidayCategory.OBSERVANCE,
                description = "Birth anniversary of Rebel Poet Kazi Nazrul Islam (11th Jyoishtho). Tributes to the poet of equality, love, and rebellion.",
                icon = "🎺",
                origin = "Born on 11th Jyoishtho 1306 BS (May 24, 1899) in Churulia village, Bardhaman.",
                significance = "His fiery, creative voice against injustice, oppression, and communalism continues to inspire generations.",
                celebration = "Nazrul Geeti concerts, poetry recitations, and commemorative seminars."
            )
        }

        // 4. Islamic Hijri Calendar Holidays (Perpetually computed via HijrahDate)
        val hDate = DateHelper.getArabicHijriDate(date)
        val hMonth = hDate.monthName
        val hDay = hDate.day

        if (hMonth.equals("Shawwal", ignoreCase = true) && hDay == 1) {
            return makeHoliday(
                name = "Eid-ul-Fitr",
                englishName = "Eid-ul-Fitr",
                isPublicHoliday = true,
                category = HolidayCategory.GOVT_HOLIDAY,
                description = "Major Islamic festival marking the end of a month of fasting with the sighting of the Shawwal moon. Full public holiday in West Bengal.",
                icon = "🕌",
                origin = "Prophet Muhammad (PBUH) instituted the celebration of Eid-ul-Fitr in Medina in the 2nd year of Hijri as a divine gift at the conclusion of Ramadan fasting.",
                significance = "A day of equality and harmony, bridging rich and poor through Zakat al-Fitr (charity) to the needy.",
                celebration = "Large Eidgah congregations, warm embraces, visiting relatives, and feasting on vermicelli (semai) and festive delicacies."
            )
        }
        if (hMonth.equals("Shawwal", ignoreCase = true) && hDay == 2) {
            return makeHoliday(
                name = "Eid-ul-Fitr (Addl. Holiday)",
                englishName = "Eid-ul-Fitr (Addl Day)",
                isPublicHoliday = true,
                category = HolidayCategory.GOVT_HOLIDAY,
                description = "Additional West Bengal state government holiday to continue Eid celebrations and share joy with relatives.",
                icon = "🌙",
                origin = "State government holiday designated to extend Eid festivities and family gatherings.",
                significance = "Strengthening family bonds and fostering harmony.",
                celebration = "Family get-togethers and outings."
            )
        }
        if ((hMonth.equals("Zilhajj", ignoreCase = true) || hMonth.equals("Dhul Hijjah", ignoreCase = true) || hMonth.equals("Dhu al-Hijjah", ignoreCase = true)) && hDay == 9) {
            return makeHoliday(
                name = "Day of Arafah / Hajj",
                englishName = "Day of Arafah",
                isPublicHoliday = false,
                category = HolidayCategory.FESTIVAL,
                description = "The core ritual of Hajj when pilgrims gather at the Plain of Arafah. A blessed day of repentance and forgiveness.",
                icon = "🕋",
                origin = "Associated with Prophet Ibrahim (AS) and Prophet Muhammad (PBUH), who delivered his historic Farewell Sermon at the Plain of Arafah.",
                significance = "Symbol of global Muslim unity and the greatest day for seeking forgiveness of sins; fasting on this day is highly virtuous.",
                celebration = "Voluntary fasting, istighfar, and special prayers for world peace."
            )
        }
        if ((hMonth.equals("Zilhajj", ignoreCase = true) || hMonth.equals("Dhul Hijjah", ignoreCase = true) || hMonth.equals("Dhu al-Hijjah", ignoreCase = true)) && hDay == 10) {
            return makeHoliday(
                name = "Eid-ul-Adha / Bakrid",
                englishName = "Eid-ul-Adha / Bakrid",
                isPublicHoliday = true,
                category = HolidayCategory.GOVT_HOLIDAY,
                description = "Festival of Sacrifice commemorating Prophet Ibrahim's (AS) devotion. A festival of sacrifice, obedience, and humanity; public holiday in West Bengal.",
                icon = "🐑",
                origin = "In complete obedience to God's command, Prophet Ibrahim (AS) was prepared to sacrifice his son Ismail (AS). Qurbani is observed worldwide in commemoration of his devotion.",
                significance = "Surrendering one's ego to God and showing compassion by sharing meat with the poor and needy.",
                celebration = "Eid prayers, animal sacrifice (Qurbani), and distributing meat in three portions among family, relatives, and the underprivileged."
            )
        }
        if ((hMonth.equals("Zilhajj", ignoreCase = true) || hMonth.equals("Dhul Hijjah", ignoreCase = true) || hMonth.equals("Dhu al-Hijjah", ignoreCase = true)) && hDay == 11) {
            return makeHoliday(
                name = "Eid-ul-Adha (Addl. Holiday)",
                englishName = "Eid-ul-Adha (Addl Day)",
                isPublicHoliday = true,
                category = HolidayCategory.GOVT_HOLIDAY,
                description = "Additional West Bengal government holiday on the occasion of Eid-ul-Adha.",
                icon = "🌙",
                origin = "Additional holiday to facilitate the smooth observance of Eid-ul-Adha rituals.",
                significance = "Distributing Qurbani meat and fulfilling kinship duties.",
                celebration = "Gatherings with relatives and friends."
            )
        }
        if (hMonth.equals("Muharram", ignoreCase = true) && hDay == 10) {
            return makeHoliday(
                name = "Muharram / Ashura",
                englishName = "Muharram / Ashura",
                isPublicHoliday = true,
                category = HolidayCategory.GOVT_HOLIDAY,
                description = "Holy Ashura, commemorating the historic sacrifice and martyrdom of Imam Hussain (RA) at Karbala. Public holiday in West Bengal.",
                icon = "🏴",
                origin = "On 10th Muharram 61 AH, Imam Hussain (RA), beloved grandson of the Prophet, was martyred at Karbala standing up for truth and justice against tyranny.",
                significance = "Standing firm against injustice and oppression, and drawing inspiration from selfless sacrifice.",
                celebration = "Voluntary fasting, Tazia processions, reciting Marsiya, and commemorative gatherings."
            )
        }
        if ((hMonth.equals("Rabi-ul-Awwal", ignoreCase = true) || hMonth.equals("Rabi' al-Awwal", ignoreCase = true) || hMonth.equals("Rabi al-Awwal", ignoreCase = true)) && hDay == 12) {
            return makeHoliday(
                name = "Fateha-Doaz-Daham / Eid Milad-un-Nabi",
                englishName = "Eid Milad-un-Nabi",
                isPublicHoliday = true,
                category = HolidayCategory.GOVT_HOLIDAY,
                description = "Birth and passing anniversary of Prophet Muhammad (PBUH). A day filled with messages of peace and love; public holiday in West Bengal.",
                icon = "🕌",
                origin = "On 12th Rabi-ul-Awwal 570 CE, Prophet Muhammad (PBUH) was born in Mecca and passed away at the age of 63 on the same date.",
                significance = "Reviving the character, ideals, and teachings of the final messenger of peace for humanity.",
                celebration = "Jashn-e-Juloos (peaceful processions), Milad gatherings, reciting Durood, and distributing tabarruk."
            )
        }
        if ((hMonth.equals("Sha'ban", ignoreCase = true) || hMonth.equals("Shaban", ignoreCase = true)) && hDay == 15) {
            return makeHoliday(
                name = "Shab-e-Barat",
                englishName = "Shab-e-Barat",
                isPublicHoliday = true,
                category = HolidayCategory.GOVT_HOLIDAY,
                description = "Laylatul Barat or the Night of Forgiveness. A night of voluntary prayers, Quran recitation, and supplication; public holiday in West Bengal.",
                icon = "✨",
                origin = "According to Hadith, on the mid-night of Sha'ban, Allah looks upon His creation with mercy and grants forgiveness to many.",
                significance = "Repentance, self-purification, and praying to Allah for future blessings.",
                celebration = "Night-long prayers in mosques, visiting graves, sharing halwa-roti, and fasting the next day."
            )
        }
        if ((hMonth.equals("Ramadan", ignoreCase = true) || hMonth.equals("Ramzan", ignoreCase = true)) && hDay == 1) {
            return makeHoliday(
                name = "First Day of Ramadan",
                englishName = "First Day of Ramadan",
                isPublicHoliday = false,
                category = HolidayCategory.FESTIVAL,
                description = "Beginning of the holy month of Ramadan—a month of restraint, fasting, and divine mercy.",
                icon = "🌙",
                origin = "Fasting is the third pillar of Islam. The Holy Quran was revealed during the month of Ramadan as guidance for humanity.",
                significance = "Attaining Taqwa (God-consciousness), empathizing with the hungry, and practicing self-discipline.",
                celebration = "Eating Suhoor, offering Taraweeh prayers, and reciting the Quran."
            )
        }
        if ((hMonth.equals("Ramadan", ignoreCase = true) || hMonth.equals("Ramzan", ignoreCase = true)) && hDay == 27) {
            return makeHoliday(
                name = "Shab-e-Qadr / Laylatul Qadr",
                englishName = "Shab-e-Qadr",
                isPublicHoliday = false,
                category = HolidayCategory.FESTIVAL,
                description = "The Night of Power, better than a thousand months. The Holy Quran was revealed on this blessed night.",
                icon = "📖",
                origin = "Surah Al-Qadr of the Holy Quran states: 'The Night of Decree is better than a thousand months.' Angels descend to earth with peace and blessings.",
                significance = "A uniquely blessed opportunity to seek forgiveness for all past sins.",
                celebration = "Night-long Tahajjud prayers in mosques, Quran recitation, dhikr, and heartfelt supplication."
            )
        }

        return null
    }

    /**
     * Generate calendar day data for all days in a given month
     */
    fun getCalendarDaysForMonth(yearMonth: YearMonth): List<CalendarDayData> {
        val daysInMonth = yearMonth.lengthOfMonth()
        val today = LocalDate.now()
        val result = ArrayList<CalendarDayData>(daysInMonth)

        for (day in 1..daysInMonth) {
            val date = yearMonth.atDay(day)
            val bDate = DateHelper.getWestBengalBengaliDate(date)
            val hDate = DateHelper.getArabicHijriDate(date)
            val holiday = getHolidayForDate(date)

            result.add(
                CalendarDayData(
                    date = date,
                    englishDay = day,
                    bengaliDate = bDate,
                    hijriDate = hDate,
                    holiday = holiday,
                    isSunday = date.dayOfWeek == java.time.DayOfWeek.SUNDAY,
                    isFriday = date.dayOfWeek == java.time.DayOfWeek.FRIDAY,
                    isToday = date == today
                )
            )
        }
        return result
    }

    /**
     * List of all holidays and festivals for a given month
     */
    fun getHolidaysForMonth(yearMonth: YearMonth): List<Pair<LocalDate, HolidayInfo>> {
        val days = getCalendarDaysForMonth(yearMonth)
        return days.filter { it.holiday != null }.map { it.date to it.holiday!! }
    }

    /**
     * List of major West Bengal government holidays for the entire year
     */
    fun getAnnualGovtHolidays(year: Int): List<Pair<LocalDate, HolidayInfo>> {
        val result = mutableListOf<Pair<LocalDate, HolidayInfo>>()
        for (month in 1..12) {
            val ym = YearMonth.of(year, month)
            for (day in 1..ym.lengthOfMonth()) {
                val d = ym.atDay(day)
                val h = getHolidayForDate(d)
                if (h != null && h.isPublicHoliday) {
                    result.add(d to h)
                }
            }
        }
        return result.distinctBy { it.second.name }
    }
}
