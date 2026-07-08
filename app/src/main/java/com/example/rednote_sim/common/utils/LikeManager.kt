package com.example.rednote_sim.common.utils

import android.content.Context
import com.example.rednote_sim.data.model.Like
import com.example.rednote_sim.data.model.LikeTargetType
import com.example.rednote_sim.data.model.Note
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.*

/**
 * 点赞管理工具类
 * 负责管理用户的点赞数据，支持添加、删除、查询点赞
 */
class LikeManager(private val context: Context) {
    private val gson = Gson()
    private val likesFile = File(context.filesDir, "likes.json")
    private val jsonDataLoader = JsonDataLoader(context)

    /**
     * 加载所有点赞数据
     */
    suspend fun loadLikes(): List<Like> = withContext(Dispatchers.IO) {
        try {
            if (!likesFile.exists()) {
                // 如果文件不存在，从 assets 复制初始数据
                copyFromAssets()
            }

            val json = likesFile.readText()
            val type = object : TypeToken<List<Like>>() {}.type
            gson.fromJson<List<Like>>(json, type) ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * 获取当前用户点赞的笔记列表
     */
    suspend fun getUserLikedNotes(userId: String = "user_current"): List<Note> {
        val allLikes = loadLikes()
        val userNoteLikes = allLikes.filter {
            it.userId == userId && it.targetType == LikeTargetType.NOTE
        }

        // 加载所有笔记数据
        val allNotes = jsonDataLoader.loadNotes()

        // 为每个点赞找到对应的笔记
        return userNoteLikes.mapNotNull { like ->
            allNotes.find { it.id == like.targetId }?.copy(isLiked = true)
        }
    }

    /**
     * 检查笔记是否已被点赞
     */
    suspend fun isNoteLiked(noteId: String, userId: String = "user_current"): Boolean {
        val likes = loadLikes()
        return likes.any {
            it.userId == userId &&
            it.targetId == noteId &&
            it.targetType == LikeTargetType.NOTE
        }
    }

    /**
     * 获取笔记的实际点赞数量
     */
    suspend fun getNoteLikeCount(noteId: String): Int {
        val allNotes = jsonDataLoader.loadNotes()
        val note = allNotes.find { it.id == noteId }
        val baseLikeCount = note?.likeCount ?: 0

        // 计算实际点赞数：基础点赞数 + 当前点赞记录数
        val likes = loadLikes()
        val currentLikeCount = likes.count {
            it.targetId == noteId && it.targetType == LikeTargetType.NOTE
        }

        return baseLikeCount + currentLikeCount
    }

    /**
     * 添加点赞
     */
    suspend fun addLike(
        targetId: String,
        targetType: LikeTargetType = LikeTargetType.NOTE,
        userId: String = "user_current"
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val likes = loadLikes().toMutableList()

            // 检查是否已经点赞
            if (likes.any {
                it.userId == userId &&
                it.targetId == targetId &&
                it.targetType == targetType
            }) {
                return@withContext false
            }

            // 创建新的点赞记录
            val newLike = Like(
                id = "like_${System.currentTimeMillis()}",
                userId = userId,
                targetId = targetId,
                targetType = targetType,
                likedAt = Date()
            )

            likes.add(newLike)
            saveLikes(likes)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * 删除点赞
     */
    suspend fun removeLike(
        targetId: String,
        targetType: LikeTargetType = LikeTargetType.NOTE,
        userId: String = "user_current"
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val likes = loadLikes().toMutableList()
            val removed = likes.removeAll {
                it.userId == userId &&
                it.targetId == targetId &&
                it.targetType == targetType
            }

            if (removed) {
                saveLikes(likes)
            }
            removed
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * 保存点赞数据到文件
     */
    private suspend fun saveLikes(likes: List<Like>) = withContext(Dispatchers.IO) {
        try {
            val json = gson.toJson(likes)
            likesFile.writeText(json)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * 从 assets 复制初始点赞数据
     */
    private suspend fun copyFromAssets() = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.assets.open("data/likes.json")
            val json = inputStream.bufferedReader().use { it.readText() }
            likesFile.writeText(json)
        } catch (e: Exception) {
            e.printStackTrace()
            // 如果 assets 中没有文件，创建空列表
            likesFile.writeText("[]")
        }
    }
}
