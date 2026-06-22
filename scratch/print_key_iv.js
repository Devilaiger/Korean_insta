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
        
        // Define window, location, document mock so that the functions can run
        const window = {
            location: {
                protocol: "https:",
                hostname: "dramafilez.embedseek.com"
            }
        };
        const document = {};
        
        const m = (...g) => String.fromCodePoint(...g);
        const p = (g, v) => g.codePointAt(v) || 0;
        
        // S() logic
        const S = () => {
            const g = ue,
                  v = window.location.protocol,
                  P = "10",
                  O = 110,
                  G = 1;
            let F = "";
            const B = p("ᵟ").toString().split("");
            for (let pe = 0; pe < B.length; pe++) F += m(P + B[pe]);
            F += m(p(v, P / 10));
            F += F.slice(1, 3);
            F += m(O, O - 1, O + 7);
            const ae = g(809).split("");
            F += m(ae[3] + ae[2], ae[1] + ae[2]);
            F += m(ae[0] * G + G + ae[3], ae[0] * G + G + ae[3]);
            F += m(ae[3] * P + ae[3] * G, ae[g(472)]().join("").slice(0, 2));
            return F;
        };
        
        // _() logic
        const _ = () => {
            const g = ue,
                  v = window.location.protocol,
                  P = v + "//",
                  O = window.location.hostname,
                  G = v.length * P.length,
                  F = 1;
            let B = "";
            for (let Re = F; Re < 10; Re++) B += m(Re + G);
            let ae = "";
            ae = F + ae + F + ae + F;
            const pe = ae.length * p(O),
                  Je = ae * F + v.length,
                  k = Je + 4,
                  se = p(v, F),
                  Ie = se * F - 2;
            return B + m(G, ae, pe, Je, k, se, Ie);
        };
        
        [S(), _()];
    `;
    const [key, iv] = eval(runCode);
    console.log("KEY STRING:", key);
    console.log("KEY HEX:", Buffer.from(key, 'utf8').toString('hex'));
    console.log("IV STRING:", iv);
    console.log("IV HEX:", Buffer.from(iv, 'utf8').toString('hex'));
} catch (e) {
    console.error("Evaluation error:", e);
}
