const fs = require('fs');

const js = fs.readFileSync('c:/Users/Anurag/Desktop/KoreanDrama/Korean_insta/scratch/index-CDXAfQOC.js', 'utf8');

// The decoder function is ue(n,e).
// Let's search for "ue(577" or "ue(0x241" or "ue(0x241,"
const targets = ['577', '0x241', '0x241', '676', '0x2a4', '0x2A4'];

for (const t of targets) {
    let pos = -1;
    while ((pos = js.indexOf(t, pos + 1)) !== -1) {
        // Ensure it's inside a function call like ue(...) or equivalent
        const snippet = js.substring(Math.max(0, pos - 150), Math.min(js.length, pos + 600));
        if (snippet.includes('ue(') || snippet.includes('v(') || snippet.includes('P(') || snippet.includes('g(') || snippet.includes('O(')) {
            console.log(`Found target '${t}' at index ${pos}`);
            console.log("Snippet:");
            console.log(snippet);
            console.log("=========================================");
        }
    }
}
