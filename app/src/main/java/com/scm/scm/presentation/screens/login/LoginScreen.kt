package com.scm.scm.presentation.screens.login

import com.scm.scm.R
import android.content.Context
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scm.scm.LocalLightMode
import com.scm.scm.LocalNavController
import com.scm.scm.network.ScmRepository
import com.scm.scm.presentation.components.ErrorText
import com.scm.scm.presentation.components.FadeInFadeoutAnimatedVisibility
import com.scm.scm.presentation.navigation.NavigationItem
import com.scm.scm.presentation.theme.DarkModeColor
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.presentation.viewmodel.LoginViewModel
import com.scm.scm.presentation.viewmodel.LoginViewModel.LogInStates
import com.scm.scm.presentation.viewmodel.factories.LoginVmFactory
import com.scm.scm.utils.Consts
import com.scm.scm.utils.DataStoreActions
import com.scm.scm.utils.Initialize
import com.scm.scm.utils.ext.SnackBarLauncher
import com.scm.scm.utils.ext.lesserAlpha
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel,
//    onLoginConfirmed: (LogInStates, String, String, String?) -> Unit
    onLoginConfirmed: (Boolean) -> Unit,
) {
    val lightMode = LocalLightMode.current
    val navController = LocalNavController.current

    updateIntroductionState(LocalContext.current, true)
    if (!hasIntroductionShown(LocalContext.current)) {
        //show introduction page
    } else {

    }

    val verificationState by viewModel.verificationState.collectAsStateWithLifecycle()
    val snackbarHostState = remember {
        SnackbarHostState()
    }
    val snackbarRunScop = rememberCoroutineScope()
    var enabledStateOf by remember { mutableStateOf<Boolean>(true) }
    var usernameValue by remember { mutableStateOf("") }
    val onUserValueChanged: (String) -> Unit = {
        usernameValue = it
    }
    var usernameError by remember { mutableStateOf(false) }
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

    var nameValue by remember { mutableStateOf("") }
    val onNameChange: (String) -> Unit = {
        nameValue = it
    }
    var nameError by remember { mutableStateOf(false) }
    var nameErrorMessage by remember {
        mutableStateOf<AnnotatedString>(buildAnnotatedString { })
    }

    var newPassValue by remember { mutableStateOf("") }
    val onNewPassChange: (String) -> Unit = {
        newPassValue = it
    }
    var newPassError by remember { mutableStateOf(false) }
    var newPassErrorMessage by remember {
        mutableStateOf<AnnotatedString>(buildAnnotatedString { })
    }
    var newPassConfirmValue by remember { mutableStateOf("") }
    val onNewPassConfirmChange: (String) -> Unit = {
        newPassConfirmValue = it
    }
    var newPassConfirmError by remember { mutableStateOf(false) }
    var newPassConfirmErrorMessage by remember {
        mutableStateOf<AnnotatedString>(buildAnnotatedString { })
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


    val context = LocalContext.current

    val currentPainter =
        painterResource(if (lightMode.value) R.drawable.ic_mode_night else R.drawable.ic_mode_light)


    LaunchedEffect(verificationState) {
        when (verificationState) {
            LogInStates.WRONG_CREDENTIALS -> {
                usernameError = true
                passwordError = true
                enabledStateOf = true
                if (!wrongCreOneTimeSnack) {
                    snackbarRunScop.launch {
                        snackbarHostState.showSnackbar(
                            message = "Wrong username or password",
                            duration = SnackbarDuration.Long
                        )
                    }
                    wrongCreOneTimeSnack = true
                }
            }

            LogInStates.APPROVED -> {
                usernameError = false
                passwordError = false
                enabledStateOf = false
                snackbarRunScop.launch {
                    snackbarHostState.showSnackbar(
                        message = "Success , you are about to login",
                        duration = SnackbarDuration.Long
                    )
                }

                context.getSharedPreferences(
                    context.packageName,
                    Context.MODE_PRIVATE
                ).edit().apply {
                    putBoolean("loginState", true)
                    apply()
                    commit()
                }
                onLoginConfirmed(true)
                //move to new page.
                navController.navigate(NavigationItem.HOME.route) {
                    popUpTo(NavigationItem.LOGIN.route) { inclusive = true }
                }
            }

            LogInStates.ACTIVATE -> {
                navController.navigate(NavigationItem.Activate.route + "/$usernameValue")
                viewModel.onMoveToActivate()
            }

            LogInStates.ERROR -> {
                enabledStateOf = true
                if (!wrongCreOneTimeSnack) {
                    snackbarRunScop.launch {
                        snackbarHostState.showSnackbar(
                            message = "Internal Error,try later",
                            duration = SnackbarDuration.Long
                        )
                    }
                    wrongCreOneTimeSnack = true
                }
            }

            else -> {}
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) {
        LazyColumn(
            modifier = modifier
                .padding(24.dp)
                .padding(it)
                .imePadding()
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
                        viewModel.onConfirmLogin(usernameValue, passwordValue)
                        enabledStateOf = false
                    },
                    modifier = Modifier
                        .fillParentMaxWidth()
                        .padding(horizontal = 24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IconsColor),
                ) {
                    Text(
                        text = "Login",
                        color = Color.White,
                        modifier = if (verificationState != LogInStates.LOADING) Modifier.align(
                            Alignment.CenterVertically
                        ) else Modifier.weight(1f)
                    )
                    FadeInFadeoutAnimatedVisibility(verificationState == LogInStates.LOADING) {
                        Spacer(Modifier.width(8.dp))
                        CircularProgressIndicator(
                            color = IconsColor,
                            modifier = Modifier.size(Consts.IconSize)
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                }
            }

        }

        /* if (verificationState == LogInStates.ACTIVATE) {
             var dialogItemsEnabled by remember { mutableStateOf(true) }
             var dialogPasswordVisible by remember { mutableStateOf(false) }
             var dialogPasswordConfirmVisible by remember { mutableStateOf(false) }
             var outLineBoxesWidth by remember { mutableStateOf(0.dp) }
             val density = LocalDensity.current

             BasicAlertDialog(
                 onDismissRequest = {},
                 properties = DialogProperties(
                     dismissOnBackPress = false,
                     dismissOnClickOutside = false
                 )
             ) {
                 Column(
                     verticalArrangement = Arrangement.Center,
                     horizontalAlignment = Alignment.Start,
                     modifier = Modifier
                         .background(
                             if (LocalLightMode.current.value) Color.White else DarkModeColor,
                             RoundedCornerShape(Consts.MessageTopEndRadius)
                         )
                         .clip(RoundedCornerShape(Consts.MessageTopEndRadius))
                         .padding(horizontal = 4.dp, vertical = 16.dp)
                 ) {
                     Text(
                         text = stringResource(R.string.loginActivate),
                         style = MaterialTheme.typography.titleMedium,
                         color = MaterialTheme.colorScheme.onSurface,
                         modifier = Modifier
                             .align(Alignment.Start)
                             .padding(start = 12.dp)
                     )

                     Spacer(Modifier.height(24.dp))

                     OutlinedTextField(
                         modifier = Modifier
 //                            .fillMaxWidth(0.7f)
                             .padding(horizontal = 24.dp)
                             .onGloballyPositioned {
                                 outLineBoxesWidth = with(density) { it.size.width.toDp() }
                             },
                         value = nameValue,
                         label = { Text(stringResource(R.string.name)) },
                         enabled = dialogItemsEnabled,
                         onValueChange = onNameChange,
                         trailingIcon = {
                             Icon(
                                 Icons.Outlined.DriveFileRenameOutline,
                                 tint = IconsColor,
                                 contentDescription = stringResource(R.string.name)
                             )
                         },
                         isError = nameError,
                         singleLine = true,
                     )
                     AnimatedVisibility(nameError) {
                         ErrorText(text = nameErrorMessage)
                     }

                     Spacer(Modifier.height(16.dp))

                     OutlinedTextField(
                         modifier = Modifier
 //                            .fillMaxWidth(0.7f)
                             .padding(horizontal = 24.dp),
                         value = newPassValue,
                         enabled = dialogItemsEnabled,
                         label = { Text(stringResource(R.string.newPass)) },
                         onValueChange = onNewPassChange,
                         keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                         visualTransformation = if (dialogPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                         trailingIcon = {
                             IconButton(
                                 enabled = dialogItemsEnabled,
                                 onClick = {
                                     dialogPasswordVisible = !dialogPasswordVisible
                                 }) {
                                 Icon(
                                     painter = painterResource(if (dialogPasswordVisible) R.drawable.ic_visibility else R.drawable.ic_visibility_off),
                                     tint = IconsColor,
                                     contentDescription = stringResource(if (dialogPasswordVisible) R.string.hidePassword else R.string.showPassword),
                                 )
                             }
                         },
                         isError = newPassError,
                         singleLine = true
                     )
                     AnimatedVisibility(newPassError) {
                         ErrorText(text = newPassErrorMessage)
                     }

                     Spacer(Modifier.height(16.dp))

                     OutlinedTextField(
                         modifier = Modifier
 //                            .fillMaxWidth(0.7f)
                             .padding(horizontal = 24.dp),
                         value = newPassConfirmValue,
                         enabled = dialogItemsEnabled,
                         label = { Text(stringResource(R.string.newPassConfirm)) },
                         onValueChange = onNewPassConfirmChange,
                         keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                         visualTransformation = if (dialogPasswordConfirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
                         trailingIcon = {
                             IconButton(
                                 enabled = dialogItemsEnabled,
                                 onClick = {
                                     dialogPasswordConfirmVisible = !dialogPasswordConfirmVisible
                                 }) {
                                 Icon(
                                     painter = painterResource(if (dialogPasswordConfirmVisible) R.drawable.ic_visibility else R.drawable.ic_visibility_off),
                                     tint = IconsColor,
                                     contentDescription = stringResource(if (dialogPasswordConfirmVisible) R.string.hidePassword else R.string.showPassword),
                                 )
                             }
                         },
                         isError = newPassConfirmError,
                         singleLine = true
                     )
                     AnimatedVisibility(newPassConfirmError) {
                         ErrorText(text = newPassConfirmErrorMessage)
                     }

                     Spacer(Modifier.height(24.dp))

                     Button(
                         enabled = dialogItemsEnabled,
                         onClick = {
                             if (nameValue.isEmpty()) {
                                 nameErrorMessage = buildAnnotatedString {
                                     withStyle(SpanStyle(color = Color.Red)) {
                                         append("Please enter your name")
                                     }
                                 }
                                 nameError = true
                                 return@Button
                             } else {
                                 nameError = false
                                 nameErrorMessage = buildAnnotatedString { }
                             }

                             if (newPassValue.isEmpty()) {
                                 newPassErrorMessage = buildAnnotatedString {
                                     withStyle(SpanStyle(color = Color.Red)) {
                                         append("Please enter your new password")
                                     }
                                 }
                                 newPassError = true
                                 return@Button
                             } else {
                                 newPassErrorMessage = buildAnnotatedString { }
                                 newPassError = false
                             }

                             if (newPassConfirmValue.isEmpty()) {
                                 newPassConfirmErrorMessage = buildAnnotatedString {
                                     withStyle(SpanStyle(color = Color.Red)) {
                                         append("Please enter your new password")
                                     }
                                 }
                                 newPassConfirmError = true
                                 return@Button
                             } else {
                                 newPassConfirmErrorMessage = buildAnnotatedString { }
                                 newPassConfirmError = false
                             }


                             if(!newPassValue.equals(newPassConfirmValue)) {
                                 newPassErrorMessage = buildAnnotatedString {
                                     withStyle(SpanStyle(color = Color.Red)) {
                                         append("Password and confirm password confirm are not the same")
                                     }
                                 }
                                 newPassError = true

                                 newPassConfirmErrorMessage = buildAnnotatedString {
                                     withStyle(SpanStyle(color = Color.Red)) {
                                         append("Password and confirm password confirm are not the same")
                                     }
                                 }
                                 newPassConfirmError = true
                                 return@Button
                             } else {
                                 newPassErrorMessage = buildAnnotatedString { }
                                 newPassError = false
                                 newPassConfirmErrorMessage = buildAnnotatedString { }
                                 newPassConfirmError = false
                             }

                             dialogItemsEnabled = false
                             viewModel.onConfirmActivateStageLogin(usernameValue, newPassValue, nameValue)
                         },
                         modifier = Modifier
 //                            .fillMaxWidth(0.7f)
                             .width(outLineBoxesWidth)
                             .padding(horizontal = 8.dp)
                             .align(Alignment.CenterHorizontally),
                         colors = ButtonDefaults.buttonColors(containerColor = IconsColor),
                     ) {
                         Text(text = "Activate", color = Color.White, modifier = if (verificationState != LogInStates.LOADING) Modifier.align(
                             Alignment.CenterVertically) else Modifier.weight(1f))
                         FadeInFadeoutAnimatedVisibility(verificationState == LogInStates.LOADING) {
                             Spacer(Modifier.width(8.dp))
                             CircularProgressIndicator(
                                 color = IconsColor,
                                 modifier = Modifier.size(Consts.IconSize)
                             )
                             Spacer(Modifier.width(8.dp))
                         }
                     }
                 }
             }
         }*/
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
    val viewModel = viewModel<LoginViewModel>(
        factory = LoginVmFactory(
            LocalContext.current,
            ScmRepository(Initialize.apiService)
        )
    )
    LoginScreen(viewModel = viewModel) {

    }
}