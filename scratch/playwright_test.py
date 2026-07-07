import asyncio
from playwright.async_api import async_playwright

async def main():
    async with async_playwright() as p:
        browser = await p.chromium.launch(headless=True)
        context = await browser.new_context(
            user_agent="Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
        )
        page = await context.new_page()
        
        url = "https://mlbd.xcloud.asia/713b90f8a31c486"
        print(f"Navigating to {url}...")
        try:
            response = await page.goto(url, wait_until="networkidle", timeout=30000)
            print(f"Status: {response.status}")
            print(f"Final URL: {page.url}")
            
            # Print page cookies
            cookies = await context.cookies()
            print("Cookies:", cookies)
            
            # Check if const SRC is in page source
            content = await page.content()
            if "const SRC" in content:
                print("Found const SRC in source!")
                # Extract it
                import re
                srcRegex = re.compile(r'const\s+SRC\s*=\s*["\'](https?://[^"\']+)["\']')
                m = srcRegex.search(content)
                if m:
                    print(f"SRC URL: {m.group(1)}")
            else:
                print("const SRC not found.")
                print("Page content length:", len(content))
                # print first 500 chars
                print(content[:500])
                
        except Exception as e:
            print("Error:", e)
        finally:
            await browser.close()

asyncio.run(main())
