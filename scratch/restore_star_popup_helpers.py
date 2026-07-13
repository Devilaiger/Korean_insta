import os

helpers = [
    ("BilibiliProvider/src/main/kotlin/com/cncverse/StarPopupHelper.kt", "com.cncverse"),
    ("CastleTvProvider/src/main/kotlin/com/cncverse/StarPopupHelper.kt", "com.cncverse"),
    ("GoldenAudiobook/src/main/kotlin/com/cncverse/StarPopupHelper.kt", "com.cncverse"),
    ("HDOProvider/src/main/kotlin/com/hdo/StarPopupHelper.kt", "com.hdo"),
    ("HDrezkaProvider/src/main/kotlin/com/hexated/StarPopupHelper.kt", "com.hexated"),
    ("LibriVoxAudiobook/src/main/kotlin/com/RowdyAvocado/StarPopupHelper.kt", "com.RowdyAvocado"),
    ("MovieBoxProvider/src/main/kotlin/com/cncverse/StarPopupHelper.kt", "com.cncverse"),
    ("MovieBoxProviderIN/src/main/kotlin/com/cncverse/StarPopupHelper.kt", "com.cncverse"),
    ("RadioIndiaProvider/src/main/kotlin/com/cncverse/radioindia/StarPopupHelper.kt", "com.cncverse.radioindia"),
    ("SKTechProvider/src/main/kotlin/com/cncverse/StarPopupHelper.kt", "com.cncverse"),
    ("TamilDhoolProvider/src/main/kotlin/com/cncverse/StarPopupHelper.kt", "com.cncverse"),
]

def main():
    base_dir = r"c:\Users\Anurag\Desktop\KoreanDrama\Korean_insta\Server_for_Korean_insta"
    for rel_path, package in helpers:
        filepath = os.path.join(base_dir, rel_path)
        os.makedirs(os.path.dirname(filepath), exist_ok=True)
        content = f"""package {package}

import android.content.Context

object StarPopupHelper {{
    fun showStarPopupIfNeeded(context: Context) {{
        // Shadow implementation to block popups dynamically
    }}
}}
"""
        with open(filepath, "w", encoding="utf-8") as f:
            f.write(content)
        print(f"[RESTORED] {rel_path} with package {package}")

if __name__ == "__main__":
    main()
