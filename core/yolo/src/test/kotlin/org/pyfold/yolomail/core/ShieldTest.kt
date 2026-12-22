package org.pyfold.yolomail.core

import androidx.core.net.toUri
import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.doesNotContain
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import kotlin.test.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ShieldTest {
    private fun clean(url: String) = LinkShield.clean(url.toUri()).toString()

    @Test
    fun `tracking parameters are removed and the rest keeps its encoding`() {
        assertThat(clean("https://a.com/x?utm_source=1&id=a%2Fb+c&fbclid=9#top")).isEqualTo("https://a.com/x?id=a%2Fb+c#top")
        assertThat(clean("https://a.com/?utm_source=1")).isEqualTo("https://a.com/")
        assertThat(clean("https://a.com/?q=%D1%8F&x")).isEqualTo("https://a.com/?q=%D1%8F&x")
        assertThat(clean("mailto:a@b.com?subject=utm_source")).isEqualTo("mailto:a@b.com?subject=utm_source")
    }

    @Test
    fun `redirect pages are skipped`() {
        assertThat(clean("https://www.google.com/url?q=https%3A%2F%2Fb.org%2F1%3Futm_id%3D2%26k%3D3")).isEqualTo("https://b.org/1?k=3")
        assertThat(clean("https://eur01.safelinks.protection.outlook.com/?url=https%3A%2F%2Fb.org&data=1")).isEqualTo("https://b.org")
        assertThat(clean("https://notgoogle.com/url?q=https://b.org")).isEqualTo("https://notgoogle.com/url?q=https://b.org")
        assertThat(clean("https://google.com/url?q=javascript:alert(1)")).contains("google.com/url")
    }

    @Test
    fun `disguised links are found`() {
        fun danger(url: String, text: String) = LinkShield.check(url.toUri(), LinkShield.hostInText(text)).danger
        assertThat(danger("https://evil.ru/login", "https://www.sberbank.ru")).isEqualTo(LinkShield.Danger.OTHER_SITE)
        assertThat(danger("https://click.shop.co.uk/1", "shop.co.uk")).isNull()
        assertThat(danger("https://shop.com/1", "Open the shop")).isNull()
        assertThat(danger("https://paypal.com@evil.ru/", "x")).isEqualTo(LinkShield.Danger.HIDDEN_LOGIN)
        assertThat(danger("https://xn--80ak6aa92e.com/", "x")).isEqualTo(LinkShield.Danger.LOOKALIKE)
        assertThat(danger("http://10.0.0.1/", "x")).isEqualTo(LinkShield.Danger.NUMERIC_ADDRESS)
    }

    @Test
    fun `invisible images are removed and real ones stay`() {
        val html = """<p>Hi</p><img src="https://a.com/logo.png" width="200" height="1"><img width=1 height=1 src='https://t.a.com/p'>
            <img src="https://x.sendgrid.net/wf/open?upn=1"><img src="cid:1" width="1" height="1">
            <img style="max-height:1px;max-width:1px" src="https://a.com/ok.png"><img style="height:1px;width:1px" src="https://a.com/b">"""
        val result = TrackerShield.process(html)
        assertThat(result.blocked).isEqualTo(3)
        assertThat(result.html).contains("logo.png")
        assertThat(result.html).contains("cid:1")
        assertThat(result.html).contains("ok.png")
        assertThat(result.html).doesNotContain("wf/open")
    }

    @Test
    fun `link text is remembered`() {
        TrackerShield.process("""<a class="b" href="https://evil.ru?a=1&amp;b=2"><b>sber.ru</b></a>""")
        assertThat(TrackerShield.claimedHost("https://evil.ru?a=1&b=2")).isEqualTo("sber.ru")
    }

    @Test
    fun `codes are found`() {
        assertThat(CodeFinder.find("Ваш код подтверждения: 482913")).isEqualTo("482913")
        assertThat(CodeFinder.find("G-203948 is your Google verification code.")).isEqualTo("203948")
        assertThat(CodeFinder.find("Your code is 123 456. It expires in 10 minutes. © 2026")).isEqualTo("123456")
        assertThat(CodeFinder.find("Код для входа 2048")).isEqualTo("2048")
    }

    @Test
    fun `codes are found in html`() {
        val html = "<html><head><style>.code{width:123456px}</style></head><body><p>Your code:</p><b>774&nbsp;210</b></body></html>"
        assertThat(CodeFinder.findInHtml("Sign in", html)).isEqualTo("774210")
    }

    @Test
    fun `other numbers are not codes`() {
        assertThat(CodeFinder.find("Заказ 482913 отправлен")).isNull()
        assertThat(CodeFinder.find("Промокод 123456 на скидку")).isNull()
        assertThat(CodeFinder.find("Use promo code 123456")).isNull()
        assertThat(CodeFinder.find("Введите код из приложения. © Компания 2026")).isNull()
        assertThat(CodeFinder.find("Код: сумма 15000 ₽")).isNull()
        assertThat(CodeFinder.find("Verify your email, call +7 495 123-456")).isNull()
        assertThat(CodeFinder.find(null)).isNull()
    }

    @Test
    fun `automated senders are recognised`() {
        assertThat(BulkMail.isBulk("no-reply@github.com")).isTrue()
        assertThat(BulkMail.isBulk("anna@news.shop.com")).isTrue()
        assertThat(BulkMail.isBulk("anna.petrova@gmail.com")).isFalse()
        assertThat(BulkMail.isBulk(null)).isFalse()
    }
}
