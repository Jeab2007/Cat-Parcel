package org.logic;

import java.util.List;

/**
 * A level blueprint with an initial map and a completion rule.
 * Each row has one character per cell. Use {@code #} for walls, a space for floors,
 * and {@code @} for the cat. Parcel markers are {@code C}, {@code R}, {@code B},
 * {@code F}, {@code T}, {@code H}, and {@code M}. Pads use {@code .} for all parcels,
 * {@code c} for cardboard, or {@code r} for rolling crates.
 *
 * @param name the title on the board and map
 * @param order the objective text shown to the player
 * @param rows the rectangular map, stored as an immutable list
 * @param goal the rule that checks completion
 */
public record Level(String name, String order, List<String> rows, LevelGoal goal) {
    /**
     * Creates a level and takes a read-only copy of the map.
     *
     * @param name the display title
     * @param order the objective text
     * @param rows the rectangular map before play
     * @param goal the completion rule
     */
    public Level {
        rows = List.copyOf(rows);
    }

    /** The 25 playable levels in the order shown on the campaign map. */
    public static final List<Level> CAMPAIGN = List.of(
        new Level("พัสดุชิ้นแรก", "เข็นกล่องกระดาษลงช่องรูปกล่อง", List.of(
            "#########",
            "#       #",
            "#   c   #",
            "#   C   #",
            "# @     #",
            "#########"
        ), new CardboardCrateGoal()),
        new Level("เบรกกลางทาง", "เข็นกล่องติดล้อลงช่องรูปล้อ", List.of(
            "#########",
            "#       #",
            "#@R  r  #",
            "#     C #",
            "#       #",
            "#########"
        ), new RollingCrateGoal()),
        new Level("ทางส่งสองใบ", "จอดกล่องทั้งสองให้ตรงรูป", List.of(
            "#########",
            "#     c #",
            "# R  r  #",
            "#     C #",
            "# @   # #",
            "#########"
        ), new AllCratesGoal()),
        // ด่านที่ 4 เป็นต้นไปใช้ใบงานแบบส่งทุกกล่อง
        deliverAll("ทางแคบ", "ส่งกล่องทั้งสองใบให้จอดบนดาว",
            "#########",
            "#       #",
            "## C  # #",
            "# R. .  #",
            "#   @ # #",
            "#########"
        ),
        deliverAll("กระเป๋าก่อนเรือออก", "เข็นกระเป๋าและกล่องติดล้อให้จอดบนดาว",
            "#########",
            "# .   B #",
            "#   .#  #",
            "#  R@## #",
            "# #     #",
            "#########"
        ),
        deliverAll("สลับฝั่ง", "จอดกล่องทั้งสองให้ตรงรูป",
            "#########",
            "#     c@#",
            "# C r   #",
            "# #  R  #",
            "#       #",
            "#########"
        ),
        deliverAll("สองช่องดาว", "ส่งกล่องทั้งสองใบให้จอดบนดาว",
            "#########",
            "##  #  @#",
            "#  R .  #",
            "#  C.   #",
            "#     # #",
            "#########"
        ),
        deliverAll("อ้อมชั้นวาง", "ส่งกล่องทั้งสองใบให้จอดบนดาว",
            "#########",
            "#  @  # #",
            "#.      #",
            "#  RC.  #",
            "#       #",
            "#########"
        ),
        deliverAll("เข็นย้อนทาง", "ส่งกล่องทั้งสองใบให้จอดบนดาว",
            "#########",
            "### #  @#",
            "#   R   #",
            "#   # C #",
            "#  ..   #",
            "#########"
        ),
        deliverAll("ดาวท้ายแถว", "ส่งลังผลไม้และกล่องติดล้อให้จอดบนดาว",
            "#########",
            "# #  .  #",
            "# .F   @#",
            "# R #   #",
            "#   # # #",
            "#########"
        ),
        deliverAll("ล้อผ่านประตู", "ส่งกล่องทั้งสองใบให้จอดบนดาว",
            "#########",
            "#   #   #",
            "#  C .R #",
            "# .     #",
            "#  @  # #",
            "#########"
        ),
        deliverAll("พัสดุใบที่สาม", "วางแผนส่งพัสดุสามใบบนช่องดาว",
            "#########",
            "#   .   #",
            "#  C    #",
            "#    .R #",
            "# @ #.C #",
            "#########"
        ),
        deliverAll("จอดทีละใบ", "วางแผนส่งพัสดุสามใบบนช่องดาว",
            "#########",
            "#    #  #",
            "#C  .   #",
            "#  C R. #",
            "#. # @ ##",
            "#########"
        ),
        deliverAll("ซอกเก็บของ", "วางแผนส่งพัสดุสามใบบนช่องดาว",
            "#########",
            "#       #",
            "# R#   .#",
            "#  C C. #",
            "#     .@#",
            "#########"
        ),
        deliverAll("ทางโค้ง", "ส่งพัสดุสามใบบนดาว",
            "#########",
            "#  .    #",
            "#   R.  #",
            "#@CT   .#",
            "#     # #",
            "#########"
        ),
        deliverAll("แนวกำแพง", "วางแผนส่งพัสดุสามใบบนช่องดาว",
            "#########",
            "#.   .. #",
            "#CC R## #",
            "#  #   @#",
            "#       #",
            "#########"
        ),
        deliverAll("สลับคิวส่ง", "วางแผนส่งพัสดุสามใบบนช่องดาว",
            "#########",
            "#@   #  #",
            "#   RC  #",
            "#.#  .C #",
            "# .     #",
            "#########"
        ),
        deliverAll("จุดพักกล่อง", "วางแผนส่งพัสดุสามใบบนช่องดาว",
            "#########",
            "# @   # #",
            "#  #    #",
            "## .C.R #",
            "#.   C  #",
            "#########"
        ),
        deliverAll("อ้อมทั้งโกดัง", "วางแผนส่งพัสดุสามใบบนช่องดาว",
            "#########",
            "# . @   #",
            "#  .RCC #",
            "#.#     #",
            "#     # #",
            "#########"
        ),
        deliverAll("ดาวสามมุม", "ส่งพัสดุสามใบบนดาว",
            "#########",
            "#    @ .#",
            "#    R ##",
            "# . .CH #",
            "#  #   ##",
            "#########"
        ),
        deliverAll("พัสดุสี่ใบ", "ส่งพัสดุสี่ใบบนช่องดาวพร้อมกัน",
            "#########",
            "#..   R.#",
            "#RC#  #@#",
            "#  C    #",
            "#     #.#",
            "#########"
        ),
        deliverAll("ทางร่วม", "ส่งพัสดุสี่ใบบนช่องดาวพร้อมกัน",
            "#########",
            "##.     #",
            "#. #C#.@#",
            "# CC.#R #",
            "#       #",
            "#########"
        ),
        deliverAll("เปลี่ยนที่จอด", "ส่งพัสดุสี่ใบบนช่องดาวพร้อมกัน",
            "#########",
            "#.   .. #",
            "#CC R## #",
            "#  # C @#",
            "#    .  #",
            "#########"
        ),
        deliverAll("จัดคิวใหม่", "ส่งพัสดุสี่ใบบนช่องดาวพร้อมกัน",
            "#########",
            "##  R.. #",
            "#   C  .#",
            "#  #CC ##",
            "#.@  #  #",
            "#########"
        ),
        deliverAll("เที่ยวส่งสุดท้าย", "ส่งพัสดุสี่ใบบนดาว",
            "#########",
            "##  R.. #",
            "#.  C   #",
            "## #MC ##",
            "#.  @#  #",
            "#########"
        )
    );

    private static Level deliverAll(String name, String order, String... rows) {
        return new Level(name, order, List.of(rows), new AllCratesGoal());
    }
}
