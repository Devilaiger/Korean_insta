const fs = require('fs');

const js = fs.readFileSync('c:/Users/Anurag/Desktop/KoreanDrama/Korean_insta/scratch/index-CDXAfQOC.js', 'utf8');

const targets = ['399', '0x18f', '0x18F'];
for (const t of targets) {
    let pos = -1;
    while ((pos = js.indexOf(t, pos + 1)) !== -1) {
        // Ensure it's a word boundary
        const prevChar = js[pos - 1] || '';
        const nextChar = js[pos + t.length] || '';
        if (/[a-zA-Z0-9_]/.test(prevChar) || /[a-zA-Z0-9_]/.test(nextChar)) {
            continue;
        }
        console.log(`Found target '${t}' at index ${pos}`);
        const start = Math.max(0, pos - 150);
        const end = Math.min(js.length, pos + 250);
        console.log("Snippet:", js.substring(start, end));
        console.log("-" * 40);
    }
}
