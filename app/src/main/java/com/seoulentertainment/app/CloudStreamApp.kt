package com.seoulentertainment.app

import com.seoulentertainment.app.SeoulEntertainmentApp

class CloudStreamApp {
    companion object {
        fun <T> setKey(path: String, value: T) {
            SeoulEntertainmentApp.setKey(path, value)
        }
        
        fun <T> setKey(folder: String, path: String, value: T) {
            SeoulEntertainmentApp.setKey(folder, path, value)
        }
        
        inline fun <reified T : Any> getKey(path: String): T? {
            return SeoulEntertainmentApp.getKey(path)
        }
        
        inline fun <reified T : Any> getKey(path: String, defVal: T?): T? {
            return SeoulEntertainmentApp.getKey(path, defVal)
        }
        
        inline fun <reified T : Any> getKey(folder: String, path: String): T? {
            return SeoulEntertainmentApp.getKey(folder, path)
        }
        
        inline fun <reified T : Any> getKey(folder: String, path: String, defVal: T?): T? {
            return SeoulEntertainmentApp.getKey(folder, path, defVal)
        }
    }
}
