const fs = require('fs');

const js = fs.readFileSync('c:/Users/Anurag/Desktop/KoreanDrama/Korean_insta/scratch/index-CDXAfQOC.js', 'utf8');

// Find the kl() function
const idx = js.indexOf("function kl(){const n=");
if (idx === -1) {
    console.log("Could not find kl() function");
    process.exit(1);
}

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

if (endArray === -1) {
    console.log("Could not find end of array");
    process.exit(1);
}

const arraySlice = js.substring(startArray, endArray + 1);

// Evaluate array slice safely
const arr = eval(arraySlice);
console.log("Parsed array size:", arr.length);

const target = "/api/v1/info?id=";
const valIdx = arr.indexOf(target);
console.log("Target index in array:", valIdx);

if (valIdx === -1) {
    console.log("Target string not found in array");
    process.exit(1);
}

const actualVal = valIdx + 343;
console.log("ue index value (decimal):", actualVal);
console.log("ue index value (hex):", "0x" + actualVal.toString(16));

// Search JS for "ue(" followed by actualVal (either in decimal or hex)
const hexVal = "0x" + actualVal.toString(16);
const hexValUpper = "0x" + actualVal.toString(16).toUpperCase();

// Let's search for "ue(399" or "ue(0x18f"
// We can use a regex to search for references
const regex = new RegExp(`\\bue\\(\\s*(?:${actualVal}|${hexVal}|${hexValUpper})\\s*,`, 'g');
let match;
while ((match = regex.exec(js)) !== null) {
    console.log(`\nFound match at position ${match.index}: ${match[0]}`);
    const start = Math.max(0, match.index - 200);
    const end = Math.min(js.length, match.index + 800);
    console.log("--- Snippet ---");
    console.log(js.substring(start, end));
    console.log("----------------");
}
