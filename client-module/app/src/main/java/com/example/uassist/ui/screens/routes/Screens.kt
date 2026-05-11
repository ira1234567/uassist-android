package com.example.uassist.ui.screens.routes

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable

sealed class Screen(val route: String) {
    //авторизація
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object ForgotPassword : Screen("forgot_password")
    data object EmailSent : Screen("email_sent")
    data object City : Screen("city")

    //головні вкладки
    data object News : Screen("news")
    data object NewsDetail : Screen("news_detail/{newsId}") {
        fun createRoute(id: Long) = "news_detail/$id"
    }
    data object Services : Screen("services")
    data object Aid : Screen("aid")
    data object Profile : Screen("profile")
    data object Notification : Screen ("notification")
}
@Serializable
data class MapRoute(val type: String)


fun Screen.getTitle(): String {
    return when (this) {
        Screen.News -> "Новини"
        Screen.Services -> "Сервіси"
        Screen.Aid -> "Допомога"
        Screen.Profile -> "Меню"
        Screen.Notification -> "Сповіщення"
        Screen.NewsDetail -> "Деталі новини"
        Screen.Login -> "Вхід"
        Screen.Register -> "Реєстрація"
        Screen.ForgotPassword -> "Забули пароль"
        Screen.EmailSent -> "Лист відправлено"
        Screen.City -> "Місто"
    }
}