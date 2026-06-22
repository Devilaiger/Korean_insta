const fs = require('fs');

const js = fs.readFileSync('c:/Users/Anurag/Desktop/KoreanDrama/Korean_insta/scratch/index-CDXAfQOC.js', 'utf8');

const iifeMatch = js.match(/\(function\([^)]+\)\{.*?\}\)\(kl,\d+\)/);
if (!iifeMatch) {
    console.log("Could not find IIFE");
    process.exit(1);
}
const rotCode = iifeMatch[0];

const ueStart = js.indexOf("function ue(n,e){");
let bracketCount = 0;
let ueEnd = -1;
for (let i = ueStart; i < js.length; i++) {
    if (js[i] === '{') bracketCount++;
    else if (js[i] === '}') {
        bracketCount--;
        if (bracketCount === 0) {
            ueEnd = i;
            break;
        }
    }
}
const ueCode = js.substring(ueStart, ueEnd + 1);

const klStart = js.indexOf("function kl(){");
bracketCount = 0;
let klEnd = -1;
for (let i = klStart; i < js.length; i++) {
    if (js[i] === '{') bracketCount++;
    else if (js[i] === '}') {
        bracketCount--;
        if (bracketCount === 0) {
            klEnd = i;
            break;
        }
    }
}
const klCode = js.substring(klStart, klEnd + 1);

try {
    const runCode = `
        ${klCode}
        ${rotCode}
        ${ueCode}
        
        const results = {};
        for (let i = 0; i < 2000; i++) {
            try {
                results[i] = ue(i);
            } catch(e) {}
        }
        results;
    `;
    const decoded = eval(runCode);
    for (const [k, v] of Object.entries(decoded)) {
        if (v && v.trim() !== "undefined") {
            console.log(`ue(${k}) -> "${v}"`);
        }
    }
} catch (e) {
    console.error("Evaluation error:", e);
}
