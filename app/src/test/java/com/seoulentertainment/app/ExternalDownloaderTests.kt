package com.seoulentertainment.app

import com.seoulentertainment.app.actions.VideoClickActionHolder
import com.seoulentertainment.app.actions.temp.FludPackage
import com.seoulentertainment.app.actions.temp.IDMPackage
import com.seoulentertainment.app.actions.temp.IDMPlusPackage
import com.seoulentertainment.app.actions.temp.VlcPackage
import com.seoulentertainment.app.utils.ExtractorLinkType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExternalDownloaderTests {

    @Test
    fun testDownloaderActionsRegistered() {
        val actions = VideoClickActionHolder.allVideoClickActions
        
        val flud = actions.firstOrNull { it is FludPackage }
        val idm = actions.firstOrNull { it is IDMPackage && it !is IDMPlusPackage }
        val idmPlus = actions.firstOrNull { it is IDMPlusPackage }
        
        assertNotNull("FludPackage should be registered", flud)
        assertNotNull("IDMPackage should be registered", idm)
        assertNotNull("IDMPlusPackage should be registered", idmPlus)
    }

    @Test
    fun testIsDownloaderProperty() {
        val actions = VideoClickActionHolder.allVideoClickActions
        
        val flud = actions.first { it is FludPackage }
        val idm = actions.first { it is IDMPackage && it !is IDMPlusPackage }
        val idmPlus = actions.first { it is IDMPlusPackage }
        val vlc = actions.firstOrNull { it is VlcPackage }
        
        assertTrue("Flud should be classified as downloader", flud.isDownloader)
        assertTrue("1DM should be classified as downloader", idm.isDownloader)
        assertTrue("1DM+ should be classified as downloader", idmPlus.isDownloader)
        
        assertFalse("Flud should not be classified as player", flud.isPlayer)
        assertFalse("1DM should not be classified as player", idm.isPlayer)
        assertFalse("1DM+ should not be classified as player", idmPlus.isPlayer)
        
        if (vlc != null) {
            assertFalse("VLC should not be classified as downloader", vlc.isDownloader)
            assertTrue("VLC should be classified as player", vlc.isPlayer)
        }
    }

    @Test
    fun testDownloaderSourceTypes() {
        val actions = VideoClickActionHolder.allVideoClickActions
        
        val flud = actions.first { it is FludPackage }
        val idm = actions.first { it is IDMPackage && it !is IDMPlusPackage }
        
        // Flud only supports MAGNET and TORRENT
        assertTrue(flud.sourceTypes.contains(ExtractorLinkType.MAGNET))
        assertTrue(flud.sourceTypes.contains(ExtractorLinkType.TORRENT))
        assertFalse(flud.sourceTypes.contains(ExtractorLinkType.DASH))
        assertFalse(flud.sourceTypes.contains(ExtractorLinkType.VIDEO))
        
        // 1DM supports all
        assertTrue(idm.sourceTypes.contains(ExtractorLinkType.DASH))
        assertTrue(idm.sourceTypes.contains(ExtractorLinkType.M3U8))
        assertTrue(idm.sourceTypes.contains(ExtractorLinkType.VIDEO))
    }
}
