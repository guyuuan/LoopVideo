package com.smartmi.loopvideo.network.download

import android.content.Context
import com.google.common.annotations.VisibleForTesting
import okio.ForwardingFileSystem
import okio.Path.Companion.toOkioPath
import okio.Path.Companion.toPath
import java.io.File

/**
 * @author: Chen
 * @createTime: 2022/11/1 16:44
 * @description:
 **/
class FileManager(private val cacheDirectory: File) {
    companion object {
        private var _instance: FileManager? = null
        fun getInstance(context: Context): FileManager {
            return _instance ?: synchronized(this) {
                _instance ?: FileManager(context.cacheDir).also {
                    _instance = it
                }
            }
        }

        @VisibleForTesting
        fun getInstanceForTest(file: File): FileManager {
            return _instance ?: synchronized(this) {
                _instance ?: FileManager(file).also {
                    _instance = it
                }
            }
        }
    }

    private val fileSystem = object : ForwardingFileSystem(SYSTEM) {

    }

    fun createTempFile(fileName: String): File {
        val file = File(cacheDirectory.absolutePath + "/$fileName.tmp")
        val path = file.toOkioPath()
        if (!fileSystem.exists(path)) {
            path.parent?.let(fileSystem::createDirectories)
            file.createNewFile()
        } else {
            fileSystem.delete(path)
            file.createNewFile()
        }
        return file
    }

    fun removeTempExtension(downloadInfo: DownloadInfo.Running): String {
        if (downloadInfo.path.endsWith(".tmp")) {
            val target = downloadInfo.path.replace(".tmp", "")
            fileSystem.atomicMove(
                downloadInfo.path.toPath(),
                target.toPath()
            )
            return target
        }
        return downloadInfo.path
    }
}