import asyncio
from playwright.async_api import async_playwright
from bs4 import BeautifulSoup

async def main():
    async with async_playwright() as p:
        browser = await p.chromium.launch(headless=True)
        context = await browser.new_context(
            user_agent="Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
        )
        page = await context.new_page()
        
        url = "https://a4aedt.movielinkbd.li/series/0pYFs7wNr3TZnv9XJNX7xGeXvq4f_VKCcVlCGLemUV6PclcVDWBTV8KXPFyJTm0Gmepu0V55mQ"
        print(f"Navigating to {url}...")
        try:
            response = await page.goto(url, wait_until="networkidle", timeout=30000)
            print(f"Status: {response.status}")
            
            content = await page.content()
            soup = BeautifulSoup(content, 'html.parser')
            
            ep_cards = soup.select("div.ep-card, [data-ep]")
            print(f"Found {len(ep_cards)} ep-cards.")
            
            for ep in ep_cards:
                h = ep.find(['h1', 'h2', 'h3', 'h4', 'h5', 'h6'])
                ep_name = ep.get("data-ep") or (h.get_text().strip() if h else "Unknown")
                print(f"\nEpisode: {ep_name}")
                links = ep.select("a[href*='/getLink/'], a[href*='/getWatch/']")
                for l in links:
                    print(f"  Text: '{l.get_text().strip()}', Href: '{l['href']}'")
                    
        except Exception as e:
            print("Error:", e)
        finally:
            await browser.close()

asyncio.run(main())
