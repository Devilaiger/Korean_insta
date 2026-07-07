import asyncio
from playwright.async_api import async_playwright

async def main():
    async with async_playwright() as p:
        browser = await p.chromium.launch(headless=True)
        context = await browser.new_context(
            user_agent="Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
        )
        page = await context.new_page()
        
        get_link_url = "https://cnmu88.movielinkbd.li/getLink/aHB5WmF6ODN0MWd6MStXYzYwNVBmTHJkK1g5NEtEbWdaNWVnbS9yQTdXVTZQNWRsYkNJWmFKdWlPY0ZWWGw5NHZRamFKVXV5cDB6aFluOGxiYVNOWDFza2ppQkduYWFuL3oraGN4cU92K1R2L3p1STl1eXVFb0kzT25VK3pVOVlTWHF0clVQUUVRUVg5Ri8vVWFDbkxQb2MrQ3VUOFJ1dU9vTEZoU3c5Vnl3VWJIN0tGSWNtajJycUZxWHp3b3lweTNkZWwxRUlvMmdiT2x6SnBwdjN1TnpsZU8ray9IUXVjVU1BRmxKT1lEMHZMbk9ybUJLci9hS2xxL0pIS1AxR3FwM0Y3K2tPUGpUQ3d6V3BmSGVyWjU0VnJqSlZDUUg3WkxNaS9wd3JNdkE9"
        file_url = "https://cnmu88.movielinkbd.li/file/eq895DQ3QdF4PRIRygGoV6Q0w-FeSKH-SomxcP0leiJKGC3whtvwVrR-rA7cxCU7TRpU7g5mZLK5iNpsKOcUlpbHRD9SV9pXURmAjcymg1IH6AgMK5IAgV9SXzLJtmEzIr1d-wgXwDKYOWeULDHKKf5DqUYIs5HK23898-zbLBA"
        
        print(f"1. Loading getLink page: {get_link_url}")
        try:
            await page.goto(get_link_url, wait_until="domcontentloaded", timeout=15000)
            print(f"Loaded getLink. Current URL: {page.url}")
            
            # Now load the file page in the same context
            print(f"\n2. Loading file page: {file_url}")
            response = await page.goto(file_url, wait_until="domcontentloaded", timeout=15000)
            print(f"Loaded file page. Status: {response.status}")
            print(f"Final URL: {page.url}")
            
            content = await page.content()
            print(f"Content length: {len(content)}")
            if "const SRC" in content:
                print("Found const SRC!")
                import re
                src = re.search(r'const\s+SRC\s*=\s*["\'](https?://[^"\']+)["\']', content)
                if src:
                    print("SRC value:", src.group(1))
            else:
                print("const SRC NOT found in file page.")
                print(content[:500])
                
        except Exception as e:
            print("Error:", e)
        finally:
            await browser.close()

asyncio.run(main())
