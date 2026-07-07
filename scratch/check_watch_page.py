import asyncio
from playwright.async_api import async_playwright

async def main():
    async with async_playwright() as p:
        browser = await p.chromium.launch(headless=True)
        context = await browser.new_context(
            user_agent="Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
        )
        page = await context.new_page()
        
        url = "https://a4aedt.movielinkbd.li/getWatch/SVVqRjVIRUlyZGk4TERKeWZzNjlLbnRLMUpnMm1DN0ZhTEhVQjlRZWhGNFUxZjZyY3MzV2pSYlJPY0hPRmZ0L0xmQTJxeTdMRUxwNjcxOFFxRDdpcWVQS0RBdzhoZVkvamVjR3NtVTB0cUVXaUtmcXM5dFZjeEVQWnZVK1MyQlZtSE1YN0dYRGJnaFhGWGJHRjNWd0NZUjRJaGt6aXp3MGk5Ylc3QTdzUGsxUEFzSTRBN1IxMDZXS1JRNTM4bllna2pEaTN2aWk0UTZuZ2lsMW9jWGhlUGJyL3NKeFV1b2ZXN3l2STg3K01lNVhUTzRsalg1V0FWNVJMMVBZYjRnV2p1b2cwN04wTT0="
        print(f"Navigating to {url}...")
        try:
            response = await page.goto(url, timeout=30000)
            print(f"Status: {response.status}")
            print(f"Final URL: {page.url}")
            content = await page.content()
            print(f"Content Length: {len(content)}")
            print("Content (first 500 chars):")
            print(content[:500])
        except Exception as e:
            print("Error:", e)
        finally:
            await browser.close()

asyncio.run(main())
