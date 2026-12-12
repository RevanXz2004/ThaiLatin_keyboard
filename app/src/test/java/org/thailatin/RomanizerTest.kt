package org.thailatin

import org.junit.Assert.assertEquals
import org.junit.Test

class RomanizerTest {
    @Test fun words() = mapOf(
        "กา" to "ka", "ฉัน" to "chan", "ครับ" to "khrap", "ค่ะ" to "kha", "คน" to "khon",
        "สวย" to "suai", "ความ" to "khwam", "เรียน" to "rian", "แมว" to "maeo",
        "สบาย" to "sabai", "สวัสดี" to "sawatdi", "น้ำ" to "nam"
    ).forEach { (th, latin) -> assertEquals(th, latin, Romanizer.romanize(th)) }

    @Test fun rowSizesMatch() = Layout.normal.indices.forEach {
        assertEquals("baris $it", Layout.normal[it].length, Layout.shift[it].length)
    }
}
