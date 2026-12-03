package com.brightfutures

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.brightfutures.ui.screens.conjugacion.ConjugacionCompletarGameScreen
import com.brightfutures.ui.screens.conjugacion.ConjugacionModeSelectorScreen
import com.brightfutures.ui.screens.profesora.OpcionesProfesoraScreen
import com.brightfutures.ui.screens.conjugacion.ConjugacionOpcionesScreen
import com.brightfutures.ui.screens.home.HomeScreen
import com.brightfutures.ui.screens.login.LoginScreen
import com.brightfutures.ui.screens.register.RegisterScreen
import com.brightfutures.ui.screens.welcome.WelcomeScreen
import com.brightfutures.ui.screens.flashcard.FlashcardScreen
import com.brightfutures.ui.screens.frases.FrasesOpcionesScreen
import com.brightfutures.ui.screens.frases.ListFlashcardScreen
import com.brightfutures.ui.screens.lesson.LessonSelectScreen
import com.brightfutures.ui.screens.login.LoginProfesoraScreen
import com.brightfutures.ui.screens.opcionesprofesora.AddClassCodeScreen
import com.brightfutures.ui.screens.opcionesprofesora.AddConjugacionCompletarScreen
import com.brightfutures.ui.screens.opcionesprofesora.AddConjugacionScreen
import com.brightfutures.ui.screens.opcionesprofesora.AddFlashcardScreen
import com.brightfutures.ui.screens.opcionesprofesora.ListConjugacionScreen
import com.brightfutures.ui.screens.opcionesprofesora.ListFraseOpcionesScreen
import com.brightfutures.ui.screens.opcionesprofesora.ListQuizScreen
import com.brightfutures.ui.screens.opcionesprofesora.ListVocabScreen
import com.brightfutures.ui.screens.opcionesprofesora.AddFraseOpcionesScreen
import com.brightfutures.ui.screens.opcionesprofesora.ListAlumnosScreen
import com.brightfutures.ui.screens.opcionesprofesora.ListConjugacionCompletarScreen
import com.brightfutures.ui.screens.quiz.AddQuizScreen
import com.brightfutures.ui.screens.quiz.QuizScreen
import com.brightfutures.ui.screens.quiz.QuizSummaryScreen
import com.brightfutures.ui.screens.vocabulario.AddVocabScreen
import com.brightfutures.ui.screens.vocabulario.VocabWord
import com.brightfutures.ui.screens.vocabulario.VocabularioScreen
import com.brightfutures.ui.theme.BRIGHTFUTURESTheme
import com.brightfutures.utils.FeedbackManager
import com.brightfutures.viewmodel.AddConjugacionCompletarViewModel
import com.brightfutures.viewmodel.AddConjugacionViewModel
import com.brightfutures.viewmodel.AddFlashcardViewModel
import com.brightfutures.viewmodel.AddFraseOpcionesViewModel
import com.brightfutures.viewmodel.ClassCodeListViewModel
import com.brightfutures.viewmodel.ClassCodeViewModel
import com.google.firebase.FirebaseApp
import com.brightfutures.viewmodel.ConjugacionViewModel
import com.brightfutures.viewmodel.FraseViewModel
import com.brightfutures.viewmodel.LoginViewModel
import com.brightfutures.viewmodel.RegisterViewModel
import com.brightfutures.viewmodel.AddQuizViewModel
import com.brightfutures.viewmodel.AddVocabViewModel
import com.brightfutures.viewmodel.ConjugacionCompletarViewModel
import com.brightfutures.viewmodel.HomeViewModel
import com.brightfutures.viewmodel.QuizViewModel
import com.brightfutures.viewmodel.VocabViewModel
import com.brightfutures.viewmodel.FlashcardViewModel
import com.brightfutures.viewmodel.ListAlumnosViewModel
import com.brightfutures.viewmodel.ProfesorActionsViewModel

object AppRoutes {
    const val WELCOME = "welcome"
    const val LOGIN_ALUMNO = "login"
    const val LOGIN_PROFESOR = "login_profesor"
    const val REGISTER = "register"
    const val REGISTER_PROFESOR = "register_profesor"
    const val HOME = "home/{username}"
    const val OPCIONES_PROFESORA = "opciones_profesora"
    const val CONJUGACION_OPCIONES = "conjugacion_opciones"
    const val QUIZ = "quiz"
    const val FLASHCARD = "flashcard"
    const val FRASES_OPCIONES = "frases_opciones"
    const val VOCABULARIO = "vocabulario"

    //Ruta de Admin
    const val ADMIN_DASHBOARD = "admin_dashboard"

    // Rutas de Profesor
    const val ADD_QUIZ_ADD = "add_quiz/add"
    const val ADD_QUIZ_EDIT = "add_quiz/edit"
    const val ADD_VOCAB_ADD = "add_vocab/add"
    const val ADD_VOCAB_EDIT = "add_vocab/edit"
    const val LIST_QUIZ = "list_quiz"
    const val LIST_VOCAB = "list_vocab"
    const val ADD_CLASS_CODE = "add_class_code"
    const val ADD_CONJUGACION_ADD = "add_conjugacion/add"
    const val ADD_CONJUGACION_EDIT = "add_conjugacion/edit"
    const val LIST_CONJUGACION = "list_conjugacion"
    const val ADD_FRASE_OPCIONES_ADD = "add_frase_opciones/add"
    const val LIST_FRASE_OPCIONES = "list_frase_opciones"
    const val ADD_FRASE_OPCIONES_EDIT = "add_frase_opciones/edit"
    const val ADD_FLASHCARD_ADD = "add_flashcard/add"
    const val ADD_FLASHCARD_EDIT = "add_flashcard/edit"
    const val LIST_FLASHCARD = "list_flashcard"
    const val RANKING = "ranking/{classCode}"

    const val SUMMARY = "summary/{score}/{total}"
    const val SETTINGS = "settings"

    const val LIST_ALUMNOS = "list_alumnos/{classCode}"

    // Rutas Nuevas
    const val CONJUGACION_MODE_SELECTOR = "conjugacion_mode_selector"
    const val CONJUGACION_COMPLETAR_GAME = "conjugacion_completar_game"

    // Rutas Profesor Nuevas
    const val ADD_CONJUGACION_COMPLETAR_ADD = "add_conjugacion_completar/add"
    const val ADD_CONJUGACION_COMPLETAR_EDIT = "add_conjugacion_completar/edit"
    const val LIST_CONJUGACION_COMPLETAR = "list_conjugacion_completar"

    const val STUDENT_HISTORY = "student_history/{studentId}/{studentName}"
    const val HISTORY_SUMMARY_DETAIL = "history_summary_detail/{score}/{total}"

    const val FRASE_MODE_SELECTOR = "frase_mode_selector"
    const val FRASE_COMPLETAR_GAME = "frase_completar_game"

