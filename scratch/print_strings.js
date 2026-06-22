const fs = require('fs');

const js = fs.readFileSync('c:/Users/Anurag/Desktop/KoreanDrama/Korean_insta/scratch/index-CDXAfQOC.js', 'utf8');

const idx = js.indexOf("function kl(){const n=");
const startArray = js.indexOf("[", idx);
let bracketCount = 0;
let endArray = -1;
for (let i = startArray; i < js.length; i++) {
    if (js[i] === '[') bracketCount++;
    else if (js[i] === ']') {
        bracketCount--;
        if (bracketCount === 0) {
            endArray = i;
            break;
        }
    }
}

const arraySlice = js.substring(startArray, endArray + 1);
const arr = eval(arraySlice);

// Let's print string indices for important strings
for (let i = 0; i < arr.length; i++) {
    const val = i + 343;
    const str = arr[i];
    if (str.includes("info") || str.includes("api") || str.includes("stream") || str.includes("play") || str.includes("decrypt") || str.includes("key") || str.includes("aes") || str.includes("iv")) {
        console.log(`ue(${val}) -> "${str}"`);
    }
}
