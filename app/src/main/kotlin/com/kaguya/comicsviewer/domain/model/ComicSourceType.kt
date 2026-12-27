package com.kaguya.comicsviewer.domain.model

import com.kaguya.comicsviewer.util.ComicFilenameParser

/** 漫画数据源类型。 */
enum class ComicSourceType {
    /** 本地文件夹（通过 SAF 取得 DocumentFile）。 */
    LOCAL,

    /** SMB 远程共享。 */
    SMB
}

/** 漫画库中一本书的元数据。 */
data class Comic(
    val id: Long,
    val sourceId: Long,
    val title: String,
    /** 从文件名解析出的艺术家，无法识别时为 [ComicFilenameParser.UNKNOWN_ARTIST]（"#"）。 */
    val artist: String = ComicFilenameParser.UNKNOWN_ARTIST,
    /** 去掉艺术家、开头日期/时间与尾部标签后的正式漫画名。 */
    val cleanTitle: String = "",
    /** true 表示艺术家由用户手工指定，重新扫描时不覆盖。 */
    val artistManual: Boolean = false,
    val filePath: String,
    val sizeBytes: Long,
    val pageCount: Int,
    val coverPath: String?,
    val addedAt: Long,
    val updatedAt: Long
)

/** 手工修改漫画艺术家时的更新项。 */
data class ComicArtistOverride(
    val comicId: Long,
    val artist: String,
    val cleanTitle: String
)

/** 漫画的本地缓存状态。 */
data class ComicCache(
    val comicId: Long,
    val state: CacheState,
    val archiveFile: String?,
    val extractedDir: String?,
    val totalBytes: Long,
    val downloadedBytes: Long,
    val lastError: String?,
    /**
     * true 表示 archiveFile 是用户原始文件（如外部存储上的压缩包，本地源直接读取场景）。
     * 此时删除缓存不应删除该文件，只清理解压目录。
     */
    val isExternalArchive: Boolean = false
)

enum class CacheState {
    /** 未缓存，需要下载/复制。 */
    PENDING,

    /** 正在下载/复制。 */
    DOWNLOADING,

    /** 已下载但未解压。 */
    DOWNLOADED,

    /** 正在解压。 */
    EXTRACTING,

    /** 已解压，可直接阅读。 */
    READY,

    /** 失败。 */
    FAILED
}

/** 阅读进度。 */
data class ReadingProgress(
    val comicId: Long,
    val page: Int,
    val updatedAt: Long,
    val isFinished: Boolean = false
)

/**
 * 漫画页的展示模型。
 * - ZIP/CBZ（直接读压缩包）：[archivePath] + [entryName] 非空，[path] 为空
 * - RAR（先整包解压）：[path] 为解压目录下的文件绝对路径，[archivePath]/[entryName] 为空
 */
data class ComicPage(
    val comicId: Long,
    val index: Int,
    val path: String? = null,
    val archivePath: String? = null,
    val entryName: String? = null
) {
    /** 是否来自 ZIP 压缩包（需按需解压单页）。 */
    val isArchive: Boolean get() = archivePath != null && entryName != null
}
