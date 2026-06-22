const fs = require('fs');

const js = fs.readFileSync('c:/Users/Anurag/Desktop/KoreanDrama/Korean_insta/scratch/index-CDXAfQOC.js', 'utf8');

// Find the definition of q which is: q=async()=>
const qIdx = js.indexOf("q=async()=>{");
if (qIdx === -1) {
    console.log("Could not find q function");
    process.exit(1);
}

// Let's print the code before q to locate M
const start = Math.max(0, qIdx - 1500);
const end = qIdx + 200;
console.log("--- Code before q ---");
console.log(js.substring(start, end));
console.log("----------------------");
