package com.scm.scm.utils

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.scm.scm.LocalLightMode
import com.scm.scm.R
import com.scm.scm.presentation.theme.DarkModeColor
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.utils.ext.textAlpha

sealed class Permissions() {

    interface Details {
        val permissionTitle: String
        val description: String
        val permoDescription: String
        val permissions: Array<String>
    }

    companion object {

        fun checkMediaPermissions(context: Context): Boolean =
            if (Build.VERSION.SDK_INT >= 33) {
                ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_MEDIA_IMAGES
                ) == PackageManager.PERMISSION_GRANTED &&
                        ActivityCompat.checkSelfPermission(
                            context,
                            Manifest.permission.READ_MEDIA_VIDEO
                        ) == PackageManager.PERMISSION_GRANTED
            } else
                ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ) == PackageManager.PERMISSION_GRANTED

        fun checkCameraPermission(context: Context) =
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED

        fun checkVideoPermission(context: Context) =
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED


        fun mediaPermission(context: Context) = object : Details {
            override val permissionTitle: String
                get() = if (Build.VERSION.SDK_INT >= 33) context.resources.getString(R.string.mediaPermTitle) else context.resources.getString(
                    R.string.readExternalPermTitle
                )
            override val description: String
                get() = if (Build.VERSION.SDK_INT >= 33) context.resources.getString(R.string.mediaDescription) else context.resources.getString(
                    R.string.readExternalPermDescription
                )
            override val permoDescription: String
                get() = if (Build.VERSION.SDK_INT >= 33) context.resources.getString(R.string.mediaPermoDescription) else context.resources.getString(
                    R.string.readExternalPermoDescription
                )
            override val permissions: Array<String>
                get() = if (Build.VERSION.SDK_INT >= 33)
                    arrayOf(
                        Manifest.permission.READ_MEDIA_VIDEO,
                        Manifest.permission.READ_MEDIA_IMAGES
                    )
                else
                    arrayOf(
                        Manifest.permission.READ_EXTERNAL_STORAGE
                    )
        }


        @RequiresApi(value = Build.VERSION_CODES.TIRAMISU)
        fun mediaAudioPermission(context: Context) = object : Details {
            override val permissionTitle: String
                get() = context.resources.getString(R.string.mediaAudioPermTitle)
            override val description: String
                get() = context.resources.getString(R.string.mediaAudioDescription)
            override val permoDescription: String
                get() = context.resources.getString(R.string.mediaAudioPermoDescription)
            override val permissions: Array<String>
                get() = arrayOf(Manifest.permission.READ_MEDIA_AUDIO)
        }

        fun cameraPermission(context: Context) = object : Details {
            override val permissionTitle: String
                get() = context.resources.getString(R.string.cameraPermTitle)
            override val description: String
                get() = context.resources.getString(R.string.mediaDescription)
            override val permoDescription: String
                get() = context.resources.getString(R.string.mediaPermoDescription)
            override val permissions: Array<String>
                get() = arrayOf(Manifest.permission.CAMERA)
        }


        fun videoPermission(context: Context) = object : Details {
            override val permissionTitle: String
                get() = context.resources.getString(R.string.videoPermTitle)
            override val description: String
                get() = context.resources.getString(R.string.videoPermDescription)
            override val permoDescription: String
                get() = context.resources.getString(R.string.videoPermPermoDescription)
            override val permissions: Array<String>
                get() = arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.RECORD_AUDIO
                )
        }


        fun didPermanentlyDeclinedMedia(context: Context): Boolean {
            val sp = context.getSharedPreferences(Consts.ConfigSp, Context.MODE_PRIVATE)
            if (Build.VERSION.SDK_INT >= 33) {
                var videoState = false
                var imageState = false
                if (sp.getBoolean(
                        Manifest.permission.READ_MEDIA_IMAGES,
                        false
                    ) == true && ActivityCompat.shouldShowRequestPermissionRationale(
                        context as Activity,
                        Manifest.permission.READ_MEDIA_IMAGES
                    ) == false
                )
                    imageState = true
                if (sp.getBoolean(
                        Manifest.permission.READ_MEDIA_VIDEO,
                        false
                    ) == true && ActivityCompat.shouldShowRequestPermissionRationale(
                        context as Activity,
                        Manifest.permission.READ_MEDIA_VIDEO
                    ) == false
                )
                    videoState = true
                if (videoState || imageState)
                    return true
            } else {
                if (sp.getBoolean(
                        Manifest.permission.READ_EXTERNAL_STORAGE,
                        false
                    ) == true && ActivityCompat.shouldShowRequestPermissionRationale(
                        context as Activity,
                        Manifest.permission.READ_EXTERNAL_STORAGE
                    ) == false
                )
                    return true
            }
            return false
        }

        fun didPermanentlyDeclinedCamera(context: Context): Boolean {
            val sp = context.getSharedPreferences(Consts.ConfigSp, Context.MODE_PRIVATE)
            return sp.getBoolean(
                Manifest.permission.CAMERA,
                false
            ) == true && ActivityCompat.shouldShowRequestPermissionRationale(
                context as Activity,
                Manifest.permission.CAMERA
            ) == false
        }

        fun didPermanentlyDeclinedVideo(context: Context): Boolean {
            val sp = context.getSharedPreferences(Consts.ConfigSp, Context.MODE_PRIVATE)
            return (sp.getBoolean(
                Manifest.permission.CAMERA,
                false
            ) == true && ActivityCompat.shouldShowRequestPermissionRationale(
                context as Activity,
                Manifest.permission.CAMERA
            ) == false) && (sp.getBoolean(
                Manifest.permission.RECORD_AUDIO,
                false
            ) == true && ActivityCompat.shouldShowRequestPermissionRationale(
                context as Activity,
                Manifest.permission.RECORD_AUDIO
            ) == false)
        }

    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionDialog(
    modifier: Modifier = Modifier,
    permission: Permissions.Details,
    isPermanentlyDeclined: Boolean,
    onDismiss: () -> Unit,
    onGoToAppSettingsClick: () -> Unit,
    onConfirm: () -> Unit
) {

    BasicAlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .background(
                    if (LocalLightMode.current.value) Color.White else DarkModeColor,
                    RoundedCornerShape(Consts.MessageTopEndRadius)
                )
                .clip(RoundedCornerShape(Consts.MessageTopEndRadius))
                .padding(16.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.ic_permission_title),
                contentDescription = null
            )

            Spacer(Modifier.height(16.dp))

            Text(
                color = MaterialTheme.colorScheme.onSurface,
                text = "${permission.permissionTitle} Permission Required",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = if (isPermanentlyDeclined) permission.permoDescription else permission.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.textAlpha()
            )

            Spacer(Modifier.height(8.dp))


            Row(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onSurface.textAlpha(),
                    )
                ) {
                    Text(
                        text = stringResource(R.string.later),
                        color = MaterialTheme.colorScheme.surface
                    )
                }

                Spacer(Modifier.width(16.dp))
                if (isPermanentlyDeclined)
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = onGoToAppSettingsClick,
                        colors = ButtonDefaults.buttonColors(containerColor = IconsColor)
                    ) {
                        Text(text = stringResource(R.string.goToSettings), color = Color.White)
                    }
                if (!isPermanentlyDeclined)
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(containerColor = IconsColor)
                    ) {
                        Text(text = stringResource(R.string.confirm), color = Color.White)
                    }
            }

        }
    }
}


@Preview(showBackground = true)
@Composable
private fun PermissionDialogPreview() {
    PermissionDialog(
        permission = Permissions.mediaPermission(LocalContext.current),
        isPermanentlyDeclined = false, onDismiss = {}, onGoToAppSettingsClick = {}, onConfirm = {})
}