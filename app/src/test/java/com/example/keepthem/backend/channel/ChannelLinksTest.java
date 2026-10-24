package com.example.keepthem.backend.channel;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.keepthem.backend.channel.domain.ChannelType;

import org.junit.Test;

public class ChannelLinksTest {
    @Test
    public void call_keepsDigitsAndPlus() {
        assertEquals("tel:+79001234567", ChannelLinks.primary(ChannelType.CALL, "+7 (900) 123-45-67"));
        assertTrue(ChannelLinks.isDial(ChannelType.CALL));
    }

    @Test
    public void call_withoutDigitsIsNull() {
        assertNull(ChannelLinks.primary(ChannelType.CALL, "мама"));
    }

    @Test
    public void telegram_usernameOpensAppWithWebFallback() {
        assertEquals("tg://resolve?domain=anna_k", ChannelLinks.primary(ChannelType.TELEGRAM, "@anna_k"));
        assertEquals("https://t.me/anna_k", ChannelLinks.fallback(ChannelType.TELEGRAM, "@anna_k"));
        assertFalse(ChannelLinks.isDial(ChannelType.TELEGRAM));
    }

    @Test
    public void telegram_linkIsUsedAsIs() {
        assertEquals("https://t.me/anna", ChannelLinks.primary(ChannelType.TELEGRAM, " https://t.me/anna "));
        assertNull(ChannelLinks.fallback(ChannelType.TELEGRAM, "https://t.me/anna"));
    }

    @Test
    public void vk_buildsProfileLink() {
        assertEquals("https://vk.com/id123", ChannelLinks.primary(ChannelType.VK, "id123"));
        assertEquals("https://vk.com/durov", ChannelLinks.primary(ChannelType.VK, "https://vk.com/durov"));
    }

    @Test
    public void meetAndBlankHaveNoLink() {
        assertNull(ChannelLinks.primary(ChannelType.MEET, "кафе"));
        assertNull(ChannelLinks.primary(ChannelType.VK, "  "));
        assertNull(ChannelLinks.primary(ChannelType.TELEGRAM, null));
    }
}