    // Rutas Profesor Frases Completar
    const val ADD_FRASE_COMPLETAR_ADD = "add_frase_completar/add"
    const val ADD_FRASE_COMPLETAR_EDIT = "add_frase_completar/edit"
    const val LIST_FRASE_COMPLETAR = "list_frase_completar"

}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        FirebaseApp.initializeApp(this)

        setContent {
            val settingsViewModel: com.brightfutures.viewmodel.SettingsViewModel = viewModel()
            val isFriendlyFontEnabled = settingsViewModel.isFriendlyFont.value

            BRIGHTFUTURESTheme (useFriendlyFont = isFriendlyFontEnabled) {
                val navController = rememberNavController()
                var currentUsername by remember { mutableStateOf("") }
                var currentClassCode by remember { mutableStateOf("") }
                var currentUserId by remember { mutableStateOf("") }
                val context = LocalContext.current
                val feedbackManager = remember { FeedbackManager(context, settingsViewModel) }

                DisposableEffect(Unit) {
                    onDispose { feedbackManager.shutdown() }
                }

                LaunchedEffect(navController) {
                    navController.addOnDestinationChangedListener { _, _, _ ->
                        feedbackManager.stop()
                        if (currentClassCode.isNotEmpty()) {
                            feedbackManager.updateLanguageFromClassCode(currentClassCode)
                        }
                    }
                }

                NavHost(navController = navController, startDestination = AppRoutes.WELCOME) {

                    // ---------------------------------------------------------
                    // BLOQUES DE NAVEGACIÓN GENERAL
                    // ---------------------------------------------------------
                    composable(AppRoutes.WELCOME) {
                        WelcomeScreen(
                            onStudentLoginClick = { navController.navigate(AppRoutes.LOGIN_ALUMNO) },
                            onTeacherLoginClick = { navController.navigate(AppRoutes.LOGIN_PROFESOR) },
                            onRegisterClick = { navController.navigate(AppRoutes.REGISTER) }
                        )
                    }

                    composable(AppRoutes.LOGIN_ALUMNO) {
                        val vm: LoginViewModel = viewModel()
                        val uiState = vm.uiState.value

                        LaunchedEffect(uiState.message) {
                            uiState.message?.let {
                                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                                vm.clearMessage()
                            }
                        }

                        LoginScreen(
                            uiState = uiState,
                            onNombreChange = { vm.onUsernameChange(it) },
                            onCodigoChange = { vm.onClassCodeChange(it) },
                            onEnterClick = {
                                vm.validateAlumnoLogin {
                                    val nombreUsuario = vm.uiState.value.username
                                    currentUsername = nombreUsuario
                                    val classCode = vm.uiState.value.classCode
                                    currentClassCode = classCode
                                    currentUserId = vm.uiState.value.userId
                                    navController.navigate("home/$currentUsername") {
                                        popUpTo(AppRoutes.WELCOME) { inclusive = true }
                                    }
                                }
                            }
                        )
                    }

                    composable(AppRoutes.LOGIN_PROFESOR) {
                        val vm: LoginViewModel = viewModel()
                        val uiState = vm.uiState.value

                        LaunchedEffect(uiState.message) {
                            uiState.message?.let {
                                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                                vm.clearMessage()
                            }
                        }

                        LoginProfesoraScreen(
                            uiState = uiState,
                            onNombreChange = { vm.onUsernameChange(it) },
                            onContraseñaChange = { vm.onClassCodeChange(it) },
                            onEnterClick = {
                                vm.validateProfesorLogin(
                                    onSuccess = {
                                        currentUsername = vm.uiState.value.username
                                        navController.navigate(AppRoutes.OPCIONES_PROFESORA) {
                                            popUpTo(AppRoutes.WELCOME) { inclusive = true } }
                                    },
                                    onAdminLogin = {
                                        currentUsername = vm.uiState.value.username
                                        navController.navigate(AppRoutes.ADMIN_DASHBOARD) {
                                            popUpTo(AppRoutes.WELCOME) { inclusive = true } }
                                    }
                                )
                            },
                            onRegisterClick = { navController.navigate(AppRoutes.REGISTER_PROFESOR) }
                        )
                    }

                    // NUEVO BLOQUE ADMIN
                    composable(AppRoutes.ADMIN_DASHBOARD) {
                        val vm: com.brightfutures.viewmodel.AdminViewModel = viewModel()
                        com.brightfutures.ui.screens.admin.AdminDashboardScreen(
                            viewModel = vm,
                            onLogout = {
                                navController.navigate(AppRoutes.WELCOME) { popUpTo(AppRoutes.WELCOME) { inclusive = true } }
                            }
                        )
                    }

                    composable(AppRoutes.REGISTER_PROFESOR) {
                        val vm: com.brightfutures.viewmodel.RegisterProfesorViewModel = viewModel()
                        com.brightfutures.ui.screens.register.RegisterProfesorScreen(
                            viewModel = vm,
                            onBackClick = { navController.popBackStack() },
                            onSuccess = { navController.popBackStack() }
                        )
                    }

                    composable(AppRoutes.REGISTER) {
                        val vm: RegisterViewModel = viewModel()
                        val uiState = vm.uiState.value

                        LaunchedEffect(uiState.message) {
                            uiState.message?.let {
                                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                                vm.clearMessage()
                            }
                        }

                        RegisterScreen(
                            uiState = uiState,
                            onNombreChange = { vm.onNombreChange(it) },
                            onContraseñaChange = { vm.onContraseñaChange(it) },
                            onRegisterClick = { vm.saveUsuario() },
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    composable(AppRoutes.SETTINGS) {
                        com.brightfutures.ui.screens.settings.SettingsScreen(
                            viewModel = settingsViewModel,
                            onCloseClick = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = "${AppRoutes.RANKING}/{classCode}",
                        arguments = listOf(navArgument("classCode") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val classCode = backStackEntry.arguments?.getString("classCode") ?: ""

                        com.brightfutures.ui.screens.ranking.RankingScreen(
                            classCode = classCode,
                            currentUsername = currentUsername,
                            onHomeClick = { navController.popBackStack() },
                            feedbackManager = feedbackManager,
                            settingsViewModel = settingsViewModel,
                            onSettingsClick = { navController.navigate(AppRoutes.SETTINGS) }
                        )
                    }

                    composable(
                        route = AppRoutes.HOME,
                        arguments = listOf(navArgument("username") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val username = backStackEntry.arguments?.getString("username") ?: ""
                        val vm: HomeViewModel = viewModel()
                        val uiState = vm.uiState.value

                        LaunchedEffect(username, currentClassCode) {
                            if (username.isNotEmpty() && currentClassCode.isNotEmpty()) {
                                vm.loadUserData(username, currentClassCode)
                            }
                        }

                        HomeScreen(
                            uiState = uiState,
                            settingsViewModel = settingsViewModel,
                            feedbackManager = feedbackManager,

                            // --- AQUÍ ESTÁ EL CAMBIO CLAVE DEL MENÚ ---
                            // Antes iba a CONJUGACION_OPCIONES, ahora va al SELECTOR
                            onNavigateToConjugacion = { navController.navigate(AppRoutes.CONJUGACION_MODE_SELECTOR) },
                            // ------------------------------------------

                            onNavigateToFlashcard = { navController.navigate(AppRoutes.FLASHCARD) },
                            onNavigateToQuiz = { navController.navigate(AppRoutes.QUIZ) },
                            onNavigateToFrases = { navController.navigate(AppRoutes.FRASE_MODE_SELECTOR) },
                            onNavigateToVocabulario = { navController.navigate(AppRoutes.VOCABULARIO) },
                            onNavigateToRanking = { navController.navigate("${AppRoutes.RANKING}/$currentClassCode") },
                            onSettingsClick = { navController.navigate(AppRoutes.SETTINGS) }
                        )
                    }

                    composable(AppRoutes.OPCIONES_PROFESORA) {
                        val classCodeVM: ClassCodeListViewModel = viewModel()

                        LaunchedEffect(currentUsername) {
                            if (currentUsername.isNotEmpty()) {
                                classCodeVM.loadClassCodes(currentUsername)
                            }
                        }

                        LaunchedEffect(classCodeVM.classCodes) {
                            if (classCodeVM.classCodes.isNotEmpty() && classCodeVM.selectedCode == null) {
                                classCodeVM.selectCode(classCodeVM.classCodes.first())
                            }
                        }

                        OpcionesProfesoraScreen(
                            classCodes = classCodeVM.classCodes,
                            selectedCode = classCodeVM.selectedCode,
                            onCodeSelected = { code -> classCodeVM.selectCode(code) },
                            onQuizClick = { navController.navigate("${AppRoutes.ADD_QUIZ_ADD}/${classCodeVM.selectedCode}") },
                            onVocabClick = { navController.navigate("${AppRoutes.ADD_VOCAB_ADD}/${classCodeVM.selectedCode}") },
                            onFraseOpcionesClick = { navController.navigate("${AppRoutes.ADD_FRASE_OPCIONES_ADD}/${classCodeVM.selectedCode}") },
                            onFlashCardClick =  { navController.navigate("${AppRoutes.ADD_FLASHCARD_ADD}/${classCodeVM.selectedCode}") },
                            onListVocabClick = { navController.navigate("${AppRoutes.LIST_VOCAB}/${classCodeVM.selectedCode}") },
                            onListQuizClick = { navController.navigate("${AppRoutes.LIST_QUIZ}/${classCodeVM.selectedCode}") },
                            onListFraseOpcionesClick = { navController.navigate("${AppRoutes.LIST_FRASE_OPCIONES}/${classCodeVM.selectedCode}") },
                            onListFlashCardClick = { navController.navigate("${AppRoutes.LIST_FLASHCARD}/${classCodeVM.selectedCode}") },
                            onAddClassCodeClick = { navController.navigate(AppRoutes.ADD_CLASS_CODE) },
                            onConjugacionClick = { navController.navigate("${AppRoutes.ADD_CONJUGACION_ADD}/${classCodeVM.selectedCode}") },
                            onListConjugacionClick = { navController.navigate("${AppRoutes.LIST_CONJUGACION}/${classCodeVM.selectedCode}") },

                            // Nuevas opciones para el profesor
                            onAddConjugacionCompletarClick = {
                                navController.navigate("${AppRoutes.ADD_CONJUGACION_COMPLETAR_ADD}/${classCodeVM.selectedCode}")
                            },
                            onListConjugacionCompletarClick = {
                                navController.navigate("${AppRoutes.LIST_CONJUGACION_COMPLETAR}/${classCodeVM.selectedCode}")
                            },

                            onListAlumnosClick = {
                                classCodeVM.selectedCode?.let { code ->
                                    navController.navigate("${AppRoutes.LIST_ALUMNOS}/$code")
                                }
                            },

                            onAddFraseCompletarClick = {
                                navController.navigate("${AppRoutes.ADD_FRASE_COMPLETAR_ADD}/${classCodeVM.selectedCode}")
                            },
                            onListFraseCompletarClick = {
                                navController.navigate("${AppRoutes.LIST_FRASE_COMPLETAR}/${classCodeVM.selectedCode}")
                            },
                            onBackClick = { navController.navigate(AppRoutes.WELCOME) { popUpTo(AppRoutes.WELCOME) { inclusive = true } } }
                        )
                    }

                    //HISTORIAL JUEGOS POR ALUMNO

                    // 1. PANTALLA HISTORIAL (Lista de juegos del alumno)
                    composable(
                        route = AppRoutes.STUDENT_HISTORY,
                        arguments = listOf(
                            navArgument("studentId") { type = NavType.StringType },
                            navArgument("studentName") { type = NavType.StringType }
                        )
                    ) { entry ->
                        val id = entry.arguments?.getString("studentId") ?: ""
                        val name = entry.arguments?.getString("studentName") ?: ""
                        val vm: com.brightfutures.viewmodel.StudentHistoryViewModel = viewModel()

                        androidx.compose.runtime.LaunchedEffect(id) {
                            vm.loadHistory(id, name)
                        }

                        com.brightfutures.ui.screens.opcionesprofesora.StudentHistoryScreen(
                            uiState = vm.uiState.value,
                            onBack = { navController.popBackStack() },
                            // AL HACER CLICK EN UN JUEGO:
                            onGameClick = { record ->
                                // A. Guardamos la lista de preguntas en el Singleton temporal
                                com.brightfutures.utils.HistoryDataHolder.selectedSummary = record.summary

                                // B. Navegamos pasando la puntuación en la URL
                                navController.navigate("history_summary_detail/${record.score}/${record.maxScore}")
                            }
                        )
                    }

                    // 2. PANTALLA DETALLE (Reutiliza el diseño de QuizSummaryScreen)
                    composable(
                        route = AppRoutes.HISTORY_SUMMARY_DETAIL,
                        arguments = listOf(
                            navArgument("score") { type = NavType.IntType },
                            navArgument("total") { type = NavType.IntType }
                        )
                    ) { backStackEntry ->
                        val score = backStackEntry.arguments?.getInt("score") ?: 0
                        val total = backStackEntry.arguments?.getInt("total") ?: 0

                        // Recuperamos la lista completa del Singleton
                        val summaryList = com.brightfutures.utils.HistoryDataHolder.selectedSummary

                        com.brightfutures.ui.screens.quiz.QuizSummaryScreen(
                            score = score,
                            totalQuestions = total,
                            summaryList = summaryList,
                            feedbackManager = feedbackManager,
                            settingsViewModel = settingsViewModel,
                            // Al pulsar casa o finalizar, volvemos a la lista de historial
                            onHomeClick = { navController.popBackStack() },
                            onFinishClick = { navController.popBackStack() },
                            onSettingsClick = { /* Opcional: navegar a settings si quieres */ },
                            // En modo "ver historial", al pinchar una pregunta no hacemos nada (o podrías mostrar un Toast)
                            onQuestionClick = { }
                        )
                    }

                    //GESTION ALUMNOS POR CLASE

                    composable(
                        route = "${AppRoutes.LIST_ALUMNOS}/{classCode}",
                        arguments = listOf(navArgument("classCode") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val classCode = backStackEntry.arguments?.getString("classCode") ?: ""
                        val vm: ListAlumnosViewModel = viewModel()
                        val uiState = vm.uiState.value
                        val profesorActionsVM: ProfesorActionsViewModel = viewModel()
                        val profesorActionsUiState = profesorActionsVM.uiState.value

                        LaunchedEffect(classCode, profesorActionsUiState.message, uiState.message) {
                            uiState.message?.let {
                                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                                vm.clearMessage()
                            }
                            profesorActionsUiState.message?.let {
                                Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                                profesorActionsVM.clearMessage()
                                vm.loadAlumnosByClassCode(classCode)
                            }
                        }

                        ListAlumnosScreen(
                            uiState = uiState,
                            onLoadAlumnos = { vm.loadAlumnosByClassCode(classCode) },
                            onMessageShown = {
                                vm.clearMessage()
                                profesorActionsVM.clearMessage()
                            },
                            onBackClick = { navController.popBackStack() },

                            // Callbacks Actualizados
                            onResetPointsClass = { code ->
                                profesorActionsVM.resetPointsForClass(code)
                                vm.loadAlumnosByClassCode(code)
                            },
                            onUpdateStudentPoints = { name, pts -> vm.updateStudentPoints(name, pts) },
                            onUpdateStudentCoins = { name, coins -> vm.updateStudentCoins(name, coins) },
                            onDeleteStudent = { name -> vm.deleteStudent(name) },
                            onStudentClick = { id, name ->
                                navController.navigate("student_history/$id/$name")
                            }
                        )
                    }

                    // ---------------------------------------------------------
                    // BLOQUES DE AGREGAR / EDITAR (PROFESORES)
                    // ---------------------------------------------------------
                    composable(AppRoutes.ADD_CLASS_CODE) {
                        val vm: ClassCodeViewModel = viewModel()

                        AddClassCodeScreen(
                            onCodeChange = { vm.onCodeChange(it) },
                            onSaveClick = {
                                vm.saveClassCode(owner = currentUsername) {
                                    navController.popBackStack()
                                }
                            },
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = "${AppRoutes.ADD_VOCAB_ADD}/{classCode}",
                        arguments = listOf(navArgument("classCode") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val classCode = backStackEntry.arguments?.getString("classCode") ?: ""
                        val vm: AddVocabViewModel = viewModel()
                        val uiState = vm.uiState.value
                        LaunchedEffect(Unit) { vm.setClassCode(classCode) }

                        AddVocabScreen(
                            uiState = uiState,
                            onInglesChange = { vm.onPalabraInglesChange(it) },
                            onEspanolChange = { vm.onPalabraEspanolChange(it) },
                            onTemaChange = { vm.onTemaChange(it) },
                            onSaveClick = { vm.saveVocab() },
                            onMessageShown = { vm.clearMessage() },
                            onBackClick = { navController.popBackStack() },
                            id = null
                        )
                    }

                    composable(
                        route = "${AppRoutes.ADD_QUIZ_ADD}/{classCode}",
                        arguments = listOf(navArgument("classCode") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val classCode = backStackEntry.arguments?.getString("classCode") ?: ""
                        val vm: AddQuizViewModel = viewModel()
                        val uiState = vm.uiState.value
                        LaunchedEffect(Unit) { vm.setClassCode(classCode) }

                        AddQuizScreen(
                            uiState = uiState,
                            onQuestionChange = { vm.onQuestionChange(it) },
                            onOption1Change = { vm.onOption1Change(it) },
                            onOption2Change = { vm.onOption2Change(it) },
                            onOption3Change = { vm.onOption3Change(it) },
                            onOption4Change = { vm.onOption4Change(it) },
                            onCorrectAnswerChange = { vm.onCorrectAnswerChange(it) },
                            onLessonIdChange = { vm.onLessonIdChange(it) },
                            onSaveClick = { vm.saveQuiz() },
                            onMessageShown = { vm.clearMessage() },
                            onBackClick = { navController.popBackStack() },
                            onVisibilityChange = { vm.onVisibilityChange(it) },
                            id = null
                        )
                    }

                    composable(
                        route = "${AppRoutes.ADD_FLASHCARD_ADD}/{classCode}",
                        arguments = listOf(navArgument("classCode") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val classCode = backStackEntry.arguments?.getString("classCode") ?: ""
                        val vm: AddFlashcardViewModel = viewModel()
                        val uiState = vm.uiState.value

                        LaunchedEffect(Unit) { vm.setClassCode(classCode) }

                        AddFlashcardScreen(
                            uiState = uiState,
                            onFlashChange = { vm.onFlashcardChange(it) },
                            onNativeChange = { vm.onNativeChange(it) },
                            onImageUrlChange = { vm.onImageUrlChange(it) },
                            onVisibilityChange = { vm.onVisibilityChange(it) },
                            onLessonIdChange = { vm.setLessonId(it) },
                            onSaveClick = { vm.saveFlash() },
                            onMessageShown = { vm.clearMessage() },
                            onBackClick = { navController.popBackStack() },
                            id = null
                        )
                    }

                    composable(
                        route = "${AppRoutes.ADD_FRASE_OPCIONES_ADD}/{classCode}",
                        arguments = listOf(navArgument("classCode") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val classCode = backStackEntry.arguments?.getString("classCode") ?: ""
                        val vm: AddFraseOpcionesViewModel = viewModel()
                        val uiState = vm.uiState.value
                        LaunchedEffect(Unit) { vm.setClassCode(classCode) }

                        AddFraseOpcionesScreen(
                            uiState = uiState,
                            onQuestionChange = { vm.onQuestionChange(it) },
                            onOption1Change = { vm.onOption1Change(it) },
                            onOption2Change = { vm.onOption2Change(it) },
                            onOption3Change = { vm.onOption3Change(it) },
                            onOption4Change = { vm.onOption4Change(it) },
                            onCorrectAnswerChange = { vm.onCorrectAnswerChange(it) },
                            onLessonIdChange = { vm.onLessonIdChange(it) },
                            onSaveClick = { vm.saveFrase() },
                            onMessageShown = { vm.clearMessage() },
                            onBackClick = { navController.popBackStack() },
                            onVisibilityChange = { vm.onVisibilityChange(it) },
                            id = null
                        )
                    }

                    composable(
                        route = "${AppRoutes.ADD_CONJUGACION_ADD}/{classCode}",
                        arguments = listOf(navArgument("classCode") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val classCode = backStackEntry.arguments?.getString("classCode") ?: ""
                        val vm: AddConjugacionViewModel = viewModel()
                        LaunchedEffect(Unit) { vm.setClassCode(classCode) }
                        AddConjugacionScreen(
                            uiState = vm.uiState.value,
                            onQuestionChange = vm::onQuestionChange,
                            onOption1Change = vm::onOption1Change,
                            onOption2Change = vm::onOption2Change,
                            onOption3Change = vm::onOption3Change,
                            onOption4Change = vm::onOption4Change,
                            onCorrectAnswerChange = vm::onCorrectAnswerChange,
                            onLessonIdChange = vm::onLessonIdChange,
                            onSaveClick = vm::saveConjugacion,
                            onMessageShown = vm::clearMessage,
                            onBackClick = { navController.popBackStack() },
                            onVisibilityChange = { vm.onVisibilityChange(it) },
                            id = null
                        )
                    }

                    // --- RUTAS DE EDICIÓN ---

                    composable(
                        route = "${AppRoutes.ADD_QUIZ_EDIT}/{id}",
                        arguments = listOf(navArgument("id") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val vm: AddQuizViewModel = viewModel()
                        val id = backStackEntry.arguments?.getString("id")
                        LaunchedEffect(id) { id?.let { vm.loadQuizById(it) } }
                        AddQuizScreen(
                            uiState = vm.uiState.value,
                            onQuestionChange = { vm.onQuestionChange(it) },
                            onOption1Change = { vm.onOption1Change(it) },
                            onOption2Change = { vm.onOption2Change(it) },
                            onOption3Change = { vm.onOption3Change(it) },
                            onOption4Change = { vm.onOption4Change(it) },
                            onCorrectAnswerChange = { vm.onCorrectAnswerChange(it) },
                            onLessonIdChange = { vm.onLessonIdChange(it) },
                            onSaveClick = { if (id != null) vm.updateQuiz(id) },
                            onMessageShown = { vm.clearMessage() },
                            onBackClick = { navController.popBackStack() },
                            onVisibilityChange = { vm.onVisibilityChange(it) },
                            id = id
                        )
                    }

                    composable(
                        route = "${AppRoutes.ADD_VOCAB_EDIT}/{id}",
                        arguments = listOf(navArgument("id") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val vm: AddVocabViewModel = viewModel()
                        val id = backStackEntry.arguments?.getString("id")
                        LaunchedEffect(id) { id?.let { vm.loadVocabById(it) } }
                        AddVocabScreen(
                            uiState = vm.uiState.value,
                            onInglesChange = { vm.onPalabraInglesChange(it) },
                            onEspanolChange = { vm.onPalabraEspanolChange(it) },
                            onTemaChange = { vm.onTemaChange(it) },
                            onSaveClick = { if (id != null) vm.updateVocab(id) },
                            onMessageShown = { vm.clearMessage() },
                            onBackClick = { navController.popBackStack() },
                            id = id
                        )
                    }

                    composable(
                        route = "${AppRoutes.ADD_FRASE_OPCIONES_EDIT}/{id}",
                        arguments = listOf(navArgument("id") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val vm: AddFraseOpcionesViewModel = viewModel()
                        val id = backStackEntry.arguments?.getString("id")
                        LaunchedEffect(id) { id?.let { vm.loadFraseById(it) } }
                        AddFraseOpcionesScreen(
                            uiState = vm.uiState.value,
                            onQuestionChange = { vm.onQuestionChange(it) },
                            onOption1Change = { vm.onOption1Change(it) },
                            onOption2Change = { vm.onOption2Change(it) },
                            onOption3Change = { vm.onOption3Change(it) },
                            onOption4Change = { vm.onOption4Change(it) },
                            onCorrectAnswerChange = { vm.onCorrectAnswerChange(it) },
                            onLessonIdChange = { vm.onLessonIdChange(it) },
                            onSaveClick = { if (id != null) vm.updateFrase(id) },
                            onMessageShown = { vm.clearMessage() },
                            onBackClick = { navController.popBackStack() },
                            onVisibilityChange = { vm.onVisibilityChange(it) },
                            id = id
                        )
                    }

                    composable(
                        route = "${AppRoutes.ADD_FLASHCARD_EDIT}/{id}",
                        arguments = listOf(navArgument("id") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val vm: AddFlashcardViewModel = viewModel()
                        val id = backStackEntry.arguments?.getString("id")
                        LaunchedEffect(id) { id?.let { vm.loadFlashcardById(it) } }
                        AddFlashcardScreen(
                            uiState = vm.uiState.value,
                            onFlashChange = { vm.onFlashcardChange(it) },
                            onNativeChange = { vm.onNativeChange(it) },
                            onImageUrlChange = { vm.onImageUrlChange(it) },
                            onVisibilityChange = { vm.onVisibilityChange(it) },
                            onLessonIdChange = { vm.setLessonId(it) },
                            onSaveClick = { if (id != null) vm.updateFlashcard(id) },
                            onMessageShown = { vm.clearMessage() },
                            onBackClick = { navController.popBackStack() },
                            id = id
                        )
                    }

                    composable(
                        route = "${AppRoutes.ADD_CONJUGACION_EDIT}/{id}",
                        arguments = listOf(navArgument("id") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val id = backStackEntry.arguments?.getString("id")
                        val vm: AddConjugacionViewModel = viewModel()
                        LaunchedEffect(id) { id?.let { vm.loadConjugacionById(it) } }
                        AddConjugacionScreen(
                            uiState = vm.uiState.value,
                            onQuestionChange = vm::onQuestionChange,
                            onOption1Change = vm::onOption1Change,
                            onOption2Change = vm::onOption2Change,
                            onOption3Change = vm::onOption3Change,
                            onOption4Change = vm::onOption4Change,
                            onCorrectAnswerChange = vm::onCorrectAnswerChange,
                            onLessonIdChange = vm::onLessonIdChange,
                            onSaveClick = { id?.let { vm.updateConjugacion(it) } },
                            onMessageShown = vm::clearMessage,
                            onBackClick = { navController.popBackStack() },
                            onVisibilityChange = { vm.onVisibilityChange(it) },
                            id = id
                        )
                    }


                    // ---------------------------------------------------------
                    // BLOQUES DE LISTADO (PROFESORES)
                    // ---------------------------------------------------------
                    composable(
                        route = "${AppRoutes.LIST_CONJUGACION}/{classCode}",
                        arguments = listOf(navArgument("classCode") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val classCode = backStackEntry.arguments?.getString("classCode") ?: ""
                        val vm: AddConjugacionViewModel = viewModel()
                        LaunchedEffect(classCode) { vm.loadConjugacionesByClassCode(classCode) }
                        ListConjugacionScreen(
                            uiState = vm.uiState.value,
                            onLoadConjugaciones = { vm.loadConjugacionesByClassCode(classCode) },
                            onEditClick = { conjugacion -> navController.navigate("${AppRoutes.ADD_CONJUGACION_EDIT}/${conjugacion.id}") },
                            onDeleteClick = { id -> vm.deleteConjugacion(id) },
                            onMessageShown = { vm.clearMessage() },
                            onBackClick = { navController.popBackStack() },
                            onToggleLessonVisibility = { lesson, visible ->
                                vm.toggleLessonVisibility(lesson, visible)
                            }
                        )
                    }

                    composable(
                        route = "${AppRoutes.LIST_FRASE_OPCIONES}/{classCode}",
                        arguments = listOf(navArgument("classCode") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val classCode = backStackEntry.arguments?.getString("classCode") ?: ""
                        val vm: AddFraseOpcionesViewModel = viewModel()
                        LaunchedEffect(classCode) { vm.loadFrasesByClassCode(classCode) }
                        ListFraseOpcionesScreen(
                            uiState = vm.uiState.value,
                            onLoadFrases = { vm.loadFrasesByClassCode(classCode) },
                            onEditClick = { frase -> navController.navigate("${AppRoutes.ADD_FRASE_OPCIONES_EDIT}/${frase.id}") },
                            onDeleteClick = { id -> vm.deleteFrase(id) },
                            onMessageShown = { vm.clearMessage() },
                            onBackClick = { navController.popBackStack() },
                            onToggleLessonVisibility = { lesson, visible ->
                                vm.toggleLessonVisibility(lesson, visible)
                            }
                        )
                    }

                    composable(
                        route = "${AppRoutes.LIST_QUIZ}/{classCode}",
                        arguments = listOf(navArgument("classCode") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val classCode = backStackEntry.arguments?.getString("classCode") ?: ""
                        val vm: AddQuizViewModel = viewModel()
                        val uiState = vm.uiState.value

                        LaunchedEffect(classCode) { vm.loadQuizzesByClassCode(classCode) }

                        ListQuizScreen(
                            uiState = uiState,
                            onLoadQuizzes = { vm.loadQuizzesByClassCode(classCode) },
                            onEditClick = { quiz -> navController.navigate("${AppRoutes.ADD_QUIZ_EDIT}/${quiz.id}") },
                            onDeleteClick = { id -> vm.deleteQuiz(id) },
                            onMessageShown = { vm.clearMessage() },
                            onBackClick = { navController.popBackStack() },
                            onToggleLessonVisibility = { lessonId, isVisible ->
                                vm.toggleLessonVisibility(lessonId, isVisible)
                            }
                        )
                    }

                    composable(
                        route = "${AppRoutes.LIST_FLASHCARD}/{classCode}",
                        arguments = listOf(navArgument("classCode") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val classCode = backStackEntry.arguments?.getString("classCode") ?: ""
                        val vm: AddFlashcardViewModel = viewModel()
                        val uiState = vm.uiState.value

                        LaunchedEffect(classCode) { vm.loadFlashcardByClassCode(classCode) }

                        ListFlashcardScreen(
                            uiState = uiState,
                            onLoadFlashcards = { vm.loadFlashcardByClassCode(classCode) },
                            onEditClick = { card -> navController.navigate("${AppRoutes.ADD_FLASHCARD_EDIT}/${card.id}")},
                            onDeleteClick = { id -> vm.deleteFlashcard(id) },
                            onMessageShown = { vm.clearMessage() },
                            onAddClick = { navController.navigate("${AppRoutes.ADD_FLASHCARD_ADD}/${classCode}") },
                            onBackClick = { navController.popBackStack() },
                            onToggleLessonVisibility = { lessonId, isVisible -> vm.toggleLessonVisibility(lessonId, isVisible)
                            }
                        )
                    }

                    composable(
                        route = "${AppRoutes.LIST_VOCAB}/{classCode}",
                        arguments = listOf(navArgument("classCode") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val classCode = backStackEntry.arguments?.getString("classCode") ?: ""
                        val vm: AddVocabViewModel = viewModel()
                        val uiState = vm.uiState.value

                        LaunchedEffect(classCode) {
                            vm.loadVocabsByClassCode(classCode)
                        }

                        ListVocabScreen (
                            uiState = uiState,
                            onLoadVocabs = { vm.loadVocabsByClassCode(classCode) },
                            onEditClick = { vocab -> navController.navigate("${AppRoutes.ADD_VOCAB_EDIT}/${vocab.id}") },
                            onDeleteClick = { id -> vm.deleteVocab(id) },
                            onMessageShown = { vm.clearMessage() },
                            onBackClick = { navController.popBackStack() },
                            onTemaFilterChange = { tema -> vm.onSelectedTemaFilterChange(tema) }
                        )
                    }

                    // ---------------------------------------------------------
                    // 🔹 NUEVO: SELECTOR DE MODO
                    // ---------------------------------------------------------
                    composable(AppRoutes.CONJUGACION_MODE_SELECTOR) {
                        ConjugacionModeSelectorScreen(
                            onOpcionesClick = { navController.navigate(AppRoutes.CONJUGACION_OPCIONES) },
                            onCompletarClick = { navController.navigate(AppRoutes.CONJUGACION_COMPLETAR_GAME) },
                            onHomeClick = { navController.popBackStack() }
                        )
                    }

                    // ---------------------------------------------------------
                    // 🔹 CONJUGACION OPCIONES
                    // ---------------------------------------------------------
                    composable(AppRoutes.CONJUGACION_OPCIONES) {
                        val vm: ConjugacionViewModel = viewModel()
                        val uiState = vm.uiState.value
                        val context = LocalContext.current

                        var selectedLessonId by remember { mutableStateOf<String?>(null) }

                        androidx.activity.compose.BackHandler(enabled = selectedLessonId != null) {
                            selectedLessonId = null
                        }

                        LaunchedEffect(Unit) {
                            vm.loadConjugacion(currentClassCode)
                            if (currentUsername.isNotEmpty()) {
                                vm.loadCoins(currentUsername)
                            }
                        }

                        LaunchedEffect(uiState.message) {
                            uiState.message?.let {
                                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                                vm.clearMessage()
                            }
                        }

                        val lessons = remember(vm.fullConjugacionList) {
                            vm.fullConjugacionList
                                .map { it.lessonId }
                                .distinct()
                                .filter { it.isNotBlank() }
                        }

                        LaunchedEffect(lessons, vm.fullConjugacionList) {
                            if (lessons.isEmpty() && vm.fullConjugacionList.isNotEmpty() && selectedLessonId == null) {
                                vm.startConjugacionWithAllContent()
                                selectedLessonId = "ALL_CONTENT"
                            }
                        }

                        when {
                            uiState.isLoading -> {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator()
                                }
                            }

                            selectedLessonId == null -> {
                                if (lessons.isEmpty()) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("No hay preguntas disponibles.", color = Color.White)
                                            Spacer(Modifier.height(16.dp))
                                            Button(onClick = { navController.popBackStack() }) {
                                                Text("Volver")
                                            }
                                        }
                                    }
                                } else {
                                    LessonSelectScreen(
                                        lessons = lessons,
                                        settingsViewModel = settingsViewModel,
                                        onLessonSelected = { lessonId ->
                                            selectedLessonId = lessonId
                                            vm.startConjugacionForLesson(lessonId)
                                        },
                                        onHomeClick = {
                                            navController.navigate("home/$currentUsername") {
                                                popUpTo(
                                                    AppRoutes.HOME
                                                ) { inclusive = true }
                                            }
                                        },
                                        onSettingsClick = { navController.navigate(AppRoutes.SETTINGS) }
                                    )
                                }
                            }

                            uiState.showSummaryScreen -> {
                                QuizSummaryScreen(
                                    score = uiState.puntos,
                                    totalQuestions = uiState.totalQuestions,
                                    summaryList = uiState.summaryList,
                                    feedbackManager = feedbackManager,
                                    settingsViewModel = settingsViewModel,
                                    onHomeClick = {
                                        selectedLessonId = null
                                        navController.navigate("home/$currentUsername") { popUpTo(AppRoutes.HOME) { inclusive = true } }
                                    },
                                    onSettingsClick = { navController.navigate(AppRoutes.SETTINGS) },
                                    onFinishClick = {
                                        selectedLessonId = null
                                        navController.navigate("home/$currentUsername") { popUpTo(AppRoutes.HOME) { inclusive = true } }
                                    },
                                    onQuestionClick = { index ->
                                        vm.activateReviewMode(index)
                                    }
                                )
                            }

                            uiState.currentConjugacion != null -> {
                                uiState.currentConjugacion?.let { quiz ->
                                    ConjugacionOpcionesScreen(
                                        question = quiz.question,
                                        options = listOf(quiz.option1, quiz.option2, quiz.option3, quiz.option4),
                                        currentIndex = uiState.questionIndex + 1,
                                        totalQuestions = uiState.totalQuestions,
                                        selectedOptionIndex = vm.currentSelectedOption.value,
                                        isReviewMode = uiState.isReviewMode,
                                        correctOptionIndex = uiState.correctOptionIndex,
                                        userCoins = uiState.userCoins,
                                        hiddenOptions = uiState.hiddenOptions,
                                        onHintClick = { vm.buyHint5050(currentUsername) },
                                        settingsViewModel = settingsViewModel,
                                        feedbackManager = feedbackManager,
                                        onHomeClick = {
                                            selectedLessonId = null
                                            navController.navigate("home/$currentUsername") { popUpTo(AppRoutes.HOME) { inclusive = true } }
                                        },
                                        onBackArrowClick = {
                                            if (selectedLessonId == "ALL_CONTENT") navController.popBackStack() else selectedLessonId = null
                                        },
                                        onSettingsClick = { navController.navigate(AppRoutes.SETTINGS) },
                                        onAnteriorClick = { vm.previousQuestion() },
                                        onSiguienteClick = { vm.nextQuestion() },
                                        onFinishConfirmed = { vm.finishConjugacion(currentUsername, currentUserId) },
                                        onOptionSelected = { option ->
                                            vm.checkAnswer(option.toInt(), username = currentUsername)
                                        },
                                        onBackToSummaryClick = { vm.backToSummary() }
                                    )
                                }
                            }
                        }
                    }

                    // ---------------------------------------------------------
                    // 🔹 FLASHCARD (Juego)
                    // ---------------------------------------------------------
                    composable(AppRoutes.FLASHCARD) {
                        val vm: FlashcardViewModel = viewModel()
                        val uiState = vm.uiState.value


                        LaunchedEffect(Unit) {
                            vm.loadFlashcards(currentClassCode)
                        }


                        if (uiState.isLoading) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        } else {


                            FlashcardScreen(

                                allFlashcards = vm.fullFlashcardList.ifEmpty { uiState.flashcards ?: emptyList() },

                                settingsViewModel = settingsViewModel,
                                feedbackManager = feedbackManager,
                                onHomeClick = {
                                    if (currentUsername.isNotEmpty()) {
                                        navController.navigate("home/$currentUsername") {
                                            popUpTo(AppRoutes.HOME) { inclusive = true }
                                        }
                                    } else {
                                        navController.navigate(AppRoutes.WELCOME)
                                    }
                                },
                                onSettingsClick = { navController.navigate(AppRoutes.SETTINGS) }
                            )
                        }
                    }
                    // ---------------------------------------------------------
                    // 🔹 QUIZ (Juego)
                    // ---------------------------------------------------------
                    composable(AppRoutes.QUIZ) {
                        val vm: QuizViewModel = viewModel()
                        val uiState = vm.uiState.value
                        val context = LocalContext.current

                        // Estado para controlar la navegación interna (Selector vs Juego)
                        var selectedLessonId by remember { mutableStateOf<String?>(null) }

                        // Manejar el botón "Atrás" del móvil
                        androidx.activity.compose.BackHandler(enabled = selectedLessonId != null) {
                            selectedLessonId = null
                        }

                        LaunchedEffect(Unit) {
                            vm.loadQuiz(currentClassCode)
                            if (currentUsername.isNotEmpty()) {
                                vm.loadCoins(currentUsername)
                            }
                        }

                        LaunchedEffect(uiState.message) {
                            uiState.message?.let {
                                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                                vm.clearMessage()
                            }
                        }

                        // Calcular las lecciones disponibles
                        val lessons = remember(vm.fullQuizList) {
                            vm.fullQuizList
                                .map { it.lessonId }
                                .distinct()
                                .filter { it.isNotBlank() }
                        }

                        // --- LÓGICA DE BYPASS (MOSTRAR TODO SI NO HAY LECCIONES) ---
                        LaunchedEffect(lessons, vm.fullQuizList) {
                            // Si no hay carpetas, pero sí hay preguntas, y aún no hemos entrado al juego...
                            if (lessons.isEmpty() && vm.fullQuizList.isNotEmpty() && selectedLessonId == null) {
                                vm.startQuizWithAllContent()
                                selectedLessonId = "ALL_CONTENT" // Marca especial para saltar al juego
                            }
                        }
                        // -----------------------------------------------------------

                        when {
                            uiState.isLoading -> {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator()
                                }
                            }

                            // CASO 1: SELECCIÓN DE LECCIÓN (Solo si hay lecciones y no estamos en bypass)
                            selectedLessonId == null -> {
                                if (lessons.isEmpty()) {
                                    // Si llega aquí es que realmente no hay NADA (ni lecciones ni preguntas)
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("No hay preguntas disponibles.", color = Color.White)
                                            Spacer(Modifier.height(16.dp))
                                            Button(onClick = { navController.popBackStack() }) {
                                                Text("Volver")
                                            }
                                        }
                                    }
                                } else {
                                    // Mostrar selector de lecciones
                                    LessonSelectScreen(
                                        lessons = lessons,
                                        settingsViewModel = settingsViewModel,
                                        onLessonSelected = { lessonId ->
                                            selectedLessonId = lessonId
                                            vm.startQuizForLesson(lessonId)
                                        },
                                        onHomeClick = {
                                            navController.navigate("home/$currentUsername") {
                                                popUpTo(
                                                    AppRoutes.HOME
                                                ) { inclusive = true }
                                            }
                                        },
                                        onSettingsClick = { navController.navigate(AppRoutes.SETTINGS) }
                                    )
                                }
                            }

                            // CASO 2: RESUMEN FINAL
                            uiState.showSummaryScreen -> {
                                QuizSummaryScreen(
                                    score = uiState.puntos,
                                    totalQuestions = uiState.totalQuestions,
                                    summaryList = uiState.summaryList,
                                    onHomeClick = {
                                        selectedLessonId = null
                                        navController.navigate("home/$currentUsername") { popUpTo(AppRoutes.HOME) { inclusive = true } }
                                    },
                                    onSettingsClick = { navController.navigate(AppRoutes.SETTINGS) },
                                    onQuestionClick = { index -> vm.activateReviewMode(index) },
                                    feedbackManager = feedbackManager,
                                    settingsViewModel = settingsViewModel,
                                    onFinishClick = {
                                        selectedLessonId = null
                                        navController.navigate("home/$currentUsername") { popUpTo(AppRoutes.HOME) { inclusive = true } }
                                    }
                                )
                            }

                            // CASO 3: JUEGO ACTIVO
                            else -> {
                                uiState.currentQuiz?.let { quiz ->
                                    QuizScreen(
                                        question = quiz.question,
                                        options = listOf(quiz.option1, quiz.option2, quiz.option3, quiz.option4),
                                        currentIndex = uiState.questionIndex + 1,
                                        totalQuestions = uiState.totalQuestions,
                                        selectedOptionIndex = vm.currentSelectedOption.value,
                                        isReviewMode = uiState.isReviewMode,
                                        correctOptionIndex = uiState.correctOptionIndex,
                                        userCoins = uiState.userCoins,
                                        hiddenOptions = uiState.hiddenOptions,
                                        onHintClick = { vm.buyHint5050(currentUsername) },
                                        settingsViewModel = settingsViewModel,
                                        feedbackManager = feedbackManager,
                                        onHomeClick = {
                                            selectedLessonId = null
                                            navController.navigate("home/$currentUsername") { popUpTo(AppRoutes.HOME) { inclusive = true } }
                                        },
                                        // Si estamos en modo "Todo el contenido", la flecha atrás vuelve al Home, no al selector vacío
                                        onBackArrowClick = {
                                            if (selectedLessonId == "ALL_CONTENT") {
                                                navController.popBackStack()
                                            } else {
                                                selectedLessonId = null
                                            }
                                        },
                                        onSettingsClick = { navController.navigate(AppRoutes.SETTINGS) },
                                        onAnteriorClick = { feedbackManager.stop(); vm.previousQuestion() },
                                        onSiguienteClick = { feedbackManager.stop(); vm.nextQuestion() },
                                        onFinishConfirmed = { feedbackManager.stop(); vm.finishQuiz(currentUsername, currentUserId) },
                                        onOptionSelected = { option -> vm.checkAnswer(option.toInt(), username = currentUsername) },
                                        onBackToSummaryClick = { feedbackManager.stop(); vm.backToSummary() }
                                    )
                                }
                            }
                        }
                    }


                    // ---------------------------------------------------------
                    // 🔹 FRASES OPCIONES
                    // ---------------------------------------------------------
                    composable(AppRoutes.FRASES_OPCIONES) {
                        val vm: FraseViewModel = viewModel()
                        val uiState = vm.uiState.value
                        val context = LocalContext.current

                        var selectedLessonId by remember { mutableStateOf<String?>(null) }

                        androidx.activity.compose.BackHandler(enabled = selectedLessonId != null) {
                            selectedLessonId = null
                        }

                        LaunchedEffect(Unit) {
                            vm.loadFrases(currentClassCode)
                            if (currentUsername.isNotEmpty()) {
                                vm.loadCoins(currentUsername)
                            }
                        }

                        LaunchedEffect(uiState.message) {
                            uiState.message?.let {
                                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                                vm.clearMessage()
                            }
                        }

                        val lessons = remember(vm.fullFraseList) {
                            vm.fullFraseList
                                .map { it.lessonId }
                                .distinct()
                                .filter { it.isNotBlank() }
                        }

                        LaunchedEffect(lessons, vm.fullFraseList) {
                            // Si no hay carpetas, pero hay frases, y no hemos entrado aún...
                            if (lessons.isEmpty() && vm.fullFraseList.isNotEmpty() && selectedLessonId == null) {
                                vm.startFraseWithAllContent()
                                selectedLessonId = "ALL_CONTENT"
                            }
                        }

                        when {
                            uiState.isLoading -> {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator()
                                }
                            }

                            selectedLessonId == null -> {
                                if (lessons.isEmpty()) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("No hay frases disponibles.", color = Color.White)
                                            Spacer(Modifier.height(16.dp))
                                            Button(onClick = { navController.popBackStack() }) {
                                                Text("Volver")
                                            }
                                        }
                                    }
                                } else {
                                    LessonSelectScreen(
                                        lessons = lessons,
                                        settingsViewModel = settingsViewModel,
                                        onLessonSelected = { lessonId ->
                                            selectedLessonId = lessonId
                                            vm.startFraseForLesson(lessonId)
                                        },
                                        onHomeClick = { navController.popBackStack() },
                                        onSettingsClick = { navController.navigate(AppRoutes.SETTINGS) }
                                    )
                                }
                            }

                            uiState.showSummaryScreen -> {
                                QuizSummaryScreen(
                                    score = uiState.puntos,
                                    totalQuestions = uiState.totalQuestions,
                                    summaryList = uiState.summaryList,
                                    onHomeClick = {
                                        selectedLessonId = null
                                        navController.navigate("home/$currentUsername") { popUpTo(AppRoutes.HOME) { inclusive = true } }
                                    },
                                    onSettingsClick = { navController.navigate(AppRoutes.SETTINGS) },
                                    onQuestionClick = { index -> vm.activateReviewMode(index) },
                                    feedbackManager = feedbackManager,
                                    settingsViewModel = settingsViewModel,
                                    onFinishClick = {
                                        selectedLessonId = null
                                        navController.navigate("home/$currentUsername") { popUpTo(AppRoutes.HOME) { inclusive = true } }
                                    }
                                )
                            }

                            else -> {
                                uiState.currentFrase?.let { frase ->
                                    FrasesOpcionesScreen(
                                        currentIndex = uiState.questionIndex + 1,
                                        totalQuestions = uiState.totalQuestions,
                                        fraseRaw = frase.frase,
                                        options = listOf(frase.option1, frase.option2, frase.option3, frase.option4),
                                        selectedOptionIndex = vm.currentSelectedOption.value,
                                        isReviewMode = uiState.isReviewMode,
                                        correctOptionIndex = uiState.correctOptionIndex,
                                        userCoins = uiState.userCoins,
                                        hiddenOptions = uiState.hiddenOptions,
                                        onHintClick = { vm.buyHint5050(currentUsername) },
                                        onHomeClick = {
                                            selectedLessonId = null
                                            navController.navigate("home/$currentUsername") { popUpTo(AppRoutes.HOME) { inclusive = true } }
                                        },
                                        onBackArrowClick = {
                                            if (selectedLessonId == "ALL_CONTENT") navController.popBackStack() else selectedLessonId = null
                                        },

                                        onSettingsClick = { navController.navigate(AppRoutes.SETTINGS) },
                                        onAnteriorClick = { vm.previousQuestion() },
                                        onSiguienteClick = { vm.nextQuestion() },
                                        settingsViewModel = settingsViewModel,
                                        feedbackManager = feedbackManager,
                                        onOptionSelected = { option ->
                                            vm.checkAnswer(option.toInt(), currentUsername)
                                        },
                                        onFinishConfirmed = { vm.finishGame(currentUsername, currentUserId) },
                                        onBackToSummaryClick = { vm.backToSummary() }
                                    )
                                }
                            }
                        }
                    }

                    // ---------------------------------------------------------
                    // 🔹 FRASES OPCIONES (Con Bypass)
                    // ---------------------------------------------------------

                    composable(AppRoutes.VOCABULARIO) {
                        val vm: VocabViewModel = viewModel()
                        val uiState = vm.uiState.value
                        LaunchedEffect(Unit) { vm.loadVocabs(currentClassCode) }
                        val vocabWords = uiState.vocabList.map { vocab ->
                            VocabWord(vocab.ingles, vocab.espanol, com.brightfutures.R.drawable.ic_launcher_foreground, vocab.tema.toIntOrNull() ?: 1)
                        }
                        VocabularioScreen(
                            vocabList = vocabWords,
                            onSettingsClick = { navController.navigate(AppRoutes.SETTINGS) },
                            feedbackManager = feedbackManager,
                            settingsViewModel = settingsViewModel,
                            onHomeClick = {
                                if (currentUsername.isNotEmpty()) navController.navigate("home/$currentUsername") { popUpTo(AppRoutes.HOME) { inclusive = true } }
                                else navController.navigate(AppRoutes.WELCOME)
                            }
                        )
                    }

                    composable(
                        route = AppRoutes.SUMMARY,
                        arguments = listOf(
                            navArgument("score") { type = NavType.IntType },
                            navArgument("total") { type = NavType.IntType }
                        )
                    ) { backStackEntry ->
                        val score = backStackEntry.arguments?.getInt("score") ?: 0
                        val total = backStackEntry.arguments?.getInt("total") ?: 0

                        QuizSummaryScreen(
                            score = score,
                            totalQuestions = total,
                            summaryList = emptyList(),
                            feedbackManager = feedbackManager,
                            settingsViewModel = settingsViewModel,
                            onHomeClick = {
                                if (currentUsername.isNotEmpty()) navController.navigate("home/$currentUsername") { popUpTo(AppRoutes.HOME) { inclusive = true } }
                                else navController.navigate(AppRoutes.WELCOME)
                            },
                            onSettingsClick = { navController.navigate(AppRoutes.SETTINGS) },
                            onFinishClick = {
                                if (currentUsername.isNotEmpty()) navController.navigate("home/$currentUsername") { popUpTo(AppRoutes.HOME) { inclusive = true } }
                                else navController.navigate(AppRoutes.WELCOME)
                            }
                        )
                    }

                    // ---------------------------------------------------------
                    // 🔹 JUEGO CONJUGACIÓN COMPLETAR
                    // ---------------------------------------------------------

                    composable(AppRoutes.CONJUGACION_COMPLETAR_GAME) {
                        val vm: ConjugacionCompletarViewModel = viewModel()
                        val uiState = vm.uiState.value

                        var selectedLessonId by remember { mutableStateOf<String?>(null) }

                        androidx.activity.compose.BackHandler(enabled = selectedLessonId != null || uiState.isReviewMode) {
                            if (uiState.isReviewMode) {
                                vm.backToSummary() // Si revisa, vuelve al resumen
                            } else {
                                selectedLessonId = null // Si elige lección, vuelve al menú
                            }
                        }

                        LaunchedEffect(Unit) {
                            vm.loadAll(currentClassCode)
                            vm.loadCoins(currentUsername)
                        }

                        val lessons = remember(vm.fullList) { vm.fullList.map { it.lessonId }.distinct() }

                        LaunchedEffect(lessons, vm.fullList) {
                            if (lessons.isEmpty() && vm.fullList.isNotEmpty() && selectedLessonId == null) {
                                vm.startGameWithAllContent()
                                selectedLessonId = "ALL_CONTENT"
                            }
                        }

                        when {
                            uiState.isLoading -> { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }

                            selectedLessonId == null -> {
                                if (lessons.isEmpty()) {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("No hay preguntas disponibles", color = Color.White)
                                            Spacer(Modifier.height(16.dp))
                                            Button(onClick = { navController.popBackStack() }) { Text("Volver") }
                                        }
                                    }
                                } else {
                                    LessonSelectScreen(
                                        lessons = lessons,
                                        settingsViewModel = settingsViewModel,
                                        onLessonSelected = { id ->
                                            selectedLessonId = id
                                            vm.startGame(id)
                                        },
                                        onHomeClick = { navController.popBackStack() },
                                        onSettingsClick = { navController.navigate(AppRoutes.SETTINGS) }
                                    )
                                }
                            }

                            uiState.showSummaryScreen -> {
                                QuizSummaryScreen(
                                    score = uiState.puntos,
                                    totalQuestions = uiState.totalQuestions,
                                    summaryList = uiState.summaryList,
                                    onHomeClick = { navController.navigate("home/$currentUsername") { popUpTo(AppRoutes.HOME) {inclusive = true} } },
                                    onFinishClick = { navController.navigate("home/$currentUsername") { popUpTo(AppRoutes.HOME) {inclusive = true} } },
                                    feedbackManager = feedbackManager,
                                    settingsViewModel = settingsViewModel,
                                    onSettingsClick = { navController.navigate(AppRoutes.SETTINGS) },
                                    onQuestionClick = { index -> vm.activateReviewMode(index) }
                                )
                            }

                            else -> {
                                com.brightfutures.ui.screens.conjugacion.ConjugacionCompletarGameScreen(
                                    uiState = uiState,
                                    onUserAnswerChange = vm::onUserAnswerChange,
                                    onNext = vm::nextQuestion,
                                    onPrev = vm::previousQuestion,
                                    onFinish = { vm.finishGame(currentUsername, currentUserId) },
                                    onHint = { vm.buyHint(currentUsername) },
                                    onBackArrow = {
                                        if (selectedLessonId == "ALL_CONTENT") navController.popBackStack() else selectedLessonId = null
                                    },
                                    onHome = { navController.navigate("home/$currentUsername") { popUpTo(AppRoutes.HOME) {inclusive = true} } },
                                    onBackToSummary = { vm.backToSummary() }
                                )
                            }
                        }
                    }

                    // ---------------------------------------------------------
                    // 🔹 NUEVO: RUTAS PROFESOR (Añadir/Listar para Completar)
                    // ---------------------------------------------------------

                    // Añadir (Add)
                    composable("${AppRoutes.ADD_CONJUGACION_COMPLETAR_ADD}/{classCode}") { entry ->
                        val code = entry.arguments?.getString("classCode") ?: ""
                        val vm: AddConjugacionCompletarViewModel = viewModel()
                        LaunchedEffect(Unit) { vm.setClassCode(code) }
                        AddConjugacionCompletarScreen(
                            uiState = vm.uiState.value,
                            onQuestionChange = vm::onQuestionChange,
                            onAnswerChange = vm::onAnswerChange,
                            onLessonIdChange = vm::onLessonIdChange,
                            onSave = vm::save,
                            onBack = { navController.popBackStack() },
                            onVisibilityChange = { vm.onVisibilityChange(it) },
                            id = null
                        )
                    }

                    // Editar (Edit)
                    composable("${AppRoutes.ADD_CONJUGACION_COMPLETAR_EDIT}/{id}") { entry ->
                        val id = entry.arguments?.getString("id")
                        val vm: AddConjugacionCompletarViewModel = viewModel()
                        LaunchedEffect(id) { id?.let { vm.loadById(it) } }
                        AddConjugacionCompletarScreen(
                            uiState = vm.uiState.value,
                            onQuestionChange = vm::onQuestionChange,
                            onAnswerChange = vm::onAnswerChange,
                            onLessonIdChange = vm::onLessonIdChange,
                            onSave = { id?.let { vm.update(it) } },
                            onBack = { navController.popBackStack() },
                            onVisibilityChange = { vm.onVisibilityChange(it) },
                            id = id
                        )
                    }

                    // Listar
                    composable("${AppRoutes.LIST_CONJUGACION_COMPLETAR}/{classCode}") { entry ->
                        val code = entry.arguments?.getString("classCode") ?: ""
                        val vm: AddConjugacionCompletarViewModel = viewModel()
                        ListConjugacionCompletarScreen(
                            uiState = vm.uiState.value,
                            onLoad = { vm.loadByClassCode(code) },
                            onEdit = { item -> navController.navigate("${AppRoutes.ADD_CONJUGACION_COMPLETAR_EDIT}/${item.id}") },
                            onDelete = vm::delete,
                            onBack = { navController.popBackStack() },
                            onToggleLessonVisibility = { lesson, visible ->
                                vm.toggleLessonVisibility(lesson, visible)
                            }

                        )
                    }

                    // --- SELECTOR DE FRASES ---
                    composable(AppRoutes.FRASE_MODE_SELECTOR) {
                        com.brightfutures.ui.screens.frases.FraseModeSelectorScreen(
                            onOpcionesClick = { navController.navigate(AppRoutes.FRASES_OPCIONES) },
                            onCompletarClick = { navController.navigate(AppRoutes.FRASE_COMPLETAR_GAME) },
                            onHomeClick = { navController.popBackStack() }
                        )
                    }

                    // ---------------------------------------------------------
                    // 🔹 FRASES COMPLETAR
                    // ---------------------------------------------------------
                    composable(AppRoutes.FRASE_COMPLETAR_GAME) {
                        val vm: com.brightfutures.viewmodel.FraseCompletarGameViewModel = viewModel()
                        val uiState = vm.uiState.value

                        var selectedLessonId by remember { mutableStateOf<String?>(null) }

                        // Manejo del botón atrás físico
                        androidx.activity.compose.BackHandler(enabled = selectedLessonId != null || uiState.isReviewMode) {
                            if (uiState.isReviewMode) vm.backToSummary()
                            else selectedLessonId = null
                        }

                        LaunchedEffect(Unit) {
                            vm.loadAll(currentClassCode)
                            if (currentUsername.isNotEmpty()) vm.loadCoins(currentUsername)
                        }

                        val lessons = remember(vm.fullList) {
                            vm.fullList.map { it.lessonId }.distinct().filter { it.isNotBlank() }
                        }

                        LaunchedEffect(lessons, vm.fullList) {
                            if (lessons.isEmpty() && vm.fullList.isNotEmpty() && selectedLessonId == null) {
                                vm.startGameWithAllContent()
                                selectedLessonId = "ALL_CONTENT"
                            }
                        }

                        when {
                            uiState.isLoading -> {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator()
                                }
                            }

                            selectedLessonId == null -> {
                                if (lessons.isEmpty()) {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("No hay frases disponibles", color = Color.White)
                                            Spacer(Modifier.height(16.dp))
                                            Button(onClick = { navController.popBackStack() }) { Text("Volver") }
                                        }
                                    }
                                } else {
                                    LessonSelectScreen(
                                        lessons = lessons,
                                        settingsViewModel = settingsViewModel,
                                        onLessonSelected = { id ->
                                            selectedLessonId = id
                                            vm.startGame(id)
                                        },
                                        onHomeClick = { navController.popBackStack() },
                                        onSettingsClick = { navController.navigate(AppRoutes.SETTINGS) }
                                    )
                                }
                            }

                            uiState.showSummaryScreen -> {
                                QuizSummaryScreen(
                                    score = uiState.puntos,
                                    totalQuestions = uiState.totalQuestions,
                                    summaryList = uiState.summaryList,
                                    onHomeClick = {
                                        selectedLessonId = null
                                        navController.navigate("home/$currentUsername") { popUpTo(AppRoutes.HOME) {inclusive = true} }
                                    },
                                    onFinishClick = {
                                        selectedLessonId = null
                                        navController.navigate("home/$currentUsername") { popUpTo(AppRoutes.HOME) {inclusive = true} }
                                    },
                                    feedbackManager = feedbackManager,
                                    settingsViewModel = settingsViewModel,
                                    onSettingsClick = { navController.navigate(AppRoutes.SETTINGS) },

                                    // --- CONEXIÓN MODO REVISIÓN ---
                                    onQuestionClick = { index -> vm.activateReviewMode(index) }
                                )
                            }

                            else -> {
                                com.brightfutures.ui.screens.frases.FraseCompletarGameScreen(
                                    uiState = uiState,
                                    onUserAnswerChange = vm::onUserAnswerChange,
                                    onNext = vm::nextQuestion,
                                    onPrev = vm::previousQuestion,
                                    onFinish = { vm.finishGame(currentUsername, currentUserId) },
                                    onHint = { vm.buyHint(currentUsername) },
                                    onBackArrow = {
                                        if (selectedLessonId == "ALL_CONTENT") navController.popBackStack() else selectedLessonId = null
                                    },
                                    onHome = { navController.navigate("home/$currentUsername") { popUpTo(AppRoutes.HOME) {inclusive = true} } },

                                    onBackToSummary = { vm.backToSummary() }
                                )
                            }
                        }
                    }

                    // --- RUTAS PROFESOR FRASES COMPLETAR ---
                    composable("${AppRoutes.ADD_FRASE_COMPLETAR_ADD}/{classCode}") { entry ->
                        val code = entry.arguments?.getString("classCode") ?: ""
                        val vm: com.brightfutures.viewmodel.AddFraseCompletarViewModel = viewModel()
                        LaunchedEffect(Unit) { vm.setClassCode(code) }
                        com.brightfutures.ui.screens.opcionesprofesora.AddFraseCompletarScreen(
                            uiState = vm.uiState.value,
                            onQuestionChange = vm::onQuestionChange,
                            onAnswerChange = vm::onAnswerChange,
                            onLessonIdChange = vm::onLessonIdChange,
                            onSave = vm::save,
                            onBack = { navController.popBackStack() },
                            onVisibilityChange = { vm.onVisibilityChange(it) },
                            id = null
                        )
                    }

                    composable("${AppRoutes.ADD_FRASE_COMPLETAR_EDIT}/{id}") { entry ->
                        val id = entry.arguments?.getString("id")
                        val vm: com.brightfutures.viewmodel.AddFraseCompletarViewModel = viewModel()
                        LaunchedEffect(id) { id?.let { vm.loadById(it) } }
                        com.brightfutures.ui.screens.opcionesprofesora.AddFraseCompletarScreen(
                            uiState = vm.uiState.value,
                            onQuestionChange = vm::onQuestionChange,
                            onAnswerChange = vm::onAnswerChange,
                            onLessonIdChange = vm::onLessonIdChange,
                            onSave = { id?.let { vm.update(it) } },
                            onBack = { navController.popBackStack() },
                            onVisibilityChange = { vm.onVisibilityChange(it) },
                            id = id
                        )
                    }

                    composable("${AppRoutes.LIST_FRASE_COMPLETAR}/{classCode}") { entry ->
                        val code = entry.arguments?.getString("classCode") ?: ""
                        val vm: com.brightfutures.viewmodel.AddFraseCompletarViewModel = viewModel()
                        com.brightfutures.ui.screens.opcionesprofesora.ListFraseCompletarScreen(
                            uiState = vm.uiState.value,
                            onLoad = { vm.loadByClassCode(code) },
                            onEdit = { item -> navController.navigate("${AppRoutes.ADD_FRASE_COMPLETAR_EDIT}/${item.id}") },
                            onDelete = vm::delete,
                            onBack = { navController.popBackStack() },
                            onToggleLessonVisibility = { lesson, visible ->
                                vm.toggleLessonVisibility(lesson, visible)
                            }
                        )
                    }
                }
            }
        }
    }
}