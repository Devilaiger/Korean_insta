import urllib.request
import os

artifact_dir = r"C:\Users\Anurag\.gemini\antigravity-ide\brain\7c600319-25b3-4015-a016-deb1e520d3a5"
os.makedirs(artifact_dir, exist_ok=True)

screenshots = {
    "seoul_serenity.jpg": "https://lh3.googleusercontent.com/aida/AP1WRLvANe29k_uk3kYxNfJS5OuP9PShbo0vd8SlTD05RlG2NWfb86e_H8_KKe5dTdSTjrPXa0Tuc5GiubE9LdtWXKo1BIBeXMLxxEoLEf1DSxPZw-SiZ9Hledw0vgOEUQCi_bt5X4RZOogdIlpBjSB7pFUiNcdilrVQ2g-yTX2Vf3fyEtBGN9bUfo9EaYHjdBZrc5SMUHzX2beLIyZxmumBxQRFT6A5cDTXYI6aM-5yVb7M_T9a0ZDd1hj8xw",
    "melody_of_the_heart.jpg": "https://lh3.googleusercontent.com/aida/AP1WRLucFoKaEjQRgUxvOxBFiM5Uu3Cxfe6eEltYOW7czrKnfo3EeDy2_vwEf-2fI_Q89zit_7gR2jtbgyR6ZBPAZ0R4ymgzA1hJW34JawjayF4KEmSAqGF6vwjtZ7GkEecopVy0Qyg4FiS18Rvnrcxg0_xc-bFPfYamkHNmWeF2ZYfBbrC79A13ua-wQyoXhz3j87aK599OW9FYgkwdWX1SuyeCrUNptN1WrCjpNjgR15wSUToDcgjWY3zxuHQ"
}

for name, url in screenshots.items():
    dest = os.path.join(artifact_dir, name)
    try:
        print(f"Downloading screenshot {name}...")
        req = urllib.request.Request(url, headers={'User-Agent': 'Mozilla/5.0'})
        with urllib.request.urlopen(req) as response:
            with open(dest, 'wb') as f:
                f.write(response.read())
        print(f"Successfully saved to {dest} ({os.path.getsize(dest)} bytes)")
    except Exception as e:
        print(f"Failed to download {name}: {e}")
