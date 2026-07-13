        case "/watch-together/room/create": {
          if (request.method !== "POST") {
            return new Response("Method not allowed", { status: 405 });
          }
          const { roomName, mediaUrl, mediaTitle } = await request.json();
          if (!mediaUrl) {
            return new Response(JSON.stringify({ error: "Missing mediaUrl" }), {
              status: 400,
              headers: { "Content-Type": "application/json", "Access-Control-Allow-Origin": "*" },
            });
          }

          // Generate a unique 6-character room code
          const roomId = Math.random().toString(36).substring(2, 8).toUpperCase();

          const roomRecord = {
            roomId,
            roomName: roomName || "Watch Room",
            creatorUid: user.uid,
            mediaUrl,
            mediaTitle: mediaTitle || "Untitled Media",
            status: "active",
            createdAt: new Date().toISOString(),
          };

          // Save room metadata in MongoDB watch_rooms collection
          await callMongoDB("insertOne", "watch_rooms", { document: roomRecord }, null, env);

          return new Response(JSON.stringify({ success: true, roomId, creatorUid: user.uid }), {
            status: 200,
            headers: { "Content-Type": "application/json", "Access-Control-Allow-Origin": "*" },
          });
        }

        default:
          return new Response(JSON.stringify({ error: "Not found" }), {
            status: 404,
            headers: { "Content-Type": "application/json", "Access-Control-Allow-Origin": "*" },
          });
      }