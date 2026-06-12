package com.lagradost.cloudstream3

import com.lagradost.cloudstream3.utils.Event

class MainActivity : androidx.appcompat.app.AppCompatActivity() {
    companion object {
        val afterPluginsLoadedEvent = Event(com.seoulentertainment.app.MainActivity.afterPluginsLoadedEvent)
        val mainPluginsLoadedEvent = Event(com.seoulentertainment.app.MainActivity.mainPluginsLoadedEvent)
        val afterRepositoryLoadedEvent = Event(com.seoulentertainment.app.MainActivity.afterRepositoryLoadedEvent)
        val bookmarksUpdatedEvent = Event(com.seoulentertainment.app.MainActivity.bookmarksUpdatedEvent)
        val reloadHomeEvent = Event(com.seoulentertainment.app.MainActivity.reloadHomeEvent)
        val reloadLibraryEvent = Event(com.seoulentertainment.app.MainActivity.reloadLibraryEvent)
    }
}
