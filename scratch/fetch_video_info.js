const https = require('https');
const crypto = require('crypto');

const keyBytes = Buffer.from("kiemtienmua911ca", 'utf8');
const ivBytes = Buffer.from("1234567890oiuytr", 'utf8');

const url = `https://dramafilez.embedseek.com/api/v1/video?id=j56ij&w=804&h=452&r=dramafilez.jo3.org`;
console.log("Fetching from:", url);

const options = {
    headers: {
        'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36',
        'Referer': 'https://dramafilez.embedseek.com/',
        'Origin': 'https://dramafilez.embedseek.com'
    },
    rejectUnauthorized: false // Ignore SSL issues if any
};

https.get(url, options, (res) => {
    console.log("Status code:", res.statusCode);
    
    let data = '';
    res.on('data', (chunk) => {
        data += chunk;
    });
    
    res.on('end', () => {
        if (res.statusCode !== 200) {
            console.error("Non-200 status code response:", data);
            return;
        }
        
        console.log("Encrypted Hex (first 100 chars):", data.substring(0, 100));
        
        try {
            const ciphertext = Buffer.from(data, 'hex');
            const decipher = crypto.createDecipheriv('aes-128-cbc', keyBytes, ivBytes);
            let decrypted = decipher.update(ciphertext);
            decrypted = Buffer.concat([decrypted, decipher.final()]);
            
            console.log("\nDecrypted Video Info JSON:");
            console.log(decrypted.toString('utf8'));
        } catch (e) {
            console.error("Decryption failed:", e.message);
        }
    });
}).on('error', (e) => {
    console.error("Request error:", e.message);
});
