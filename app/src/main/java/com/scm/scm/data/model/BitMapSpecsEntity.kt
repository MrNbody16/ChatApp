package com.scm.scm.data.model

import android.graphics.Bitmap
import android.graphics.Color
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.scm.scm.utils.generateColoredBitmap


@Entity(tableName = "bitmaps")
data class BitMapSpecsEntity(
    @PrimaryKey(autoGenerate = true) var id: Int = 0,
    val red: Int,
    val green: Int,
    val blue: Int,
    val width: Int,
    val height: Int,
    val alpha: Int,
    var bitmapRelatedId: String,
    var bitmapPurpose: Purpose = Purpose.PROFILE
) {
    companion object {
        fun extractBitmapSpecs(
            bitmap: Bitmap = generateColoredBitmap(width = 240, height = 240),
            relatedId: String,
            purpose: Purpose = Purpose.PROFILE
        ): BitMapSpecsEntity {
            // Get the width and height
            val width = bitmap.width
            val height = bitmap.height
            // Assume the bitmap is uniformly colored and sample the color from (0, 0)
            val colorInt = bitmap.getPixel(0, 0)
            // Extract RGB values
            val red = Color.red(colorInt)
            val green = Color.green(colorInt)
            val blue = Color.blue(colorInt)
            val alpha = Color.alpha(colorInt)
            // Create and return the BitmapSpecEntity
            return BitMapSpecsEntity(
                red = red,
                green = green,
                blue = blue,
                width = width,
                height = height,
                alpha = alpha,
                bitmapRelatedId = relatedId,
                bitmapPurpose = purpose
            )
        }

        fun extractBitmapSpecs(bitmapSpecs: BitMapSpecsEntity): Bitmap {
            return generateColoredBitmap(
                color = _root_ide_package_.androidx.compose.ui.graphics.Color(
                    red = bitmapSpecs.red, green = bitmapSpecs.green,
                    blue = bitmapSpecs.blue
                ),
                width = bitmapSpecs.width,
                height = bitmapSpecs.height
            )
        }

    }

    enum class Purpose(val value: Int) {
        PROFILE(0), OTHER(-1)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is BitMapSpecsEntity) return false
        return id == other.id &&
                width == other.width &&
                height == other.height &&
                bitmapRelatedId == other.bitmapRelatedId &&
                bitmapPurpose == other.bitmapPurpose &&
                red == other.red &&
                blue == other.blue &&
                green == other.green &&
                alpha == other.alpha
    }

    override fun hashCode(): Int {
        var result = id
        result = 31 * result + red
        result = 31 * result + green
        result = 31 * result + blue
        result = 31 * result + width
        result = 31 * result + height
        result = 31 * result + alpha
        result = 31 * result + bitmapRelatedId.hashCode()
        result = 31 * result + bitmapPurpose.hashCode()
        return result
    }


}
