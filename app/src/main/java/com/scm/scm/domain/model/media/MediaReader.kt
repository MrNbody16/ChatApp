package com.scm.scm.domain.model.media

import android.content.ContentUris
import android.content.Context
import android.os.Build
import android.provider.MediaStore
import okhttp3.MediaType

class MediaReader(
    private val context: Context
) {
    fun getShareMediaFiles(): List<MediaFile> {
        val mediaFiles = mutableListOf<MediaFile>()

        if(Build.VERSION.SDK_INT >= 26) {
            val queryUri = if (Build.VERSION.SDK_INT >= 29)
                MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL)
            else
                MediaStore.Files.getContentUri("external")

            val projection = arrayOf(
                MediaStore.Files.FileColumns._ID,
                MediaStore.Files.FileColumns.DISPLAY_NAME,
                MediaStore.Files.FileColumns.MIME_TYPE,
                MediaStore.Files.FileColumns.DURATION
            )
            context.contentResolver.query(
                queryUri, projection, null, null
            )?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
                val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DISPLAY_NAME)
                val mimeColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MIME_TYPE)
                val durationColumn = cursor.getColumnIndex(MediaStore.Files.FileColumns.DURATION)
                while(cursor.moveToNext()) {
                    val id = cursor.getLong(idColumn)
                    val name = cursor.getString(nameColumn)
                    val mimeType = cursor.getString(mimeColumn)
                    val duration = cursor.getInt(durationColumn)

                    if(name != null && mimeType != null) {
                        val contentUri = ContentUris.withAppendedId(queryUri ,id)
                        val mediaType = when {
                            mimeType.startsWith("audio/") -> MediaTypes.AUDIO
                            mimeType.startsWith("video/") -> MediaTypes.VIDEO
                            else -> MediaTypes.IMAGE
                        }
                        mediaFiles.add(
                            MediaFile(
                                uri =  contentUri,
                                name = name ,
                                type = mediaType ,
                                duration = duration ?: 0
                            )
                        )
                    }

                }
            }

        }
        return mediaFiles.toList()
    }
}