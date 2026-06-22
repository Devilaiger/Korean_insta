const fs = require('fs');

const js = fs.readFileSync('c:/Users/Anurag/Desktop/KoreanDrama/Korean_insta/scratch/index-CDXAfQOC.js', 'utf8');

// Find the definition of T = async
const tIdx = js.indexOf("T=async g=>{");
if (tIdx === -1) {
    console.log("Could not find T function");
    process.exit(1);
}

// Let's print 5000 characters before T
const start = Math.max(0, tIdx - 4000);
const end = tIdx + 1000;
console.log("--- Code around T ---");
console.log(js.substring(start, end));
console.log("----------------------");
