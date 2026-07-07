from curl_cffi import requests

url = "https://xcloud.autos/apis/redirect/ejVDQ-Xg5L2-RsdEl-mdjZK-VS82M-2IzUS-tzb0h-UK3NX-STlJV-nA1Tl-o2QVZ-XOU9r-M29lc-WNXcH-pMSHh-wVWsv-cXkvS-lZoVj-JiMEZ-pc3JR-aE11Y-UNTL0-VMWmd-wSFMz-dXFJM-1Frck-I5ZHM-zT1VB-OEhjT-ER1V2-c0YmV-COUx5-cjNsd-mtPZU-pKdXh-4aXlR-dmp6U-0c5U0-Q2eEZ-GbUZF-dHFZR-2I5U0-tYTm1-oejdW-NkJxa-0l0ej-Nnc2F-4bk1w-aTJlS-HQvek-9qd0R-Rd2lU-eFZOa-WtlaE-R6U0F-kM1NF-UHROV-HJyNF-BlRGN-kWTdq-K0E5Z-0xqZH-FvT2h-PdWN1-K0Jnb-HlkZD-Z0K1R-1OCto-R0FJc-29sUy-9SMyt-qU1Fv-eEQ2R-3orM0-VOcDZ-aeFk4-elVYY-XVjcF-BycWV-mUEg3-R3VpR-UJraG-txVUd-tNHJK-NDNIa-09nWn-lVN0t-5dmdB-QkNJd-zViTT-JEQjR-YbWNW-amNMR-kQyWn-EyTW5-UTURP-ZXdCb-1VTcm-p0NW9-UTzdX-MXVaY-1puRE-9yem5-EUFl4-My91O-EMwaG-xsdlF-TV1Ax-YjRtb-00wMU-9jZFd-2SVZy-Yys3Y-TlIbV-Bsck8-zOVZU-cXVjT-GJrOD-EwaS9-hQmNN-M1RUa-3pudj-lFZWt-zalc5-VEFpO-FN4OH-JnV3V-NUlht-RmROT-25hNU-5vR1d-RMVE4-VFNXO-EVobn-B0OG8-xZFBV-dGhId-GtJbX-ZhM1B-OT21v-UkZ0W-UxDdD-Q2TTN-5UVZG-OFNjb-1Jad0-VYazF-TSDFo-WVRhM-kRBSU-JPRDc-rbUx0-czBrR-UFRMm-tiQ3I-4ODI4-VFRtZ-E1KRz-RyZjR-QMFZj-UHhUU-EhlM2-5RL1d-qYkpr-b0hXN-zBLOW-9HRFc-xb0FQ-cWU2d-jVXSD-duVk1-qMnZh-cXk4b-npabm-dHQXg-3Wk1n-TkFEU-URwZk-JWUFB-jNGlR-bktZZ-3FVSH-c9"
headers = {
    "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
    "Referer": "https://xcloud.autos/stream_713b90f8a31c486"
}

print(f"Fetching redirect link: {url}")
try:
    r = requests.get(url, headers=headers, impersonate="chrome124", allow_redirects=False)
    print(f"Status: {r.status_code}")
    print("Headers:")
    for k, v in r.headers.items():
        print(f"  {k}: {v}")
except Exception as e:
    print("Error:", e)
