package com.kaguya.comicsviewer.util

import org.junit.Assert.assertEquals
import org.junit.Test

class ComicFilenameParserTest {

    @Test
    fun `user examples`() {
        assertEquals(
            ParsedComicName("23.4ド (イチリ)", "ボクの理想の異世界生活 Illustrations 2 (オリジナル)"),
            ComicFilenameParser.parse("[23.4ド (イチリ)] ボクの理想の異世界生活 Illustrations 2 (オリジナル)")
        )
        assertEquals(
            ParsedComicName("doumou", "夏と箱 (COMIC Shingeki 2017-09)"),
            ComicFilenameParser.parse("[doumou] 夏と箱 (COMIC Shingeki 2017-09) [Chinese] [丧尸汉化] [Digital]")
        )
        assertEquals(
            ParsedComicName("うさ城まに", "私、先輩のこと好きでした"),
            ComicFilenameParser.parse("(うさ城まに) 私、先輩のこと好きでした [中国翻訳] [DL版] [白杨汉化组]")
        )
        assertEquals(
            ParsedComicName("ATF Maker (Tsubaki)", "Black Gold Saw"),
            ComicFilenameParser.parse("ATF Maker (Tsubaki) - Black Gold Saw")
        )
        assertEquals(
            ParsedComicName("Bangni 邦尼", "情色漫畫老師 和泉紗霧"),
            ComicFilenameParser.parse("Bangni 邦尼 - 情色漫畫老師 和泉紗霧")
        )
        assertEquals(
            ParsedComicName("稚乖画册", "赤西夜夜 - 女仆"),
            ComicFilenameParser.parse("稚乖画册 - 赤西夜夜 - 女仆")
        )
    }

    @Test
    fun `leading date and time are excluded`() {
        assertEquals(
            ParsedComicName("doumou", "夏と箱"),
            ComicFilenameParser.parse("2023-04-01 [doumou] 夏と箱 [Digital]")
        )
        assertEquals(
            ParsedComicName("Artist", "Title"),
            ComicFilenameParser.parse("[2023.04.01] [Artist] Title")
        )
        assertEquals(
            ParsedComicName("Artist", "Title"),
            ComicFilenameParser.parse("20230401 - Artist - Title")
        )
        assertEquals(
            ParsedComicName("Artist", "Title"),
            ComicFilenameParser.parse("2023年4月5日 (Artist) Title")
        )
        assertEquals(
            ParsedComicName("Artist", "Title"),
            ComicFilenameParser.parse("12:30 [Artist] Title")
        )
        assertEquals(
            ParsedComicName(ComicFilenameParser.UNKNOWN_ARTIST, "Some Comic Title"),
            ComicFilenameParser.parse("2023-04-01 Some Comic Title [Chinese]")
        )
    }

    @Test
    fun `unknown artist keeps full name excluding leading date and trailing tags`() {
        assertEquals(
            ParsedComicName(ComicFilenameParser.UNKNOWN_ARTIST, "孤独摇滚 第1卷"),
            ComicFilenameParser.parse("孤独摇滚 第1卷 [Chinese]")
        )
        assertEquals(
            ParsedComicName(ComicFilenameParser.UNKNOWN_ARTIST, "No Artist Here"),
            ComicFilenameParser.parse("No Artist Here")
        )
        assertEquals(
            ParsedComicName(ComicFilenameParser.UNKNOWN_ARTIST, "Title With [Special] Note"),
            ComicFilenameParser.parse("Title With [Special] Note")
        )
    }

    @Test
    fun `metadata tags at start are skipped`() {
        assertEquals(
            ParsedComicName("Circle (Author)", "Work Title"),
            ComicFilenameParser.parse("[Chinese] [Circle (Author)] Work Title [Digital]")
        )
        assertEquals(
            ParsedComicName("Author", "Work Title"),
            ComicFilenameParser.parse("[Vol.1] [Author] Work Title")
        )
    }

    @Test
    fun `whitespace and separators are normalized`() {
        assertEquals(
            ParsedComicName("画师", "正式标题"),
            ComicFilenameParser.parse("画师\u3000-\u3000正式标题")
        )
        assertEquals(
            ParsedComicName("Artist", "Title"),
            ComicFilenameParser.parse("[Artist]  -  Title  ")
        )
        assertEquals(
            ParsedComicName(ComicFilenameParser.UNKNOWN_ARTIST, ComicFilenameParser.UNKNOWN_ARTIST),
            ComicFilenameParser.parse("   ")
        )
    }

    @Test
    fun `reclean after manual artist edit`() {
        assertEquals(
            "夏と箱 (COMIC Shingeki 2017-09)",
            ComicFilenameParser.reclean(
                "[doumou] 夏と箱 (COMIC Shingeki 2017-09) [Chinese] [丧尸汉化] [Digital]",
                "doumou 修正"
            )
        )
        assertEquals(
            "ボクの理想の異世界生活 Illustrations 2 (オリジナル)",
            ComicFilenameParser.reclean(
                "[23.4ド (イチリ)] ボクの理想の異世界生活 Illustrations 2 (オリジナル)",
                "イチリ"
            )
        )
        assertEquals(
            "孤独摇滚 第1卷",
            ComicFilenameParser.reclean("2023-04-01 孤独摇滚 第1卷 [Chinese]", "某画师")
        )
        assertEquals(
            "Black Gold Saw",
            ComicFilenameParser.reclean("[Chinese] [ATF Maker (Tsubaki)] Black Gold Saw [Digital]", "Tsubaki")
        )
        assertEquals(
            "夏と箱",
            ComicFilenameParser.reclean("[Chinese] [doumou] 夏と箱", "doumou")
        )
    }
}
