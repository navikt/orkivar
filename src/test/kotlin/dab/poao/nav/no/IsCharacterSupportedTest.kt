package dab.poao.nav.no

import dab.poao.nav.no.pdfgenClient.vaskStringForUgyldigeTegn
import dab.poao.nav.no.pdfgenClient.sanitizeForPdfText
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class IsCharacterSupportedTest: StringSpec({

    "Skal ikke vaske bort japansk hiragana" {
      "heiら".vaskStringForUgyldigeTegn() shouldBe "heiら"
    }

    "Skal vaske bort kinesiske tegn" {
        "før诶简etter".vaskStringForUgyldigeTegn() shouldBe "føretter"
    }

    "Skal vaske bort delte kinesiske tegn og japansk kanji" {
        "体中文 繁體 日本語".vaskStringForUgyldigeTegn() shouldBe "  "
    }

    "Skal vaske bort kinesiske tegn utenfor BMP uten å skade andre tegn" {
        "før\uD840\uDC87😃etter".vaskStringForUgyldigeTegn() shouldBe "før😃etter"
    }

    "Skal bruke erstatning en gang per kinesisk kodepunkt" {
        "诶\uD840\uDC87中".sanitizeForPdfText("?") shouldBe "???"
    }

    "Skal vaske bort grensene i CJK-intervallene og kompatibilitetstegn" {
        val codePoints = listOf(
            0x3400, 0x4DBF, 0x4E00, 0x9FFF, 0xF900, 0xFAFF,
            0x20000, 0x2F800, 0x2FA1F, 0x30000, 0x3FFFF,
        )
        codePoints.forEach { codePoint ->
            val character = String(Character.toChars(codePoint))

            "før${character}etter".vaskStringForUgyldigeTegn() shouldBe "føretter"
        }
    }

    "Skal beholde tegn rett utenfor CJK-intervallene" {
        val codePoints = listOf(0x33FF, 0x4DC0, 0x4DFF, 0xA000, 0xFB00, 0x1FFFF, 0x40000)
        val text = codePoints.joinToString("") { String(Character.toChars(it)) }

        text.vaskStringForUgyldigeTegn() shouldBe text
    }

    "Skal bevare andre skriftsystemer og symboler" {
        val text = "Æøå ら カ မြန်မာ हिन्दी বাংলা ગુજરાતી ♡ ➢ 😃\n\t"

        text.vaskStringForUgyldigeTegn() shouldBe text
    }

    "Skal ikke vaske bort ugyldig Downwards Arrow from Bar (U+21A7)" {
      "hei↧".vaskStringForUgyldigeTegn() shouldBe "hei↧"
    }

    "Skal erstatte pilen U+1F86A med U+2192" {
      "før\uD83E\uDC6Aetter".vaskStringForUgyldigeTegn() shouldBe "før\u2192etter"
    }

    "Skal erstatte U+2981 med bullet U+2022" {
      "hei\u2981".vaskStringForUgyldigeTegn() shouldBe "hei\u2022"
    }

    "Skal erstatte U+F06F med tom firkant U+25A1" {
        "hei \uF06F".vaskStringForUgyldigeTegn() shouldBe "hei \u25A1"
    }

    "Skal erstatte U+F0A7 med fylt firkant U+25A0" {
        "hei \uF0A7".vaskStringForUgyldigeTegn() shouldBe "hei \u25A0"
    }

    "Skal erstatte U+F076 med bullet U+2022" {
        "hei \uF076".vaskStringForUgyldigeTegn() shouldBe "hei \u2022"
    }

    "Skal erstatte U+F06C med bullet U+2022" {
        "hei \uF06C".vaskStringForUgyldigeTegn() shouldBe "hei \u2022"
    }

    "Skal erstatte fete sans-serif Unicode-bokstaver med vanlige bokstaver" {
        "𝗔𝗕𝗖𝗗𝗘𝗙𝗚𝗛𝗜𝗝𝗞𝗟𝗠𝗡𝗢𝗣𝗤𝗥𝗦𝗧𝗨𝗩𝗪𝗫𝗬𝗭".vaskStringForUgyldigeTegn() shouldBe
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
        "𝗮𝗯𝗰𝗱𝗲𝗳𝗴𝗵𝗶𝗷𝗸𝗹𝗺𝗻𝗼𝗽𝗾𝗿𝘀𝘁𝘂𝘃𝘄𝘅𝘆𝘇".vaskStringForUgyldigeTegn() shouldBe
            "abcdefghijklmnopqrstuvwxyz"
    }

    "Skal normalisere andre matematiske bokstavstiler og tall" {
        "𝐀𝑏𝒄𝔇𝕖𝙁𝚐 𝟬𝟭𝟮𝟯𝟰𝟱𝟲𝟳𝟴𝟵".vaskStringForUgyldigeTegn() shouldBe "AbcDeFg 0123456789"
    }

    "Skal ikke normalisere tegn utenfor matematiske alfanumeriske symboler" {
        "² ½ \u212B".vaskStringForUgyldigeTegn() shouldBe "² ½ \u212B"
    }

    "Skal vaske bort vertical tab tegn" {
        "hei\u000B\u000B".vaskStringForUgyldigeTegn() shouldBe "hei"
    }

    "Skal ikke vaske bort emojis" {
        "hei \uD83D\uDE03".vaskStringForUgyldigeTegn() shouldBe "hei \uD83D\uDE03"
    }

    "Skal ikke vaske bort gyldige Unicode-tegn bare fordi de ikke er i Source Sans" {
        "hei \u2764".vaskStringForUgyldigeTegn() shouldBe "hei \u2764"
    }

    "Skal ikke vaske bort spesialtegn" {
        "åæøöÄ@\\".vaskStringForUgyldigeTegn() shouldBe "åæøöÄ@\\"
    }

    "Skal ikke vaske bort mattematiske uttrykk" {
        "1+2-3=4?#%".vaskStringForUgyldigeTegn() shouldBe "1+2-3=4?#%"
    }

    "skal vaske bort vertical tab" {
        "lol\u000b".vaskStringForUgyldigeTegn() shouldBe "lol"
    }

    "skal ikke vaske bort newlines eller tabs" {
        "\n \t".vaskStringForUgyldigeTegn() shouldBe "\n \t"
    }

    "Skal ikke vaske tegn ofte brukt i markdown" {
        "```#_[]<>0*".vaskStringForUgyldigeTegn() shouldBe "```#_[]<>0*"
    }

    "Skal ikke vaske bort hjertetegn" {
      "♡".vaskStringForUgyldigeTegn() shouldBe "♡"
    }

    "Skal ikke vaske bort pil tegn" {
      "➢".vaskStringForUgyldigeTegn() shouldBe "➢"
    }

    "Skal ikke vaske bort hand som peker tegn" {
      "☞".vaskStringForUgyldigeTegn() shouldBe "☞"
    }

    "Skal erstatte U+F0B7 med bullet U+2022" {
        "hei \uF0B7".vaskStringForUgyldigeTegn() shouldBe "hei \u2022"
    }

    "Skal vaske bort tegn fra alle Private Use Areas, men beholde vanlig Unicode" {
        val codePoints = listOf(0xE000, 0xF8FF, 0xF0000, 0xFFFFD, 0x100000, 0x10FFFD)
        val privateUseCharacters = codePoints.joinToString("") { String(Character.toChars(it)) }

        "før${privateUseCharacters}etter".vaskStringForUgyldigeTegn() shouldBe "føretter"
    }
})