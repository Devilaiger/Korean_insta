package com.seoulentertainment.app.utils.premium

import android.content.Context
import android.util.Log
import java.io.BufferedInputStream
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

object HlsClipper {

    private const val TAG = "HlsClipper"

    data class HlsSegment(
        val url: String,
        val duration: Double,
        val sequenceNumber: Int,
        val keyUrl: String?,
        val keyIv: String?
    )

    /**
     * Clips a segment of an HLS playlist and saves it to a local output file.
     * Supports both plain TS segments and AES-128 encrypted segments.
     */
    fun clipHls(
        context: Context,
        m3u8Url: String,
        startTimeSec: Double,
        endTimeSec: Double,
        outputFile: File,
        progressListener: (progress: Int) -> Unit
    ): Boolean {
        try {
            if (outputFile.exists()) {
                outputFile.delete()
            }
            outputFile.createNewFile()

            Log.d(TAG, "Starting HLS clip from: $m3u8Url ($startTimeSec to $endTimeSec)")
            
            // 1. Resolve master playlist to media playlist if necessary
            val mediaPlaylistUrl = resolveMediaPlaylistUrl(m3u8Url)
            Log.d(TAG, "Resolved media playlist URL: $mediaPlaylistUrl")

            // 2. Parse the media playlist to extract segments
            val segments = parseMediaPlaylist(mediaPlaylistUrl)
            if (segments.isEmpty()) {
                Log.e(TAG, "No segments found in media playlist")
                return false
            }

            // 3. Filter segments within the time range
            val targetSegments = mutableListOf<HlsSegment>()
            var cumulativeTime = 0.0
            for (segment in segments) {
                val segStart = cumulativeTime
                val segEnd = cumulativeTime + segment.duration
                
                if (segEnd > startTimeSec && segStart < endTimeSec) {
                    targetSegments.add(segment)
                }
                
                cumulativeTime = segEnd
            }

            if (targetSegments.isEmpty()) {
                Log.e(TAG, "No segments match the requested time range")
                return false
            }

            Log.d(TAG, "Selected ${targetSegments.size} segments to download")

            // Cache for encryption keys to avoid downloading the same key multiple times
            val keyCache = mutableMapOf<String, ByteArray>()

            // 4. Download and concatenate segments
            val outputStream = outputFile.outputStream()
            for (i in targetSegments.indices) {
                val segment = targetSegments[i]
                
                // Update progress
                val percent = (i * 100) / targetSegments.size
                progressListener(percent)

                Log.d(TAG, "Downloading segment ${i + 1}/${targetSegments.size}: ${segment.url}")
                val segmentBytes = downloadBytes(segment.url)
                if (segmentBytes == null) {
                    Log.e(TAG, "Failed to download segment: ${segment.url}")
                    outputStream.close()
                    return false
                }

                var finalBytes = segmentBytes

                // Decrypt if AES-128 is used
                if (segment.keyUrl != null) {
                    val keyBytes = keyCache.getOrPut(segment.keyUrl) {
                        downloadBytes(segment.keyUrl) ?: throw Exception("Failed to download key from ${segment.keyUrl}")
                    }
                    finalBytes = decryptAes128(segmentBytes, keyBytes, segment.sequenceNumber, segment.keyIv)
                }

                outputStream.write(finalBytes)
            }

            outputStream.flush()
            outputStream.close()
            progressListener(100)
            Log.d(TAG, "Successfully exported clip to: ${outputFile.absolutePath}")
            return true
        } catch (e: Exception) {
            Log.e(TAG, "Error clipping HLS", e)
            return false
        }
    }

    private fun resolveMediaPlaylistUrl(m3u8Url: String): String {
        val content = downloadText(m3u8Url) ?: return m3u8Url
        val lines = content.lineSequence().map { it.trim() }.toList()

        var bestUrl: String? = null
        var maxBandwidth = 0

        for (i in lines.indices) {
            val line = lines[i]
            if (line.startsWith("#EXT-X-STREAM-INF:")) {
                // Parse bandwidth or resolution to select best stream
                val bandwidth = line.split(",")
                    .firstOrNull { it.contains("BANDWIDTH=") }
                    ?.substringAfter("BANDWIDTH=")
                    ?.toIntOrNull() ?: 0

                val nextLine = lines.getOrNull(i + 1)
                if (nextLine != null && !nextLine.startsWith("#") && nextLine.isNotEmpty()) {
                    val resolved = resolveAbsoluteUrl(m3u8Url, nextLine)
                    if (bandwidth > maxBandwidth) {
                        maxBandwidth = bandwidth
                        bestUrl = resolved
                    }
                }
            }
        }

        return bestUrl ?: m3u8Url
    }

