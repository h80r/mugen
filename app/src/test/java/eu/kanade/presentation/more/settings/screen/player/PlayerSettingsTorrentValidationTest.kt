package eu.kanade.presentation.more.settings.screen.player

import io.kotest.matchers.shouldBe
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PlayerSettingsTorrentValidationTest {

    @Test
    fun `port validation accepts valid range`() {
        PlayerAdvancedTab.isValidPort("0") shouldBe true
        PlayerAdvancedTab.isValidPort("1") shouldBe true
        PlayerAdvancedTab.isValidPort("8090") shouldBe true
        PlayerAdvancedTab.isValidPort("65535") shouldBe true
    }

    @Test
    fun `port validation rejects invalid values`() {
        PlayerAdvancedTab.isValidPort("") shouldBe false
        PlayerAdvancedTab.isValidPort("-1") shouldBe false
        PlayerAdvancedTab.isValidPort("65536") shouldBe false
        PlayerAdvancedTab.isValidPort("abc") shouldBe false
    }

    @Test
    fun `proxy validation accepts blank and supported protocols`() {
        PlayerAdvancedTab.isValidProxyUrl("") shouldBe true
        PlayerAdvancedTab.isValidProxyUrl("http://proxy.example:8080") shouldBe true
        PlayerAdvancedTab.isValidProxyUrl("https://proxy.example:8080") shouldBe true
        PlayerAdvancedTab.isValidProxyUrl("socks4://proxy.example:1080") shouldBe true
        PlayerAdvancedTab.isValidProxyUrl("socks4a://proxy.example:1080") shouldBe true
        PlayerAdvancedTab.isValidProxyUrl("socks5://proxy.example:1080") shouldBe true
        PlayerAdvancedTab.isValidProxyUrl("socks5h://proxy.example:1080") shouldBe true
    }

    @Test
    fun `proxy validation rejects invalid protocols and missing host`() {
        PlayerAdvancedTab.isValidProxyUrl("ftp://proxy.example:21") shouldBe false
        PlayerAdvancedTab.isValidProxyUrl("http://") shouldBe false
        PlayerAdvancedTab.isValidProxyUrl("not a uri") shouldBe false
    }
}
