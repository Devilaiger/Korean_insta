package com.seoulentertainment.app

import kotlinx.coroutines.runBlocking
import org.junit.Test
import java.net.URL
import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.MediaType.Companion.toMediaType

class ProviderTests {

    private val secretKeyDefault = base64DecodeArray("NzZpUmwwN3MweFNOOWpxbUVXQXQ3OUVCSlp1bElRSXNWNjRGWnIyTw==")

    private fun base64DecodeArray(string: String): ByteArray {
        return java.util.Base64.getDecoder().decode(string)
    }

    private fun base64Encode(array: ByteArray): String {
        return java.util.Base64.getEncoder().encodeToString(array)
    }

    private fun md5(input: ByteArray): String {
        return MessageDigest.getInstance("MD5").digest(input)
            .joinToString("") { "%02x".format(it) }
    }

    private fun generateXClientToken(timestamp: Long): String {
        val tsStr = timestamp.toString()
        val reversed = tsStr.reversed()
        val hash = md5(reversed.toByteArray())
        return "$tsStr,$hash"
    }

    private fun buildCanonicalString(
        method: String,
        accept: String?,
        contentType: String?,
        url: String,
        body: String?,
        timestamp: Long
    ): String {
        val parsed = URL(url)
        val path = parsed.path
        val queryRaw = parsed.query ?: ""
        
        val query = if (queryRaw.isNotEmpty()) {
            queryRaw.split("&")
                .map {
                    val idx = it.indexOf("=")
                    if (idx != -1) {
                        it.substring(0, idx) to it.substring(idx + 1)
                    } else {
                        it to ""
                    }
                }
                .sortedBy { it.first }
                .joinToString("&") { "${it.first}=${it.second}" }
        } else ""

        val canonicalUrl = if (query.isNotEmpty()) "$path?$query" else path

        val bodyBytes = body?.toByteArray(Charsets.UTF_8)
        val bodyHash = if (bodyBytes != null) {
            val trimmed = if (bodyBytes.size > 102400) bodyBytes.copyOfRange(0, 102400) else bodyBytes
            md5(trimmed)
        } else ""

        val bodyLength = bodyBytes?.size?.toString() ?: ""
        return "${method.uppercase()}\n" +
                "${accept ?: ""}\n" +
                "${contentType ?: ""}\n" +
                "$bodyLength\n" +
                "$timestamp\n" +
                "$bodyHash\n" +
                canonicalUrl
    }

    private fun generateXTrSignature(
        method: String,
        accept: String?,
        contentType: String?,
        url: String,
        body: String?,
        timestamp: Long
    ): String {
        val canonical = buildCanonicalString(method, accept, contentType, url, body, timestamp)
        
        val secretKeyDefaultStr = buildString(secretKeyDefault.size) {
            for (b in secretKeyDefault) {
                append((b.toInt() and 0xFF).toChar())
            }
        }
        val secretBytesEmulated = java.util.Base64.getDecoder().decode(secretKeyDefaultStr)

        val mac = Mac.getInstance("HmacMD5")
        mac.init(SecretKeySpec(secretBytesEmulated, "HmacMD5"))
        val sigBytes = mac.doFinal(canonical.toByteArray(Charsets.UTF_8))
        val sig = "$timestamp|2|${base64Encode(sigBytes)}"

        return sig
    }

