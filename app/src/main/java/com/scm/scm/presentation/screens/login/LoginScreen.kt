package com.scm.scm.presentation.screens.login

import com.scm.scm.R
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.scm.scm.LocalLightMode
import com.scm.scm.LocalNavController
import com.scm.scm.presentation.components.ErrorText
import com.scm.scm.presentation.navigation.NavigationItem
import com.scm.scm.presentation.screens.chats.X
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.utils.Consts
import com.scm.scm.utils.DataStoreActions
import com.scm.scm.utils.ext.SnackBarLauncher
import com.scm.scm.utils.ext.lesserAlpha
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


enum class LogInStates {
    NONE, WRONG_CREDENTIALS, APPROVED, LOGGED_IN
}

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    verificationState: LogInStates = LogInStates.NONE,
    onLoginConfirmed: (String, String) -> Unit
) {
    val lightMode = LocalLightMode.current
    val navController = LocalNavController.current

    updateIntroductionState(LocalContext.current, true)
    if (!hasIntroductionShown(LocalContext.current)) {
        //show introduction page
    } else {

    }

    val snackbarHostState = remember {
        SnackbarHostState()
    }
    val  snackbarRunScop = rememberCoroutineScope()

    var enabledStateOf by remember { mutableStateOf<Boolean>(true) }
    var usernameValue by remember { mutableStateOf("") }
    var usernameError by remember { mutableStateOf(false) }
    val onUserValueChanged: (String) -> Unit = {
        usernameValue = it
    }
    var usernameErrorMessage by remember {
        mutableStateOf<AnnotatedString>(buildAnnotatedString { })
    }
    var passwordValue by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf(false) }
    val onPasswordValueChanged: (String) -> Unit = {
        passwordValue = it
    }
    var passwordErrorMessage by remember {
        mutableStateOf<AnnotatedString>(buildAnnotatedString { })
    }
    var passwordVisible by remember { mutableStateOf(false) }

    var wrongCreOneTimeSnack = false

    var isRotating by remember {
        mutableStateOf(false)
    }
    val rotation by animateFloatAsState(
        targetValue = if (isRotating) 0f else 360f,
        animationSpec = tween(durationMillis = 400, easing = LinearEasing),
        finishedListener = {
            if (isRotating) {
                lightMode.value = !lightMode.value
                isRotating = false
            }
        }
    )

    val currentPainter =
        painterResource(if (lightMode.value) R.drawable.ic_mode_night else R.drawable.ic_mode_light)


    when (verificationState) {
        LogInStates.WRONG_CREDENTIALS -> {
            usernameError = true
            passwordError = true
            enabledStateOf = true
            if (!wrongCreOneTimeSnack) {
                with(SnackBarLauncher) {
                    snackbarRunScop.launch {
                        snackbarHostState.showSnackbar(
                            message = "Wrong username or password",
                            duration = SnackbarDuration.Long
                        )
                    }
                }
                wrongCreOneTimeSnack = true
            }
        }

        LogInStates.APPROVED -> {
            usernameError = false
            passwordError = false
            enabledStateOf = false
            // save credentials of the user in encrypted mode
            DataStoreActions.saveUsername(LocalContext.current, usernameValue)
            DataStoreActions.savePassword(LocalContext.current, passwordValue)
            with(SnackBarLauncher) {
                snackbarRunScop.launch {
                    snackbarHostState.showSnackbar(
                        message = "Success , you are about to login",
                        duration = SnackbarDuration.Long
                    )
                }
            }
            //move to new page.
            navController.navigate(NavigationItem.HOME.route) {
                popUpTo(NavigationItem.LOGIN.route) { inclusive = true }
            }
            LocalContext.current.getSharedPreferences(
                LocalContext.current.packageName,
                Context.MODE_PRIVATE
            )
                .edit().apply {
                    putBoolean("loginState", true)
                    apply()
                }
        }
        else -> {}
    }
    Scaffold(
        snackbarHost = { SnackbarHost(hostState = SnackBarLauncher.snackbarHostState) },
    ) {
        LazyColumn(
            modifier = modifier
                .padding(24.dp)
                .padding(it)
        ) {
            item {
                Spacer(Modifier.height(48.dp))
                Column(
                    modifier = Modifier
                        .height(128.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.Top,
                    horizontalAlignment = Alignment.End
                ) {
                    IconButton(
                        modifier = Modifier.graphicsLayer(rotationZ = rotation),
                        enabled = enabledStateOf && !isRotating,
                        onClick = {
//                        onLightModeChanged(!lightModel)
                            isRotating = true
                        }) {
                        Icon(
                            modifier = Modifier
                                .rotate(30f),
                            painter = currentPainter,
                            tint = IconsColor,
                            contentDescription = "Change Light Mode icon"
                        )
                    }
                }
                Column(
                    modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.yourCredentialsTitle),
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                    )
                    Text(
                        minLines = 2,
                        softWrap = true,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(0.5f),
                        text = stringResource(R.string.yourCredentialsDesc),
                        color = MaterialTheme.colorScheme.onSurface.lesserAlpha()
                    )
                }

            }

            item {
                Spacer(Modifier.height(48.dp))
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    value = usernameValue,
                    label = { Text(stringResource(R.string.username)) },
                    enabled = enabledStateOf,
                    onValueChange = onUserValueChanged,
                    trailingIcon = {
                        Icon(
                            Icons.Default.AccountCircle,
                            tint = IconsColor,
                            contentDescription = stringResource(R.string.username)
                        )
                    },
                    isError = usernameError,
                    singleLine = true
                )
                AnimatedVisibility(usernameError && verificationState != LogInStates.WRONG_CREDENTIALS) {
                    ErrorText(text = usernameErrorMessage)
                }


                Spacer(modifier = Modifier.height(48.dp))

                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    value = passwordValue,
                    enabled = enabledStateOf,
                    label = { Text(stringResource(R.string.password)) },
                    onValueChange = onPasswordValueChanged,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(
                            enabled = enabledStateOf,
                            onClick = {
                                passwordVisible = !passwordVisible
                            }) {
                            Icon(
                                painter = painterResource(if (passwordVisible) R.drawable.ic_visibility else R.drawable.ic_visibility_off),
                                tint = IconsColor,
                                contentDescription = stringResource(if (passwordVisible) R.string.hidePassword else R.string.showPassword),
                            )
                        }
                    },
                    isError = passwordError,
                    singleLine = true
                )
                AnimatedVisibility(passwordError && verificationState != LogInStates.WRONG_CREDENTIALS) {
                    ErrorText(text = passwordErrorMessage)
                }
            }

            item {
                Spacer(Modifier.height(48.dp))
                Button(
                    enabled = enabledStateOf,
                    onClick = {
                        if (usernameValue.isEmpty()) {
                            usernameErrorMessage = buildAnnotatedString {
                                withStyle(SpanStyle(color = Color.Red)) {
                                    append("Please enter your username")
                                }
                            }
                            usernameError = true
                            return@Button
                        } else {
                            usernameError = false
                            usernameErrorMessage = buildAnnotatedString { }
                        }

                        if (passwordValue.isEmpty()) {
                            passwordErrorMessage = buildAnnotatedString {
                                withStyle(SpanStyle(color = Color.Red)) {
                                    append("Please enter your password")
                                }
                            }
                            passwordError = true
                            return@Button
                        } else {
                            passwordErrorMessage = buildAnnotatedString { }
                            passwordError = false
                        }
                        wrongCreOneTimeSnack = false
                        onLoginConfirmed(usernameValue, passwordValue)
                        enabledStateOf = false
                    },
                    modifier = Modifier
                        .fillParentMaxWidth()
                        .padding(horizontal = 24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IconsColor)
                ) {
                    Text(text = "Login", color = Color.White)
                }
            }

        }
    }
}


private fun hasIntroductionShown(context: Context): Boolean {
    return context.getSharedPreferences(Consts.ConfigSp, Context.MODE_PRIVATE)
        .getBoolean("introduction", false)
}

private fun updateIntroductionState(context: Context, state: Boolean) {
    context.getSharedPreferences(Consts.ConfigSp, Context.MODE_PRIVATE).edit().apply {
        putBoolean("introduction", state)
        apply()
    }
}


@Preview(showSystemUi = true)
@Composable
private fun LoginScreenPrev() {
    LoginScreen(onLoginConfirmed = { user, pass ->

    })
}