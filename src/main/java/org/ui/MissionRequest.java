package org.ui;

import java.util.Map;

/**
 * An illustrated request displayed before a special level.
 *
 * @param speaker the character name
 * @param dialogue the request text
 * @param hint the optional gameplay hint
 * @param artwork the background asset name
 */
record MissionRequest(String speaker, String dialogue, String hint, String artwork) {
    private static final Map<Integer, MissionRequest> BY_LEVEL = Map.of(
            5, new MissionRequest("นักธุรกิจที่ท่าเรือ",
                    "ช่วยเข็นกระเป๋ากับกล่องติดล้อไปที่จุดรับของหน่อยครับ เรือใกล้จะออกแล้ว",
                    "กระเป๋าขยับครั้งละ 2 ช่อง ทั้งสองช่องต้องโล่ง", "mission-businessman"),
            10, new MissionRequest("แม่ค้าในตลาด",
                    "ตลาดใกล้เปิดแล้ว ช่วยเข็นลังผลไม้กับกล่องสินค้าไปที่จุดรับของทีจ้ะ",
                    "ลังผลไม้เข็นได้เฉพาะซ้ายขวา", "mission-market"),
            15, new MissionRequest("ช่างซ่อมเรือ",
                    "ผมต้องใช้อะไหล่สามกล่อง ช่วยพาไปจอดบนช่องดาวให้ครบก่อนเริ่มซ่อมเรือครับ",
                    "ลังอะไหล่เข็นได้เฉพาะขึ้นลง", "mission-repair"),
            20, new MissionRequest("คนรับของที่ท่า",
                    "เรือรอบเย็นกำลังเข้าท่า ช่วยจัดพัสดุสามใบให้พร้อมขนลงเรือทีครับ",
                    "ลังล้อเลื่อนไหลได้สูงสุด 2 ช่อง ถ้าช่องที่สองตันจะหยุดที่ช่องแรก", "mission-dock"),
            25, new MissionRequest("นายท่า",
                    "เหลือพัสดุสี่ใบสุดท้ายแล้ว ช่วยเข็นไปที่จุดส่งให้ครบก่อนปิดโกดังนะ",
                    "ลังประทับตราจะล็อกเมื่อจอดบนดาว กด Z เพื่อย้อนก้าวได้", "mission-master")
    );

    /**
     * Finds the request associated with a campaign level.
     *
     * @param levelNumber the one-based level number
     * @return the mission request or {@code null} for a regular level
     */
    static MissionRequest forLevel(int levelNumber) {
        return BY_LEVEL.get(levelNumber);
    }
}
