package com.semyqofu.exschool.data.cache

import android.content.Context
import com.google.gson.Gson
import com.semyqofu.exschool.domain.DiarySnapshot
import java.io.File

/** Lightweight local Gson snapshot cache in `noBackupFilesDir` for instant startup & offline reading. */
class DiaryCache(context: Context) {

    private val file = File(context.applicationContext.noBackupFilesDir, "diary_snapshot.json")
    private val gson = Gson()

    fun load(): DiarySnapshot? = runCatching {
        if (!file.exists()) return null
        file.readText(Charsets.UTF_8).takeIf { it.isNotBlank() }?.let {
            gson.fromJson(it, DiarySnapshot::class.java)
        }
    }.getOrNull()

    fun save(snapshot: DiarySnapshot) {
        runCatching {
            val tmp = File(file.parentFile, "${file.name}.tmp")
            tmp.writeText(gson.toJson(snapshot), Charsets.UTF_8)
            if (!tmp.renameTo(file)) {
                file.writeText(gson.toJson(snapshot), Charsets.UTF_8)
                tmp.delete()
            }
        }
    }

    fun clear() {
        runCatching { file.delete() }
    }
}
