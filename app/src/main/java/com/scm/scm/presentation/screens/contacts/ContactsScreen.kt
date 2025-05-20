package com.scm.scm.presentation.screens.contacts

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scm.scm.LocalLightMode
import com.scm.scm.LocalNavController
import com.scm.scm.R
import com.scm.scm.data.model.UserEntity
import com.scm.scm.presentation.activities.MainActivity
import com.scm.scm.presentation.components.Components
import com.scm.scm.presentation.components.ErrorText
import com.scm.scm.presentation.components.FadeInFadeoutAnimatedVisibility
import com.scm.scm.presentation.navigation.NavigationItem
import com.scm.scm.presentation.screens.main.ContactItemModel
import com.scm.scm.presentation.theme.DarkModeColor
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.presentation.viewmodel.ChatsViewModel
import com.scm.scm.presentation.viewmodel.ContactsViewModel
import com.scm.scm.presentation.viewmodel.LoginViewModel.LogInStates
import com.scm.scm.presentation.viewmodel.factories.ContactsVmFactory
import com.scm.scm.utils.Consts
import com.scm.scm.utils.data
import com.scm.scm.utils.ext.lesserAlpha
import com.scm.scm.utils.ext.scmTopAppBarColor
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(
    modifier: Modifier = Modifier,
    viewModel: ContactsViewModel,
    chatsViewModel: ChatsViewModel,
    contactsList: List<UserEntity> = emptyList<UserEntity>()
) {

    var searchModeState by remember {
        mutableStateOf(false)
    }
    val context =LocalContext.current
    //add new contact
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showBottomSheet by remember {
        mutableStateOf(false)
    }
    val scope = rememberCoroutineScope()
    var ncName by remember {
        mutableStateOf("")
    }
    var ncLastname by remember {
        mutableStateOf("")
    }
    var ncScmNumber by remember {
        mutableStateOf("")
    }

    var ncNameErr by remember {
        mutableStateOf(false)
    }

    var ncScmErr by remember {
        mutableStateOf(false)
    }
    var ncScmErrMessage by remember {
        mutableStateOf<AnnotatedString>(buildAnnotatedString { })
    }

    val onNcNameChange: (String) -> Unit = {
        ncName = it
    }
    val onNcLastnameChange: (String) -> Unit = {
        ncLastname = it
    }
    val onNcScmNumChange: (String) -> Unit = {
        ncScmNumber = it
    }

    val addNewContactStates by viewModel.addNewContactStage.collectAsStateWithLifecycle()

    // add new contact


    val navController = LocalNavController.current
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()

    // -------- search mode ----------
    var isSearchState by remember { mutableStateOf(false) }
    var querySearch by remember { mutableStateOf("") }
    // FocusRequester to focus on the text field
    val focusRequester = remember { FocusRequester() }
    // Get the KeyboardController to show/hide the keyboard
    val keyboardController = LocalSoftwareKeyboardController.current
    // Focus manager to manage focus changes
    val focusManager = LocalFocusManager.current

    val filteredContacts = if (querySearch.isNotEmpty()) {
        remember(contacts, querySearch) {
            contacts.filter { contact ->
                contact.user.name.contains(
                    querySearch,
                    ignoreCase = true
                ) || contact.user.username.contains(querySearch, ignoreCase = true) ||
                        contact.user.scmNumber.contains(querySearch)
            }
        }
    } else {
        emptyList()
    }

    val hostState = remember {
        SnackbarHostState()
    }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(addNewContactStates) {
        when(addNewContactStates) {
            ContactsViewModel.AddContactStages.FAILED -> {
                showBottomSheet = false
                scope.launch {
                    hostState.showSnackbar("Adding new contact failed", duration = SnackbarDuration.Long)
                }
            }
            ContactsViewModel.AddContactStages.ZSTAGE_FAILED -> {
                ncScmErrMessage  = buildAnnotatedString {
                    withStyle(SpanStyle(color = Color.Red)) {
                        append("Scm number does not exist")
                    }
                }
                ncScmErr = true
                viewModel.startAddingContact()
            }
            ContactsViewModel.AddContactStages.PENDING -> {
                showBottomSheet = false
                scope.launch {
                    hostState.showSnackbar("New Contact Request Sent Successfully", duration = SnackbarDuration.Long)
                }
            }
            else -> {}
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState) },
        containerColor = if (LocalLightMode.current.value) Color.White else DarkModeColor,
        modifier = modifier
            .imePadding(),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.scmTopAppBarColor(),
                title = {
                    if (!searchModeState)
                        Text(
                            stringResource(R.string.contacts),
                            color = Color.White,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    else {
                        /*SearchTextField(
                            modifier = Modifier
                                .focusRequester(focusRequester)
                                .padding(16.dp),
                            value = querySearch,
                            onValueChange = {
                                querySearch = it
                            },
                            focusRequester = focusRequester,
                            keyboardController = keyboardController,
                            focusManager = focusManager
                        )*/
                        BasicTextField(
                            value = querySearch,
                            onValueChange = { newText ->
                                querySearch = newText
                            },
                            modifier = Modifier
                                .focusRequester(focusRequester)
                                .padding(16.dp),
                            textStyle = TextStyle(color = Color.White, fontSize = 18.sp),
                            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    keyboardController?.hide()
                                    focusManager.clearFocus()
                                }),
                            cursorBrush = SolidColor(IconsColor),
                            decorationBox = { innerTextField ->
                                if (querySearch.isEmpty()) {
                                    Text(
                                        text = "Search",
                                        style = TextStyle(
                                            color = Color.White,
                                            fontSize = 18.sp
                                        ),
                                    )
                                }
                                innerTextField()
                            })
                    }
                },
                navigationIcon = {
                    if (!isSearchState)
                        IconButton(onClick = {
                            navController.popBackStack()
                        }) {
                            Icon(
                                Icons.AutoMirrored.Outlined.ArrowBack,
                                tint = Color.White,
                                contentDescription = null
                            )
                        }
                    else {
                        IconButton(
                            onClick = {
                                isSearchState = false
                                querySearch = ""
                            }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                tint = Color.White,
                                contentDescription = null
                            )
                        }
                    }
                } ,
                actions = {
                    if (!isSearchState)
                        /*IconButton(onClick = {
                            // trigger search action
                            isSearchState = true
                            keyboardController?.show()
                        }) {
                            Icon(
                                Icons.Default.Search,
                                tint = Color.White,
                                contentDescription = stringResource(R.string.searchInChats)
                            )
                        }*/
                    else {
                        if (querySearch != "") {
                            IconButton(onClick = {
                                querySearch = ""
                            }) {
                                Icon(
                                    Icons.Default.Close,
                                    tint = Color.White,
                                    contentDescription = stringResource(R.string.searchInChats)
                                )
                            }
                        }
                    }
                }
            )
        },
        floatingActionButtonPosition = FabPosition.End,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.startAddingContact()
                    showBottomSheet = true
                },
                shape = CircleShape,
                containerColor = IconsColor,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.PersonAdd,
                    contentDescription = stringResource(R.string.newChat),
                    tint = Color.White
                )
            }
        }
    ) { paddingValues ->
        if (showBottomSheet) {
            var enableState by remember { mutableStateOf(true) }
            ModalBottomSheet(
                sheetState = sheetState,
                onDismissRequest = {
                    showBottomSheet = false
                    ncName = ""
                    ncLastname = ""
                    ncScmNumber = ""
                    ncScmErr = false
                    ncNameErr = false
                    ncScmErrMessage = buildAnnotatedString { "" }
                },
                containerColor = if (LocalLightMode.current.value) Color.White else DarkModeColor,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        stringResource(com.scm.scm.R.string.newContact),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = 16.dp , start = 16.dp , end = 16.dp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        enabled = enableState,
                        isError = ncNameErr,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        value = ncName,
                        onValueChange = onNcNameChange,
                        textStyle = MaterialTheme.typography.bodyMedium,
                        label = { Text("First name (required)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IconsColor,
                            focusedLabelColor = IconsColor
                        )
                    )
                    OutlinedTextField(
                        enabled = enableState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        value = ncLastname,
                        onValueChange = onNcLastnameChange,
                        textStyle = MaterialTheme.typography.bodyMedium,
                        label = { Text("Last name (optional)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IconsColor,
                            focusedLabelColor = IconsColor
                        )
                    )
                    OutlinedTextField(
                        enabled = enableState,
                        isError = ncScmErr,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        value = ncScmNumber,
                        onValueChange = onNcScmNumChange,
                        textStyle = MaterialTheme.typography.bodyMedium,
                        label = { Text("Scm number (required)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IconsColor,
                            focusedLabelColor = IconsColor
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )
                    FadeInFadeoutAnimatedVisibility(ncScmErr) {
                        ErrorText(text = ncScmErrMessage)
                    }

                    TextButton(
                        enabled = enableState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        onClick = {
                            if (ncName.isEmpty()) {
                                ncNameErr = true
                                return@TextButton
                            } else
                                ncNameErr = false

                            if (ncScmNumber.isEmpty()) {
                                ncScmErr = true
                                return@TextButton
                            } else ncScmErr = false

                            if (ncScmNumber == (context as MainActivity).me.value.number) {
                                ncScmErr = true
                                ncScmErrMessage = buildAnnotatedString {
                                    withStyle(SpanStyle(color = Color.Red)) {
                                        append("You cannot add yourself as contact")
                                    }
                                }
                                return@TextButton
                            }
                            ncScmErrMessage = buildAnnotatedString { "" }

                            viewModel.addNewContact(ncName, ncLastname, ncScmNumber)
                            ncName = ""
                            ncLastname = ""
                            ncScmNumber = ""
                        },
                        colors = ButtonDefaults.elevatedButtonColors(containerColor = IconsColor)
                    ) {
                        Box(contentAlignment = Alignment.Center , modifier = Modifier.fillMaxWidth()) {
                            FadeInFadeoutAnimatedVisibility((addNewContactStates == ContactsViewModel.AddContactStages.NONE)) {
                                Text("Confirm", color = Color.White)
                            }
                            FadeInFadeoutAnimatedVisibility((addNewContactStates != ContactsViewModel.AddContactStages.NONE)) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(Consts.IconSize)
                                        .align(Alignment.Center),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            }
                        }
                    }
                }
            }
        }
        AnimatedVisibility(!isSearchState) {
            LazyColumn(modifier = Modifier.padding(paddingValues)) {
                item {
                    Components.RowWithIcon(
                        Icons.Outlined.Group,
                        stringResource(R.string.newGroups)
                    ) {}
                    Components.RowWithIcon(
                        Icons.Outlined.PersonAdd,
                        stringResource(R.string.newContact)
                    ) {
                        viewModel.startAddingContact()
                        showBottomSheet = true
                    }
                    Components.RowWithIcon(
                        Icons.Outlined.Campaign,
                        stringResource(R.string.newChannel)
                    ) {}
                    HorizontalDivider(
                        thickness = 2.dp,
                        color = MaterialTheme.colorScheme.onSurface.lesserAlpha(0.5f)
                    )
                }


                if (!contacts.isEmpty())
                    itemsIndexed(contacts) { index, contact ->
                        ContactItemModel(uiUserModel = contact) { userUuid ->
                            coroutineScope.launch {
                                // Fetch or create a chat ID inside a coroutine
                                val chatId = chatsViewModel.getChatIdForUser(userUuid)

                                if (chatId != null) {
                                    // Navigate to the chat screen with the correct chatId
                                    navController.navigate(NavigationItem.CHAT.route + "/$chatId")
                                } else {
                                    // bug
                                    // Handle case where chat does not exist (create new chat if needed)
                                    val newChatId = chatsViewModel.createNewChat(userUuid , contact.user.name) //TODO
                                    navController.navigate(NavigationItem.CHAT.route + "/$newChatId")
                                }
                            }
                        }
                    }
                // else if its empty
            }
        }
        AnimatedVisibility(isSearchState) {
            LazyColumn(modifier = Modifier.padding(paddingValues)) {
                itemsIndexed(filteredContacts) { index, contact ->
                    ContactItemModel(uiUserModel = contact) {
                    }
                }
            }
        }

    }
}

//
//@Preview(showSystemUi = true)
//@Composable
//private fun ContactsScreenPrev() {
//    val users = data.users
//    val contacts = users.filter { it.isContacted }
//    val viewModel = viewModel<ContactsViewModel>(
//        factory = ContactsVmFactory(LocalContext.current)
//    )
//    ContactsScreen(viewModel = viewModel, contactsList = contacts)
//}