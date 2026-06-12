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
        val url = "https://sometv128.top/view/690"
        val request = Request.Builder()
            .url(url)
            .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
            .build()
        try {
            client.newCall(request).execute().use { response ->
                println("SomeTV GET code: ${response.code}")
                val html = response.body?.string() ?: ""
                println("SomeTV GET HTML length: ${html.length}")
                val doc = org.jsoup.Jsoup.parse(html, "https://sometv128.top/")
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
    fun testSomeTVFullPlay() {
        val client = OkHttpClient.Builder()
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
        val url = "https://sometv128.top/view/690?source=0&vid=1"
        try {
            val baseUrl = url.split("?")[0]
            val req1 = Request.Builder()
                .url(baseUrl)
                .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .build()
            val html1 = client.newCall(req1).execute().use { it.body!!.string() }
            val doc = org.jsoup.Jsoup.parse(html1, "https://sometv128.top/")
            val iframeSrc = doc.selectFirst("iframe")?.absUrl("src")
            println("Iframe Src: $iframeSrc")
            if (iframeSrc == null) return

            val req2 = Request.Builder()
                .url(iframeSrc)
                .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:109.0) Gecko/20100101 Firefox/115.0")
                .addHeader("Referer", "https://sometv128.top/")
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
}