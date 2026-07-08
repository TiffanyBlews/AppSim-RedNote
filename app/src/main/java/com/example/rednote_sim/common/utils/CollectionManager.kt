package com.example.rednote_sim.common.utils

import android.content.Context
import com.example.rednote_sim.data.model.Collection
import com.example.rednote_sim.data.model.Note
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

/**
 * 收藏管理工具类
 * 负责管理用户的收藏数据，支持添加、删除、查询收藏
 */
class CollectionManager(private val context: Context) {
    private val gson = Gson()
    private val collectionsFile = File(context.filesDir, "collections.json")
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
    private val jsonDataLoader = JsonDataLoader(context)

    /**
     * 加载所有收藏数据
     */
    suspend fun loadCollections(): List<Collection> = withContext(Dispatchers.IO) {
        try {
            if (!collectionsFile.exists()) {
                // 如果文件不存在，从 assets 复制初始数据
                copyFromAssets()
            }

            val json = collectionsFile.readText()
            val type = object : TypeToken<List<Collection>>() {}.type
            gson.fromJson<List<Collection>>(json, type) ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * 获取当前用户的收藏列表
     */
    suspend fun getUserCollections(userId: String = "user_current"): List<Collection> {
        val allCollections = loadCollections()
        val userCollections = allCollections.filter { it.userId == userId }

        // 加载所有笔记数据
        val allNotes = jsonDataLoader.loadNotes()

        // 为每个收藏填充完整的note对象
        return userCollections.mapNotNull { collection ->
            val note = allNotes.find { it.id == collection.noteId }
            if (note != null) {
                collection.copy(note = note)
            } else {
                null // 如果找不到对应的笔记，过滤掉这个收藏
            }
        }
    }

    /**
     * 检查笔记是否已被收藏
     */
    suspend fun isNoteCollected(noteId: String, userId: String = "user_current"): Boolean {
        val collections = getUserCollections(userId)
        return collections.any { it.noteId == noteId }
    }

    /**
     * 添加收藏
     */
    suspend fun addCollection(
        noteId: String,
        userId: String = "user_current",
        folderName: String = "默认收藏夹",
        folderId: String = "folder_default"
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val collections = loadCollections().toMutableList()

            // 检查是否已经收藏
            if (collections.any { it.noteId == noteId && it.userId == userId }) {
                return@withContext false
            }

            // 加载笔记数据
            val allNotes = jsonDataLoader.loadNotes()
            val note = allNotes.find { it.id == noteId } ?: return@withContext false

            // 创建新的收藏记录
            val newCollection = Collection(
                id = "collection_${System.currentTimeMillis()}",
                userId = userId,
                noteId = noteId,
                note = note,
                folderId = folderId,
                folderName = folderName,
                collectedAt = Date()
            )

            collections.add(newCollection)
            saveCollections(collections)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * 删除收藏
     */
    suspend fun removeCollection(
        noteId: String,
        userId: String = "user_current"
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val collections = loadCollections().toMutableList()
            val removed = collections.removeAll { it.noteId == noteId && it.userId == userId }

            if (removed) {
                saveCollections(collections)
            }
            removed
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * 保存收藏数据到文件
     */
    private suspend fun saveCollections(collections: List<Collection>) = withContext(Dispatchers.IO) {
        try {
            val json = gson.toJson(collections)
            collectionsFile.writeText(json)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * 从 assets 复制初始收藏数据
     */
    private suspend fun copyFromAssets() = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.assets.open("data/collections.json")
            val json = inputStream.bufferedReader().use { it.readText() }
            collectionsFile.writeText(json)
        } catch (e: Exception) {
            e.printStackTrace()
            // 如果 assets 中没有文件，创建空列表
            collectionsFile.writeText("[]")
        }
    }
}
