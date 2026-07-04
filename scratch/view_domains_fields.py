import os
import re

ROOT_DIR = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta"

files_to_check = [
    r"Zinkmovies\src\main\kotlin\com\zinkmovies\ZinkmoviesPlugin.kt",
    r"Ultima\src\main\kotlin\com\phisher98\Utils\UltimaUtils.kt",
    r"UHDmoviesProvider\src\main\kotlin\com\phisher98\UHDmoviesProviderPlugin.kt",
    r"Toonstream\src\main\kotlin\com\Toonstream\ToonstreamProvider.kt",
    r"Tamilblasters\src\main\kotlin\tamilblasters\TamilblastersPlugin.kt",
    r"StreamPlay\src\main\kotlin\com\Phisher98\StreamPlayParser.kt",
    r"Pmsm\src\main\kotlin\com\pmsm\PmsmPlugin.kt",
    r"MultiMoviesProvider\src\main\kotlin\com\phisher98\MultiMoviesProviderPlugin.kt",
    r"Movierulzhd\src\main\kotlin\com\phisher98\MovierulzhdPlugin.kt",
    r"Movies4u\src\main\kotlin\com\movies4u\Movies4uProvider.kt",
    r"Hindmoviez\src\main\kotlin\com\hindmoviez\hindmoviezPlugin.kt",
    r"HDhub4u\src\main\kotlin\com\hdhub4u\HDhub4uPlugin.kt",
    r"FourKHDHub\src\main\kotlin\com\fourKHDHub\FourKHDHubProvider.kt",
    r"Fibwatch\src\main\kotlin\com\Fibwatch\FibwatchPlugin.kt",
    r"DudeFilms\src\main\kotlin\com\dudefilms\dudefilmsPlugin.kt",
    r"Cinefreak\src\main\kotlin\com\cinefreak\CinefreakPlugin.kt",
    r"BanglaPlex\src\main\kotlin\com\BanglaPlex\BanglaPlexProvider.kt"
]

for rel_path in files_to_check:
    full_path = os.path.join(ROOT_DIR, rel_path)
    if not os.path.exists(full_path):
        print(f"NOT FOUND: {rel_path}")
        continue
    try:
        with open(full_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # Search for Domains or DomainsParser class definition and print 15 lines
        match = re.search(r'(data class Domains|class DomainsParser)', content)
        if match:
            start_idx = match.start()
            # find line number
            line_no = content.count('\n', 0, start_idx) + 1
            print(f"=== {rel_path} ===")
            lines_content = content.split('\n')[line_no-1 : line_no+15]
            print('\n'.join(lines_content))
            print()
        else:
            print(f"=== {rel_path} === (No pattern matched)")
    except Exception as e:
        print(f"ERROR reading {rel_path}: {e}")
