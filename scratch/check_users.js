const { MongoClient } = require('mongodb');
const uri = "mongodb+srv://seoul_entertainments:seoul@cluster0.7cvkl.mongodb.net/?appName=Cluster0";
const client = new MongoClient(uri);

async function run() {
  try {
    await client.connect();
    const db = client.db('seoul_insta_db');
    const col = db.collection('users');
    const users = await col.find({}).toArray();
    console.log("Users in DB:", JSON.stringify(users, null, 2));
  } finally {
    await client.close();
  }
}
run().catch(console.dir);
