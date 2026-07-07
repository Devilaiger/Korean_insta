import asyncio
from playwright.async_api import async_playwright
from bs4 import BeautifulSoup
import re

urls = {
    "Watch Online": "https://a4aedt.movielinkbd.li/getWatch/SVVqRjVIRUlyZGk4TERKeWZzNjlLbnRLMUpnMm1DN0ZhTEhVQjlRZWhGNFUxZjZyY3MzV2pSYlJPY0hPRmZ0L0xmQTJxeTdMRUxwNjcxOFFxRDdpcWVQS0RBdzhoZVkvamVjR3NtVTB0cUVXaUtmcXM5dFZjeEVQWnZVK1MyQlZtSE1YN0dYRGJnaFhGWGJHRjNWd0NZUjRJaGt6aXp3MGk5Ylc3QTdzUGsxUEFzSTRBN1IxMDZXS1JRNTM4bllna2pEaTN2aWk0UTZuZ2lsMW9jWGhlUGJyL3NKeFV1b2ZXN3l2STg3K01lNVhUTzRsalg1V0FWNVJMMVBZYjRnV2p1b2cwN04wTT0=",
    "720p": "https://a4aedt.movielinkbd.li/getLink/aHB5WmF6ODN0MWd6MStXYzYwNVBmTHJkK1g5NEtEbWdaNWVnbS9yQTdXVTZQNWRsYkNJWmFKdWlPY0ZWWGw5NHZRamFKVXV5cDB6aFluOGxiYVNOWDFza2ppQkduYWFuL3oraGN4cU92K1R2L3p1STl1eXVFb0kzT25VK3pVOVlTWHF0clVQUUVRUVg5Ri8vVWFDbkxQb2MrQ3VUOFJ1dU9vTEZoU3c5Vnl3VWJIN0tGSWNtajJycUZxWHp3b3lweTNkZWwxRUlvMmdiT2x6SnBwdjN1TnpsZU8ray9IUXVjVU1BRmxKT1lEMHZMbk9ybUJLci9hS2xxL0pIS1AxR3FwM0Y3K2tPUGpUQ3d6V3BmSGVyWjU0VnJqSlZDUUg3WkxNaS9wd3JNdkE9",
    "1080p": "https://a4aedt.movielinkbd.li/getLink/S00zckpyTmpQZDlJNnlxNVhWQlpNN1hSdEEvR0ZqaEJZQy9DMWpQTUxKR1VPQjhXaDYyZi93U05hVXBVUHVTZytWZDdwR011SlZzWGVJb2dadS9BbW5DV2wxM29tYjZtdkpMTmxxTVpCei9uVWpGTkIzMVZPSzd1WnlCaitrYk9YSlppMjc3NUF1c0E4VkNnMnNNNmxsOHFrc1VIdFdBWDI0c0N1Tm9QN21iN256TVlQVlRjeHpJeEh6S1EwKzRyQ2ZNaUVYUi8yV3B2ODJZbzhWZFZtaDIzWWM3NlVjRlFnVFo5VDBES1Y0aTNTOVlzTzlLemtBYWNhYlZXbFp6R2RyRmlCbmFzUnF6a1N1YXorVUxreVk0Lzl1MXVhWVNaaTF5Um12cDVQZEk9"
}

async def inspect_url(name, url, context):
    page = await context.new_page()
    print(f"\n[{name}] Loading: {url}")
    try:
        await page.goto(url, wait_until="networkidle", timeout=30000)
        final_url = page.url
        content = await page.content()
        soup = BeautifulSoup(content, 'html.parser')
        
        print(f"[{name}] Loaded: {final_url}")
        
        # Look for links
        anchors = []
        for a in soup.find_all('a', href=True):
            href = a['href']
            text = a.get_text().strip()
            anchors.append(f"Text: '{text}', Href: '{href}'")
            
        # Save HTML for analysis
        with open(f"scratch/{name.replace(' ', '_').lower()}.html", "w", encoding="utf-8") as f:
            f.write(content)

        print(f"[{name}] Found {len(anchors)} links:")
        for anchor in anchors:
            if 'file' in anchor.lower() or 'watch' in anchor.lower() or 'xcloud' in anchor.lower() or 'mcloud' in anchor.lower():
                try:
                    print(f"  * {anchor}")
                except Exception:
                    # Avoid charmap encode error
                    print(f"  * [encoding issue printing link]")
                
    except Exception as e:
        print(f"[{name}] Error: {e}")
    finally:
        await page.close()

async def main():
    async with async_playwright() as p:
        browser = await p.chromium.launch(headless=True)
        context = await browser.new_context(
            user_agent="Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
        )
        
        for name, url in urls.items():
            await inspect_url(name, url, context)
            
        await browser.close()

asyncio.run(main())