    @Test
    fun testRealGetApiCall() {
        val url = "https://api3.aoneroom.com/wefeed-mobile-bff/tab/ranking-list?tabId=0&categoryType=7878715743607948784&page=1&perPage=15"
        val ts = System.currentTimeMillis()
        val token = generateXClientToken(ts)
        val sig = generateXTrSignature("GET", "application/json", "application/json", url, null, ts)

        println("=== Requesting Real GET API ===")
        val client = OkHttpClient()
        val request = Request.Builder()
            .url(url)
            .addHeader("user-agent", "com.community.mbox.in/50020042 (Linux; U; Android 16; en_IN; sdk_gphone64_x86_64; Build/BP22.250325.006; Cronet/133.0.6876.3)")
            .addHeader("accept", "application/json")
            .addHeader("content-type", "application/json")
            .addHeader("connection", "keep-alive")
            .addHeader("x-client-token", token)
            .addHeader("x-tr-signature", sig)
            .addHeader("x-client-info", """{"package_name":"com.community.mbox.in","version_name":"3.0.03.0529.03","version_code":50020042,"os":"android","os_version":"16","device_id":"c00df00ddeadbeef","install_store":"ps","gaid":"d7578036d13336cc","brand":"google","model":"Pixel 6","system_language":"en","net":"NETWORK_WIFI","region":"IN","timezone":"Asia/Calcutta","sp_code":""}""")
            .addHeader("x-client-status", "0")
            .build()

        try {
            client.newCall(request).execute().use { response ->
                println("GET Response code: ${response.code}")
                val body = response.body?.string()
                println("GET Response body length: ${body?.length}")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @Test
    fun testRealPostApiCall() {
        val url = "https://api3.aoneroom.com/wefeed-mobile-bff/subject-api/list"
        val ts = System.currentTimeMillis()
        val jsonBody = """{"page":1,"perPage":15,"channelId":"1","classify":"All","country":"All","year":"All","genre":"All","sort":"ForYou"}"""
        
        // Let's generate signature with identical parameters
        val token = generateXClientToken(ts)
        val sig = generateXTrSignature("POST", "application/json", "application/json", url, jsonBody, ts)

        println("=== Requesting Real POST API ===")
        val client = OkHttpClient()
        val mediaType = "application/json".toMediaType()
        val body = jsonBody.toRequestBody(mediaType)
        
        val request = Request.Builder()
            .url(url)
            .post(body)
            .addHeader("user-agent", "com.community.mbox.in/50020042 (Linux; U; Android 16; en_IN; sdk_gphone64_x86_64; Build/BP22.250325.006; Cronet/133.0.6876.3)")
            .addHeader("accept", "application/json")
            .addHeader("content-type", "application/json")
            .addHeader("connection", "keep-alive")
            .addHeader("x-client-token", token)
            .addHeader("x-tr-signature", sig)
            .addHeader("x-client-info", """{"package_name":"com.community.mbox.in","version_name":"3.0.03.0529.03","version_code":50020042,"os":"android","os_version":"16","device_id":"c00df00ddeadbeef","install_store":"ps","gaid":"d7578036d13336cc","brand":"google","model":"Pixel 6","system_language":"en","net":"NETWORK_WIFI","region":"IN","timezone":"Asia/Calcutta","sp_code":""}""")
            .addHeader("x-client-status", "0")
            .addHeader("x-play-mode", "2")
            .build()

        try {
            client.newCall(request).execute().use { response ->
                println("POST Response code: ${response.code}")
                val respBody = response.body?.string()
                println("POST Response body length: ${respBody?.length}")
                println("POST Response body: $respBody")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @Test
    fun testGoodstreamEmbed() {
        val client = OkHttpClient.Builder()
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
        val url = "https://goodstream.one/embed-8lxi680d3r3j.html"
        val request = Request.Builder()
            .url(url)
            .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:109.0) Gecko/20100101 Firefox/115.0")
            .addHeader("Referer", "https://sometv127.top/")
            .build()
        try {
            client.newCall(request).execute().use { response ->
                println("Embed GET code: ${response.code}")
                println("Embed GET headers: ${response.headers}")
                val html = response.body?.string() ?: ""
                println("Embed GET body prefix: ${html.take(2000)}")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @Test
    fun testSomeTVViewPage() {
        val client = OkHttpClient.Builder()
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
        val url = "https://sometv129.top/view/690"
        val request = Request.Builder()
            .url(url)
            .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
            .build()
        try {
            client.newCall(request).execute().use { response ->
                println("SomeTV GET code: ${response.code}")
                val html = response.body?.string() ?: ""
                println("SomeTV GET HTML length: ${html.length}")
                val doc = org.jsoup.Jsoup.parse(html, "https://sometv129.top/")
                val iframe = doc.selectFirst("iframe")
                println("SomeTV Iframe: ${iframe?.outerHtml()}")
                val iframeSrc = iframe?.absUrl("src")
                println("SomeTV Iframe Src: $iframeSrc")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @Test
    fun testSomeTVSearch() {
        val client = OkHttpClient.Builder()
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
        val query = "붉은"
        val url = "https://sometv129.top/search?q=${java.net.URLEncoder.encode(query, "UTF-8")}"
        println("Requesting search URL: $url")
        val request = Request.Builder()
            .url(url)
            .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
            .build()
        try {
            client.newCall(request).execute().use { response ->
                println("Search Response Code: ${response.code}")
                val html = response.body?.string() ?: ""
                val doc = org.jsoup.Jsoup.parse(html, "https://sometv129.top/")
                val items = doc.select("div.video-card a[href*=\"/view/\"]")
                println("Found matching elements: ${items.size}")
                items.forEach { el ->
                    val href = el.absUrl("href")
                    val title = el.selectFirst("h4")?.text()
                    val poster = el.selectFirst("img")?.attr("src")
                    println("Parsed item: title=$title, href=$href, poster=$poster")
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @Test
    fun testSomeTVFullPlay() {
        val client = OkHttpClient.Builder()
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
        val url = "https://sometv129.top/view/690?source=0&vid=1"
        try {
            val baseUrl = url.split("?")[0]
            val req1 = Request.Builder()
                .url(baseUrl)
                .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .build()
            val html1 = client.newCall(req1).execute().use { it.body!!.string() }
            val doc = org.jsoup.Jsoup.parse(html1, "https://sometv129.top/")
            val iframeSrc = doc.selectFirst("iframe")?.absUrl("src")
            println("Iframe Src: $iframeSrc")
            if (iframeSrc == null) return

            val req2 = Request.Builder()
                .url(iframeSrc)
                .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:109.0) Gecko/20100101 Firefox/115.0")
                .addHeader("Referer", "https://sometv129.top/")
                .build()
            val html2 = client.newCall(req2).execute().use { it.body!!.string() }

            val m3u8Url = Regex("""file\s*:\s*"(.*?)"""").find(html2)?.groupValues?.get(1)
            val fileId = Regex("""file_id',\s*'(\d+)'""").find(html2)?.groupValues?.get(1) ?: ""
            val aff = Regex("""aff',\s*'(\d+)'""").find(html2)?.groupValues?.get(1) ?: ""
            val refUrl = Regex("""ref_url',\s*'([^']+)'""").find(html2)?.groupValues?.get(1) ?: ""

            println("Extracted M3U8: $m3u8Url")
            println("Extracted Cookies: file_id=$fileId, aff=$aff, ref_url=$refUrl")

            if (m3u8Url == null) return

            val cookieHeader = "file_id=$fileId; aff=$aff; ref_url=$refUrl"

            val req3 = Request.Builder()
                .url(m3u8Url)
                .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:109.0) Gecko/20100101 Firefox/115.0")
                .addHeader("Referer", "https://goodstream.one/")
                .addHeader("Origin", "https://goodstream.one")
                .addHeader("Cookie", cookieHeader)
                .build()

            client.newCall(req3).execute().use { response ->
                println("M3U8 Response Code: ${response.code}")
                val body = response.body?.string() ?: ""
                println("M3U8 Body Prefix: ${body.take(500)}")
                
                val variantUrl = body.lines().firstOrNull { it.contains(".m3u8") }?.let {
                    if (it.startsWith("http")) it
                    else {
                        val uri = java.net.URI(m3u8Url)
                        uri.resolve(it).toString()
                    }
                }
                println("Parsed Variant URL: $variantUrl")
                if (variantUrl != null) {
                    val varReq1 = Request.Builder()
                        .url(variantUrl)
                        .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:109.0) Gecko/20100101 Firefox/115.0")
                        .addHeader("Referer", "https://goodstream.one/")
                        .addHeader("Origin", "https://goodstream.one")
                        .addHeader("Cookie", cookieHeader)
                        .build()
                    client.newCall(varReq1).execute().use { varResp1 ->
                        println("Variant (with headers) Code: ${varResp1.code}")
                        val varBody = varResp1.body?.string() ?: ""
                        println("Variant (with headers) Body: ${varBody.take(300)}")
                        
                        val segmentUrl = varBody.lines().firstOrNull { !it.startsWith("#") && it.isNotBlank() }?.let {
                            if (it.startsWith("http")) it
                            else {
                                val uri = java.net.URI(variantUrl)
                                uri.resolve(it).toString()
                            }
                        }
                        println("Parsed Segment URL: $segmentUrl")
                        if (segmentUrl != null) {
                            val segReq1 = Request.Builder()
                                .url(segmentUrl)
                                .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:109.0) Gecko/20100101 Firefox/115.0")
                                .addHeader("Referer", "https://goodstream.one/")
                                .addHeader("Origin", "https://goodstream.one")
                                .addHeader("Cookie", cookieHeader)
                                .build()
                            client.newCall(segReq1).execute().use { segResp1 ->
                                println("Segment (with headers) Code: ${segResp1.code}")
                            }
                            
                            val segReq2 = Request.Builder()
                                .url(segmentUrl)
                                .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:109.0) Gecko/20100101 Firefox/115.0")
                                .addHeader("Referer", "https://goodstream.one/")
                                .addHeader("Origin", "https://goodstream.one")
                                .build()
                            client.newCall(segReq2).execute().use { segResp2 ->
                                println("Segment (no cookie) Code: ${segResp2.code}")
                            }

                            val segReq3 = Request.Builder()
                                .url(segmentUrl)
                                .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:109.0) Gecko/20100101 Firefox/115.0")
                                .addHeader("Cookie", cookieHeader)
                                .build()
                            client.newCall(segReq3).execute().use { segResp3 ->
                                println("Segment (no referer) Code: ${segResp3.code}")
                            }
                        }
                    }
                    
                    val varReq2 = Request.Builder()
                        .url(variantUrl)
                        .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:109.0) Gecko/20100101 Firefox/115.0")
                        .addHeader("Referer", "https://goodstream.one/")
                        .addHeader("Origin", "https://goodstream.one")
                        .build()
                    client.newCall(varReq2).execute().use { varResp2 ->
                        println("Variant (no cookie) Code: ${varResp2.code}")
                    }
                    
                    val varReq3 = Request.Builder()
                        .url(variantUrl)
                        .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:109.0) Gecko/20100101 Firefox/115.0")
                        .addHeader("Cookie", cookieHeader)
                        .build()
                    client.newCall(varReq3).execute().use { varResp3 ->
                        println("Variant (no referer) Code: ${varResp3.code}")
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @Test
    fun testHDRezkaLoad() {
        val url = "https://rezka.ag/series/melodrama/90031-stoykiy-doktor-2026.html"

        println("--- Testing HTTP/1.1 Only ---")
        try {
            val client11 = OkHttpClient.Builder()
                .protocols(listOf(okhttp3.Protocol.HTTP_1_1))
                .followRedirects(true)
                .followSslRedirects(true)
                .build()
            val request = Request.Builder()
                .url(url)
                .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .build()
            client11.newCall(request).execute().use { response ->
                println("HTTP/1.1 GET code: ${response.code}")
                println("HTTP/1.1 Response body length: ${response.body?.string()?.length}")
            }
        } catch (e: Exception) {
            println("HTTP/1.1 Failed:")
            e.printStackTrace()
        }

        println("--- Testing HTTP/2 and HTTP/1.1 (Default) ---")
        try {
            val clientDefault = OkHttpClient.Builder()
                .followRedirects(true)
                .followSslRedirects(true)
                .build()
            val request = Request.Builder()
                .url(url)
                .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .build()
            clientDefault.newCall(request).execute().use { response ->
                println("Default GET code: ${response.code}")
                println("Default Response body length: ${response.body?.string()?.length}")
            }
        } catch (e: Exception) {
            println("Default Failed:")
            e.printStackTrace()
        }
    }

    @Test
    fun testCastleLinks() {
        val client = OkHttpClient()
        val mapper = com.fasterxml.jackson.module.kotlin.jacksonObjectMapper().apply {
            configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
        }

        try {
            // 1. Get Security Key
            val keyUrl = "https://api.hlowb.com/v0.1/system/getSecurityKey/1?channel=IndiaA&clientType=1&lang=en-US"
            val keyReq = Request.Builder().url(keyUrl).build()
            val securityKey = client.newCall(keyReq).execute().use { response ->
                val body = response.body?.string() ?: ""
                val json = mapper.readTree(body)
                json.get("data")?.asText()
            } ?: throw Exception("Failed to get security key")
            println("Security Key: $securityKey")

            // 2. Fetch Home Page to get a movie ID
            val homeUrl = "https://api.hlowb.com/film-api/v0.1/category/home?channel=IndiaA&clientType=1&clientType=1&lang=en-US&locationId=1001&mode=1&packageName=com.external.castle&page=1&size=17"
            val homeReq = Request.Builder().url(homeUrl).build()
            val homeEncrypted = client.newCall(homeReq).execute().use { it.body?.string()?.trim() ?: "" }
            val homeDecrypted = decryptCastle(homeEncrypted, securityKey) ?: throw Exception("Failed to decrypt home page")
            val homeJson = mapper.readTree(homeDecrypted)
            val firstMovie = homeJson.get("data").get("rows").get(0).get("contents").get(0)
            val movieId = firstMovie.get("redirectId").asLong().toString()
            val movieTitle = firstMovie.get("title").asText()
            println("Found movie: $movieTitle (ID: $movieId)")

            // 3. Fetch Movie Details to get an episode ID
            val detailsUrl = "https://api.hlowb.com/film-api/v1.9.9/movie?channel=IndiaA&clientType=1&clientType=1&lang=en-US&movieId=$movieId&packageName=com.external.castle"
            val detailsReq = Request.Builder().url(detailsUrl).build()
            val detailsEncrypted = client.newCall(detailsReq).execute().use { it.body?.string()?.trim() ?: "" }
            val detailsDecrypted = decryptCastle(detailsEncrypted, securityKey) ?: throw Exception("Failed to decrypt movie details")
            val detailsJson = mapper.readTree(detailsDecrypted)
            val episodesNode = detailsJson.get("data").get("episodes")
            val firstEp = episodesNode.get(0)
            val episodeId = firstEp.get("id").asLong().toString()
            println("Found first episode ID: $episodeId")

            // 4. Fetch getVideo2 for resolutions 3, 2, 1
            val videoUrl = "https://api.hlowb.com/film-api/v2.0.1/movie/getVideo2?clientType=1&packageName=com.external.castle&channel=IndiaA&lang=en-US"
            for (resolution in listOf(3, 2, 1)) {
                val postBodyJson = """
                    {
                      "mode": "1",
                      "appMarket": "GuanWang",
                      "clientType": "1",
                      "woolUser": "false",
                      "apkSignKey": "ED0955EB04E67A1D9F3305B95454FED485261475",
                      "androidVersion": "13",
                      "movieId": "$movieId",
                      "episodeId": "$episodeId",
                      "isNewUser": "true",
                      "resolution": "$resolution",
                      "packageName": "com.external.castle"
                    }
                """.trimIndent()
                val mediaType = "application/json; charset=utf-8".toMediaType()
                val reqBody = postBodyJson.toRequestBody(mediaType)
                val videoReq = Request.Builder().url(videoUrl).post(reqBody).build()
                client.newCall(videoReq).execute().use { resp ->
                    val videoEncrypted = resp.body?.string()?.trim() ?: ""
                    val videoDecrypted = decryptCastle(videoEncrypted, securityKey)
                    println("=== RESOLUTION $resolution ===")
                    if (videoDecrypted != null) {
                        val videoData = mapper.readTree(videoDecrypted)
                        println("Response: $videoDecrypted")
                        val streamUrl = videoData.get("data")?.get("videoUrl")?.asText()
                        println("Extracted Video URL: $streamUrl")
                        if (streamUrl != null) {
                            val streamReq = Request.Builder().url(streamUrl).build()
                            client.newCall(streamReq).execute().use { streamResp ->
                                val streamBody = streamResp.body?.string() ?: ""
                                println("M3U8 Content (First 15 lines):")
                                println(streamBody.lines().take(15).joinToString("\n"))
                            }
                        }
                    } else {
                        println("Failed to decrypt video data!")
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun decryptCastle(encryptedB64: String, apiKeyB64: String): String? {
        return try {
            val keyMaterial = java.util.Base64.getDecoder().decode(apiKeyB64) + "T!BgJB".toByteArray(java.nio.charset.StandardCharsets.US_ASCII)
            val aesKey = when {
                keyMaterial.size < 16 -> keyMaterial + ByteArray(16 - keyMaterial.size)
                keyMaterial.size > 16 -> keyMaterial.copyOfRange(0, 16)
                else -> keyMaterial
            }
            val cipher = javax.crypto.Cipher.getInstance("AES/CBC/PKCS5Padding")
            val secretKey = javax.crypto.spec.SecretKeySpec(aesKey, "AES")
            val ivSpec = javax.crypto.spec.IvParameterSpec(aesKey)
            cipher.init(javax.crypto.Cipher.DECRYPT_MODE, secretKey, ivSpec)
            val encryptedData = java.util.Base64.getDecoder().decode(encryptedB64)
            val decryptedBytes = cipher.doFinal(encryptedData)
            String(decryptedBytes, java.nio.charset.StandardCharsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    @Test
    fun testRegex() {
        val title1 = "Watch Human Vapor (2026) S01 Hindi Dubbed"
        val title2 = "Watch Human Vapor (2026) S1 Hindi Dubbed"
        val title3 = "Watch Human Vapor (2026) Ep 1 Hindi Dubbed"
        val title4 = "Watch Human Vapor (2026) Movie"
        
        fun isTvSeries(title: String): Boolean {
            return title.contains("Season", true) || 
                   title.contains("S0", true) ||
                   title.contains("Complete", true) || 
                   title.contains("Episode", true) || 
                   title.contains("Series", true) ||
                   Regex("""(?i)\bs\d+\b""").containsMatchIn(title) ||
                   Regex("""(?i)\bep\s*\d+\b""").containsMatchIn(title)
        }
        
        assert(isTvSeries(title1))
        assert(isTvSeries(title2))
        assert(isTvSeries(title3))
        assert(!isTvSeries(title4))
        println("Regex tests passed successfully!")
    }

    @Test
    fun testKatMovieHDSearch() {
        val client = OkHttpClient.Builder()
            .dns(object : okhttp3.Dns {
                override fun lookup(hostname: String): List<java.net.InetAddress> {
                    if (hostname.contains("katmoviehd")) {
                        return listOf(
                            java.net.InetAddress.getByName("104.21.46.195"),
                            java.net.InetAddress.getByName("172.67.182.170")
                        )
                    }
                    return okhttp3.Dns.SYSTEM.lookup(hostname)
                }
            })
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
        val url = "https://katmoviehd.to/?s=Human+Vapor"
        val request = Request.Builder()
            .url(url)
            .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
            .build()
        try {
            client.newCall(request).execute().use { response ->
                println("Search Response Code: ${response.code}")
                val html = response.body?.string() ?: ""
                println("Search HTML Length: ${html.length}")
                val doc = org.jsoup.Jsoup.parse(html, "https://katmoviehd.to/")
                val items = doc.select("ul.recent-posts > li, li.post, article, div.post, div.post-cards > article, div.post-grid > article, div.movies-grid > a")
                println("Found matching elements: ${items.size}")
                items.forEach { item ->
                    val aTag = item.selectFirst("a") ?: (if (item.tagName() == "a") item else null)
                    val href = aTag?.attr("href")
                    val title = item.selectFirst("h2.entry-title, h1.entry-title, h2, h3")?.text() 
                        ?: item.selectFirst("img")?.attr("alt") 
                        ?: item.text()
                    println(" - Title: $title, URL: $href")
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}