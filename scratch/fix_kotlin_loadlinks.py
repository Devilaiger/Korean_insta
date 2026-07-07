path = r"Server_for_Korean_insta\MovieLinkBDProvider\src\main\kotlin\com\cncverse\MovieLinkBDProvider.kt"
with open(path, "r", encoding="utf-8", errors="ignore") as f:
    content = f.read()

# Let's locate the segment between the end of load() and resolveGetLink
start_str = "return newTvSeriesLoadResponse"
end_str = "private suspend fun resolveGetLink"

start_idx = content.find(start_str)
end_idx = content.find(end_str)

if start_idx != -1 and end_idx != -1:
    pos = content.find("Load links", start_idx, end_idx)
    if pos != -1:
        comment_idx = content.rfind("//", start_idx, pos)
        if comment_idx != -1:
            to_replace = content[comment_idx:end_idx]
            replacement = """override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {
        data.split(" ; ").forEach { item ->
            val parts = item.split("|")
            val qualityLabel = parts.getOrNull(0)?.trim() ?: ""
            val linkUrl = parts.getOrNull(1)?.trim() ?: item.trim()
            if (linkUrl.isEmpty()) return@forEach

            when {
                // getLink page -> resolve to direct URL
                linkUrl.contains("/getLink/") -> {
                    resolveGetLink(linkUrl, qualityLabel, callback)
                }
                // getWatch page -> resolve to stream URL
                linkUrl.contains("/getWatch/") -> {
                    resolveGetWatch(linkUrl, qualityLabel, callback)
                }
                // Direct file link
                linkUrl.contains("/file/") -> {
                    resolveDirectFile(linkUrl, qualityLabel, callback)
                }
                else -> {
                    // Try loading as generic extractor link
                    com.lagradost.cloudstream3.utils.loadExtractor(linkUrl, mainUrl, subtitleCallback, callback)
                }
            }
        }
        return true
    }

    """
            new_content = content.replace(to_replace, replacement)
            with open(path, "w", encoding="utf-8") as f:
                f.write(new_content)
            print("Success fixing loadLinks")
        else:
            print("Could not find '//' preceding 'Load links'")
    else:
        print("Could not find 'Load links' substring")
else:
    print("Could not find start/end markers")
