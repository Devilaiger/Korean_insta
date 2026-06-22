import asyncio
from playwright.async_api import async_playwright

async def run():
    async with async_playwright() as p:
        # Launch browser headlessly
        browser = await p.chromium.launch(headless=True)
        context = await browser.new_context(
            user_agent="Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
        )
        page = await context.new_page()

        # Monitor network requests
        requests_log = []
        def handle_request(request):
            requests_log.append(f"REQ: {request.method} {request.url}")
            
        def handle_response(response):
            requests_log.append(f"RES: {response.status} {response.url}")

        page.on("request", handle_request)
        page.on("response", handle_response)

        print("Navigating to watch page...")
        try:
            await page.goto("https://dramafilez.jo3.org/watch/husbands-in-action/1/", timeout=60000)
            print("Page loaded. Waiting for network to settle or iframe to load...")
            # Wait for 15 seconds to let the video play/network requests happen
            await asyncio.sleep(15)
        except Exception as e:
            print("Error during navigation/wait:", e)

        print("\n--- Network Traffic ---")
        for log in requests_log:
            print(log)
            
        # Let's check the frames on the page
        print("\n--- Frames ---")
        for frame in page.frames:
            print(f"Frame name: {frame.name}, url: {frame.url}")

        await browser.close()

asyncio.run(run())