    private fun parseMediaPlaylist(mediaPlaylistUrl: String): List<HlsSegment> {
        val content = downloadText(mediaPlaylistUrl) ?: return emptyList()
        val segments = mutableListOf<HlsSegment>()

        var currentDuration = 0.0
        var currentKeyUrl: String? = null
        var currentKeyIv: String? = null
        var sequenceNumber = 0
        var mediaSequence = 0

        val lines = content.lineSequence().map { it.trim() }
        for (line in lines) {
            if (line.startsWith("#EXT-X-MEDIA-SEQUENCE:")) {
                mediaSequence = line.substringAfter("#EXT-X-MEDIA-SEQUENCE:").toIntOrNull() ?: 0
                sequenceNumber = mediaSequence
            } else if (line.startsWith("#EXT-X-KEY:")) {
                // Parse AES-128 encryption key details
                // Format: #EXT-X-KEY:METHOD=AES-128,URI="https://key-url",IV=0x123...
                if (line.contains("METHOD=AES-128")) {
                    val uriPart = line.split(",").firstOrNull { it.startsWith("URI=") }
                    currentKeyUrl = uriPart?.substringAfter("URI=\"")?.substringBefore("\"")
                    if (currentKeyUrl != null) {
                        currentKeyUrl = resolveAbsoluteUrl(mediaPlaylistUrl, currentKeyUrl)
                    }
                    val ivPart = line.split(",").firstOrNull { it.startsWith("IV=") }
                    currentKeyIv = ivPart?.substringAfter("IV=")
                } else if (line.contains("METHOD=NONE")) {
                    currentKeyUrl = null
                    currentKeyIv = null
                }
            } else if (line.startsWith("#EXTINF:")) {
                // Extract segment duration
                val durationStr = line.substringAfter("#EXTINF:").substringBefore(",")
                currentDuration = durationStr.toDoubleOrNull() ?: 0.0
            } else if (line.isNotEmpty() && !line.startsWith("#")) {
                val resolvedUrl = resolveAbsoluteUrl(mediaPlaylistUrl, line)
                segments.add(
                    HlsSegment(
                        url = resolvedUrl,
                        duration = currentDuration,
                        sequenceNumber = sequenceNumber,
                        keyUrl = currentKeyUrl,
                        keyIv = currentKeyIv
                    )
                )
                sequenceNumber++
            }
        }

        return segments
    }

    private fun resolveAbsoluteUrl(baseUrl: String, relativeUrl: String): String {
        return try {
            if (relativeUrl.startsWith("http://") || relativeUrl.startsWith("https://")) {
                relativeUrl
            } else {
                URI(baseUrl).resolve(relativeUrl).toString()
            }
        } catch (e: Exception) {
            relativeUrl
        }
    }

    private fun downloadText(urlStr: String): String? {
        return try {
            val url = URL(urlStr)
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            conn.requestMethod = "GET"
            conn.inputStream.use { stream ->
                BufferedReader(InputStreamReader(stream)).readText()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to download text from $urlStr", e)
            null
        }
    }

    private fun downloadBytes(urlStr: String): ByteArray? {
        return try {
            val url = URL(urlStr)
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 15000
            conn.readTimeout = 15000
            conn.requestMethod = "GET"
            conn.inputStream.use { stream ->
                BufferedInputStream(stream).readBytes()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to download bytes from $urlStr", e)
            null
        }
    }

    private fun decryptAes128(
        encryptedBytes: ByteArray,
        keyBytes: ByteArray,
        sequenceNumber: Int,
        ivHex: String?
    ): ByteArray {
        val keySpec = SecretKeySpec(keyBytes, "AES")
        
        val ivBytes = if (ivHex != null && ivHex.startsWith("0x")) {
            // Parse custom IV hex string
            val cleanHex = ivHex.substring(2).padStart(32, '0')
            hexStringToByteArray(cleanHex)
        } else {
            // Default HLS sequence number IV
            val buffer = ByteArray(16)
            for (i in 0..7) {
                buffer[15 - i] = ((sequenceNumber shr (i * 8)) and 0xFF).toByte()
            }
            buffer
        }

        val ivSpec = IvParameterSpec(ivBytes)
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec)
        return cipher.doFinal(encryptedBytes)
    }

    private fun hexStringToByteArray(s: String): ByteArray {
        val len = s.length
        val data = ByteArray(len / 2)
        var i = 0
        while (i < len) {
            data[i / 2] = ((Character.digit(s[i], 16) shl 4) + Character.digit(s[i + 1], 16)).toByte()
            i += 2
        }
        return data
    }
}
